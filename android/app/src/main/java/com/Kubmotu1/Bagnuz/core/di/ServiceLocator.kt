package com.Kubmotu1.Bagnuz.core.di

import android.content.Context
import com.Kubmotu1.Bagnuz.data.local.SurveyPreferences
import com.Kubmotu1.Bagnuz.data.repository.SurveyRepositoryImpl
import com.Kubmotu1.Bagnuz.domain.model.RoundSummary
import com.Kubmotu1.Bagnuz.domain.repository.SurveyRepository

object ServiceLocator {

    private var survey: SurveyRepository? = null

    fun init(context: Context) {
        if (survey == null) {
            survey = SurveyRepositoryImpl(SurveyPreferences(context))
        }
    }

    private fun repository(): SurveyRepository = requireNotNull(survey)

    fun factory(): AppViewModelFactory = AppViewModelFactory(repository())

    fun roundFactory(level: Int, attempt: Int): AppViewModelFactory =
        AppViewModelFactory(repository(), round = RoundArgs(level, attempt))

    fun resultFactory(summary: RoundSummary): AppViewModelFactory =
        AppViewModelFactory(repository(), summary = summary)
}
