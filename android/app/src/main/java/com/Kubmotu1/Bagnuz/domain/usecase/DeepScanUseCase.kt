package com.Kubmotu1.Bagnuz.domain.usecase

import com.Kubmotu1.Bagnuz.domain.model.Cell
import com.Kubmotu1.Bagnuz.domain.model.chebyshev

class DeepScanUseCase {

    operator fun invoke(beacon: Cell, hidden: List<Cell>, radius: Int): Int =
        hidden.count { chebyshev(beacon, it) <= radius }
}
