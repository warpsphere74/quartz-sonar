package com.Kubmotu1.Bagnuz.domain.model

import kotlin.math.abs

data class Cell(val col: Int, val row: Int) {
    val label: String
        get() = "${'A' + col}${row + 1}"
}

fun chebyshev(from: Cell, to: Cell): Int = maxOf(abs(from.col - to.col), abs(from.row - to.row))
