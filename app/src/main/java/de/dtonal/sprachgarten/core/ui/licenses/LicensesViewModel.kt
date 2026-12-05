package de.dtonal.sprachgarten.core.ui.licenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.licenses.LibraryLicenseRepository
import de.dtonal.sprachgarten.core.data.licenses.ThirdPartyLibrary
import de.dtonal.sprachgarten.core.model.LexiconSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Lexicon sources of one language, in the order of the exchange format. */
data class LexiconSourceGroup(
    /** Language code of the exchange format, `es` or `sv`. */
    val language: String,
    val sources: List<LexiconSource>,
)

/**
 * What the sources and licenses screen shows (SG-32).
 *
 * @property lexiconSources only languages that name sources; empty if the lexicon names none
 * @property expandedLibraryId library whose license text is shown, null for none
 */
data class LicensesUiState(
    val loading: Boolean = true,
    val lexiconSources: List<LexiconSourceGroup> = emptyList(),
    val libraries: List<ThirdPartyLibrary> = emptyList(),
    val expandedLibraryId: String? = null,
)

/**
 * Sources and licenses the app has to name (SG-32): the sources of the lexicon data, read from the
 * lexicon database (doc-7 F1, doc-6), and the licenses of the shipped libraries.
 */
@HiltViewModel
class LicensesViewModel
    @Inject
    constructor(
        private val lexicon: LexiconRepository,
        private val libraryLicenses: LibraryLicenseRepository,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(LicensesUiState())
        val state: StateFlow<LicensesUiState> = mutableState.asStateFlow()

        init {
            viewModelScope.launch {
                val sources =
                    lexicon
                        .sources()
                        .groupBy { it.language }
                        .map { (language, sources) -> LexiconSourceGroup(language, sources) }
                val libraries = libraryLicenses.libraries()
                mutableState.update { it.copy(loading = false, lexiconSources = sources, libraries = libraries) }
            }
        }

        /** Shows the license text of library [id], or hides it if it is shown. */
        fun toggleLibrary(id: String) {
            mutableState.update {
                it.copy(expandedLibraryId = if (it.expandedLibraryId == id) null else id)
            }
        }
    }
