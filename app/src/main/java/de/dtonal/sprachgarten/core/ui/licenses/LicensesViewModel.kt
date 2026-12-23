package de.dtonal.sprachgarten.core.ui.licenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.data.app.AppRelease
import de.dtonal.sprachgarten.core.data.app.AppVersion
import de.dtonal.sprachgarten.core.data.app.AppVersionRepository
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
 * What the screen about the app shows: versions (SG-52), sources and licenses (SG-32).
 *
 * @property appVersion version of the installed app, null while loading
 * @property lexiconVersion version of the installed lexicon (doc-3 E7), null while loading
 * @property lexiconSources only languages that name sources; empty if the lexicon names none
 * @property expandedLibraryId library whose license text is shown, null for none
 */
data class LicensesUiState(
    val releases: List<AppRelease> = emptyList(),
    val loading: Boolean = true,
    val appVersion: AppVersion? = null,
    val lexiconVersion: Int? = null,
    val lexiconSources: List<LexiconSourceGroup> = emptyList(),
    val libraries: List<ThirdPartyLibrary> = emptyList(),
    val expandedLibraryId: String? = null,
)

/**
 * Versions of the app and the lexicon, so it is clear which version runs on a device (SG-52), and
 * the sources and licenses the app has to name (SG-32): the sources of the lexicon data, read from the
 * lexicon database (doc-7 F1, doc-6), and the licenses of the shipped libraries.
 */
@HiltViewModel
class LicensesViewModel
    @Inject
    constructor(
        private val lexicon: LexiconRepository,
        private val libraryLicenses: LibraryLicenseRepository,
        private val appVersions: AppVersionRepository,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(LicensesUiState())
        val state: StateFlow<LicensesUiState> = mutableState.asStateFlow()

        init {
            viewModelScope.launch {
                val appVersion = appVersions.appVersion()
                val releases = appVersions.releases()
                val lexiconVersion = lexicon.version()
                val sources =
                    lexicon
                        .sources()
                        .groupBy { it.language }
                        .map { (language, sources) -> LexiconSourceGroup(language, sources) }
                val libraries = libraryLicenses.libraries()
                mutableState.update {
                    it.copy(
                        releases = releases,
                        loading = false,
                        appVersion = appVersion,
                        lexiconVersion = lexiconVersion,
                        lexiconSources = sources,
                        libraries = libraries,
                    )
                }
            }
        }

        /** Shows the license text of library [id], or hides it if it is shown. */
        fun toggleLibrary(id: String) {
            mutableState.update {
                it.copy(expandedLibraryId = if (it.expandedLibraryId == id) null else id)
            }
        }
    }
