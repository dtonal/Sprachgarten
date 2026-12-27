package de.dtonal.sprachgarten.core.data.app

import android.app.UiModeManager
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

/** Tells the system which appearance the app uses, so its splash screen and window match (SG-104.1). */
fun interface AppNightMode {
    fun apply(mode: ThemeMode)
}

/**
 * The system keeps the night mode per app and applies it from the cold start on, before the first
 * frame of the app. A change recreates the activity like any configuration change; view models and
 * saved state survive it.
 */
class UiModeManagerNightMode
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : AppNightMode {
        override fun apply(mode: ThemeMode) {
            val nightMode =
                when (mode) {
                    ThemeMode.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
                    ThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
                    ThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
                }
            context.getSystemService(UiModeManager::class.java).setApplicationNightMode(nightMode)
        }
    }

/**
 * The appearance of the app (SG-104). Read once when created, so the first frame already shows the
 * stored choice; a new choice applies at once and is kept for the next start.
 *
 * The stored choice is the only source of truth: it is handed to the system when created and with
 * every choice, so the system's copy for the splash screen follows it, also after the app data was
 * cleared (SG-104.1).
 */
@Singleton
class ThemeModeRepository
    @Inject
    constructor(
        private val store: ThemeModeStore,
        private val nightMode: AppNightMode,
    ) {
        private val current = MutableStateFlow(ThemeMode.fromStored(store.load()))

        val mode: StateFlow<ThemeMode> = current.asStateFlow()

        init {
            nightMode.apply(current.value)
        }

        fun select(mode: ThemeMode) {
            store.save(mode.name)
            current.value = mode
            nightMode.apply(mode)
        }
    }
