package com.Kubmotu1.Bagnuz.domain.model

data class Reading(
    val beaconId: Int,
    val distance: Int,
    val order: Int,
    val wide: Boolean,
    val consumed: Boolean
)
