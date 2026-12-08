package com.Kubmotu1.Bagnuz.domain.repository

import com.Kubmotu1.Bagnuz.domain.model.SurveyRecord

interface SurveyRepository {
    fun load(): SurveyRecord
    fun save(record: SurveyRecord)
}
