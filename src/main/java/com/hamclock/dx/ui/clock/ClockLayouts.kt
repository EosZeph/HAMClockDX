package com.hamclock.dx.ui.clock

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamclock.dx.domain.model.ClockBoardMode
import com.hamclock.dx.domain.model.ClockDataFreshness
import com.hamclock.dx.domain.model.ClockLayout
import com.hamclock.dx.domain.model.ClockPresentation
import com.hamclock.dx.domain.model.ClockSettings
import com.hamclock.dx.domain.model.ClockStationData
import com.hamclock.dx.domain.model.PrimaryTimeZone
import com.hamclock.dx.domain.model.PropagationBand
import com.hamclock.dx.data.callsign.CallsignResolver
import com.hamclock.dx.ui.theme.ClockPalette
import com.hamclock.dx.ui.theme.LocalClockPalette
import kotlin.math.roundToInt

@Composable
internal fun ClockLayoutContent(
    layout: ClockLayout,
    settings: ClockSettings,
    presentation: ClockPresentation,
    data: ClockStationData,
    compactHeight: Boolean,
    reserveControlsSpace: Boolean,
    isRefreshing: Boolean,
    onTogglePrimaryTimeZone: () -> Unit,
    onRefreshData: () -> Unit,
) {
    when (layout) {
        ClockLayout.HAMCLOCK -> HamclockLayout(
            settings = settings,
            presentation = presentation,
            data = data,
            compactHeight = compactHeight,
            reserveControlsSpace = reserveControlsSpace,
            isRefreshing = isRefreshing,
            onTogglePrimaryTimeZone = onTogglePrimaryTimeZone,
            onRefreshData = onRefreshData,
        )

        ClockLayout.CLASSIC -> ClassicLayout(
            settings = settings,
            presentation = presentation,
            data = data,
            compactHeight = compactHeight,
            reserveControlsSpace = reserveControlsSpace,
            isRefreshing = isRefreshing,
            onTogglePrimaryTimeZone = onTogglePrimaryTimeZone,
            onRefreshData = onRefreshData,
        )

        ClockLayout.MINIMAL -> MinimalLayout(
            settings = settings,
            presentation = presentation,
            data = data,
            compactHeight = compactHeight,
            reserveControlsSpace = reserveControlsSpace,
            isRefreshing = isRefreshing,
            onTogglePrimaryTimeZone = onTogglePrimaryTimeZone,
            onRefreshData = onRefreshData,
        )

        ClockLayout.RETRO -> RetroLayout(
            settings = settings,
            presentation = presentation,
            data = data,
            compactHeight = compactHeight,
            reserveControlsSpace = reserveControlsSpace,
            isRefreshing = isRefreshing,
            onTogglePrimaryTimeZone = onTogglePrimaryTimeZone,
            onRefreshData = onRefreshData,
        )
    }
}

@Composable
private fun HamclockLayout(
    settings: ClockSettings,
    presentation: ClockPresentation,
    data: ClockStationData,
    compactHeight: Boolean,
    reserveControlsSpace: Boolean,
    isRefreshing: Boolean,
    onTogglePrimaryTimeZone: () -> Unit,
    onRefreshData: () -> Unit,
) {
    val palette = LocalClockPalette.current
    val scale = settings.layoutScale(compactHeight)
    val pad = if (compactHeight) 18.dp else 34.dp
    val metrics = metricsFor(settings.boardMode, data)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = pad, vertical = if (compactHeight) 12.dp else 22.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StationHeader(settings = settings, compactHeight = compactHeight, modifier = Modifier.weight(1f))
            if (settings.showDate) {
                Text(
                    text = presentation.dateText,
                    color = palette.dim,
                    fontSize = (if (compactHeight) 10 else 12).sp * scale,
                    modifier = Modifier.padding(
                        end = if (reserveControlsSpace) 104.dp else 0.dp,
                    ),
                )
            }
        }
        Spacer(Modifier.height(if (compactHeight) 7.dp else 12.dp))
        HorizontalDivider(color = palette.divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(5f)
                    .timeToggle(
                        primaryTimeZone = settings.primaryTimeZone,
                        presentation = presentation,
                        onToggle = onTogglePrimaryTimeZone,
                    ),
            ) {
                Text(
                    text = presentation.primaryLabel,
                    color = palette.dim,
                    fontSize = (if (compactHeight) 9 else 10).sp * scale,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.sp,
                )
                TimeText(
                    time = presentation.primaryTime,
                    color = palette.foreground,
                    fontSize = (if (compactHeight) 72 else 92).sp * scale,
                    fontWeight = FontWeight.Light,
                )
                if (settings.showLocal) {
                    SecondaryTimeLine(
                        presentation = presentation,
                        color = palette.accent,
                        compactHeight = compactHeight,
                        scale = scale,
                    )
                }
            }
            Spacer(Modifier.width(if (compactHeight) 18.dp else 34.dp))
            MetricTable(
                metrics = metrics,
                palette = palette,
                compactHeight = compactHeight,
                scale = scale,
                modifier = Modifier.weight(4f),
            )
        }
        HorizontalDivider(color = palette.divider)
        Spacer(Modifier.height(if (compactHeight) 6.dp else 10.dp))
        if (settings.showBands) {
            BandRail(
                bands = data.bands,
                palette = palette,
                compactHeight = compactHeight,
                scale = scale,
            )
        }
        if (settings.showDataInfo) {
            Spacer(Modifier.height(if (compactHeight) 5.dp else 8.dp))
            DataStatusLine(
                data = data,
                palette = palette,
                compactHeight = compactHeight,
                scale = scale,
                isRefreshing = isRefreshing,
                onRefresh = onRefreshData,
            )
        }
    }
}

@Composable
private fun ClassicLayout(
    settings: ClockSettings,
    presentation: ClockPresentation,
    data: ClockStationData,
    compactHeight: Boolean,
    reserveControlsSpace: Boolean,
    isRefreshing: Boolean,
    onTogglePrimaryTimeZone: () -> Unit,
    onRefreshData: () -> Unit,
) {
    val palette = LocalClockPalette.current
    val scale = settings.layoutScale(compactHeight)
    val horizontalPad = if (compactHeight) 22.dp else 42.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = horizontalPad, vertical = if (compactHeight) 12.dp else 24.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CallsignBlock(
                settings = settings,
                presentation = presentation,
                palette = palette,
                compactHeight = compactHeight,
                scale = scale,
                modifier = Modifier.weight(3f),
            )
            Column(
                modifier = Modifier
                    .weight(4f)
                    .timeToggle(
                        primaryTimeZone = settings.primaryTimeZone,
                        presentation = presentation,
                        onToggle = onTogglePrimaryTimeZone,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = presentation.primaryLabel,
                    color = palette.dim,
                    fontSize = (if (compactHeight) 10 else 13).sp * scale,
                    fontWeight = FontWeight.SemiBold,
                )
                TimeText(
                    time = presentation.primaryTime,
                    color = palette.foreground,
                    fontSize = (if (compactHeight) 66 else 88).sp * scale,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Center,
                )
                if (settings.showLocal) {
                    Text(
                        text = "${presentation.secondaryLabel}  ${presentation.secondaryTime}",
                        color = palette.dim,
                        fontSize = (if (compactHeight) 11 else 14).sp * scale,
                    )
                }
            }
            if (settings.showBands || settings.showDataInfo) {
                PropagationBlock(
                    settings = settings,
                    data = data,
                    palette = palette,
                    compactHeight = compactHeight,
                    scale = scale,
                    modifier = Modifier
                        .weight(3f)
                        .padding(start = if (compactHeight) 14.dp else 24.dp),
                )
            }
        }
        if (settings.showDataInfo) {
            Spacer(Modifier.height(8.dp))
            DataStatusLine(
                data = data,
                palette = palette,
                compactHeight = compactHeight,
                scale = scale,
                isRefreshing = isRefreshing,
                onRefresh = onRefreshData,
            )
        }
    }
}

@Composable
private fun MinimalLayout(
    settings: ClockSettings,
    presentation: ClockPresentation,
    data: ClockStationData,
    compactHeight: Boolean,
    reserveControlsSpace: Boolean,
    isRefreshing: Boolean,
    onTogglePrimaryTimeZone: () -> Unit,
    onRefreshData: () -> Unit,
) {
    val palette = LocalClockPalette.current
    val scale = settings.layoutScale(compactHeight)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = if (compactHeight) 14.dp else 22.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = if (reserveControlsSpace) 104.dp else 0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CallsignFlag(
                    callsign = settings.callsign,
                    fontSize = (if (compactHeight) 20 else 25).sp * scale,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = settings.callsign.ifBlank { "NOCALL" },
                    color = palette.foreground,
                    fontSize = (if (compactHeight) 20 else 26).sp * scale,
                    fontWeight = FontWeight.Bold,
                )
                if (settings.showGrid && settings.grid.isNotBlank()) {
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = settings.grid,
                        color = palette.dim,
                        fontSize = (if (compactHeight) 11 else 14).sp * scale,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.timeToggle(
                    primaryTimeZone = settings.primaryTimeZone,
                    presentation = presentation,
                    onToggle = onTogglePrimaryTimeZone,
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = presentation.primaryLabel,
                    color = palette.dim,
                    fontSize = (if (compactHeight) 9 else 11).sp * scale,
                    fontWeight = FontWeight.Bold,
                )
                TimeText(
                    time = presentation.primaryTime,
                    color = palette.foreground,
                    fontSize = (if (compactHeight) 104 else 142).sp * scale,
                    fontWeight = FontWeight.ExtraLight,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (settings.showBands) {
            BandRail(
                bands = data.bands,
                palette = palette,
                compactHeight = compactHeight,
                scale = scale,
            )
            Spacer(Modifier.height(6.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (settings.showDate) {
                Text(
                    text = presentation.dateText,
                    color = palette.dim,
                    fontSize = (if (compactHeight) 11 else 14).sp * scale,
                )
            }
            if (settings.showLocal) {
                Spacer(Modifier.width(14.dp))
                Text(
                    text = "${presentation.secondaryLabel}  ${presentation.secondaryTime}",
                    color = palette.dim,
                    fontSize = (if (compactHeight) 11 else 14).sp * scale,
                )
            }
            Spacer(Modifier.weight(1f))
            if (settings.showDataInfo) {
                ValuePair("SFI", data.sfi, palette, compactHeight, scale)
                Spacer(Modifier.width(10.dp))
                ValuePair("A", data.aIndex, palette, compactHeight, scale)
                Spacer(Modifier.width(10.dp))
                ValuePair("K", data.kIndex, palette, compactHeight, scale)
            }
        }
        if (settings.showDataInfo) {
            Spacer(Modifier.height(5.dp))
            DataStatusLine(
                data = data,
                palette = palette,
                compactHeight = compactHeight,
                scale = scale,
                isRefreshing = isRefreshing,
                onRefresh = onRefreshData,
            )
        }
    }
}

@Composable
private fun RetroLayout(
    settings: ClockSettings,
    presentation: ClockPresentation,
    data: ClockStationData,
    compactHeight: Boolean,
    reserveControlsSpace: Boolean,
    isRefreshing: Boolean,
    onTogglePrimaryTimeZone: () -> Unit,
    onRefreshData: () -> Unit,
) {
    val palette = LocalClockPalette.current
    val scale = settings.layoutScale(compactHeight)
    val outerPad = if (compactHeight) 10.dp else 18.dp
    val panelPad = if (compactHeight) 14.dp else 22.dp
    val borderShape = RoundedCornerShape(14.dp)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(outerPad),
    ) {
        val narrow = maxWidth < 720.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, palette.foreground.copy(alpha = 0.25f), borderShape)
                .background(palette.foreground.copy(alpha = 0.03f), borderShape)
                .padding(horizontal = panelPad, vertical = if (compactHeight) 10.dp else 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = if (reserveControlsSpace) 96.dp else 0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CallsignFlag(
                        callsign = settings.callsign,
                        fontSize = (if (compactHeight) 21 else 27).sp * scale,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = settings.callsign.ifBlank { "NOCALL" },
                        color = palette.foreground,
                        fontSize = (if (compactHeight) 20 else 28).sp * scale,
                        fontWeight = FontWeight.Bold,
                    )
                    if (settings.showGrid && settings.grid.isNotBlank()) {
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = settings.grid,
                            color = palette.accent,
                            fontSize = (if (compactHeight) 10 else 13).sp * scale,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Column(
                    modifier = Modifier.timeToggle(
                        primaryTimeZone = settings.primaryTimeZone,
                        presentation = presentation,
                        onToggle = onTogglePrimaryTimeZone,
                    ),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(
                        text = presentation.primaryLabel,
                        color = palette.dim,
                        fontSize = (if (compactHeight) 9 else 11).sp * scale,
                    )
                    TimeText(
                        time = presentation.primaryTime,
                        color = palette.foreground,
                        fontSize = (if (compactHeight) 34 else 44).sp * scale,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.End,
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = if (compactHeight) 7.dp else 10.dp),
                color = palette.divider,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (settings.showDataInfo) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MetricGauge(
                            value = data.sfi.toIntOrNull() ?: -1,
                            max = 300,
                            label = "SFI",
                            palette = palette,
                            compactHeight = compactHeight,
                            scale = scale,
                        )
                        MetricGauge(
                            value = data.aIndex.toIntOrNull() ?: -1,
                            max = 50,
                            label = "A",
                            palette = palette,
                            compactHeight = compactHeight,
                            scale = scale,
                        )
                        MetricGauge(
                            value = data.kIndex.toDoubleOrNull()?.roundToInt() ?: -1,
                            max = 9,
                            label = "K",
                            palette = palette,
                            compactHeight = compactHeight,
                            scale = scale,
                        )
                    }
                }
                if (settings.showBands) {
                    if (settings.showDataInfo) {
                        Spacer(Modifier.width(if (narrow) 10.dp else 18.dp))
                    }
                    PropagationBlock(
                        settings = settings,
                        data = data,
                        palette = palette,
                        compactHeight = compactHeight,
                        scale = scale,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = if (compactHeight) 7.dp else 10.dp),
                color = palette.divider,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (settings.showDate) {
                    Text(
                        text = presentation.dateText,
                        color = palette.dim,
                        fontSize = (if (compactHeight) 10 else 12).sp * scale,
                    )
                }
                if (settings.showLocal) {
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = "${presentation.secondaryLabel}  ${presentation.secondaryTime}",
                        color = palette.dim,
                        fontSize = (if (compactHeight) 10 else 12).sp * scale,
                    )
                }
                Spacer(Modifier.weight(1f))
                if (settings.showDataInfo) {
                    DataStatusLine(
                        data = data,
                        palette = palette,
                        compactHeight = compactHeight,
                        scale = scale,
                        isRefreshing = isRefreshing,
                        onRefresh = onRefreshData,
                    )
                }
            }
        }
    }
}

@Composable
private fun StationHeader(
    settings: ClockSettings,
    compactHeight: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalClockPalette.current
    val scale = settings.layoutScale(compactHeight)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CallsignFlag(
            callsign = settings.callsign,
            fontSize = (if (compactHeight) 24 else 30).sp * scale,
        )
        Spacer(Modifier.width(if (compactHeight) 8.dp else 12.dp))
        Column {
            Text(
                text = settings.callsign.ifBlank { "NOCALL" },
                color = palette.foreground,
                fontSize = (if (compactHeight) 20 else 27).sp * scale,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (settings.showGrid && settings.grid.isNotBlank()) {
                Text(
                    text = settings.grid,
                    color = palette.dim,
                    fontSize = (if (compactHeight) 8 else 10).sp * scale,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.sp,
                )
            }
        }
    }
}

@Composable
private fun CallsignBlock(
    settings: ClockSettings,
    presentation: ClockPresentation,
    palette: ClockPalette,
    compactHeight: Boolean,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CallsignFlag(
                callsign = settings.callsign,
                fontSize = (if (compactHeight) 34 else 50).sp * scale,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = settings.callsign.ifBlank { "NOCALL" },
                color = palette.foreground,
                fontSize = (if (compactHeight) 40 else 60).sp * scale,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (settings.showDate) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = presentation.dateText,
                color = palette.dim,
                fontSize = (if (compactHeight) 10 else 13).sp * scale,
            )
        }
        if (settings.showGrid && settings.grid.isNotBlank()) {
            Text(
                text = settings.grid,
                color = palette.accent,
                fontSize = (if (compactHeight) 11 else 14).sp * scale,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun MetricTable(
    metrics: List<Pair<String, String>>,
    palette: ClockPalette,
    compactHeight: Boolean,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        metrics.forEachIndexed { index, (label, value) ->
            if (index > 0) {
                HorizontalDivider(color = palette.foreground.copy(alpha = 0.08f))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = when {
                            metrics.size > 5 -> if (compactHeight) 1.dp else 2.dp
                            else -> 4.dp
                        },
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    color = palette.dim,
                    fontSize = (if (compactHeight) 8 else 10).sp * scale,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = value,
                    color = palette.foreground,
                    fontSize = (
                        if (metrics.size > 5) {
                            if (compactHeight) 13 else 18
                        } else {
                            if (compactHeight) 24 else 32
                        }
                        ).sp * scale,
                    fontWeight = FontWeight.Light,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun PropagationBlock(
    settings: ClockSettings,
    data: ClockStationData,
    palette: ClockPalette,
    compactHeight: Boolean,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        if (settings.showBands) {
            Text(
                text = "PROPAGATION",
                color = palette.dim,
                fontSize = (if (compactHeight) 9 else 11).sp * scale,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(5.dp))
            data.bands.forEach { band ->
                PropagationBandRow(
                    band = band,
                    palette = palette,
                    compactHeight = compactHeight,
                    scale = scale,
                )
            }
        }
    }
}

@Composable
private fun PropagationBandRow(
    band: PropagationBand,
    palette: ClockPalette,
    compactHeight: Boolean,
    scale: Float,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (compactHeight) 2.dp else 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = band.name,
            color = palette.dim,
            fontSize = (if (compactHeight) 9 else 11).sp * scale,
            modifier = Modifier.width(if (compactHeight) 52.dp else 64.dp),
            maxLines = 1,
        )
        QualityDot(band.day, palette)
        Spacer(Modifier.width(4.dp))
        Text(
            text = band.day,
            color = palette.foreground.copy(alpha = 0.78f),
            fontSize = (if (compactHeight) 9 else 11).sp * scale,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        QualityDot(band.night, palette)
        Spacer(Modifier.width(4.dp))
        Text(
            text = band.night,
            color = palette.foreground.copy(alpha = 0.58f),
            fontSize = (if (compactHeight) 9 else 11).sp * scale,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BandRail(
    bands: List<PropagationBand>,
    palette: ClockPalette,
    compactHeight: Boolean,
    scale: Float,
) {
    val groups = listOf(
        "40m" to "80m-40m",
        "30m" to "30m-20m",
        "20m" to "30m-20m",
        "17m" to "17m-15m",
        "15m" to "17m-15m",
        "12m" to "12m-10m",
        "10m" to "12m-10m",
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        groups.forEach { (label, groupName) ->
            val quality = bands.firstOrNull { it.name == groupName }?.best ?: "UNKNOWN"
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((if (compactHeight) 5 else 8).dp * scale)
                        .background(qualityColor(quality, palette), RoundedCornerShape(3.dp)),
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = label,
                    color = palette.dim,
                    fontSize = (if (compactHeight) 8 else 10).sp * scale,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun SecondaryTimeLine(
    presentation: ClockPresentation,
    color: Color,
    compactHeight: Boolean,
    scale: Float,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = presentation.secondaryLabel,
            color = LocalClockPalette.current.dim,
            fontSize = (if (compactHeight) 10 else 13).sp * scale,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = presentation.secondaryTime,
            color = color,
            fontSize = (if (compactHeight) 16 else 20).sp * scale,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
private fun DataStatusLine(
    data: ClockStationData,
    palette: ClockPalette,
    compactHeight: Boolean,
    scale: Float,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(
                    when (data.freshness) {
                        ClockDataFreshness.LIVE -> palette.good
                        ClockDataFreshness.CACHED -> palette.fair
                        ClockDataFreshness.DEMO -> palette.dim
                    },
                    CircleShape,
                ),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = data.sourceText,
            color = palette.dim,
            fontSize = (if (compactHeight) 9 else 11).sp * scale,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = data.updatedText,
            color = palette.dim,
            fontSize = (if (compactHeight) 9 else 11).sp * scale,
        )
        Spacer(Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .size(if (compactHeight) 30.dp else 34.dp)
                .clickable(
                    role = Role.Button,
                    onClickLabel = "立即刷新数据",
                    onClick = onRefresh,
                )
                .semantics { contentDescription = "立即刷新数据" },
            contentAlignment = Alignment.Center,
        ) {
            if (isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(15.dp),
                    color = palette.accent,
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
private fun ValuePair(
    label: String,
    value: String,
    palette: ClockPalette,
    compactHeight: Boolean,
    scale: Float,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            color = palette.dim,
            fontSize = (if (compactHeight) 9 else 11).sp * scale,
        )
        Text(
            text = value,
            color = palette.foreground,
            fontSize = (if (compactHeight) 13 else 16).sp * scale,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun MetricGauge(
    value: Int,
    max: Int,
    label: String,
    palette: ClockPalette,
    compactHeight: Boolean,
    scale: Float,
) {
    val gaugeSize = (if (compactHeight) 66 else 88).dp * scale
    val strokeWidth = (if (compactHeight) 4 else 6).dp
    Box(
        modifier = Modifier.size(gaugeSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2
            val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = palette.dim.copy(alpha = 0.30f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (value >= 0 && max > 0) {
                drawArc(
                    color = palette.accent,
                    startAngle = 135f,
                    sweepAngle = 270f * (value.toFloat() / max.toFloat()).coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (value < 0) "--" else value.toString(),
                color = palette.foreground,
                fontSize = (if (compactHeight) 15 else 20).sp * scale,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                color = palette.dim,
                fontSize = (if (compactHeight) 8 else 10).sp * scale,
            )
        }
    }
}

@Composable
private fun QualityDot(value: String, palette: ClockPalette) {
    Box(
        modifier = Modifier
            .size(7.dp)
            .background(qualityColor(value, palette), CircleShape),
    )
}

@Composable
private fun CallsignFlag(
    callsign: String,
    fontSize: TextUnit,
) {
    val entity = androidx.compose.runtime.remember(callsign) {
        CallsignResolver.resolve(callsign)
    }
    Text(
        text = entity?.flag ?: "◎",
        color = LocalClockPalette.current.foreground,
        fontSize = fontSize,
        maxLines = 1,
    )
}

@Composable
private fun TimeText(
    time: String,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight,
    textAlign: TextAlign = TextAlign.Start,
) {
    Text(
        text = time,
        modifier = Modifier.fillMaxWidth(),
        color = color,
        textAlign = textAlign,
        maxLines = 1,
        softWrap = false,
        style = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontSize = fontSize,
            fontWeight = fontWeight,
            letterSpacing = 0.sp,
            lineHeight = fontSize,
            fontFeatureSettings = "tnum",
        ),
    )
}

@Composable
private fun Modifier.timeToggle(
    primaryTimeZone: PrimaryTimeZone,
    presentation: ClockPresentation,
    onToggle: () -> Unit,
): Modifier {
    val action = if (primaryTimeZone == PrimaryTimeZone.UTC) {
        "切换为本地时间"
    } else {
        "切换为 UTC"
    }
    return this
        .clickable(
            role = Role.Button,
            onClickLabel = action,
            onClick = onToggle,
        )
        .semantics(mergeDescendants = true) {
            contentDescription =
                "主时间 ${presentation.primaryLabel} ${presentation.primaryTime}，点击${action}"
        }
}

private fun metricsFor(
    mode: ClockBoardMode,
    data: ClockStationData,
): List<Pair<String, String>> = when (mode) {
    ClockBoardMode.CONTEST -> listOf(
        "SFI" to data.sfi,
        "K-INDEX" to data.kIndex,
        "A-INDEX" to data.aIndex,
        "SOLAR WIND" to data.solarWind,
    )

    ClockBoardMode.PROPAGATION -> listOf(
        "SFI" to data.sfi,
        "SUNSPOTS" to data.sunspots,
        "K-INDEX" to data.kIndex,
        "A-INDEX" to data.aIndex,
        "X-RAY" to data.xray,
        "SOLAR WIND" to data.solarWind,
        "GEOMAG" to data.geomag,
        "NOISE" to data.noise,
    )

    ClockBoardMode.STANDARD -> listOf(
        "SFI" to data.sfi,
        "SUNSPOTS" to data.sunspots,
        "K-INDEX" to data.kIndex,
        "A-INDEX" to data.aIndex,
    )
}

private fun qualityColor(value: String, palette: ClockPalette): Color = when {
    value.startsWith("good", ignoreCase = true) -> palette.good
    value.startsWith("fair", ignoreCase = true) -> palette.fair
    value.startsWith("poor", ignoreCase = true) ||
        value.startsWith("closed", ignoreCase = true) -> palette.poor

    else -> palette.unknown
}

private fun ClockSettings.layoutScale(compactHeight: Boolean): Float {
    return fontScale.coerceAtMost(if (compactHeight) 1.1f else 1.4f)
}
