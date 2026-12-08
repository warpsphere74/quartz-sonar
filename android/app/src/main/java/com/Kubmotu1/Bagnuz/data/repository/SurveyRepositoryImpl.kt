package com.Kubmotu1.Bagnuz.data.repository

import com.Kubmotu1.Bagnuz.data.local.SurveyPreferences
import com.Kubmotu1.Bagnuz.domain.model.SurveyRecord
import com.Kubmotu1.Bagnuz.domain.repository.SurveyRepository

class SurveyRepositoryImpl(private val preferences: SurveyPreferences) : SurveyRepository {

    override fun load(): SurveyRecord = preferences.read()

    override fun save(record: SurveyRecord) = preferences.write(record)
}
