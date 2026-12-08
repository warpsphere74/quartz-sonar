package com.Kubmotu1.Bagnuz.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Kubmotu1.Bagnuz.domain.model.RoundOutcome
import com.Kubmotu1.Bagnuz.domain.model.RoundSummary
import com.Kubmotu1.Bagnuz.domain.repository.SurveyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameOverViewModel(
    private val summary: RoundSummary,
    private val repository: SurveyRepository
) : ViewModel() {

    private val cleared = summary.outcome == RoundOutcome.ALL_LOGGED

    private val _state = MutableStateFlow(
        GameOverUiState(
            summary = summary,
            accuracy = if (summary.marksMade == 0) 0 else summary.marksHit * 100 / summary.marksMade,
            nextLevel = if (cleared) summary.level + 1 else summary.level,
            nextAttempt = summary.attempt + 1
        )
    )
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        store()
    }

    fun toggleProof() {
        _state.update { it.copy(showProof = !it.showProof) }
    }

    private fun store() {
        viewModelScope.launch {
            val record = withContext(Dispatchers.IO) { repository.load() }
            val nextLevel = if (cleared) summary.level + 1 else summary.level
            val updated = record.copy(
                currentLevel = nextLevel,
                currentAttempt = summary.attempt + 1,
                bestScore = maxOf(record.bestScore, summary.score),
                bestLevel = maxOf(record.bestLevel, nextLevel),
                sheltersLogged = record.sheltersLogged + summary.sheltersFound,
                cleanReads = record.cleanReads + summary.cleanReads,
                marksMade = record.marksMade + summary.marksMade,
                marksHit = record.marksHit + summary.marksHit
            )
            withContext(Dispatchers.IO) { repository.save(updated) }
            _state.update { it.copy(newRecord = summary.score > record.bestScore) }
        }
    }
}
