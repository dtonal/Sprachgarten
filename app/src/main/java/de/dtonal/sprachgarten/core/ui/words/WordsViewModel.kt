package de.dtonal.sprachgarten.core.ui.words

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.session.LearnedWord
import de.dtonal.sprachgarten.core.session.LoadWordDetails
import de.dtonal.sprachgarten.core.session.WordDetails
import de.dtonal.sprachgarten.core.session.WordHolds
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
enum class WordFilter {
    ALL,
    IN_TRAINING,
    MASTERED,
    PAUSED,
    BLOCKED,
    ;

    /** Whether [word] passes the filter; held words count only as paused or blocked (doc-4 R5.1). */
    fun accepts(word: LearnedWord): Boolean =
        when (this) {
            ALL -> true
            IN_TRAINING -> word.hold == null && word.status == LearningStatus.IN_TRAINING
            MASTERED -> word.hold == null && word.status == LearningStatus.MASTERED
            PAUSED -> word.hold == HoldKind.PAUSED
            BLOCKED -> word.hold == HoldKind.BLOCKED
        }
}

/**
 * What the word overview shows (SG-50, SG-75).
 *
 * @property words all learned and held words in alphabetical order, null until loaded
 * @property filter the status the list is filtered by
 */
data class WordsUiState(
    val words: List<LearnedWord>? = null,
    val details: WordDetails? = null,
    val filter: WordFilter = WordFilter.ALL,
) {
    /** The words that pass [filter]; empty until loaded. */
    val shownWords: List<LearnedWord> = words.orEmpty().filter(filter::accepts)

    /** Number of words per filter; zero until loaded. */
    val counts: Map<WordFilter, Int> =
        WordFilter.entries.associateWith { filter -> words.orEmpty().count(filter::accepts) }
}

/**
 * Overview of the words with learning progress in the language taught (SG-50). No action here
 * changes the learning progress; the only action brings a paused or blocked word back into the
 * training (SG-75). The screen loads the list through [refresh] each time it is shown, so it
 * includes the sessions since.
 */
@HiltViewModel
class WordsViewModel
    @Inject
    constructor(
        private val details: LoadWordDetails,
        private val overview: WordOverview,
        languageModules: LanguageModules,
        private val holds: WordHolds? = null,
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
            selectWord(null)
            loading?.cancel()
            loading =
                viewModelScope.launch {
                    val words = overview.learnedWords(language)
                    mutableState.update { it.copy(words = words) }
                }
        }

        /** Brings [entryId] back into the training (doc-4 R5.1); the list is loaded again. */
        fun release(entryId: String) {
            val wordHolds = holds ?: return
            viewModelScope.launch {
                wordHolds.release(entryId)
                refresh()
            }
        }

        private var selection: Job? = null

        fun selectWord(word: LearnedWord?) {
            selection?.cancel()
            mutableState.update { it.copy(details = null) }
            if (word == null) return
            selection =
                viewModelScope.launch {
                    val result = details.load(word, language)
                    mutableState.update { it.copy(details = result) }
                }
        }

        fun selectFilter(filter: WordFilter) {
            mutableState.update { it.copy(filter = filter) }
        }
    }
