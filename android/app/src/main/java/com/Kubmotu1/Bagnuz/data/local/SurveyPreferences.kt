package com.Kubmotu1.Bagnuz.data.local

import android.content.Context
import android.content.SharedPreferences
import com.Kubmotu1.Bagnuz.domain.model.SurveyRecord

class SurveyPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun read(): SurveyRecord = SurveyRecord(
        currentLevel = prefs.getInt(KEY_CURRENT_LEVEL, 1).coerceAtLeast(1),
        currentAttempt = prefs.getInt(KEY_CURRENT_ATTEMPT, 1).coerceAtLeast(1),
        bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
        bestLevel = prefs.getInt(KEY_BEST_LEVEL, 1).coerceAtLeast(1),
        sheltersLogged = prefs.getInt(KEY_SHELTERS, 0),
        cleanReads = prefs.getInt(KEY_CLEAN_READS, 0),
        marksMade = prefs.getInt(KEY_MARKS_MADE, 0),
        marksHit = prefs.getInt(KEY_MARKS_HIT, 0)
    )

    fun write(record: SurveyRecord) {
        prefs.edit()
            .putInt(KEY_CURRENT_LEVEL, record.currentLevel)
            .putInt(KEY_CURRENT_ATTEMPT, record.currentAttempt)
            .putInt(KEY_BEST_SCORE, record.bestScore)
            .putInt(KEY_BEST_LEVEL, record.bestLevel)
            .putInt(KEY_SHELTERS, record.sheltersLogged)
            .putInt(KEY_CLEAN_READS, record.cleanReads)
            .putInt(KEY_MARKS_MADE, record.marksMade)
            .putInt(KEY_MARKS_HIT, record.marksHit)
            .apply()
    }

    private companion object {
        const val STORE = "quartz_sonar_prefs"
        const val KEY_CURRENT_LEVEL = "current_level"
        const val KEY_CURRENT_ATTEMPT = "current_attempt"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_BEST_LEVEL = "best_level"
        const val KEY_SHELTERS = "shelters_logged"
        const val KEY_CLEAN_READS = "clean_reads"
        const val KEY_MARKS_MADE = "marks_made"
        const val KEY_MARKS_HIT = "marks_hit"
    }
}
