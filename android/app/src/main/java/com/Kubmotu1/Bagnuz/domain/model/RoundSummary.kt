package com.Kubmotu1.Bagnuz.domain.model

enum class RoundOutcome { ALL_LOGGED, PROBES_SPENT, ABANDONED }

enum class Rank { ICE_CADET, SONAR_MATE, DEEP_READER, QUARTZ_MASTER }

data class RoundSummary(
    val outcome: RoundOutcome,
    val level: Int,
    val attempt: Int,
    val seed: Int,
    val shelterCount: Int,
    val sheltersFound: Int,
    val cleanReads: Int,
    val probesLeft: Int,
    val probesTotal: Int,
    val pulsesUsed: Int,
    val marksMade: Int,
    val marksHit: Int,
    val score: Int,
    val rank: Rank,
    val board: BoardView
)
