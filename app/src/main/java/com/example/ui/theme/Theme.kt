package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.data.model.AccentPreset
import com.example.data.model.AppSettings
import com.example.data.model.SurfacePreset

@Immutable
data class ChemoraAccentPalette(
    val primary: Color,
    val tint: Color,
    val border: Color,
    val onPrimary: Color,
    val bgDeep: Color,
    val cardSurface: Color,
    val cardElevated: Color
)

fun accentColorFor(preset: AccentPreset): Color = when (preset) {
    AccentPreset.CYAN -> Color(0xFF22D3EE)
    AccentPreset.EMERALD -> Color(0xFF34D399)
    AccentPreset.VIOLET -> Color(0xFFA78BFA)
    AccentPreset.AMBER -> Color(0xFFFBBF24)
    AccentPreset.ROSE -> Color(0xFFFB7185)
}

fun onAccentColorFor(preset: AccentPreset): Color = when (preset) {
    AccentPreset.CYAN -> Color(0xFF04202A)
    AccentPreset.EMERALD -> Color(0xFF032318)
    AccentPreset.VIOLET -> Color(0xFF1A0F35)
    AccentPreset.AMBER -> Color(0xFF291A02)
    AccentPreset.ROSE -> Color(0xFF2C0810)
}

fun surfacePaletteFor(preset: SurfacePreset): Triple<Color, Color, Color> = when (preset) {
    SurfacePreset.DEEP_NAVY -> Triple(Color(0xFF020816), Color(0xFF0B1426), Color(0xFF101C33))
    SurfacePreset.AMOLED -> Triple(Color(0xFF000000), Color(0xFF0C0E12), Color(0xFF161A22))
    SurfacePreset.SLATE -> Triple(Color(0xFF0B1220), Color(0xFF131D31), Color(0xFF1B2842))
}

val LocalChemoraPalette = staticCompositionLocalOf {
    ChemoraAccentPalette(
        primary = AccentCyan,
        tint = AccentCyanTint,
        border = AccentCyanBorder,
        onPrimary = AccentOnCyan,
        bgDeep = BgDeep,
        cardSurface = CardSurface,
        cardElevated = CardElevated
    )
}

val LocalAppSettings = staticCompositionLocalOf { AppSettings() }

val ChemoraShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun ChemoraTheme(
    settings: AppSettings = AppSettings(),
    content: @Composable () -> Unit
) {
    val accent = accentColorFor(settings.accentPreset)
    val onAccent = onAccentColorFor(settings.accentPreset)
    val (bg, card, cardElev) = surfacePaletteFor(settings.surfacePreset)

    val palette = ChemoraAccentPalette(
        primary = accent,
        tint = accent.copy(alpha = 0.14f),
        border = accent.copy(alpha = 0.40f),
        onPrimary = onAccent,
        bgDeep = bg,
        cardSurface = card,
        cardElevated = cardElev
    )

    val colorScheme = darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accent.copy(alpha = 0.14f),
        onPrimaryContainer = accent,
        secondary = AccentSky,
        onSecondary = onAccent,
        secondaryContainer = cardElev,
        onSecondaryContainer = TextPrimary,
        tertiary = WarnAmber,
        onTertiary = bg,
        background = bg,
        onBackground = TextPrimary,
        surface = card,
        onSurface = TextPrimary,
        surfaceVariant = cardElev,
        onSurfaceVariant = TextMuted,
        surfaceContainerLowest = bg,
        surfaceContainerLow = card,
        surfaceContainer = card,
        surfaceContainerHigh = cardElev,
        surfaceContainerHighest = cardElev,
        outline = LineSubtle,
        outlineVariant = LineSubtle,
        error = BadCoral,
        onError = bg,
        errorContainer = BadTint,
        onErrorContainer = BadCoral
    )

    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = baseDensity.fontScale * settings.textScalePreset.factor
    )

    CompositionLocalProvider(
        LocalChemoraPalette provides palette,
        LocalAppSettings provides settings,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ChemoraTypography,
            shapes = ChemoraShapes,
            content = content
        )
    }
}
