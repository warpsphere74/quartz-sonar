package com.Kubmotu1.Bagnuz.domain.model

import com.Kubmotu1.Bagnuz.core.config.GameConfig

data class BoardLayout(
    val level: Int,
    val attempt: Int,
    val seed: Int,
    val beacons: List<Beacon>,
    val shelters: List<Cell>,
    val probes: Int
)

object SurveyGrid {
    val beaconCells: List<Cell> = listOf(Cell(3, 0), Cell(0, 4), Cell(6, 2), Cell(3, 6))

    val beacons: List<Beacon> = beaconCells.mapIndexed { index, cell -> Beacon(index, cell) }

    val fallbackShelters: List<Cell> = listOf(Cell(2, 2), Cell(5, 1), Cell(4, 5), Cell(0, 6), Cell(6, 4))

    val allCells: List<Cell> = (0 until GameConfig.ROWS).flatMap { row ->
        (0 until GameConfig.COLS).map { col -> Cell(col, row) }
    }

    fun indexOf(cell: Cell): Int = cell.row * GameConfig.COLS + cell.col

    fun signature(cell: Cell): List<Int> = beaconCells.map { chebyshev(cell, it) }
}
