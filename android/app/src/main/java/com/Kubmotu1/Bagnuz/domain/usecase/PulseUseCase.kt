package com.Kubmotu1.Bagnuz.domain.usecase

import com.Kubmotu1.Bagnuz.domain.model.Cell
import com.Kubmotu1.Bagnuz.domain.model.chebyshev

class PulseUseCase {

    operator fun invoke(beacon: Cell, hidden: List<Cell>): Int =
        hidden.minOfOrNull { chebyshev(beacon, it) } ?: 0

    fun band(beacon: Cell, distance: Int, cells: List<Cell>): List<Cell> =
        cells.filter { chebyshev(beacon, it) == distance }

    fun cold(beacon: Cell, distance: Int, cells: List<Cell>): List<Cell> =
        cells.filter { chebyshev(beacon, it) < distance }
}
