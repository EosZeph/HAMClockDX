package com.hamclock.dx.domain.model

enum class PrimaryTimeZone {
    UTC,
    LOCAL,
}

enum class ClockLayout(val label: String) {
    HAMCLOCK("HamClock"),
    CLASSIC("经典双栏"),
    MINIMAL("极简大字"),
    RETRO("复古面板"),
}

enum class ClockThemeStyle(val label: String) {
    DEEP_SPACE("深空黑"),
    AMBER("琥珀荧光"),
}

enum class ClockBoardMode(val label: String) {
    STANDARD("标准"),
    CONTEST("比赛"),
    PROPAGATION("传播"),
}

enum class DataRefreshInterval(val minutes: Int, val label: String) {
    FIFTEEN(15, "15 分钟"),
    THIRTY(30, "30 分钟"),
    SIXTY(60, "60 分钟"),
}

enum class ClockDataFreshness {
    LIVE,
    CACHED,
    DEMO,
}

data class ClockSettings(
    val callsign: String = "",
    val grid: String = "",
    val primaryTimeZone: PrimaryTimeZone = PrimaryTimeZone.UTC,
    val layout: ClockLayout = ClockLayout.HAMCLOCK,
    val theme: ClockThemeStyle = ClockThemeStyle.DEEP_SPACE,
    val boardMode: ClockBoardMode = ClockBoardMode.STANDARD,
    val showSeconds: Boolean = true,
    val showLocal: Boolean = true,
    val showDate: Boolean = true,
    val showGrid: Boolean = true,
    val showBands: Boolean = true,
    val showDataInfo: Boolean = true,
    val dataRefreshInterval: DataRefreshInterval = DataRefreshInterval.THIRTY,
    val fontScale: Float = 1.0f,
)

data class ClockPresentation(
    val primaryTime: String,
    val primaryLabel: String,
    val secondaryTime: String,
    val secondaryLabel: String,
    val dateText: String,
)

data class PropagationBand(
    val name: String,
    val day: String,
    val night: String,
) {
    val best: String
        get() = when {
            day.contains("GOOD", ignoreCase = true) || night.contains("GOOD", ignoreCase = true) -> "GOOD"
            day.contains("FAIR", ignoreCase = true) || night.contains("FAIR", ignoreCase = true) -> "FAIR"
            day.contains("POOR", ignoreCase = true) || night.contains("POOR", ignoreCase = true) -> "POOR"
            else -> "UNKNOWN"
        }
}

data class ClockStationData(
    val sfi: String,
    val sunspots: String,
    val kIndex: String,
    val aIndex: String,
    val xray: String,
    val solarWind: String,
    val geomag: String,
    val noise: String,
    val bands: List<PropagationBand>,
    val sourceText: String,
    val updatedText: String,
    val freshness: ClockDataFreshness = ClockDataFreshness.DEMO,
)

val DemoClockData = ClockStationData(
    sfi = "82",
    sunspots = "36",
    kIndex = "1",
    aIndex = "6",
    xray = "B1.2",
    solarWind = "370.2",
    geomag = "QUIET",
    noise = "S0-S1",
    bands = listOf(
        PropagationBand("80m-40m", "Fair", "Good"),
        PropagationBand("30m-20m", "Fair", "Fair"),
        PropagationBand("17m-15m", "Poor", "Poor"),
        PropagationBand("12m-10m", "Poor", "Poor"),
    ),
    sourceText = "DEMO DATA",
    updatedText = "等待 NOAA / HamQSL",
    freshness = ClockDataFreshness.DEMO,
)
