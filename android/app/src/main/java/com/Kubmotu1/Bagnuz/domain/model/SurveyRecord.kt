package com.Kubmotu1.Bagnuz.domain.model

data class SurveyRecord(
    val currentLevel: Int,
    val currentAttempt: Int,
    val bestScore: Int,
    val bestLevel: Int,
    val sheltersLogged: Int,
    val cleanReads: Int,
    val marksMade: Int,
    val marksHit: Int
) {
    val accuracy: Int
        get() = if (marksMade == 0) 0 else marksHit * 100 / marksMade
}
