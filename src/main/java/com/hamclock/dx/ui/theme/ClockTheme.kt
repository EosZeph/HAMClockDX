package com.hamclock.dx.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.hamclock.dx.domain.model.ClockThemeStyle

@Immutable
data class ClockPalette(
    val background: Color,
    val surface: Color,
    val divider: Color,
    val foreground: Color,
    val dim: Color,
    val accent: Color,
    val good: Color,
    val fair: Color,
    val poor: Color,
    val unknown: Color,
)

private val DeepSpacePalette = ClockPalette(
    background = Color(0xFF070B10),
    surface = Color(0xFF0C131A),
    divider = Color(0xFF1D2B36),
    foreground = Color(0xFFE2F0FF),
    dim = Color(0xFF5B6B7C),
    accent = Color(0xFF38BDF8),
    good = Color(0xFF35D07F),
    fair = Color(0xFFE8D44D),
    poor = Color(0xFFE5484D),
    unknown = Color(0xFF4B5563),
)

private val AmberPalette = ClockPalette(
    background = Color(0xFF0F0900),
    surface = Color(0xFF1A1003),
    divider = Color(0xFF3B2A0B),
    foreground = Color(0xFFFFB000),
    dim = Color(0xFF8A6A2A),
    accent = Color(0xFFFFD166),
    good = Color(0xFF4ADE80),
    fair = Color(0xFFF4CC45),
    poor = Color(0xFFFF6B6B),
    unknown = Color(0xFF6B562A),
)

val LocalClockPalette = staticCompositionLocalOf { DeepSpacePalette }

@Composable
fun HAMClockDXTheme(
    style: ClockThemeStyle,
    content: @Composable () -> Unit,
) {
    val palette = when (style) {
        ClockThemeStyle.DEEP_SPACE -> DeepSpacePalette
        ClockThemeStyle.AMBER -> AmberPalette
    }
    val colorScheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = Color(0xFF001419),
        background = palette.background,
        onBackground = palette.foreground,
        surface = palette.surface,
        onSurface = palette.foreground,
        surfaceVariant = palette.surface,
        onSurfaceVariant = palette.dim,
        primaryContainer = palette.accent.copy(alpha = 0.18f),
        onPrimaryContainer = palette.foreground,
        secondaryContainer = palette.accent.copy(alpha = 0.14f),
        onSecondaryContainer = palette.foreground,
        outline = palette.divider,
        error = palette.poor,
    )

    CompositionLocalProvider(LocalClockPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}
