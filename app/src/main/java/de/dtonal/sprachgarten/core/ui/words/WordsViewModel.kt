package de.dtonal.sprachgarten.core.ui.words

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.session.LearnedWord
import de.dtonal.sprachgarten.core.session.WordOverview
import de.dtonal.sprachgarten.core.ui.LearningLanguage
import de.dtonal.sprachgarten.lang.api.LanguageModule
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Which words the overview shows. */
enum class WordFilter(
    val status: LearningStatus?,
) {
    ALL(null),
    IN_TRAINING(LearningStatus.IN_TRAINING),
    MASTERED(LearningStatus.MASTERED),
}

/**
 * What the word overview shows (SG-50).
 *
 * @property words all learned words in alphabetical order, null until loaded
 * @property filter the status the list is filtered by
 */
data class WordsUiState(
    val words: List<LearnedWord>? = null,
    val filter: WordFilter = WordFilter.ALL,
) {
    /** The words that pass [filter]; empty until loaded. */
    val shownWords: List<LearnedWord> =
        words.orEmpty().let { all -> filter.status?.let { status -> all.filter { it.status == status } } ?: all }

    /** Number of words per filter; zero until loaded. */
    val counts: Map<WordFilter, Int> =
        WordFilter.entries.associateWith { filter ->
            filter.status?.let { status -> words.orEmpty().count { it.status == status } } ?: words.orEmpty().size
        }
}

/**
 * Overview of the words with learning progress in the language taught (SG-50). It only reads: no
 * action here changes the learning progress. The screen loads the list through [refresh] each time it
 * is shown, so it includes the sessions since.
 */
@HiltViewModel
class WordsViewModel
    @Inject
    constructor(
        private val overview: WordOverview,
        languageModules: LanguageModules,
    ) : ViewModel() {
        private val language: LanguageModule = languageModules[LearningLanguage.TAG]

        private val mutableState = MutableStateFlow(WordsUiState())
        val state: StateFlow<WordsUiState> = mutableState.asStateFlow()

        private var loading: Job? = null

        /**
         * Loads the words again; the previous list stays visible meanwhile. A load still running is
         * cancelled, so an older result never replaces a newer one.
         */
        fun refresh() {
            loading?.cancel()
            loading =
                viewModelScope.launch {
                    val words = overview.learnedWords(language)
                    mutableState.update { it.copy(words = words) }
                }
        }

        fun selectFilter(filter: WordFilter) {
            mutableState.update { it.copy(filter = filter) }
        }
    }
