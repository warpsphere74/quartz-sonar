package com.Kubmotu1.Bagnuz.presentation.menu

import com.Kubmotu1.Bagnuz.core.config.GameConfig

data class MenuUiState(
    val level: Int = 1,
    val attempt: Int = 1,
    val shelterCount: Int = GameConfig.BASE_SHELTERS,
    val bestScore: Int = 0,
    val bestLevel: Int = 1,
    val sheltersLogged: Int = 0,
    val cleanReads: Int = 0,
    val accuracy: Int = 0
)
