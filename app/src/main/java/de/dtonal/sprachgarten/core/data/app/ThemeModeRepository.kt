package de.dtonal.sprachgarten.core.data.app

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.core.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Where the chosen appearance is kept: the name of a [ThemeMode], null if none was chosen yet. */
interface ThemeModeStore {
    fun load(): String?

    fun save(name: String)
}

/**
 * The appearance in a preferences file. Device-local and not backed up: the backup rules only
 * include the learner and personal databases (doc-3 E9).
 */
class PreferencesThemeModeStore
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : ThemeModeStore {
        private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

        override fun load(): String? = preferences.getString(KEY_MODE, null)

        override fun save(name: String) {
            preferences.edit { putString(KEY_MODE, name) }
        }

        private companion object {
            const val FILE_NAME = "appearance"
            const val KEY_MODE = "theme_mode"
        }
    }

/**
 * The appearance of the app (SG-104). Read once when created, so the first frame already shows the
 * stored choice; a new choice applies at once and is kept for the next start.
 */
@Singleton
class ThemeModeRepository
    @Inject
    constructor(
        private val store: ThemeModeStore,
    ) {
        private val current = MutableStateFlow(ThemeMode.fromStored(store.load()))

        val mode: StateFlow<ThemeMode> = current.asStateFlow()

        fun select(mode: ThemeMode) {
            store.save(mode.name)
            current.value = mode
        }
    }
