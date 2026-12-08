package com.Kubmotu1.Bagnuz.core.navigation

import com.Kubmotu1.Bagnuz.domain.model.RoundSummary

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data object HowToPlay : Screen
    data class Game(val level: Int, val attempt: Int) : Screen
    data class GameOver(val summary: RoundSummary) : Screen
}
