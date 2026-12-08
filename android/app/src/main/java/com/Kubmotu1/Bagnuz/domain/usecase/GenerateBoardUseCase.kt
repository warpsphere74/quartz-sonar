package com.Kubmotu1.Bagnuz.domain.usecase

import com.Kubmotu1.Bagnuz.core.config.GameConfig
import com.Kubmotu1.Bagnuz.domain.model.BoardLayout
import com.Kubmotu1.Bagnuz.domain.model.Cell
import com.Kubmotu1.Bagnuz.domain.model.SurveyGrid
import kotlin.math.abs
import kotlin.random.Random

class GenerateBoardUseCase {

    operator fun invoke(level: Int, attempt: Int): BoardLayout {
        val seed = (level * 7919) xor (attempt * 104729)
        val random = Random(seed)
        val shelterCount = minOf(GameConfig.BASE_SHELTERS + level - 1, GameConfig.MAX_SHELTERS)
        val probes = minOf(
            GameConfig.BASE_PROBES + GameConfig.PROBES_PER_LEVEL * (level - 1),
            GameConfig.MAX_PROBES
        )
        val legal = SurveyGrid.allCells.filter { it !in SurveyGrid.beaconCells && isUnique(it) }
        var shelters = SurveyGrid.fallbackShelters.take(shelterCount)
        for (tryIndex in 0 until GameConfig.MAX_GENERATION_ATTEMPTS) {
            val candidate = legal.shuffled(random).take(shelterCount)
            if (isSolvable(candidate)) {
                shelters = candidate
                break
            }
        }
        return BoardLayout(
            level = level,
            attempt = attempt,
            seed = abs(seed),
            beacons = SurveyGrid.beacons,
            shelters = shelters,
            probes = probes
        )
    }

    private fun isUnique(cell: Cell): Boolean {
        val signature = SurveyGrid.signature(cell)
        return SurveyGrid.allCells.count { SurveyGrid.signature(it) == signature } == 1
    }

    private fun isSolvable(cells: List<Cell>): Boolean {
        if (cells.size != cells.distinct().size) return false
        if (cells.map { SurveyGrid.signature(it) }.distinct().size != cells.size) return false
        for (first in cells.indices) {
            for (second in first + 1 until cells.size) {
                val a = cells[first]
                val b = cells[second]
                if (abs(a.col - b.col) + abs(a.row - b.row) == 1) return false
            }
        }
        return true
    }
}
