package com.hamclock.dx.data.clockdata

import android.content.Context
import com.hamclock.dx.domain.model.ClockDataFreshness
import com.hamclock.dx.domain.model.ClockStationData
import com.hamclock.dx.domain.model.DemoClockData
import com.hamclock.dx.domain.model.PropagationBand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.w3c.dom.Element
import java.io.IOException
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.xml.parsers.DocumentBuilderFactory
import org.xml.sax.InputSource
import kotlin.math.roundToInt

data class ClockDataLoadResult(
    val data: ClockStationData,
    val message: String? = null,
)

private data class SpaceWeatherSnapshot(
    val kp: Double,
    val aRunning: Int,
    val sfi: Int,
    val ssn: Int,
    val kpTimeTag: String,
    val sfiTimeTag: String,
    val ssnTimeTag: String,
    val fetchedAtEpochMillis: Long,
)

private data class HamQslSnapshot(
    val sfi: String,
    val aIndex: String,
    val kIndex: String,
    val xray: String,
    val sunspots: String,
    val solarWind: String,
    val geomag: String,
    val noise: String,
    val bands: List<PropagationBand>,
    val updatedText: String,
    val fetchedAtEpochMillis: Long,
)

class LiveClockDataRepository(context: Context) {
    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun cachedOrDemo(): ClockStationData {
        val noaa = readNoaaCache()
        val hamQsl = readHamQslCache()
        return if (noaa != null && hamQsl != null) {
            combine(noaa, hamQsl, ClockDataFreshness.CACHED)
        } else {
            DemoClockData
        }
    }

    suspend fun loadLatest(): ClockDataLoadResult = coroutineScope {
        val noaaResult = async(Dispatchers.IO) {
            runCatching { fetchNoaa() }
        }
        val hamQslResult = async(Dispatchers.IO) {
            runCatching { fetchHamQsl() }
        }

        val freshNoaa = noaaResult.await().getOrNull()
        val freshHamQsl = hamQslResult.await().getOrNull()
        freshNoaa?.let(::writeNoaaCache)
        freshHamQsl?.let(::writeHamQslCache)

        val noaa = freshNoaa ?: readNoaaCache()
        val hamQsl = freshHamQsl ?: readHamQslCache()
        when {
            noaa != null && hamQsl != null -> {
                val freshness = if (freshNoaa != null && freshHamQsl != null) {
                    ClockDataFreshness.LIVE
                } else {
                    ClockDataFreshness.CACHED
                }
                ClockDataLoadResult(
                    data = combine(noaa, hamQsl, freshness),
                    message = if (freshness == ClockDataFreshness.CACHED) {
                        "部分数据源使用缓存"
                    } else {
                        null
                    },
                )
            }

            else -> ClockDataLoadResult(
                data = DemoClockData.copy(
                    updatedText = "无法连接 NOAA / HamQSL",
                ),
                message = "无法连接 NOAA / HamQSL",
            )
        }
    }

    private fun combine(
        noaa: SpaceWeatherSnapshot,
        hamQsl: HamQslSnapshot,
        freshness: ClockDataFreshness,
    ): ClockStationData {
        val fetchedAt = maxOf(noaa.fetchedAtEpochMillis, hamQsl.fetchedAtEpochMillis)
        val time = DateTimeFormatter.ofPattern("HH:mm")
            .withZone(ZoneOffset.UTC)
            .format(Instant.ofEpochMilli(fetchedAt))
        return ClockStationData(
            sfi = noaa.sfi.toString(),
            sunspots = noaa.ssn.toString(),
            kIndex = formatKp(noaa.kp),
            aIndex = noaa.aRunning.toString(),
            xray = hamQsl.xray,
            solarWind = hamQsl.solarWind,
            geomag = hamQsl.geomag,
            noise = hamQsl.noise,
            bands = hamQsl.bands,
            sourceText = when (freshness) {
                ClockDataFreshness.LIVE -> "NOAA SWPC + HamQSL"
                ClockDataFreshness.CACHED -> "OFFLINE CACHE"
                ClockDataFreshness.DEMO -> "DEMO DATA"
            },
            updatedText = when (freshness) {
                ClockDataFreshness.LIVE -> "更新 $time UTC"
                ClockDataFreshness.CACHED -> "缓存 $time UTC"
                ClockDataFreshness.DEMO -> "等待实时数据"
            },
            freshness = freshness,
        )
    }

    private fun fetchNoaa(): SpaceWeatherSnapshot {
        val kpPayload = requestText(KP_URL)
        val sfiPayload = requestText(SFI_URL)
        val ssnPayload = requestText(SSN_URL)
        return parseNoaa(kpPayload, sfiPayload, ssnPayload, System.currentTimeMillis())
    }

    private fun fetchHamQsl(): HamQslSnapshot {
        val payload = requestText(HAMQSL_URL)
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            isExpandEntityReferences = false
        }
        runCatching {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }
        val document = factory.newDocumentBuilder().parse(InputSource(StringReader(payload)))

        fun tag(name: String): String =
            document.getElementsByTagName(name).item(0)?.textContent?.trim().orEmpty()

        val bands = mutableMapOf<Pair<String, String>, String>()
        val nodes = document.getElementsByTagName("band")
        for (index in 0 until nodes.length) {
            val node = nodes.item(index) as? Element ?: continue
            val band = node.getAttribute("name").trim()
            val period = node.getAttribute("time").trim().lowercase()
            bands[band to period] = node.textContent.trim()
        }
        val orderedBands = listOf("80m-40m", "30m-20m", "17m-15m", "12m-10m")
            .map { name ->
                PropagationBand(
                    name = name,
                    day = bands[name to "day"] ?: "Unknown",
                    night = bands[name to "night"] ?: "Unknown",
                )
            }
        return HamQslSnapshot(
            sfi = tag("solarflux").ifBlank { "--" },
            aIndex = tag("aindex").ifBlank { "--" },
            kIndex = tag("kindex").ifBlank { "--" },
            xray = tag("xray").ifBlank { "--" },
            sunspots = tag("sunspots").ifBlank { "--" },
            solarWind = tag("solarwind").ifBlank { "--" },
            geomag = tag("geomagfield").ifBlank { "--" },
            noise = tag("signalnoise").ifBlank { "--" },
            bands = orderedBands,
            updatedText = tag("updated"),
            fetchedAtEpochMillis = System.currentTimeMillis(),
        )
    }

    private fun requestText(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 18_000
            setRequestProperty("User-Agent", "HAMClock-Solo/0.2")
        }
        return try {
            val status = connection.responseCode
            if (status !in 200..299) throw IOException("HTTP $status")
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseNoaa(
        kpPayload: String,
        sfiPayload: String,
        ssnPayload: String,
        fetchedAtEpochMillis: Long,
    ): SpaceWeatherSnapshot {
        val kpArray = JSONArray(kpPayload)
        var latestKpTime = ""
        var kp = 0.0
        var aRunning = 0
        for (index in 0 until kpArray.length()) {
            val item = kpArray.getJSONObject(index)
            val time = item.optString("time_tag")
            if (time > latestKpTime) {
                latestKpTime = time
                kp = item.optDouble("Kp")
                aRunning = item.optInt("a_running")
            }
        }

        val fluxArray = JSONArray(sfiPayload)
        var latestFluxTime = ""
        var sfi = 0
        for (index in 0 until fluxArray.length()) {
            val item = fluxArray.getJSONObject(index)
            val time = item.optString("time_tag")
            val flux = item.optDouble("flux")
            if (item.optInt("frequency") == 2800 && flux > 0 && time > latestFluxTime) {
                latestFluxTime = time
                sfi = flux.roundToInt()
            }
        }

        val ssnArray = JSONArray(ssnPayload)
        var latestSsnTime = ""
        var ssn = 0.0
        for (index in 0 until ssnArray.length()) {
            val item = ssnArray.getJSONObject(index)
            val time = item.optString("time-tag")
            val observed = item.optDouble("observed_swpc_ssn", -1.0)
            val monthly = item.optDouble("ssn", -1.0)
            val value = if (observed > 0.0) observed else monthly
            if (value > 0.0 && time > latestSsnTime) {
                latestSsnTime = time
                ssn = value
            }
        }
        check(latestKpTime.isNotBlank() && latestFluxTime.isNotBlank() && latestSsnTime.isNotBlank()) {
            "NOAA payload is incomplete"
        }
        return SpaceWeatherSnapshot(
            kp = kp,
            aRunning = aRunning,
            sfi = sfi,
            ssn = ssn.roundToInt(),
            kpTimeTag = latestKpTime,
            sfiTimeTag = latestFluxTime,
            ssnTimeTag = latestSsnTime,
            fetchedAtEpochMillis = fetchedAtEpochMillis,
        )
    }

    private fun writeNoaaCache(snapshot: SpaceWeatherSnapshot) {
        val json = JSONObject()
            .put("kp", snapshot.kp)
            .put("aRunning", snapshot.aRunning)
            .put("sfi", snapshot.sfi)
            .put("ssn", snapshot.ssn)
            .put("kpTimeTag", snapshot.kpTimeTag)
            .put("sfiTimeTag", snapshot.sfiTimeTag)
            .put("ssnTimeTag", snapshot.ssnTimeTag)
            .put("fetchedAt", snapshot.fetchedAtEpochMillis)
        preferences.edit().putString(KEY_NOAA, json.toString()).apply()
    }

    private fun readNoaaCache(): SpaceWeatherSnapshot? {
        val raw = preferences.getString(KEY_NOAA, null) ?: return null
        return runCatching {
            val json = JSONObject(raw)
            SpaceWeatherSnapshot(
                kp = json.getDouble("kp"),
                aRunning = json.getInt("aRunning"),
                sfi = json.getInt("sfi"),
                ssn = json.getInt("ssn"),
                kpTimeTag = json.getString("kpTimeTag"),
                sfiTimeTag = json.getString("sfiTimeTag"),
                ssnTimeTag = json.getString("ssnTimeTag"),
                fetchedAtEpochMillis = json.getLong("fetchedAt"),
            )
        }.getOrNull()
    }

    private fun writeHamQslCache(snapshot: HamQslSnapshot) {
        val bands = JSONArray()
        snapshot.bands.forEach { band ->
            bands.put(
                JSONObject()
                    .put("name", band.name)
                    .put("day", band.day)
                    .put("night", band.night),
            )
        }
        val json = JSONObject()
            .put("sfi", snapshot.sfi)
            .put("aIndex", snapshot.aIndex)
            .put("kIndex", snapshot.kIndex)
            .put("xray", snapshot.xray)
            .put("sunspots", snapshot.sunspots)
            .put("solarWind", snapshot.solarWind)
            .put("geomag", snapshot.geomag)
            .put("noise", snapshot.noise)
            .put("bands", bands)
            .put("updatedText", snapshot.updatedText)
            .put("fetchedAt", snapshot.fetchedAtEpochMillis)
        preferences.edit().putString(KEY_HAMQSL, json.toString()).apply()
    }

    private fun readHamQslCache(): HamQslSnapshot? {
        val raw = preferences.getString(KEY_HAMQSL, null) ?: return null
        return runCatching {
            val json = JSONObject(raw)
            val bandsArray = json.getJSONArray("bands")
            val bands = mutableListOf<PropagationBand>()
            for (index in 0 until bandsArray.length()) {
                val item = bandsArray.getJSONObject(index)
                bands += PropagationBand(
                    name = item.getString("name"),
                    day = item.getString("day"),
                    night = item.getString("night"),
                )
            }
            HamQslSnapshot(
                sfi = json.getString("sfi"),
                aIndex = json.getString("aIndex"),
                kIndex = json.getString("kIndex"),
                xray = json.getString("xray"),
                sunspots = json.getString("sunspots"),
                solarWind = json.getString("solarWind"),
                geomag = json.getString("geomag"),
                noise = json.getString("noise"),
                bands = bands,
                updatedText = json.getString("updatedText"),
                fetchedAtEpochMillis = json.getLong("fetchedAt"),
            )
        }.getOrNull()
    }

    private fun formatKp(value: Double): String {
        val rounded = kotlin.math.round(value * 3.0) / 3.0
        return if (rounded == rounded.toInt().toDouble()) {
            rounded.toInt().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", rounded)
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "live_clock_data"
        const val KEY_NOAA = "noaa"
        const val KEY_HAMQSL = "hamqsl"
        const val KP_URL =
            "https://services.swpc.noaa.gov/products/noaa-planetary-k-index.json"
        const val SFI_URL =
            "https://services.swpc.noaa.gov/json/f107_cm_flux.json"
        const val SSN_URL =
            "https://services.swpc.noaa.gov/json/solar-cycle/observed-solar-cycle-indices.json"
        const val HAMQSL_URL = "https://www.hamqsl.com/solarxml.php"
    }
}
