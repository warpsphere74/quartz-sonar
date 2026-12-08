package com.Kubmotu1.Bagnuz.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Kubmotu1.Bagnuz.core.config.GameConfig
import com.Kubmotu1.Bagnuz.domain.model.BoardView
import com.Kubmotu1.Bagnuz.domain.model.Cell
import com.Kubmotu1.Bagnuz.domain.model.CellState
import com.Kubmotu1.Bagnuz.domain.model.CellView
import com.Kubmotu1.Bagnuz.domain.model.Reading
import com.Kubmotu1.Bagnuz.domain.model.RingView
import com.Kubmotu1.Bagnuz.domain.model.RoundOutcome
import com.Kubmotu1.Bagnuz.domain.model.RoundSummary
import com.Kubmotu1.Bagnuz.domain.model.SurveyGrid
import com.Kubmotu1.Bagnuz.domain.model.chebyshev
import com.Kubmotu1.Bagnuz.domain.usecase.BuildProofUseCase
import com.Kubmotu1.Bagnuz.domain.usecase.DeepScanUseCase
import com.Kubmotu1.Bagnuz.domain.usecase.EvaluateMarkUseCase
import com.Kubmotu1.Bagnuz.domain.usecase.GenerateBoardUseCase
import com.Kubmotu1.Bagnuz.domain.usecase.PulseUseCase
import com.Kubmotu1.Bagnuz.domain.usecase.ScoreRoundUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(
    private val level: Int,
    private val attempt: Int,
    generateBoard: GenerateBoardUseCase,
    private val pulseSonar: PulseUseCase,
    private val deepScan: DeepScanUseCase,
    private val evaluateMark: EvaluateMarkUseCase,
    private val buildProof: BuildProofUseCase,
    private val scoreRound: ScoreRoundUseCase
) : ViewModel() {

    private val layout = generateBoard(level, attempt)
    private val beaconCells = layout.beacons.map { it.cell }

    private var found: List<Cell> = emptyList()
    private var missed: List<Cell> = emptyList()
    private var readings: List<Reading> = emptyList()
    private var readBeacons: Set<Int> = emptySet()
    private var areas: Map<Int, Int> = emptyMap()
    private var probesLeft = layout.probes
    private var marksMade = 0
    private var marksHit = 0
    private var pulsesUsed = 0
    private var cleanRun = true
    private var cleanReads = 0
    private var deepScanArmed = false
    private var deepScanUsed = false
    private var mode = Mode.PULSE
    private var showProof = false
    private var ended = false
    private var screenActive = false
    private var dialogPaused = false
    private var driftWarn = false
    private var idleMs = 0L
    private var roundMs = 0L
    private var pulseToken = 0
    private var shakeToken = 0
    private var pulseBeacon = -1
    private var pulseDistance = 0
    private var toast: ToastKind? = null
    private var ticker: Job? = null
    private var toastJob: Job? = null

    private val _state = MutableStateFlow(snapshot())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<RoundSummary>(Channel.BUFFERED)
    val events: Flow<RoundSummary> = _events.receiveAsFlow()

    fun resume() {
        if (ended) return
        screenActive = true
        runLoop()
    }

    fun pause() {
        screenActive = false
        ticker?.cancel()
        ticker = null
    }

    fun openPause() {
        if (ended) return
        dialogPaused = true
        publish()
    }

    fun closePause() {
        dialogPaused = false
        idleMs = 0L
        driftWarn = false
        publish()
    }

    fun setMode(next: Mode) {
        if (ended || dialogPaused) return
        idleMs = 0L
        mode = next
        if (next == Mode.MARK) deepScanArmed = false
        publish()
    }

    fun armDeepScan() {
        if (ended || dialogPaused) return
        if (deepScanUsed || deepScanArmed || probesLeft < GameConfig.COST_DEEP_SCAN) {
            refuse()
            return
        }
        idleMs = 0L
        deepScanArmed = true
        mode = Mode.PULSE
        publish()
    }

    fun toggleProof() {
        if (ended || dialogPaused) return
        idleMs = 0L
        showProof = !showProof
        publish()
    }

    fun onCellTap(cell: Cell) {
        if (ended || dialogPaused) return
        idleMs = 0L
        driftWarn = false
        val beaconIndex = beaconCells.indexOf(cell)
        if (mode == Mode.PULSE) {
            if (beaconIndex >= 0) firePulse(beaconIndex) else refuse()
        } else {
            if (beaconIndex >= 0) refuse() else placeMark(cell)
        }
    }

    fun onChipTap(beaconId: Int) {
        if (ended || dialogPaused) return
        idleMs = 0L
        driftWarn = false
        val last = lastReading(beaconId)
        if (last == null) {
            refuse()
            return
        }
        pulseToken += 1
        pulseBeacon = beaconId
        pulseDistance = last.distance
        publish()
    }

    override fun onCleared() {
        ticker?.cancel()
        toastJob?.cancel()
        super.onCleared()
    }

    private fun runLoop() {
        if (ticker != null) return
        ticker = viewModelScope.launch {
            while (isActive && !ended) {
                delay(GameConfig.TICK_MS)
                if (!screenActive || dialogPaused) continue
                idleMs += GameConfig.TICK_MS
                roundMs += GameConfig.TICK_MS
                if (idleMs >= GameConfig.DRIFT_IDLE_MS || roundMs >= GameConfig.ROUND_CAP_MS) {
                    endRound(RoundOutcome.ABANDONED)
                    return@launch
                }
                val warn = idleMs >= GameConfig.DRIFT_WARN_MS
                if (warn != driftWarn) {
                    driftWarn = warn
                    publish()
                }
            }
        }
    }

    private fun firePulse(beaconId: Int) {
        val wide = deepScanArmed
        val cost = if (wide) GameConfig.COST_DEEP_SCAN else GameConfig.COST_PULSE
        if (!wide && readBeacons.contains(beaconId)) {
            refuse()
            return
        }
        if (probesLeft < cost) {
            refuse()
            return
        }
        probesLeft -= cost
        pulsesUsed += 1
        val remaining = hidden()
        if (wide) {
            areas = areas + (beaconId to deepScan(
                beaconCells[beaconId],
                remaining,
                GameConfig.DEEP_SCAN_RADIUS
            ))
            deepScanArmed = false
            deepScanUsed = true
            pulseBeacon = beaconId
            pulseDistance = GameConfig.DEEP_SCAN_RADIUS
        } else {
            val distance = pulseSonar(beaconCells[beaconId], remaining)
            readings = readings.map {
                if (it.beaconId == beaconId && !it.wide) it.copy(consumed = true) else it
            } + Reading(beaconId, distance, readings.size, false, false)
            readBeacons = readBeacons + beaconId
            pulseBeacon = beaconId
            pulseDistance = distance
        }
        pulseToken += 1
        publish()
        checkProbes()
    }

    private fun placeMark(cell: Cell) {
        val view = _state.value.board.cells.getOrNull(SurveyGrid.indexOf(cell))
        if (view == null ||
            view.state == CellState.COLD ||
            view.state == CellState.SHELTER ||
            view.state == CellState.MISS ||
            view.state == CellState.BEACON
        ) {
            refuse()
            return
        }
        val outcome = evaluateMark(cell, hidden(), cleanRun)
        marksMade += 1
        probesLeft = (probesLeft - outcome.probeCost + outcome.refund).coerceAtLeast(0)
        if (outcome.hit) {
            marksHit += 1
            found = found + cell
            if (outcome.cleanRead) cleanReads += 1
            readings = readings.map {
                if (!it.wide && chebyshev(beaconCells[it.beaconId], cell) == it.distance) {
                    it.copy(consumed = true)
                } else {
                    it
                }
            }
            readBeacons = emptySet()
            if (outcome.cleanRead) {
                flashToast(ToastKind.CLEAN_READ)
            } else {
                publish()
            }
        } else {
            missed = missed + cell
            cleanRun = false
            flashToast(ToastKind.COLD_RETURN)
        }
        if (found.size >= layout.shelters.size) {
            endRound(RoundOutcome.ALL_LOGGED)
            return
        }
        checkProbes()
    }

    private fun checkProbes() {
        if (!ended && probesLeft <= 0) endRound(RoundOutcome.PROBES_SPENT)
    }

    private fun refuse() {
        shakeToken += 1
        flashToast(ToastKind.REFUSED)
    }

    private fun flashToast(kind: ToastKind) {
        toast = kind
        publish()
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            delay(GameConfig.TOAST_MS)
            toast = null
            publish()
        }
    }

    private fun endRound(outcome: RoundOutcome) {
        if (ended) return
        ended = true
        ticker?.cancel()
        ticker = null
        toastJob?.cancel()
        toast = null
        showProof = true
        driftWarn = false
        dialogPaused = false
        publish()
        val score = scoreRound(found.size, cleanReads, probesLeft)
        val summary = RoundSummary(
            outcome = outcome,
            level = level,
            attempt = attempt,
            seed = layout.seed,
            shelterCount = layout.shelters.size,
            sheltersFound = found.size,
            cleanReads = cleanReads,
            probesLeft = probesLeft,
            probesTotal = layout.probes,
            pulsesUsed = pulsesUsed,
            marksMade = marksMade,
            marksHit = marksHit,
            score = score,
            rank = scoreRound.rank(score),
            board = _state.value.board
        )
        viewModelScope.launch {
            delay(GameConfig.END_HOLD_MS)
            _events.send(summary)
        }
    }

    private fun publish() {
        _state.update { snapshot() }
    }

    private fun hidden(): List<Cell> = layout.shelters.filter { !found.contains(it) }

    private fun lastReading(beaconId: Int): Reading? =
        readings.filter { it.beaconId == beaconId && !it.wide }.maxByOrNull { it.order }

    private fun coldCells(): Set<Cell> {
        val result = mutableSetOf<Cell>()
        readings.filter { !it.wide }.forEach { reading ->
            result.addAll(
                pulseSonar.cold(beaconCells[reading.beaconId], reading.distance, SurveyGrid.allCells)
            )
        }
        return result
    }

    private fun bandMap(): Map<Cell, List<Int>> {
        val result = mutableMapOf<Cell, MutableList<Int>>()
        readings.filter { !it.wide && !it.consumed }.forEach { reading ->
            pulseSonar.band(
                beaconCells[reading.beaconId],
                reading.distance,
                SurveyGrid.allCells
            ).forEach { cell ->
                val list = result.getOrPut(cell) { mutableListOf() }
                if (!list.contains(reading.beaconId)) list.add(reading.beaconId)
            }
        }
        return result
    }

    private fun buildBoard(reveal: Boolean): BoardView {
        val cold = coldCells()
        val bands = bandMap()
        val remaining = hidden()
        val cells = SurveyGrid.allCells.map { cell ->
            val beaconIndex = beaconCells.indexOf(cell)
            val bandIds = bands[cell].orEmpty()
            val cellState = when {
                beaconIndex >= 0 -> CellState.BEACON
                found.contains(cell) -> CellState.SHELTER
                missed.contains(cell) -> CellState.MISS
                reveal && remaining.contains(cell) -> CellState.REVEALED
                cold.contains(cell) -> CellState.COLD
                bandIds.isNotEmpty() -> CellState.BAND
                else -> CellState.UNKNOWN
            }
            val shown = if (beaconIndex >= 0) {
                lastReading(beaconIndex)?.distance ?: -1
            } else {
                -1
            }
            CellView(
                cell = cell,
                state = cellState,
                bands = bandIds,
                beaconId = beaconIndex,
                reading = shown,
                highlight = cellState == CellState.BAND && bandIds.size >= 2
            )
        }
        val rings = readings
            .filter { !it.wide }
            .map { RingView(it.beaconId, beaconCells[it.beaconId], it.distance) }
        val proof = buildProof(
            found,
            if (reveal) remaining else emptyList(),
            readings,
            layout.beacons
        )
        return BoardView(GameConfig.COLS, GameConfig.ROWS, cells, rings, proof)
    }

    private fun snapshot(): GameUiState = GameUiState(
        level = level,
        seed = layout.seed,
        probesLeft = probesLeft,
        probesTotal = layout.probes,
        shelterCount = layout.shelters.size,
        sheltersFound = found.size,
        score = scoreRound(found.size, cleanReads, probesLeft),
        board = buildBoard(ended),
        beacons = layout.beacons.map { beacon ->
            BeaconUi(
                id = beacon.id,
                reading = lastReading(beacon.id)?.distance ?: -1,
                area = areas[beacon.id] ?: -1,
                enabled = deepScanArmed || !readBeacons.contains(beacon.id)
            )
        },
        mode = mode,
        deepScanArmed = deepScanArmed,
        deepScanUsed = deepScanUsed,
        showProof = showProof,
        driftWarning = driftWarn,
        pauseOpen = dialogPaused,
        phase = when {
            ended -> Phase.FINISHED
            readings.isEmpty() -> Phase.IDLE
            else -> Phase.READING
        },
        toast = toast,
        pulseToken = pulseToken,
        pulseBeacon = pulseBeacon,
        pulseDistance = pulseDistance,
        shakeToken = shakeToken,
        hasReadings = readings.any { !it.wide }
    )
}
