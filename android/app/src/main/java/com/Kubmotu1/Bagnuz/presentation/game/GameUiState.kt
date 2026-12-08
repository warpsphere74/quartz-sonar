package com.Kubmotu1.Bagnuz.presentation.game

import com.Kubmotu1.Bagnuz.core.config.GameConfig
import com.Kubmotu1.Bagnuz.domain.model.BoardView

enum class Mode { PULSE, MARK }

enum class Phase { IDLE, READING, FINISHED }

enum class ToastKind { COLD_RETURN, CLEAN_READ, REFUSED }

data class BeaconUi(
    val id: Int,
    val reading: Int,
    val area: Int,
    val enabled: Boolean
)

data class GameUiState(
    val level: Int = 1,
    val seed: Int = 0,
    val probesLeft: Int = 0,
    val probesTotal: Int = 0,
    val shelterCount: Int = 0,
    val sheltersFound: Int = 0,
    val score: Int = 0,
    val board: BoardView = BoardView(
        cols = GameConfig.COLS,
        rows = GameConfig.ROWS,
        cells = emptyList(),
        rings = emptyList(),
        proof = emptyList()
    ),
    val beacons: List<BeaconUi> = emptyList(),
    val mode: Mode = Mode.PULSE,
    val deepScanArmed: Boolean = false,
    val deepScanUsed: Boolean = false,
    val showProof: Boolean = false,
    val driftWarning: Boolean = false,
    val pauseOpen: Boolean = false,
    val phase: Phase = Phase.IDLE,
    val toast: ToastKind? = null,
    val pulseToken: Int = 0,
    val pulseBeacon: Int = -1,
    val pulseDistance: Int = 0,
    val shakeToken: Int = 0,
    val hasReadings: Boolean = false
)
