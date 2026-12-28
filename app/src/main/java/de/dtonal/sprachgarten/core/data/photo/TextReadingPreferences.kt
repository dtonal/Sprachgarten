package de.dtonal.sprachgarten.core.data.photo

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** The two modes of the area "Foto" (doc-15 T1 step 1). Stored by name, never rename. */
enum class PhotoMode {
    /** The photo lesson of doc-13. */
    LESSONS,

    /** "Text lesen" of doc-15. */
    READING,
}

/**
 * What the device keeps for "Text lesen" (doc-15 T8): the mode chosen last and whether the notice
 * before the first reading text (T6.4) was confirmed. Separate from [PhotoNotice], because the notice
 * says more (details of others, stored text).
 */
interface TextReadingPreferences {
    fun mode(): PhotoMode

    fun setMode(mode: PhotoMode)

    fun noticeAcknowledged(): Boolean

    fun acknowledgeNotice()
}

/**
 * [TextReadingPreferences] in the device's preferences. The backup rules include only the two
 * databases (`res/xml/data_extraction_rules.xml`), so the preferences stay out of the backup (T8).
 */
class SharedTextReadingPreferences
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : TextReadingPreferences {
        private val preferences by lazy { context.getSharedPreferences("text_reading", Context.MODE_PRIVATE) }

        override fun mode(): PhotoMode =
            preferences.getString(MODE, null)?.let { name -> PhotoMode.entries.find { it.name == name } }
                ?: PhotoMode.LESSONS

        override fun setMode(mode: PhotoMode) {
            preferences.edit { putString(MODE, mode.name) }
        }

        override fun noticeAcknowledged(): Boolean = preferences.getBoolean(ACKNOWLEDGED, false)

        override fun acknowledgeNotice() {
            preferences.edit { putBoolean(ACKNOWLEDGED, true) }
        }

        private companion object {
            const val MODE = "mode"
            const val ACKNOWLEDGED = "notice_acknowledged"
        }
    }
