package de.dtonal.sprachgarten.core.ui.photo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.audio.SoundSetting
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechOutput
import de.dtonal.sprachgarten.core.data.content.PhotoLessonService
import de.dtonal.sprachgarten.core.data.content.PhotoPractice
import de.dtonal.sprachgarten.core.data.content.PhotoPracticeSummary
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.session.PhotoTask
import de.dtonal.sprachgarten.core.ui.LearningLanguage
import de.dtonal.sprachgarten.lang.api.LanguageModules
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

/**
 * The answer to the exercise shown.
 *
 * @property reported the word or sentence was reported; it does not come again (P7.4)
 */
data class PhotoFeedback(
    val input: String,
    val grade: Grade,
    val reported: Boolean = false,
)

/** The steps of a practice of a photo lesson (doc-13 P7). */
sealed interface PhotoPracticeStep {
    data object Loading : PhotoPracticeStep

    /** An exercise, with [feedback] once it is answered. */
    data class Question(
        val task: PhotoTask,
        val feedback: PhotoFeedback? = null,
    ) : PhotoPracticeStep

    /** The line at the end, without points (P1 step 8). */
    data class Finished(
        val summary: PhotoPracticeSummary,
    ) : PhotoPracticeStep

    /** The lesson is gone or has nothing to practise. */
    data object Gone : PhotoPracticeStep
}

/**
 * The practice on screen.
 *
 * @property lessonId the lesson practised; null while no practice is open
 */
data class PhotoPracticeUiState(
    val locale: Locale,
    val specialCharacters: List<String>,
    val lessonId: String? = null,
    val scene: String = "",
    val step: PhotoPracticeStep = PhotoPracticeStep.Loading,
    val speech: SpeechAvailability? = null,
)

/**
 * A practice of a photo lesson (doc-13 P7): "Erkennen", "Abrufen" and sentences in the order of
 * P7.2, graded offline, read aloud after the answer like in the training, "Melden" in the result
 * of an exercise (P7.4). It runs outside the training: every answer goes to the log of the photo
 * lesson only (P10.4); learning progress, the answer log of the training and the planning of
 * sessions stay as they are. Ending it keeps nothing, the next start begins from the beginning (P7.3).
 */
@HiltViewModel
class PhotoPracticeViewModel
    @Inject
    constructor(
        private val lessons: PhotoLessonService,
        private val speech: SpeechOutput,
        private val soundSetting: SoundSetting,
        private val clock: Clock,
        languageModules: LanguageModules,
    ) : ViewModel() {
        private val language = languageModules[LearningLanguage.TAG]
        private val mutableState =
            MutableStateFlow(PhotoPracticeUiState(language.locale, language.specialCharacters))
        val state: StateFlow<PhotoPracticeUiState> = mutableState.asStateFlow()

        private var practice: PhotoPractice? = null
        private var shownAt: Instant = clock.instant()
        private var busy = false

        /** Starts lesson [lessonId] from the beginning, also without network (P7.3, P8). */
        fun start(lessonId: String) {
            speech.stop()
            practice = null
            mutableState.update { it.copy(lessonId = lessonId, scene = "", step = PhotoPracticeStep.Loading) }
            viewModelScope.launch {
                val started = lessons.practice(LearningLanguage.TAG, lessonId)
                if (mutableState.value.lessonId != lessonId) return@launch
                practice = started
                if (started == null) {
                    mutableState.update { it.copy(step = PhotoPracticeStep.Gone) }
                    return@launch
                }
                val availability = speech.availability(language.locale)
                mutableState.update { it.copy(scene = started.archived.scene, speech = availability) }
                showNext(started)
            }
        }

        /** "Erkennen": the chosen option. */
        fun choose(option: String) = answer(option)

        /** "Abrufen" and sentences: the typed answer. */
        fun submit(input: String) = answer(input)

        private fun answer(input: String) {
            val current = practice ?: return
            val question = mutableState.value.step as? PhotoPracticeStep.Question ?: return
            if (question.feedback != null || busy) return
            val task = question.task
            val grade = current.session.grade(task, input)
            current.session.answer(grade.result)
            val millis = Duration.between(shownAt, clock.instant()).toMillis()
            mutableState.update { it.copy(step = question.copy(feedback = PhotoFeedback(input, grade))) }
            viewModelScope.launch {
                lessons.recordAnswer(current, task.exercise.word, task.exercise.kind, grade.result, millis)
            }
            if (!soundSetting.soundOff.value) speak(spoken(task))
        }

        /** The next exercise, or the line at the end. */
        fun next() {
            val current = practice ?: return
            val question = mutableState.value.step as? PhotoPracticeStep.Question ?: return
            if (question.feedback == null || busy) return
            speech.stop()
            viewModelScope.launch { showNext(current) }
        }

        private suspend fun showNext(current: PhotoPractice) {
            val task = current.session.task()
            if (task == null) {
                busy = true
                val summary = lessons.summary(current.archived.id, current.session.practisedWords.size)
                busy = false
                if (practice === current) mutableState.update { it.copy(step = PhotoPracticeStep.Finished(summary)) }
                return
            }
            shownAt = clock.instant()
            mutableState.update { it.copy(step = PhotoPracticeStep.Question(task)) }
        }

        /** Reads the word aloud, after a sentence exercise the whole sentence (like doc-4 R8.1). */
        fun readAloud() {
            val question = mutableState.value.step as? PhotoPracticeStep.Question ?: return
            if (question.feedback == null && question.task !is PhotoTask.Recognize) return
            speak(spoken(question.task))
        }

        /**
         * "Melden" after an answer (P7.4). "Wort falsch erkannt" and a report on an exercise without
         * sentence take the word out with its sentence; any other reason on a sentence takes out the
         * sentence alone.
         */
        fun report(reason: AiReportReason?) {
            val current = practice ?: return
            val question = mutableState.value.step as? PhotoPracticeStep.Question ?: return
            val feedback = question.feedback?.takeUnless { it.reported } ?: return
            val number = question.task.exercise.word
            val sentenceOnly = question.task is PhotoTask.Sentence && reason != AiReportReason.WORD_MISRECOGNIZED
            if (sentenceOnly) current.session.removeSentence(number) else current.session.removeWord(number)
            mutableState.update { it.copy(step = question.copy(feedback = feedback.copy(reported = true))) }
            busy = true
            viewModelScope.launch {
                try {
                    if (sentenceOnly) {
                        lessons.reportSentence(LearningLanguage.TAG, current.archived.id, number, reason)
                    } else {
                        lessons.reportWord(LearningLanguage.TAG, current.archived.id, number, reason)
                    }
                } finally {
                    busy = false
                }
            }
        }

        /** Ends the practice at any time; nothing of it is kept (P7.3). */
        fun close() {
            speech.stop()
            practice = null
            mutableState.update { it.copy(lessonId = null, step = PhotoPracticeStep.Loading) }
        }

        private fun spoken(task: PhotoTask): String =
            when (task) {
                is PhotoTask.Sentence -> task.sentence.plainText
                else -> task.wordSpeech
            }

        private fun speak(text: String) {
            viewModelScope.launch {
                val availability = speech.speak(text, language.locale)
                mutableState.update { it.copy(speech = availability) }
            }
        }

        override fun onCleared() = speech.stop()
    }
