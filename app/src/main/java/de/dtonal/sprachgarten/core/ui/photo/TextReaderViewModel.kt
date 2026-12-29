package de.dtonal.sprachgarten.core.ui.photo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.audio.SoundSetting
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechOutput
import de.dtonal.sprachgarten.core.audio.SpeechRate
import de.dtonal.sprachgarten.core.data.content.ReadingOwnWord
import de.dtonal.sprachgarten.core.data.content.ReadingTextPage
import de.dtonal.sprachgarten.core.data.content.TextReaderService
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.data.learner.TextReading
import de.dtonal.sprachgarten.core.data.learner.TextReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.TextReadingTap
import de.dtonal.sprachgarten.core.learner.ListeningProgress
import de.dtonal.sprachgarten.core.learner.ReadingDisplay
import de.dtonal.sprachgarten.core.learner.ReadingWordAction
import de.dtonal.sprachgarten.core.learner.ReadingWordTarget
import de.dtonal.sprachgarten.core.ui.LearningLanguage
import de.dtonal.sprachgarten.lang.api.LanguageModule
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.Locale
import javax.inject.Inject

/** A tapped word of the open reading text: the number of its sentence and its index there (T4.2). */
data class TappedReadingWord(
    val sentence: Int,
    val word: Int,
)

/** What "Melden" is about (doc-15 T9.3). */
sealed interface ReadingReportTarget {
    data class Sentence(
        val number: Int,
    ) : ReadingReportTarget

    data object Text : ReadingReportTarget
}

/** The form for own words is to open for [word] (T5.3). */
data class ReadingOwnWordRequest(
    val word: ReadingOwnWord,
    val fromSuggestions: Boolean,
)

/**
 * The reading text being read (doc-15 T4, T5).
 *
 * @property translations numbers of the sentences whose translation and explanations are shown
 * @property waiting the length of the waiting list after the last reservation, shown once (T5.2)
 * @property confirmDelete the question before "Löschen" is shown
 * @property listening "Erst hören" with the text hidden (T4.4); null once revealed or never chosen
 */
data class OpenReadingText(
    val page: ReadingTextPage,
    val translations: Set<Int> = emptySet(),
    val selected: TappedReadingWord? = null,
    val reporting: ReadingReportTarget? = null,
    val waiting: Int? = null,
    val textReported: Boolean = false,
    val confirmDelete: Boolean = false,
    val listening: ListeningProgress? = null,
) {
    /** All translations are open. */
    val allShown: Boolean get() =
        page.opened.text.sentences
            .all { it.number in translations }
}

/**
 * What the reading view shows.
 *
 * @property open null while no text is open
 * @property ownWord a request for the form of own words, taken by the screen with
 *   [TextReaderViewModel.ownWordShown]
 * @property gone the text to open no longer exists or no longer passes the check
 * @property speech whether a voice can be used; "Erst hören" is offered only if it can speak (T4.4)
 */
data class TextReaderUiState(
    val locale: Locale,
    val open: OpenReadingText? = null,
    val speech: SpeechAvailability? = null,
    val ownWord: ReadingOwnWordRequest? = null,
    val gone: Boolean = false,
)

/**
 * The reading view of "Text lesen" (doc-15 T4, T5, T9.2, T9.3): the text sentence by sentence,
 * translations one by one or all at once, explanations, tapping with the actions of T5.2, the list
 * "Wörter aus diesem Text", reading aloud, reporting and deleting, and "Erst hören" (T4.4): the text
 * hidden and heard sentence by sentence until it is revealed. Works offline. Nothing here
 * changes learning progress; the reading data go to the learner database (T9.2). An opening is stored
 * when the text is shown and brought up to date with every change, so the counts survive the app
 * being closed.
 */
@HiltViewModel
class TextReaderViewModel
    @Inject
    constructor(
        private val reader: TextReaderService,
        private val log: TextReadingLogRepository,
        private val speech: SpeechOutput,
        private val sound: SoundSetting,
        private val clock: Clock,
        languageModules: LanguageModules,
    ) : ViewModel() {
        private val language: LanguageModule = languageModules[LearningLanguage.TAG]

        private val mutableState = MutableStateFlow(TextReaderUiState(locale = language.locale))
        val state: StateFlow<TextReaderUiState> = mutableState.asStateFlow()

        private var reading: TextReading? = null
        private var acting: Job? = null

        /** Active time of the open text: foreground only (T9.2). */
        private var activeBefore: Duration = Duration.ZERO
        private var foregroundSince: Instant? = null

        /** Asks whether a voice can be used, so the list offers "Erst hören" only with one (T4.4). */
        fun checkSpeech() {
            viewModelScope.launch {
                val availability = speech.availability(language.locale)
                mutableState.update { it.copy(speech = availability) }
            }
        }

        /** Opens text [id] of the archive, also without network (T4.3), with [listen] hidden for "Erst hören" (T4.4). */
        fun open(
            id: String,
            listen: Boolean = false,
        ) {
            viewModelScope.launch {
                val page = reader.open(LearningLanguage.TAG, id)
                if (page == null) {
                    mutableState.update { it.copy(gone = true) }
                    return@launch
                }
                if (reading != null) {
                    saveReading()
                    speech.stop()
                }
                val now = clock.instant()
                activeBefore = Duration.ZERO
                foregroundSince = now
                reading =
                    log.openReading(
                        TextReading(readingTextId = id, requestId = page.archived.requestId, openedAt = now),
                    )
                mutableState.update { it.copy(open = OpenReadingText(page), gone = false) }
                val availability = speech.availability(language.locale)
                mutableState.update { it.copy(speech = availability) }
                if (listen) startListening()
            }
        }

        /**
         * "Erst hören" (T4.4): hides the text and plays the first sentence, unless "Ohne Ton" is on
         * (doc-4 R2). Only with a voice that can speak; otherwise the hint says why.
         */
        fun startListening() {
            val open = mutableState.value.open ?: return
            if (open.listening != null || sentences(open).isEmpty()) return
            viewModelScope.launch {
                val availability = speech.availability(language.locale)
                mutableState.update { it.copy(speech = availability) }
                val current = mutableState.value.open ?: return@launch
                if (!availability.canSpeak ||
                    current.page.archived.id != open.page.archived.id ||
                    current.listening != null
                ) {
                    return@launch
                }
                val progress = ListeningProgress(sentenceCount = sentences(current).size)
                update { it.copy(listening = progress, selected = null, waiting = null) }
                if (reading?.listenedFirst == false) count { it.copy(listenedFirst = true) }
                if (!sound.soundOff.value) playSentence()
            }
        }

        /** "Weiter": the next sentence, played at once. */
        fun nextSentence() = moveAndPlay { it.next() }

        /** "Zurück": the previous sentence, played at once. */
        fun previousSentence() = moveAndPlay { it.previous() }

        /** "Nochmal" or "Abspielen": the current sentence again. */
        fun repeatSentence() = moveAndPlay { it }

        /** "Langsamer": the next sentences are spoken slower, or at normal speed again. */
        fun toggleSlow() {
            updateListening { it.toggleSlow() }
        }

        /**
         * "Text aufdecken": the normal reading view (T4.1). The reading data keep after how many
         * sentences, counted once per opening (T9.2).
         */
        fun reveal() {
            val listening = mutableState.value.open?.listening ?: return
            speech.stop()
            update { it.copy(listening = null) }
            if (reading?.revealedAfterSentences == null) {
                count { it.copy(revealedAfterSentences = listening.heardCount) }
            }
        }

        private fun sentences(open: OpenReadingText) = open.page.opened.text.sentences

        private fun moveAndPlay(move: (ListeningProgress) -> ListeningProgress) {
            if (mutableState.value.open?.listening == null) return
            updateListening(move)
            playSentence()
        }

        private fun updateListening(change: (ListeningProgress) -> ListeningProgress) {
            update { open -> open.copy(listening = open.listening?.let(change)) }
        }

        /**
         * Plays the current sentence without placeholders (T4.1); a sentence of placeholders only
         * stays silent. Not a "Vorlese-Aufruf" of T9.2, the opening notes listening.
         */
        private fun playSentence() {
            val open = mutableState.value.open ?: return
            val listening = open.listening ?: return
            val sentence = sentences(open).getOrNull(listening.current) ?: return
            updateListening { it.played() }
            val text = ReadingDisplay.spoken(sentence.text)
            if (text.isBlank()) return
            viewModelScope.launch {
                val rate = if (listening.slow) SpeechRate.SLOW else SpeechRate.NORMAL
                val availability = speech.speak(text, language.locale, rate)
                mutableState.update { it.copy(speech = availability) }
            }
        }

        /** The note that a text is gone was shown. */
        fun goneShown() {
            mutableState.update { it.copy(gone = false) }
        }

        /** Closes the text, back to the list. */
        fun close() {
            saveReading()
            reading = null
            foregroundSince = null
            speech.stop()
            mutableState.update { it.copy(open = null) }
        }

        /** Shows or hides the translation of sentence [number]; showing counts (T9.2). */
        fun toggleTranslation(number: Int) {
            val open = mutableState.value.open ?: return
            val shown = number in open.translations
            val translations = if (shown) open.translations - number else open.translations + number
            update { it.copy(translations = translations) }
            if (!shown) count { it.copy(translationsShown = it.translationsShown + 1) }
        }

        /** "Alle Übersetzungen zeigen" or "verbergen" (T4.1). */
        fun toggleAll() {
            val open = mutableState.value.open ?: return
            if (open.allShown) {
                update { it.copy(translations = emptySet()) }
            } else {
                update {
                    it.copy(
                        translations =
                            open.page.opened.text.sentences
                                .mapTo(mutableSetOf()) { s -> s.number },
                    )
                }
                if (reading?.allTranslationsShown == false) count { it.copy(allTranslationsShown = true) }
            }
        }

        /** Taps a word: shows its card and logs the tap without the form (T4.2, T9.2). */
        fun tapWord(
            sentence: Int,
            word: Int,
        ) {
            val open = mutableState.value.open ?: return
            val tapped =
                open.page.words.sentences
                    .find { it.sentence == sentence }
                    ?.words
                    ?.getOrNull(word) ?: return
            update { it.copy(selected = TappedReadingWord(sentence, word), waiting = null) }
            val readingId = reading?.id ?: return
            viewModelScope.launch { log.recordTap(TextReadingTap(readingId, clock.instant(), tapped.target)) }
        }

        fun dismissWord() {
            update { it.copy(selected = null, waiting = null) }
        }

        /**
         * An action of T5.2 or T5.4 on the word with [target], from the card or from the list of
         * suggestions; it works at once. "Als eigenes Wort übernehmen" goes through [takeOverOwn].
         */
        fun act(
            action: ReadingWordAction,
            target: ReadingWordTarget,
            fromSuggestions: Boolean,
        ) {
            val open = mutableState.value.open ?: return
            if (acting?.isActive == true) return
            acting =
                viewModelScope.launch {
                    val result = reader.act(open.page, action, target, fromSuggestions) ?: return@launch
                    update {
                        it.copy(
                            page = result.page,
                            waiting = result.waiting.takeIf { action == ReadingWordAction.RESERVE },
                        )
                    }
                }
        }

        /** "Als eigenes Wort übernehmen" on the card of the tapped word (T5.3). */
        fun takeOverOwn() {
            val open = mutableState.value.open ?: return
            val selected = open.selected ?: return
            val word = reader.ownWord(open.page, selected.sentence, selected.word) ?: return
            mutableState.update { it.copy(ownWord = ReadingOwnWordRequest(word, fromSuggestions = false)) }
        }

        /** "Als eigenes Wort übernehmen" on glossary word [number] in the suggestions (T5.5). */
        fun takeOverOwnSuggestion(number: Int) {
            val open = mutableState.value.open ?: return
            val word = reader.ownWord(open.page, number) ?: return
            mutableState.update { it.copy(ownWord = ReadingOwnWordRequest(word, fromSuggestions = true)) }
        }

        /** The form of [TextReaderUiState.ownWord] is open. */
        fun ownWordShown() {
            mutableState.update { it.copy(ownWord = null) }
        }

        /**
         * The own word [personalId] was saved from [request]: the text refers to it, and the words
         * are matched again so the card shows it (T5.3).
         */
        fun ownWordSaved(
            request: ReadingOwnWordRequest,
            personalId: String,
        ) {
            viewModelScope.launch {
                reader.ownWordSaved(request.word, personalId, request.fromSuggestions)
                val open = mutableState.value.open ?: return@launch
                if (open.page.archived.id != request.word.textId) return@launch
                val page = reader.reload(LearningLanguage.TAG, open.page.opened)
                update { it.copy(page = page, selected = null) }
            }
        }

        /** Reads sentence [number] aloud, or the whole text for null; placeholders are left out (T4.1). */
        fun readAloud(number: Int?) {
            val open = mutableState.value.open ?: return
            val sentences = open.page.opened.text.sentences
            val text =
                if (number == null) {
                    sentences.joinToString(" ") { it.text }
                } else {
                    sentences.find { it.number == number }?.text
                }?.let(ReadingDisplay::spoken)
            if (text.isNullOrBlank()) return
            count { it.copy(readAlouds = it.readAlouds + 1) }
            viewModelScope.launch {
                val availability = speech.speak(text, language.locale)
                mutableState.update { it.copy(speech = availability) }
            }
        }

        /** Person A reached the end of the text (T9.2). */
        fun scrolledToEnd() {
            if (reading?.scrolledToEnd == false) count { it.copy(scrolledToEnd = true) }
        }

        fun startReport(target: ReadingReportTarget) {
            update { it.copy(reporting = target) }
        }

        fun cancelReport() {
            update { it.copy(reporting = null) }
        }

        /**
         * Reports the sentence or the text being reported (T9.3). A reported sentence stays with the
         * mark "Gemeldet"; with "Erklärung falsch" its explanations go. The text stays.
         */
        fun report(reason: AiReportReason?) {
            val open = mutableState.value.open ?: return
            val target = open.reporting ?: return
            update { it.copy(reporting = null) }
            viewModelScope.launch {
                when (target) {
                    is ReadingReportTarget.Sentence -> {
                        reader.reportSentence(LearningLanguage.TAG, open.page.archived.id, target.number, reason)
                        val current = mutableState.value.open ?: return@launch
                        val reloaded = reader.reload(LearningLanguage.TAG, current.page.opened)
                        val page =
                            if (reason == AiReportReason.NOTE_WRONG) reloaded.withoutNotes(target.number) else reloaded
                        update { it.copy(page = page) }
                    }

                    ReadingReportTarget.Text -> {
                        reader.reportText(open.page.archived.id, reason)
                        update { it.copy(textReported = true) }
                    }
                }
            }
        }

        fun startDelete() {
            update { it.copy(confirmDelete = true) }
        }

        fun cancelDelete() {
            update { it.copy(confirmDelete = false) }
        }

        /** "Löschen" in the reading view: the text goes at once, back to the list (T8). */
        fun delete(onDeleted: () -> Unit) {
            val open = mutableState.value.open ?: return
            viewModelScope.launch {
                reader.delete(open.page.archived.id)
                close()
                onDeleted()
            }
        }

        /** The app went to the background: the reading time stops (T9.2). */
        fun onBackground() {
            val since = foregroundSince ?: return
            activeBefore += Duration.between(since, clock.instant()).coerceAtLeast(Duration.ZERO)
            foregroundSince = null
            speech.stop()
            saveReading()
        }

        /** The app came back: the reading time goes on. */
        fun onForeground() {
            if (reading != null && foregroundSince == null) foregroundSince = clock.instant()
        }

        // The counts were stored with every change and on leaving the app.
        override fun onCleared() = speech.stop()

        private fun update(change: (OpenReadingText) -> OpenReadingText) {
            mutableState.update { state -> state.copy(open = state.open?.let(change)) }
        }

        /** Changes a count of the open reading and stores it. */
        private fun count(change: (TextReading) -> TextReading) {
            reading = reading?.let(change) ?: return
            saveReading()
        }

        private fun saveReading() {
            val current = reading ?: return
            val running = foregroundSince?.let { Duration.between(it, clock.instant()) } ?: Duration.ZERO
            val updated = current.copy(activeMillis = (activeBefore + running).toMillis().coerceAtLeast(0))
            reading = updated
            viewModelScope.launch { log.updateReading(updated) }
        }

        private fun ReadingTextPage.withoutNotes(number: Int): ReadingTextPage {
            val text = opened.text
            val paragraphs =
                text.paragraphs.map { paragraph ->
                    paragraph.copy(
                        sentences =
                            paragraph.sentences.map {
                                if (it.number == number) it.copy(notes = emptyList()) else it
                            },
                    )
                }
            return copy(opened = opened.copy(text = text.copy(paragraphs = paragraphs)))
        }

        private fun Duration.coerceAtLeast(minimum: Duration): Duration = if (this < minimum) minimum else this
    }
