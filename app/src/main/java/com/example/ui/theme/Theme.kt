package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GameDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = DeepCharcoal,
    secondary = GoldStar,
    onSecondary = DeepCharcoal,
    tertiary = NeonMagenta,
    onTertiary = TextPrimary,
    background = DeepCharcoal,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = TextSecondary,
    outline = CharcoalBorder,
    error = CoralAlert,
    onError = TextPrimary
)

@Composable
fun ColorWaterSortTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameDarkColorScheme,
        typography = AppTypography,
        content = content
    )
}
