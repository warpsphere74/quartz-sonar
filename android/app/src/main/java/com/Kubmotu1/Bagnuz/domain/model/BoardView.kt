package com.Kubmotu1.Bagnuz.domain.model

enum class ProofKind { ON_BAND, CLEARS, MISSED }

data class ProofLine(val beaconId: Int, val distance: Int, val kind: ProofKind)

data class ProofEntry(val cell: Cell, val missed: Boolean, val lines: List<ProofLine>)

data class RingView(val beaconId: Int, val cell: Cell, val distance: Int)

data class CellView(
    val cell: Cell,
    val state: CellState,
    val bands: List<Int>,
    val beaconId: Int,
    val reading: Int,
    val highlight: Boolean
)

data class BoardView(
    val cols: Int,
    val rows: Int,
    val cells: List<CellView>,
    val rings: List<RingView>,
    val proof: List<ProofEntry>
)
