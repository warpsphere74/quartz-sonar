package com.Kubmotu1.Bagnuz.domain.usecase

import com.Kubmotu1.Bagnuz.core.config.GameConfig
import com.Kubmotu1.Bagnuz.domain.model.Cell

data class MarkOutcome(
    val hit: Boolean,
    val probeCost: Int,
    val refund: Int,
    val cleanRead: Boolean,
    val scoreDelta: Int
)

class EvaluateMarkUseCase {

    operator fun invoke(cell: Cell, hidden: List<Cell>, cleanRun: Boolean): MarkOutcome {
        val hit = hidden.contains(cell)
        if (!hit) {
            return MarkOutcome(
                hit = false,
                probeCost = GameConfig.COST_MARK + GameConfig.MISS_PENALTY,
                refund = 0,
                cleanRead = false,
                scoreDelta = 0
            )
        }
        val clean = cleanRun
        return MarkOutcome(
            hit = true,
            probeCost = GameConfig.COST_MARK,
            refund = if (clean) GameConfig.CLEAN_READ_REFUND else 0,
            cleanRead = clean,
            scoreDelta = GameConfig.SCORE_PER_SHELTER +
                if (clean) GameConfig.SCORE_PER_CLEAN_READ else 0
        )
    }
}
