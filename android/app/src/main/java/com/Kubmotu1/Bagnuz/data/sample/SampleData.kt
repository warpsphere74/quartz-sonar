package com.Kubmotu1.Bagnuz.data.sample

import com.Kubmotu1.Bagnuz.R
import com.Kubmotu1.Bagnuz.domain.model.Rank

data class RulesCard(val titleRes: Int, val bodyRes: Int, val diagram: Int)

object SampleData {

    val beaconNameRes: List<Int> = listOf(
        R.string.beacon_north,
        R.string.beacon_west,
        R.string.beacon_east,
        R.string.beacon_south
    )

    val rulesCards: List<RulesCard> = listOf(
        RulesCard(R.string.htp_pulse_title, R.string.htp_pulse_body, 0),
        RulesCard(R.string.htp_bands_title, R.string.htp_bands_body, 1),
        RulesCard(R.string.htp_crossing_title, R.string.htp_crossing_body, 2),
        RulesCard(R.string.htp_mark_title, R.string.htp_mark_body, 3),
        RulesCard(R.string.htp_prices_title, R.string.htp_prices_body, 4)
    )

    fun rankNameRes(rank: Rank): Int = when (rank) {
        Rank.ICE_CADET -> R.string.rank_cadet
        Rank.SONAR_MATE -> R.string.rank_mate
        Rank.DEEP_READER -> R.string.rank_reader
        Rank.QUARTZ_MASTER -> R.string.rank_master
    }
}
