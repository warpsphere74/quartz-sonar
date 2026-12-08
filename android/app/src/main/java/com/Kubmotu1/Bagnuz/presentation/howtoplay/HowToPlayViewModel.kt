package com.Kubmotu1.Bagnuz.presentation.howtoplay

import androidx.lifecycle.ViewModel
import com.Kubmotu1.Bagnuz.data.sample.RulesCard
import com.Kubmotu1.Bagnuz.data.sample.SampleData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HowToPlayUiState(
    val cards: List<RulesCard> = SampleData.rulesCards,
    val beaconNames: List<Int> = SampleData.beaconNameRes,
    val selected: Int = 0
)

class HowToPlayViewModel : ViewModel() {

    private val _state = MutableStateFlow(HowToPlayUiState())
    val state: StateFlow<HowToPlayUiState> = _state.asStateFlow()

    fun select(index: Int) {
        _state.update { it.copy(selected = if (it.selected == index) -1 else index) }
    }
}
