package de.dtonal.sprachgarten.core.ui.appearance

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.data.app.ThemeModeRepository
import de.dtonal.sprachgarten.core.model.ThemeMode
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/** The appearance chosen in the app (SG-104), for the theme of all screens and for its choice. */
@HiltViewModel
class AppearanceViewModel
    @Inject
    constructor(
        private val repository: ThemeModeRepository,
    ) : ViewModel() {
        val mode: StateFlow<ThemeMode> = repository.mode

        fun select(mode: ThemeMode) = repository.select(mode)
    }
