package com.Kubmotu1.Bagnuz.presentation.gameover

import com.Kubmotu1.Bagnuz.domain.model.RoundSummary

data class GameOverUiState(
    val summary: RoundSummary,
    val showProof: Boolean = true,
    val newRecord: Boolean = false,
    val accuracy: Int = 0,
    val nextLevel: Int = 1,
    val nextAttempt: Int = 1
)
