package com.Kubmotu1.Bagnuz.core.theme

import androidx.compose.ui.graphics.Color

object SonarPalette {
    const val name = "OCEAN_FRESH"

    val Background = Color(0xFFE8F4F8)
    val SurfaceSoft = Color(0xFFD1E7EE)
    val SurfaceDeep = Color(0xFFB8DBE5)
    val SurfaceDeepest = Color(0xFF9DCEDB)
    val Accent = Color(0xFF00A6CB)
    val AccentWarm = Color(0xFFF2A541)
    val AccentWarmInk = Color(0xFF9A5B12)
    val Structure = Color(0xFF00558B)
    val SplashTop = Color(0xFF004E80)
    val SplashMid = Color(0xFF073049)
    val SplashDeep = Color(0xFF041C2B)
    val TextPrimary = Color(0xFF073049)
    val TextSecondary = Color(0xFF4A7689)
    val TextInverse = Color(0xFFEAF7FB)
    val TextOnDeep = Color(0xFF7FC6DD)
    val Danger = Color(0xFFE2663C)
    val Glass = Color(0xFFFFFFFF)
    val Halo = Color(0xFF7FE0F2)

    val beaconColors: List<Color> = listOf(
        Color(0xFF00A6CB),
        Color(0xFF00558B),
        Color(0xFF5BBFA3),
        Color(0xFF7A6FD0)
    )

    val splashOverlay: List<Color> = listOf(
        Color(0xE6004E80),
        Color(0xF2073049),
        Color(0xFF041C2B)
    )

    val menuOverlay: List<Color> = listOf(
        Color(0xF2E8F4F8),
        Color(0xE6D1E7EE),
        Color(0xF5B8DBE5)
    )

    val gameOverlay: List<Color> = listOf(
        Color(0xF7FAFDFE),
        Color(0xEDD1E7EE),
        Color(0xF59DCEDB)
    )

    val rulesOverlay: List<Color> = listOf(
        Color(0xF5DCEEF4),
        Color(0xEFB8DBE5),
        Color(0xF59DCEDB)
    )

    val winOverlay: List<Color> = listOf(
        Color(0xF2E8F7FB),
        Color(0xE9B8E6F0),
        Color(0xF57FD4E8)
    )

    val lossOverlay: List<Color> = listOf(
        Color(0xF2D8E7EC),
        Color(0xEA9DCEDB),
        Color(0xF56E99AD)
    )

    val ctaGradient: List<Color> = listOf(Accent, Structure)
}
