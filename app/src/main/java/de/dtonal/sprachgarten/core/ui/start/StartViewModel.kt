package de.dtonal.sprachgarten.core.ui.start

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechOutput
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.lang.api.LanguageModule
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

/**
 * What the start screen shows: a sample word and sentence from the lexicon to read aloud, and
 * whether speech output works for the language taught.
 *
 * @property word display form of the sample entry, null until loaded or if the lexicon has none
 * @property sentence example sentence of the sample entry without its marking
 * @property speech null until checked
 */
data class StartUiState(
    val locale: Locale,
    val word: String? = null,
    val sentence: String? = null,
    val speech: SpeechAvailability? = null,
)

/**
 * Start screen until the session start follows (SG-27). Checks the speech output on start, so a
 * missing voice is pointed out before the training needs it (SG-24).
 */
@HiltViewModel
class StartViewModel
    @Inject
    constructor(
        private val speech: SpeechOutput,
        private val lexicon: LexiconRepository,
        languageModules: LanguageModules,
    ) : ViewModel() {
        private val language: LanguageModule = languageModules[LANGUAGE_TAG]
        private var wordSpeech: String? = null

        private val mutableState = MutableStateFlow(StartUiState(locale = language.locale))
        val state: StateFlow<StartUiState> = mutableState.asStateFlow()

        init {
            viewModelScope.launch { loadSample() }
            viewModelScope.launch {
                val availability = speech.availability(language.locale)
                mutableState.update { it.copy(speech = availability) }
            }
        }

        fun speakWord() = speakText(wordSpeech)

        fun speakSentence() = speakText(state.value.sentence)

        override fun onCleared() {
            speech.stop()
        }

        private suspend fun loadSample() {
            val entry =
                lexicon
                    .entriesByRank(language.locale.language, limit = SAMPLE_CANDIDATES)
                    .firstOrNull { it.examples.isNotEmpty() } ?: return
            wordSpeech = language.speechText(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles)
            mutableState.update {
                it.copy(
                    word = language.displayForm(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles),
                    sentence = entry.examples.first().plainText,
                )
            }
        }

        private fun speakText(text: String?) {
            if (text == null) return
            viewModelScope.launch {
                val availability = speech.speak(text, language.locale)
                mutableState.update { it.copy(speech = availability) }
            }
        }

        companion object {
            /** The MVP teaches Spanish only (doc-2 section 7); choosing the language follows later. */
            const val LANGUAGE_TAG = "es-ES"

            /** Most frequent entries searched for one with an example sentence. */
            internal const val SAMPLE_CANDIDATES = 50
        }
    }
