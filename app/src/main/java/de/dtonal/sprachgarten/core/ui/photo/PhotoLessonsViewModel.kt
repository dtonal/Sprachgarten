package de.dtonal.sprachgarten.core.ui.photo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechOutput
import de.dtonal.sprachgarten.core.data.content.ArchivedPhotoLesson
import de.dtonal.sprachgarten.core.data.content.OpenedPhotoLesson
import de.dtonal.sprachgarten.core.data.content.PhotoLessonService
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.learner.PhotoLessonReview
import de.dtonal.sprachgarten.core.learner.PhotoSelection
import de.dtonal.sprachgarten.core.learner.WishExample
import de.dtonal.sprachgarten.core.learner.WordInfo
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.ui.LearningLanguage
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

/** A tapped word of a text from the photo (doc-13 P6.2). */
data class SelectedTextWord(
    val text: Int,
    val word: Int,
    val info: WordInfo?,
)

/**
 * The result of a lesson being checked (doc-13 P1 step 6).
 *
 * @property selection the current ticks; taken over only with "Übungen starten" or "Später üben"
 * @property translations indices of the texts whose translation is shown
 * @property busy the ticks are being taken over
 */
data class OpenPhotoLesson(
    val opened: OpenedPhotoLesson,
    val selection: PhotoSelection,
    val translations: Set<Int> = emptySet(),
    val selected: SelectedTextWord? = null,
    val busy: Boolean = false,
)

/**
 * A word of a lesson to take over as an own word (doc-13 P4.3): the form for own words opens filled
 * with it; the screen reports the saved id back with [PhotoLessonsViewModel.ownWordSaved].
 */
data class PhotoOwnWordRequest(
    val lessonId: String,
    val number: Int,
    val lemma: String,
    val partOfSpeech: PartOfSpeech,
    val gender: Gender?,
    val meaning: String,
    val sentence: WishExample?,
)

/** A short note on the list after a taking over or when a lesson is gone. */
sealed interface PhotoLessonsMessage {
    /** "Später üben": the lesson is in the list; [reserved] words reserved, [collected] collected now. */
    data class Taken(
        val reserved: Int,
        val collected: Int,
    ) : PhotoLessonsMessage

    /** The lesson no longer passes the check with the current lexicon and was removed. */
    data object Removed : PhotoLessonsMessage

    /** "Lektion melden": the lesson was reported and deleted (P7.4). */
    data object Reported : PhotoLessonsMessage
}

/**
 * What the lessons of the area "Foto" show.
 *
 * @property lessons the archive, opened last first; null until loaded
 * @property open the result being checked, null on the list
 * @property practice lesson whose practice is to start now ("Übungen starten"); the screen reports
 *   back with [PhotoLessonsViewModel.practiceShown]
 */
data class PhotoLessonsUiState(
    val locale: Locale,
    val lessons: List<ArchivedPhotoLesson>? = null,
    val open: OpenPhotoLesson? = null,
    val message: PhotoLessonsMessage? = null,
    val ownWord: PhotoOwnWordRequest? = null,
    val speech: SpeechAvailability? = null,
    val practice: String? = null,
)

/**
 * The lessons of the area "Foto" (doc-13 P1 steps 6 and 8, P3.3, P4, P6.2, P7.3, P11): the list of
 * the archive, also without network, and the result of a lesson with its ticks for reserving,
 * collecting and "Nicht üben", the readings of an ambiguous word, taking a word over as an own word
 * and the texts of the photo with translation, reading aloud and tapping. The ticks change nothing
 * until "Übungen starten" or "Später üben" take them over ([PhotoLessonService.take]); catching up
 * later works the same from the list.
 */
@HiltViewModel
class PhotoLessonsViewModel
    @Inject
    constructor(
        private val lessons: PhotoLessonService,
        private val speech: SpeechOutput,
        languageModules: LanguageModules,
    ) : ViewModel() {
        private val locale = languageModules[LearningLanguage.TAG].locale
        private val mutableState = MutableStateFlow(PhotoLessonsUiState(locale = locale))
        val state: StateFlow<PhotoLessonsUiState> = mutableState.asStateFlow()

        /**
         * Loads the list again, e.g. when the area is shown. An open result is matched again, so an
         * own word saved meanwhile counts as found; the ticks stay.
         */
        fun refresh() {
            viewModelScope.launch {
                mutableState.value.open?.let { reopen(it) }
                loadList()
            }
        }

        private suspend fun loadList() {
            val list = lessons.lessons(LearningLanguage.TAG)
            mutableState.update { it.copy(lessons = list) }
        }

        /** Opens the result of lesson [id], e.g. right after it was made or from the list. */
        fun open(id: String) {
            viewModelScope.launch {
                speech.stop()
                val opened = lessons.open(LearningLanguage.TAG, id)
                if (opened == null) {
                    mutableState.update { it.copy(open = null, message = PhotoLessonsMessage.Removed) }
                } else {
                    mutableState.update {
                        it.copy(open = OpenPhotoLesson(opened, opened.initialSelection()), message = null)
                    }
                    val availability = speech.availability(locale)
                    mutableState.update { it.copy(speech = availability) }
                }
                loadList()
            }
        }

        private suspend fun reopen(current: OpenPhotoLesson) {
            val opened = lessons.open(LearningLanguage.TAG, current.opened.archived.id)
            if (opened == null) {
                mutableState.update { it.copy(open = null, message = PhotoLessonsMessage.Removed) }
                return
            }
            // New own words come with their id; their reservation from saving shows as a tick.
            val initial = opened.initialSelection()
            val ownWords = opened.archived.ownWords - current.opened.archived.ownWords
            val selection =
                current.selection.copy(
                    choices = current.selection.choices + opened.archived.choices.filterKeys { it in ownWords },
                    reserve = current.selection.reserve + initial.reserve.filter { it in ownWords },
                )
            mutableState.update { state ->
                state.copy(open = state.open?.copy(opened = opened, selection = selection, selected = null))
            }
        }

        /** Back to the list without taking anything over. */
        fun close() {
            speech.stop()
            mutableState.update { it.copy(open = null) }
            viewModelScope.launch { loadList() }
        }

        fun setPractised(
            number: Int,
            practised: Boolean,
        ) = select { review, selection -> review.withPractised(selection, number, practised) }

        fun setReserve(
            number: Int,
            reserve: Boolean,
        ) = select { review, selection -> review.withReserve(selection, number, reserve) }

        fun setCollect(
            number: Int,
            collect: Boolean,
        ) = select { review, selection -> review.withCollect(selection, number, collect) }

        /** Picks a reading of an ambiguous word, or none for null (P3.2). */
        fun choose(
            number: Int,
            entryId: String?,
        ) = select { review, selection -> review.withChoice(selection, number, entryId) }

        private fun select(change: (PhotoLessonReview, PhotoSelection) -> PhotoSelection) {
            mutableState.update { state ->
                val open = state.open?.takeUnless { it.busy } ?: return@update state
                state.copy(open = open.copy(selection = change(open.opened.review, open.selection)))
            }
        }

        /** "Als eigenes Wort übernehmen": the form for own words opens filled from the word (P4.3). */
        fun takeOverOwnWord(number: Int) {
            val open = mutableState.value.open ?: return
            val word = open.opened.lesson.word(number) ?: return
            val sentence =
                open.opened.lesson
                    .sentenceOf(number)
                    ?.sentence
            mutableState.update {
                it.copy(
                    ownWord =
                        PhotoOwnWordRequest(
                            lessonId = open.opened.archived.id,
                            number = number,
                            lemma = word.draft.lemma,
                            partOfSpeech = word.draft.partOfSpeech,
                            gender = word.draft.gender,
                            meaning = word.draft.meaning,
                            sentence = sentence?.let { s -> WishExample(s.text, s.translation) },
                        ),
                )
            }
        }

        /** The form was opened for [PhotoLessonsUiState.ownWord]. */
        fun ownWordShown() {
            mutableState.update { it.copy(ownWord = null) }
        }

        /** The own word taken over from word [number] of lesson [lessonId] was saved as [entryId]. */
        suspend fun ownWordSaved(
            lessonId: String,
            number: Int,
            entryId: String,
        ) = lessons.linkOwnWord(LearningLanguage.TAG, lessonId, number, entryId)

        /** "Später üben": takes the ticks over, the lesson stays in the list (P1 step 6). */
        fun later() = take(practice = false)

        /** "Übungen starten": takes the ticks over like [later], then the practice starts (P7). */
        fun startPractice() = take(practice = true)

        /** The practice of [PhotoLessonsUiState.practice] was started. */
        fun practiceShown() {
            mutableState.update { it.copy(practice = null) }
        }

        /** "Lektion melden" in the list (P7.4): the lesson is deleted with its consequences. */
        fun reportLesson(
            id: String,
            reason: AiReportReason?,
        ) {
            viewModelScope.launch {
                lessons.reportLesson(LearningLanguage.TAG, id, reason)
                mutableState.update { it.copy(message = PhotoLessonsMessage.Reported) }
                loadList()
            }
        }

        private fun take(practice: Boolean) {
            val open = mutableState.value.open?.takeUnless { it.busy } ?: return
            mutableState.update { it.copy(open = open.copy(busy = true)) }
            viewModelScope.launch {
                val review = open.opened.review
                val reserved = review.toReserve(open.selection).size
                val collected = review.toCollect(open.selection).size
                try {
                    lessons.take(open.opened, open.selection)
                } finally {
                    speech.stop()
                    mutableState.update {
                        if (practice) {
                            it.copy(open = null, message = null, practice = open.opened.archived.id)
                        } else {
                            it.copy(open = null, message = PhotoLessonsMessage.Taken(reserved, collected))
                        }
                    }
                    loadList()
                }
            }
        }

        fun dismissMessage() {
            mutableState.update { it.copy(message = null) }
        }

        /** Shows or hides the translation of text [index] (P6.2). */
        fun toggleTranslation(index: Int) {
            mutableState.update { state ->
                val open = state.open ?: return@update state
                val shown = index in open.translations
                state.copy(
                    open =
                        open.copy(
                            translations =
                                if (shown) {
                                    open.translations - index
                                } else {
                                    open.translations +
                                        index
                                },
                        ),
                )
            }
        }

        /** Reads text [index] aloud through `core.audio` (P6.2). */
        fun readAloud(index: Int) {
            val text =
                mutableState.value.open
                    ?.opened
                    ?.lesson
                    ?.texts
                    ?.getOrNull(index)
                    ?.text ?: return
            viewModelScope.launch {
                val availability = speech.speak(text, locale)
                mutableState.update { it.copy(speech = availability) }
            }
        }

        /** Taps a word of a text: base form, meaning and cell (P6.2). */
        fun tapWord(
            text: Int,
            word: Int,
        ) {
            mutableState.update { state ->
                val open = state.open ?: return@update state
                val tapped =
                    open.opened.texts
                        .getOrNull(text)
                        ?.words
                        ?.getOrNull(word) ?: return@update state
                state.copy(open = open.copy(selected = SelectedTextWord(text, word, tapped.info)))
            }
        }

        fun dismissWord() {
            mutableState.update { state -> state.copy(open = state.open?.copy(selected = null)) }
        }

        override fun onCleared() = speech.stop()
    }
