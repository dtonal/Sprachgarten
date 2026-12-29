package de.dtonal.sprachgarten.core.ui.anki

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.data.anki.AnkiAvailability
import de.dtonal.sprachgarten.core.data.anki.AnkiDroid
import de.dtonal.sprachgarten.core.data.anki.AnkiImportStatus
import de.dtonal.sprachgarten.core.data.anki.AnkiImportTrigger
import de.dtonal.sprachgarten.core.data.anki.AnkiResult
import de.dtonal.sprachgarten.core.data.anki.AnkiSettingsRepository
import de.dtonal.sprachgarten.core.model.AnkiDeck
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * What the AnkiDroid settings show (doc-3 E21).
 *
 * @property availability null until checked
 * @property decks the decks to choose from, null until read or while AnkiDroid cannot be read
 * @property decksFailed reading the decks failed although AnkiDroid looked ready
 * @property askPermission the screen should ask for the access now; reset by [AnkiSettingsViewModel.permissionAnswered]
 */
data class AnkiSettingsUiState(
    val enabled: Boolean = false,
    val availability: AnkiAvailability? = null,
    val decks: List<AnkiDeck>? = null,
    val chosenDeckIds: Set<Long> = emptySet(),
    val decksFailed: Boolean = false,
    val askPermission: Boolean = false,
    val takeover: AnkiImportStatus = AnkiImportStatus(),
) {
    val canImport: Boolean
        get() =
            enabled && availability == AnkiAvailability.READY &&
                !takeover.running && decks.orEmpty().any { it.id in chosenDeckIds }
}

/**
 * Settings of the link to AnkiDroid (SG-81.1): switch it on, grant the access and choose decks.
 * The access is only asked for once the learner switches the link on.
 */
@HiltViewModel
class AnkiSettingsViewModel
    @Inject
    constructor(
        private val anki: AnkiDroid,
        private val settings: AnkiSettingsRepository,
        private val importer: AnkiImportTrigger,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(stateOf(AnkiSettingsUiState()))
        val state: StateFlow<AnkiSettingsUiState> = mutableState.asStateFlow()

        private var shown = false

        init {
            viewModelScope.launch {
                importer.status.collect { status ->
                    mutableState.update {
                        val availability = if (it.availability == null) null else anki.availability()
                        it.copy(takeover = status, availability = availability)
                    }
                }
            }
        }

        fun importNow() {
            if (state.value.canImport) importer.start()
        }

        /** The screen opens; AnkiDroid may have been installed or updated meanwhile. */
        fun open() {
            shown = true
            refresh()
        }

        fun close() {
            shown = false
        }

        /** The app comes back, e.g. from installing AnkiDroid or granting the access in the system settings. */
        fun onForeground() {
            if (shown) refresh()
        }

        fun refresh() {
            viewModelScope.launch {
                val availability = anki.availability()
                mutableState.update { stateOf(it).copy(availability = availability) }
                if (settings.settings.value.enabled && availability == AnkiAvailability.READY) loadDecks()
            }
        }

        fun setEnabled(enabled: Boolean) {
            settings.setEnabled(enabled)
            val availability = anki.availability()
            mutableState.update {
                stateOf(it).copy(
                    availability = availability,
                    askPermission = enabled && availability == AnkiAvailability.NO_PERMISSION,
                )
            }
            if (enabled && availability == AnkiAvailability.READY) viewModelScope.launch { loadDecks() }
        }

        /** Asks for the access again, e.g. after it was refused once. */
        fun requestPermission() {
            if (mutableState.value.enabled) mutableState.update { it.copy(askPermission = true) }
        }

        /** The system dialog for the access was answered; the result is read from the system again. */
        fun permissionAnswered() {
            mutableState.update { it.copy(askPermission = false) }
            refresh()
        }

        fun setDeckChosen(
            deckId: Long,
            chosen: Boolean,
        ) {
            settings.setDeckChosen(deckId, chosen)
            mutableState.update { stateOf(it) }
        }

        private suspend fun loadDecks() {
            when (val result = anki.decks()) {
                is AnkiResult.Success -> {
                    mutableState.update { stateOf(it).copy(decks = result.value, decksFailed = false) }
                }

                is AnkiResult.Failure -> {
                    // The access may have been revoked meanwhile; the check shows why.
                    val availability = anki.availability()
                    mutableState.update {
                        stateOf(it).copy(
                            availability = availability,
                            decks = null,
                            decksFailed = availability == AnkiAvailability.READY,
                        )
                    }
                }
            }
        }

        private fun stateOf(state: AnkiSettingsUiState): AnkiSettingsUiState {
            val current = settings.settings.value
            return state.copy(enabled = current.enabled, chosenDeckIds = current.deckIds)
        }
    }
