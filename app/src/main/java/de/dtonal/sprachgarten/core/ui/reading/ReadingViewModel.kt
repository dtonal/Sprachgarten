package de.dtonal.sprachgarten.core.ui.reading

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.audio.SoundSetting
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechOutput
import de.dtonal.sprachgarten.core.audio.SpeechRate
import de.dtonal.sprachgarten.core.data.content.ArchivedStory
import de.dtonal.sprachgarten.core.data.content.ReadingOverview
import de.dtonal.sprachgarten.core.data.content.StoryResult
import de.dtonal.sprachgarten.core.data.content.StoryService
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.data.learner.ReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.StoryQuestionAnswer
import de.dtonal.sprachgarten.core.data.learner.StoryReading
import de.dtonal.sprachgarten.core.data.learner.StoryWordTap
import de.dtonal.sprachgarten.core.learner.ListeningProgress
import de.dtonal.sprachgarten.core.learner.StorySentenceWords
import de.dtonal.sprachgarten.core.learner.WordInfo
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

/** The state of asking for a new story (doc-12 I3.1, I9). */
sealed interface StoryRequestState {
    data object Idle : StoryRequestState

    /** The request runs; it can be cancelled. */
    data object Waiting : StoryRequestState

    /** Both attempts failed the checks: "Gerade keine passende Geschichte". */
    data object NoFittingStory : StoryRequestState

    /** The service did not answer; [noNetwork] if it could not be reached. */
    data class Failed(
        val noNetwork: Boolean,
    ) : StoryRequestState
}

/** A tapped word of the open story (doc-12 I3.3). */
data class SelectedWord(
    val sentence: Int,
    val word: Int,
    val info: WordInfo?,
)

/**
 * The story being read (doc-12 I3.3, I3.4).
 *
 * @property translations indices of the sentences whose translation is shown
 * @property answers chosen option per question index
 * @property reporting the dialog to report the story is open (I8.3)
 * @property listening "Erst hören" with the text hidden (I3.8); null once revealed or never chosen
 */
data class OpenStory(
    val story: ArchivedStory,
    val sentences: List<StorySentenceWords>,
    val translations: Set<Int> = emptySet(),
    val answers: Map<Int, Int> = emptyMap(),
    val selected: SelectedWord? = null,
    val reporting: Boolean = false,
    val listening: ListeningProgress? = null,
)

/**
 * What "Lesen" shows (doc-12 I3).
 *
 * @property overview null until loaded
 * @property open the story being read, null on the list
 * @property reported a story was just reported; the list says so once
 * @property speech whether a voice can be used; "Erst hören" is offered only if it can speak (I3.8)
 */
data class ReadingUiState(
    val locale: Locale,
    val overview: ReadingOverview? = null,
    val request: StoryRequestState = StoryRequestState.Idle,
    val open: OpenStory? = null,
    val speech: SpeechAvailability? = null,
    val reported: Boolean = false,
)

/**
 * The area "Lesen" (doc-12 I3): progress until it is unlocked, a new story on demand with waiting and
 * cancelling, the archive and the story with tapping, translations, reading aloud, comprehension
 * questions and reporting, and "Erst hören" (I3.8): the story hidden and heard sentence by sentence
 * until it is revealed. Nothing here changes learning progress; the reading data go to the
 * learner database (I11.2). An opening is stored when the story is shown and brought up to date with
 * every change, so the counts survive the app being closed.
 */
@HiltViewModel
class ReadingViewModel
    @Inject
    constructor(
        private val stories: StoryService,
        private val readingLog: ReadingLogRepository,
        private val speech: SpeechOutput,
        private val sound: SoundSetting,
        private val clock: Clock,
        languageModules: LanguageModules,
    ) : ViewModel() {
        private val language: LanguageModule = languageModules[LearningLanguage.TAG]

        private val mutableState = MutableStateFlow(ReadingUiState(locale = language.locale))
        val state: StateFlow<ReadingUiState> = mutableState.asStateFlow()

        private var request: Job? = null
        private var showResult = true
        private var reporting: Job? = null
        private var reading: StoryReading? = null

        /** Active time of the open story: foreground only (doc-12 I11.2). */
        private var activeBefore: Duration = Duration.ZERO
        private var foregroundSince: Instant? = null

        /** Start of the time to the next answer of a question. */
        private var answerClockStart: Instant = clock.instant()

        /** Loads the state of "Lesen" again, e.g. when the area is shown. */
        fun refresh() {
            viewModelScope.launch {
                val overview = stories.overview(LearningLanguage.TAG)
                // Decides whether the archive offers "Erst hören" (I3.8).
                val availability = speech.availability(language.locale)
                mutableState.update { it.copy(overview = overview, speech = availability) }
            }
        }

        /**
         * Asks for a new story; it opens when it passed the checks (doc-12 I3.1). While a request
         * the reader left with [cancelRequest] is still running, the reader waits for that one again
         * instead of sending a second one.
         */
        fun newStory() {
            mutableState.update { it.copy(request = StoryRequestState.Waiting, reported = false) }
            showResult = true
            if (request?.isActive == true) return
            request =
                viewModelScope.launch {
                    val result = stories.newStory(LearningLanguage.TAG)
                    if (showResult) {
                        mutableState.update { it.copy(request = result.requestState()) }
                        // A story opened from the archive meanwhile stays open; the new one waits there.
                        if (result is StoryResult.Ready && mutableState.value.open == null) show(result.story)
                    }
                    refresh()
                }
        }

        /**
         * Stops waiting. The request itself runs on: it was paid for and counts against the daily
         * limit, so it is still logged, and a story that passes the checks lands in the archive.
         */
        fun cancelRequest() {
            showResult = false
            mutableState.update { it.copy(request = StoryRequestState.Idle) }
            refresh()
        }

        private fun StoryResult.requestState(): StoryRequestState =
            when (this) {
                is StoryResult.Ready, is StoryResult.Blocked -> StoryRequestState.Idle
                StoryResult.NoFittingStory -> StoryRequestState.NoFittingStory
                is StoryResult.Failed -> StoryRequestState.Failed(noNetwork)
            }

        /** Opens a story of the archive again (doc-12 I3.5), with [listen] hidden for "Erst hören" (I3.8). */
        fun open(
            id: String,
            listen: Boolean = false,
        ) {
            viewModelScope.launch {
                val story = stories.reopen(id) ?: return@launch refresh()
                show(story)
                if (listen) startListening()
            }
        }

        /**
         * "Erst hören" (I3.8): hides the text and plays the first sentence, unless "Ohne Ton" is on
         * (doc-4 R2). Only with a voice that can speak; otherwise the hint says why.
         */
        fun startListening() {
            val open = mutableState.value.open ?: return
            if (open.listening != null ||
                open.story.story.sentences
                    .isEmpty()
            ) {
                return
            }
            viewModelScope.launch {
                val availability = speech.availability(language.locale)
                mutableState.update { it.copy(speech = availability) }
                val current = mutableState.value.open ?: return@launch
                if (!availability.canSpeak || current.story.id != open.story.id || current.listening != null) {
                    return@launch
                }
                val progress = ListeningProgress(sentenceCount = current.story.story.sentences.size)
                mutableState.update { it.copy(open = current.copy(listening = progress, selected = null)) }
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
         * "Text aufdecken": the normal reading view (I3.3). The reading data keep after how many
         * sentences, counted once per opening (I11.2).
         */
        fun reveal() {
            val open = mutableState.value.open ?: return
            val listening = open.listening ?: return
            speech.stop()
            mutableState.update { it.copy(open = open.copy(listening = null)) }
            if (reading?.revealedAfterSentences == null) {
                count { it.copy(revealedAfterSentences = listening.heardCount) }
            }
        }

        private fun moveAndPlay(move: (ListeningProgress) -> ListeningProgress) {
            if (mutableState.value.open?.listening == null) return
            updateListening(move)
            playSentence()
        }

        private fun updateListening(change: (ListeningProgress) -> ListeningProgress) {
            mutableState.update { state ->
                val open = state.open ?: return@update state
                state.copy(open = open.copy(listening = open.listening?.let(change)))
            }
        }

        /** Plays the current sentence; not a "Vorlese-Aufruf" of I11.2, the opening notes listening. */
        private fun playSentence() {
            val open = mutableState.value.open ?: return
            val listening = open.listening ?: return
            val text =
                open.story.story.sentences
                    .getOrNull(listening.current)
                    ?.text ?: return
            updateListening { it.played() }
            viewModelScope.launch {
                val rate = if (listening.slow) SpeechRate.SLOW else SpeechRate.NORMAL
                val availability = speech.speak(text, language.locale, rate)
                mutableState.update { it.copy(speech = availability) }
            }
        }

        /** Closes the story and goes back to the list. */
        fun close() {
            saveReading()
            reading = null
            foregroundSince = null
            speech.stop()
            mutableState.update { it.copy(open = null) }
            refresh()
        }

        /** Taps a word: shows its data and logs the tap (doc-12 I3.3, I11.2). */
        fun tapWord(
            sentence: Int,
            word: Int,
        ) {
            val open = mutableState.value.open ?: return
            val tapped =
                open.sentences
                    .getOrNull(sentence)
                    ?.words
                    ?.getOrNull(word) ?: return
            val selected = SelectedWord(sentence, word, tapped.info)
            mutableState.update { it.copy(open = open.copy(selected = selected)) }
            val readingId = reading?.id ?: return
            val info = tapped.info
            viewModelScope.launch {
                readingLog.recordTap(
                    StoryWordTap(
                        readingId = readingId,
                        tappedAt = clock.instant(),
                        form = tapped.form,
                        entryId =
                            when (info) {
                                is WordInfo.Lexicon -> info.entryId
                                is WordInfo.Personal -> info.entryId
                                else -> null
                            },
                        targetWord = (info as? WordInfo.Lexicon)?.target == true,
                        glossaryWord = info is WordInfo.Glossary,
                    ),
                )
            }
        }

        fun dismissWord() {
            mutableState.update { state -> state.copy(open = state.open?.copy(selected = null)) }
        }

        /** Shows or hides the translation of a sentence; showing counts (doc-12 I11.2). */
        fun toggleTranslation(sentence: Int) {
            val open = mutableState.value.open ?: return
            val shown = sentence in open.translations
            mutableState.update {
                it.copy(
                    open =
                        open.copy(
                            translations =
                                if (shown) {
                                    open.translations - sentence
                                } else {
                                    open.translations +
                                        sentence
                                },
                        ),
                )
            }
            if (!shown) count { it.copy(translationsShown = it.translationsShown + 1) }
        }

        /** Reads one sentence aloud, or the whole story for null (doc-12 I3.3). */
        fun readAloud(sentence: Int?) {
            val open = mutableState.value.open ?: return
            val sentences = open.story.story.sentences
            val text =
                if (sentence ==
                    null
                ) {
                    sentences.joinToString(" ") { it.text }
                } else {
                    sentences.getOrNull(sentence)?.text
                }
            if (text == null) return
            count { it.copy(readAlouds = it.readAlouds + 1) }
            viewModelScope.launch {
                val availability = speech.speak(text, language.locale)
                mutableState.update { it.copy(speech = availability) }
            }
        }

        /** The learner reached the end of the story (doc-12 I11.2). */
        fun scrolledToEnd() {
            if (reading?.scrolledToEnd == false) count { it.copy(scrolledToEnd = true) }
        }

        /** Answers a comprehension question once; no effect on learning progress (doc-12 I3.4). */
        fun answer(
            question: Int,
            option: Int,
        ) {
            val open = mutableState.value.open ?: return
            val asked =
                open.story.story.questions
                    .getOrNull(question) ?: return
            if (question in open.answers || option !in asked.options.indices) return
            mutableState.update { it.copy(open = open.copy(answers = open.answers + (question to option))) }
            val now = clock.instant()
            val responseMillis = Duration.between(answerClockStart, now).toMillis().coerceAtLeast(0)
            answerClockStart = now
            val readingId = reading?.id ?: return
            viewModelScope.launch {
                readingLog.recordAnswer(
                    StoryQuestionAnswer(readingId, now, question, option, option == asked.correct, responseMillis),
                )
            }
        }

        fun startReport() {
            mutableState.update { state -> state.copy(open = state.open?.copy(reporting = true)) }
        }

        fun cancelReport() {
            mutableState.update { state -> state.copy(open = state.open?.copy(reporting = false)) }
        }

        /** Reports the open story with an optional reason; it leaves the archive (doc-12 I8.3). */
        fun report(reason: AiReportReason?) {
            val story = mutableState.value.open?.story ?: return
            if (reporting?.isActive == true) return
            reporting =
                viewModelScope.launch {
                    stories.report(story, reason)
                    close()
                    mutableState.update { it.copy(reported = true) }
                }
        }

        /** The app went to the background: the reading time stops (doc-12 I11.2). */
        fun onBackground() {
            val since = foregroundSince ?: return
            activeBefore += Duration.between(since, clock.instant()).coerceAtLeast(Duration.ZERO)
            foregroundSince = null
            speech.stop()
            saveReading()
        }

        /** The app came back: the reading time goes on, the network may have changed. */
        fun onForeground() {
            if (reading != null && foregroundSince == null) foregroundSince = clock.instant()
            if (mutableState.value.overview != null) refresh()
        }

        // The counts were stored with every change and on leaving the app.
        override fun onCleared() = speech.stop()

        private suspend fun show(story: ArchivedStory) {
            if (reading != null) {
                saveReading()
                speech.stop()
            }
            val sentences = stories.words(LearningLanguage.TAG, story)
            val now = clock.instant()
            activeBefore = Duration.ZERO
            foregroundSince = now
            answerClockStart = now
            reading =
                readingLog.openReading(StoryReading(storyId = story.id, requestId = story.requestId, openedAt = now))
            mutableState.update { it.copy(open = OpenStory(story, sentences), reported = false) }
            val availability = speech.availability(language.locale)
            mutableState.update { it.copy(speech = availability) }
        }

        /** Changes a count of the open reading and stores it. */
        private fun count(change: (StoryReading) -> StoryReading) {
            reading = reading?.let(change) ?: return
            saveReading()
        }

        private fun saveReading() {
            val current = reading ?: return
            val running = foregroundSince?.let { Duration.between(it, clock.instant()) } ?: Duration.ZERO
            val updated = current.copy(activeMillis = (activeBefore + running).toMillis().coerceAtLeast(0))
            reading = updated
            viewModelScope.launch { readingLog.updateReading(updated) }
        }

        private fun Duration.coerceAtLeast(minimum: Duration): Duration = if (this < minimum) minimum else this
    }
