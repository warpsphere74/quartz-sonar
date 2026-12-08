package com.Kubmotu1.Bagnuz.domain.usecase

import com.Kubmotu1.Bagnuz.domain.model.Beacon
import com.Kubmotu1.Bagnuz.domain.model.Cell
import com.Kubmotu1.Bagnuz.domain.model.ProofEntry
import com.Kubmotu1.Bagnuz.domain.model.ProofKind
import com.Kubmotu1.Bagnuz.domain.model.ProofLine
import com.Kubmotu1.Bagnuz.domain.model.Reading
import com.Kubmotu1.Bagnuz.domain.model.chebyshev

class BuildProofUseCase {

    operator fun invoke(
        logged: List<Cell>,
        missed: List<Cell>,
        readings: List<Reading>,
        beacons: List<Beacon>
    ): List<ProofEntry> {
        val entries = logged.map { cell -> ProofEntry(cell, false, linesFor(cell, readings, beacons)) }
        val lost = missed.map { cell ->
            ProofEntry(cell, true, listOf(ProofLine(-1, 0, ProofKind.MISSED)))
        }
        return entries + lost
    }

    private fun linesFor(cell: Cell, readings: List<Reading>, beacons: List<Beacon>): List<ProofLine> {
        val direct = readings
            .filter { !it.wide && chebyshev(beacons[it.beaconId].cell, cell) == it.distance }
            .distinctBy { it.beaconId }
            .map { ProofLine(it.beaconId, it.distance, ProofKind.ON_BAND) }
        val clearing = readings
            .filter { !it.wide && chebyshev(beacons[it.beaconId].cell, cell) > it.distance }
            .maxByOrNull { it.distance }
        return if (clearing == null) direct
        else direct + ProofLine(clearing.beaconId, clearing.distance, ProofKind.CLEARS)
    }
}
