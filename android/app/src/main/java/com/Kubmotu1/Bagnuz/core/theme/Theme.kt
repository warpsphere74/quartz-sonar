package com.Kubmotu1.Bagnuz.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SonarColorScheme = lightColorScheme(
    primary = SonarPalette.Accent,
    onPrimary = SonarPalette.TextInverse,
    primaryContainer = SonarPalette.Structure,
    onPrimaryContainer = SonarPalette.TextInverse,
    secondary = SonarPalette.AccentWarm,
    onSecondary = SonarPalette.AccentWarmInk,
    secondaryContainer = SonarPalette.SurfaceDeep,
    onSecondaryContainer = SonarPalette.TextPrimary,
    tertiary = SonarPalette.Structure,
    onTertiary = SonarPalette.TextInverse,
    background = SonarPalette.Background,
    onBackground = SonarPalette.TextPrimary,
    surface = SonarPalette.SurfaceSoft,
    onSurface = SonarPalette.TextPrimary,
    surfaceVariant = SonarPalette.SurfaceDeep,
    onSurfaceVariant = SonarPalette.TextSecondary,
    outline = SonarPalette.SurfaceDeepest,
    outlineVariant = SonarPalette.SurfaceDeep,
    error = SonarPalette.Danger,
    onError = SonarPalette.TextInverse
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SonarColorScheme,
        typography = AppTypography,
        content = content
    )
}
