package de.dtonal.sprachgarten.core.data.personal

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal data class ManualSharing(
    val allowed: Boolean = false,
    val kind: Boolean = true,
    val meaning: Boolean = true,
)

/** Device-local opt-in, excluded from backup like the other preferences. */
internal class WordAssistPreferences
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val preferences = context.getSharedPreferences("word_assist", Context.MODE_PRIVATE)

        var manual: ManualSharing
            get() =
                ManualSharing(
                    preferences.getBoolean("manual", false),
                    preferences.getBoolean("sendKind", true),
                    preferences.getBoolean("sendMeaning", true),
                )
            set(value) {
                preferences.edit {
                    putBoolean("manual", value.allowed)
                    putBoolean("sendKind", value.kind)
                    putBoolean("sendMeaning", value.meaning)
                }
            }

        var quick: Boolean
            get() = preferences.getBoolean("quick", false)
            set(value) {
                preferences.edit { putBoolean("quick", value) }
            }
    }
