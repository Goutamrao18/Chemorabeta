package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ChemoraDarkColorScheme = darkColorScheme(
    primary = AccentCyan,
    onPrimary = AccentOnCyan,
    primaryContainer = AccentCyanTint,
    onPrimaryContainer = AccentCyan,
    secondary = AccentSky,
    onSecondary = AccentOnCyan,
    secondaryContainer = CardElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = WarnAmber,
    onTertiary = BgDeep,
    background = BgDeep,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardElevated,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = BgDeep,
    surfaceContainerLow = CardSurface,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = CardElevated,
    surfaceContainerHighest = CardElevated,
    outline = LineSubtle,
    outlineVariant = LineSubtle,
    error = BadCoral,
    onError = BgDeep,
    errorContainer = BadTint,
    onErrorContainer = BadCoral
)

val ChemoraShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun ChemoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChemoraDarkColorScheme,
        typography = ChemoraTypography,
        shapes = ChemoraShapes,
        content = content
    )
}
