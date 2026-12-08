package com.Kubmotu1.Bagnuz.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Kubmotu1.Bagnuz.core.config.GameConfig
import com.Kubmotu1.Bagnuz.domain.repository.SurveyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MenuViewModel(private val repository: SurveyRepository) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val record = withContext(Dispatchers.IO) { repository.load() }
            _state.update {
                it.copy(
                    level = record.currentLevel,
                    attempt = record.currentAttempt,
                    shelterCount = minOf(
                        GameConfig.BASE_SHELTERS + record.currentLevel - 1,
                        GameConfig.MAX_SHELTERS
                    ),
                    bestScore = record.bestScore,
                    bestLevel = record.bestLevel,
                    sheltersLogged = record.sheltersLogged,
                    cleanReads = record.cleanReads,
                    accuracy = record.accuracy
                )
            }
        }
    }
}
