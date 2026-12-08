package com.Kubmotu1.Bagnuz.domain.usecase

import com.Kubmotu1.Bagnuz.core.config.GameConfig
import com.Kubmotu1.Bagnuz.domain.model.Rank

class ScoreRoundUseCase {

    operator fun invoke(shelters: Int, cleanReads: Int, probesLeft: Int): Int =
        shelters * GameConfig.SCORE_PER_SHELTER +
            cleanReads * GameConfig.SCORE_PER_CLEAN_READ +
            probesLeft * GameConfig.SCORE_PER_PROBE

    fun rank(score: Int): Rank = when {
        score < 250 -> Rank.ICE_CADET
        score < 450 -> Rank.SONAR_MATE
        score < 650 -> Rank.DEEP_READER
        else -> Rank.QUARTZ_MASTER
    }
}
