package com.hamclock.dx.ui.clock

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.hamclock.dx.core.time.ClockFormatter
import com.hamclock.dx.domain.model.ClockBoardMode
import com.hamclock.dx.domain.model.ClockLayout
import com.hamclock.dx.domain.model.ClockSettings
import com.hamclock.dx.domain.model.ClockStationData
import com.hamclock.dx.domain.model.ClockThemeStyle
import com.hamclock.dx.ui.theme.LocalClockPalette
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import kotlin.math.abs

@Composable
fun ClockScreen(
    now: Instant,
    settings: ClockSettings,
    data: ClockStationData,
    isRefreshing: Boolean,
    onTogglePrimaryTimeZone: () -> Unit,
    onRefreshData: () -> Unit,
    onSettingsChange: (ClockSettings) -> Unit,
    onExit: () -> Unit,
) {
    val palette = LocalClockPalette.current
    val localZone = remember { ZoneId.systemDefault() }
    var controlsVisible by rememberSaveable { mutableStateOf(true) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var interactionTick by remember { mutableIntStateOf(0) }
    val lastTapTime = remember { mutableLongStateOf(0L) }

    val presentation = remember(
        now,
        settings.primaryTimeZone,
        settings.showSeconds,
        localZone,
    ) {
        ClockFormatter.format(
            now = now,
            primaryTimeZone = settings.primaryTimeZone,
            localZone = localZone,
            showSeconds = settings.showSeconds,
        )
    }

    LaunchedEffect(controlsVisible, showSettings, interactionTick) {
        if (controlsVisible && !showSettings) {
            delay(6_000L)
            controlsVisible = false
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .pointerInput(
                settings.layout,
                settings.boardMode,
                settings.theme,
                controlsVisible,
            ) {
                val swipeThreshold = 64.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val start = down.position
                    val pointerId = down.id
                    var dragged = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        val totalDrag = change.position - start
                        if (!dragged && totalDrag.getDistance() > viewConfiguration.touchSlop) {
                            dragged = true
                        }
                        if (dragged) {
                            change.consume()
                        }
                        if (!change.pressed) {
                            if (dragged) {
                                if (abs(totalDrag.x) > abs(totalDrag.y) &&
                                    abs(totalDrag.x) > swipeThreshold
                                ) {
                                    val layouts = ClockLayout.entries
                                    val direction = if (totalDrag.x < 0f) 1 else -1
                                    val next = layouts[
                                        Math.floorMod(
                                            settings.layout.ordinal + direction,
                                            layouts.size,
                                        )
                                    ]
                                    onSettingsChange(settings.copy(layout = next))
                                    interactionTick++
                                } else if (abs(totalDrag.y) > swipeThreshold) {
                                    val modes = ClockBoardMode.entries
                                    val direction = if (totalDrag.y < 0f) 1 else -1
                                    val next = modes[
                                        Math.floorMod(
                                            settings.boardMode.ordinal + direction,
                                            modes.size,
                                        )
                                    ]
                                    onSettingsChange(settings.copy(boardMode = next))
                                    interactionTick++
                                }
                            } else {
                                val now = SystemClock.uptimeMillis()
                                if (now - lastTapTime.longValue in 1..500) {
                                    val nextTheme = when (settings.theme) {
                                        ClockThemeStyle.DEEP_SPACE -> ClockThemeStyle.AMBER
                                        ClockThemeStyle.AMBER -> ClockThemeStyle.DEEP_SPACE
                                    }
                                    onSettingsChange(settings.copy(theme = nextTheme))
                                    interactionTick++
                                    lastTapTime.longValue = 0L
                                } else {
                                    lastTapTime.longValue = now
                                    val next = !controlsVisible
                                    controlsVisible = next
                                    if (next) interactionTick++
                                }
                            }
                            break
                        }
                    }
                }
            },
    ) {
        val compactHeight = maxHeight < 560.dp

        ClockLayoutContent(
            layout = settings.layout,
            settings = settings,
            presentation = presentation,
            data = data,
            compactHeight = compactHeight,
            reserveControlsSpace = controlsVisible,
            isRefreshing = isRefreshing,
            onTogglePrimaryTimeZone = onTogglePrimaryTimeZone,
            onRefreshData = onRefreshData,
        )

        if (controlsVisible) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp),
            ) {
                ClockControlButton(
                    icon = Icons.Filled.Settings,
                    contentDescription = "打开时钟设置",
                    onClick = {
                        controlsVisible = true
                        interactionTick++
                        showSettings = true
                    },
                )
                Box(modifier = Modifier.size(8.dp))
                ClockControlButton(
                    icon = Icons.Filled.Close,
                    contentDescription = "退出时钟",
                    onClick = onExit,
                )
            }
        }
    }

    if (showSettings) {
        ClockSettingsSheet(
            settings = settings,
            onDismiss = {
                showSettings = false
                controlsVisible = true
            },
            onApply = { updated ->
                onSettingsChange(updated)
                showSettings = false
                controlsVisible = true
            },
        )
    }
}

@Composable
private fun ClockControlButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val palette = LocalClockPalette.current
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(palette.foreground.copy(alpha = 0.08f), shape)
            .border(1.dp, palette.foreground.copy(alpha = 0.18f), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.foreground.copy(alpha = 0.82f),
            modifier = Modifier.size(20.dp),
        )
    }
}
