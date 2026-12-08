package com.Kubmotu1.Bagnuz.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.Kubmotu1.Bagnuz.domain.model.RoundSummary
import com.Kubmotu1.Bagnuz.domain.repository.SurveyRepository
import com.Kubmotu1.Bagnuz.domain.usecase.BuildProofUseCase
import com.Kubmotu1.Bagnuz.domain.usecase.DeepScanUseCase
import com.Kubmotu1.Bagnuz.domain.usecase.EvaluateMarkUseCase
import com.Kubmotu1.Bagnuz.domain.usecase.GenerateBoardUseCase
import com.Kubmotu1.Bagnuz.domain.usecase.PulseUseCase
import com.Kubmotu1.Bagnuz.domain.usecase.ScoreRoundUseCase
import com.Kubmotu1.Bagnuz.presentation.app.AppViewModel
import com.Kubmotu1.Bagnuz.presentation.game.GameViewModel
import com.Kubmotu1.Bagnuz.presentation.gameover.GameOverViewModel
import com.Kubmotu1.Bagnuz.presentation.howtoplay.HowToPlayViewModel
import com.Kubmotu1.Bagnuz.presentation.menu.MenuViewModel
import com.Kubmotu1.Bagnuz.presentation.splash.SplashViewModel

data class RoundArgs(val level: Int, val attempt: Int)

class AppViewModelFactory(
    private val repository: SurveyRepository,
    private val round: RoundArgs? = null,
    private val summary: RoundSummary? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(repository)
            modelClass.isAssignableFrom(HowToPlayViewModel::class.java) -> HowToPlayViewModel()
            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                level = round?.level ?: 1,
                attempt = round?.attempt ?: 1,
                generateBoard = GenerateBoardUseCase(),
                pulseSonar = PulseUseCase(),
                deepScan = DeepScanUseCase(),
                evaluateMark = EvaluateMarkUseCase(),
                buildProof = BuildProofUseCase(),
                scoreRound = ScoreRoundUseCase()
            )
            modelClass.isAssignableFrom(GameOverViewModel::class.java) -> GameOverViewModel(
                summary = requireNotNull(summary),
                repository = repository
            )
            else -> throw IllegalArgumentException(modelClass.name)
        }
        return created as T
    }
}
