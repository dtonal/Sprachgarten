package de.dtonal.sprachgarten.core.data.ai

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.core.ai.AiQuotaRecord
import de.dtonal.sprachgarten.core.ai.AiQuotaStore
import java.time.LocalDate
import javax.inject.Inject

/**
 * Count of the daily limit (doc-3 E16) in a preferences file. Not backed up: the backup rules only
 * include the learner database (doc-3 E9).
 */
class PreferencesAiQuotaStore
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : AiQuotaStore {
        private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

        override fun load(): AiQuotaRecord? {
            val day = preferences.getString(KEY_DAY, null)?.let(LocalDate::parse) ?: return null
            return AiQuotaRecord(
                day = day,
                count = preferences.getInt(KEY_COUNT, 0),
                wordCount = preferences.getInt(KEY_WORD_COUNT, 0),
            )
        }

        override fun save(record: AiQuotaRecord) {
            // Written at once: a request counts even if the app dies right after it (doc-12 I9).
            preferences.edit(commit = true) {
                putString(KEY_DAY, record.day.toString())
                putInt(KEY_COUNT, record.count)
                putInt(KEY_WORD_COUNT, record.wordCount)
            }
        }

        companion object {
            const val FILE_NAME = "ai_quota"
            private const val KEY_DAY = "day"
            private const val KEY_WORD_COUNT = "word_count"
            private const val KEY_COUNT = "count"
        }
    }
