package de.dtonal.sprachgarten.core.data.anki

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The learner's choice for the takeover from AnkiDroid (doc-3 E21).
 *
 * @property enabled the link is switched on in the settings; off by default
 * @property deckIds the decks whose notes are taken over; only IDs, never names
 */
data class AnkiSettings(
    val enabled: Boolean = false,
    val deckIds: Set<Long> = emptySet(),
)

/** Where [AnkiSettings] are kept. */
interface AnkiSettingsStore {
    fun load(): AnkiSettings

    fun save(settings: AnkiSettings)
}

/**
 * The settings in a preferences file. Device-local and not backed up: the backup rules only include
 * the learner and personal databases (doc-3 E9), and deck IDs are only valid in this Anki
 * installation.
 */
class PreferencesAnkiSettingsStore
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : AnkiSettingsStore {
        private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

        override fun load(): AnkiSettings =
            AnkiSettings(
                enabled = preferences.getBoolean(KEY_ENABLED, false),
                deckIds =
                    preferences
                        .getStringSet(KEY_DECKS, emptySet())
                        .orEmpty()
                        .mapNotNull { it.toLongOrNull() }
                        .toSet(),
            )

        override fun save(settings: AnkiSettings) {
            preferences.edit {
                putBoolean(KEY_ENABLED, settings.enabled)
                putStringSet(KEY_DECKS, settings.deckIds.map { it.toString() }.toSet())
            }
        }

        private companion object {
            const val FILE_NAME = "anki"
            const val KEY_ENABLED = "enabled"
            const val KEY_DECKS = "deck_ids"
        }
    }

/** The takeover settings, read once and kept in step with every change. */
@Singleton
class AnkiSettingsRepository
    @Inject
    constructor(
        private val store: AnkiSettingsStore,
    ) {
        private val current = MutableStateFlow(store.load())

        val settings: StateFlow<AnkiSettings> = current.asStateFlow()

        /** Switching off keeps the chosen decks for switching on again. */
        fun setEnabled(enabled: Boolean) = change { it.copy(enabled = enabled) }

        fun setDeckChosen(
            deckId: Long,
            chosen: Boolean,
        ) = change { it.copy(deckIds = if (chosen) it.deckIds + deckId else it.deckIds - deckId) }

        private fun change(update: (AnkiSettings) -> AnkiSettings) {
            val next = update(current.value)
            store.save(next)
            current.value = next
        }
    }
