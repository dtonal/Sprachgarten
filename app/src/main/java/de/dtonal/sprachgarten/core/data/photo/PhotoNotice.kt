package de.dtonal.sprachgarten.core.data.photo

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Whether the privacy notice before the first photo was confirmed with "Verstanden" (doc-13 P9.3).
 * Once per device: the state is not backed up, so the notice comes again after a new installation.
 */
interface PhotoNotice {
    fun acknowledged(): Boolean

    fun acknowledge()
}

/**
 * [PhotoNotice] in the device's preferences. The backup rules include only the two databases
 * (`res/xml/data_extraction_rules.xml`), so the preferences stay out of the backup.
 */
class PreferencesPhotoNotice
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : PhotoNotice {
        private val preferences by lazy { context.getSharedPreferences("photo", Context.MODE_PRIVATE) }

        override fun acknowledged(): Boolean = preferences.getBoolean(ACKNOWLEDGED, false)

        override fun acknowledge() {
            preferences.edit { putBoolean(ACKNOWLEDGED, true) }
        }

        private companion object {
            const val ACKNOWLEDGED = "notice_acknowledged"
        }
    }
