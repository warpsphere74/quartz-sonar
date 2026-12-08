package com.Kubmotu1.Bagnuz.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L
    const val COLS = 7
    const val ROWS = 7
    const val BOARD_MAX_DP = 380
    const val BOARD_PAD_DP = 6
    const val BOARD_BORDER_DP = 2
    const val DRIFT_WARN_MS = 15000L
    const val DRIFT_IDLE_MS = 25000L
    const val ROUND_CAP_MS = 180000L
    const val TICK_MS = 250L
    const val END_HOLD_MS = 650L
    const val TOAST_MS = 1400L
    const val COST_PULSE = 1
    const val COST_MARK = 1
    const val MISS_PENALTY = 2
    const val COST_DEEP_SCAN = 3
    const val CLEAN_READ_REFUND = 2
    const val DEEP_SCAN_RADIUS = 3
    const val BASE_PROBES = 14
    const val PROBES_PER_LEVEL = 2
    const val MAX_PROBES = 20
    const val BASE_SHELTERS = 3
    const val MAX_SHELTERS = 5
    const val SCORE_PER_SHELTER = 100
    const val SCORE_PER_CLEAN_READ = 50
    const val SCORE_PER_PROBE = 25
    const val MAX_GENERATION_ATTEMPTS = 20
}
