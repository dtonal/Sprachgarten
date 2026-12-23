package de.dtonal.sprachgarten.core.data.personal

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Device-local opt-in, excluded from backup like the other preferences. */
internal class WordAssistPreferences
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val preferences = context.getSharedPreferences("word_assist", Context.MODE_PRIVATE)

        var quick: Boolean
            get() = preferences.getBoolean("quick", false)
            set(value) {
                preferences.edit { putBoolean("quick", value) }
            }
    }
