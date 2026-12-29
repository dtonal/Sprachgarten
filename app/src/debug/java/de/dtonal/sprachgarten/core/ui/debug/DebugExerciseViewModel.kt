package de.dtonal.sprachgarten.core.ui.debug

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechOutput
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.learner.AnswerLexicon
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.core.session.ExerciseTask
import de.dtonal.sprachgarten.core.ui.LearningLanguage
import de.dtonal.sprachgarten.core.ui.training.Feedback
import de.dtonal.sprachgarten.core.ui.training.TrainingUiState
import de.dtonal.sprachgarten.lang.api.LanguageModule
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * What the debug picker shows (SG-44).
 *
 * @property matches entries of the [stage] matching [query], at most [DebugExerciseViewModel.MAX_MATCHES]
 * @property candidateCount entries that can be asked on [stage] at all
 * @property notFound the last start found no entry for the stage and query
 */
data class DebugPickerState(
    val loading: Boolean = true,
    val stage: Int = 1,
    val feedback: DebugFeedback = DebugFeedback.REAL,
    val query: String = "",
    val matches: List<LexiconEntry> = emptyList(),
    val candidateCount: Int = 0,
    val notFound: Boolean = false,
)

/**
 * Debug mode (SG-44): opens any exercise stage directly with a chosen or random lexicon entry and
 * shows it on the real training screen. It has no session and no access to the learner database,
 * so answers given here change neither the learning progress nor the answer log.
 */
@HiltViewModel
class DebugExerciseViewModel
    @Inject
    constructor(
        private val exercises: DebugExercises,
        private val lexicon: LexiconRepository,
        private val speech: SpeechOutput,
        languageModules: LanguageModules,
    ) : ViewModel() {
        private val language: LanguageModule = languageModules[LearningLanguage.TAG]

        private val mutablePicker = MutableStateFlow(DebugPickerState())
        val picker: StateFlow<DebugPickerState> = mutablePicker.asStateFlow()

        private val mutableTraining = MutableStateFlow<TrainingUiState>(TrainingUiState.Idle)

        /** The exercise on screen, [TrainingUiState.Idle] while the picker is shown. */
        val training: StateFlow<TrainingUiState> = mutableTraining.asStateFlow()

        private class Loaded(
            val entries: List<LexiconEntry>,
            val answerLexicon: AnswerLexicon,
            val speech: SpeechAvailability,
        )

        private val loaded =
            viewModelScope.async {
                val entries = lexicon.entriesByRank(language.locale.language)
                Loaded(entries, AnswerLexicon(entries, language), speech.availability(language.locale))
            }

        /** The stages that can be chosen (doc-4 R2). */
        val stages: IntRange get() = exercises.stages

        /** Query of the running exercise; "Weiter" picks again with it, a blank one at random. */
        private var currentQuery: String? = null

        init {
            viewModelScope.launch {
                loaded.await()
                mutablePicker.update { it.copy(loading = false) }
                refreshMatches()
            }
        }

        fun selectStage(stage: Int) {
            if (stage !in exercises.stages) return
            mutablePicker.update { it.copy(stage = stage, notFound = false) }
            refreshMatches()
        }

        fun selectFeedback(feedback: DebugFeedback) = mutablePicker.update { it.copy(feedback = feedback) }

        fun updateQuery(query: String) {
            mutablePicker.update { it.copy(query = query, notFound = false) }
            refreshMatches()
        }

        /** Starts with the given settings, e.g. from the extras of an `adb shell am start`. */
        fun startWith(
            stage: Int,
            feedback: DebugFeedback,
            query: String?,
        ) {
            if (stage !in exercises.stages) return
            mutablePicker.update { it.copy(stage = stage, feedback = feedback, query = query.orEmpty()) }
            refreshMatches()
            start(query)
        }

        /** Shows the exercise of the selected stage for the best match of [query], a random entry if blank. */
        fun start(query: String?) {
            // The stage as chosen now; the lexicon may still be loading.
            val settings = mutablePicker.value
            viewModelScope.launch {
                val data = loaded.await()
                val candidates = exercises.candidates(data.entries, settings.stage, language)
                val entry = exercises.pick(candidates, query)
                if (entry == null) {
                    mutablePicker.update { it.copy(notFound = true) }
                    return@launch
                }
                currentQuery = query
                val task =
                    exercises.build(
                        entry = entry,
                        stage = settings.stage,
                        language = language,
                        all = data.entries,
                        speechAvailable = data.speech.canSpeak,
                        wordCells = lexicon.formTables(listOf(entry.id))[entry.id].orEmpty(),
                    )
                mutableTraining.value =
                    TrainingUiState.Question(
                        task = task,
                        locale = language.locale,
                        specialCharacters = language.specialCharacters,
                        speech = data.speech,
                    )
                // Like the training: stage 1 is seen and heard, stage 2 only heard (doc-2 #6).
                if (task is ExerciseTask.Choice) speak(task.wordSpeech)
            }
        }

        /** Answer in stage 1 or 2. */
        fun choose(option: String) = answer(option)

        /** Answer in stage 3 or 4. */
        fun submit(input: String) = answer(input)

        /** "Weiter": the next exercise with the same stage and query. */
        fun next() {
            val question = mutableTraining.value as? TrainingUiState.Question ?: return
            if (question.feedback == null) return
            start(currentQuery)
        }

        fun readAloud() {
            val question = mutableTraining.value as? TrainingUiState.Question ?: return
            if (!question.canReadAloud) return
            val text =
                when (val task = question.task) {
                    is ExerciseTask.Gap -> task.sentence.plainText
                    else -> task.wordSpeech
                }
            speak(text)
        }

        /** Reads a word of the feedback aloud (doc-17 D3). */
        fun readWord(text: String) {
            val question = mutableTraining.value as? TrainingUiState.Question ?: return
            if (question.feedback != null) speak(text)
        }

        /** Back to the picker. */
        fun end() {
            speech.stop()
            mutableTraining.value = TrainingUiState.Idle
        }

        fun stopSpeech() = speech.stop()

        override fun onCleared() {
            speech.stop()
        }

        private fun answer(input: String) {
            val question =
                (mutableTraining.value as? TrainingUiState.Question)?.takeIf { it.feedback == null } ?: return
            viewModelScope.launch {
                val data = loaded.await()
                val task = question.task
                val grade = exercises.grade(task, input, data.answerLexicon, mutablePicker.value.feedback)
                val others = exercises.confusedWith(task, input, grade, data.answerLexicon)
                mutableTraining.value = question.copy(feedback = Feedback(input, grade, others = others))
                if (task is ExerciseTask.Gap) speak(task.sentence.plainText)
            }
        }

        private fun refreshMatches() {
            if (!loaded.isCompleted) return
            viewModelScope.launch {
                val data = loaded.await()
                mutablePicker.update { state ->
                    val candidates = exercises.candidates(data.entries, state.stage, language)
                    state.copy(
                        matches = exercises.matching(candidates, state.query).take(MAX_MATCHES),
                        candidateCount = candidates.size,
                    )
                }
            }
        }

        private fun speak(text: String) {
            viewModelScope.launch {
                val availability = speech.speak(text, language.locale)
                mutableTraining.update { state ->
                    if (state !is TrainingUiState.Question) return@update state
                    val task = state.task
                    // Without sound stage 2 is shown like stage 1, as in the training (doc-4 R2).
                    val shown =
                        if (task is ExerciseTask.Choice && !availability.canSpeak) {
                            task.withoutSound(ListeningMode.NO_VOICE)
                        } else {
                            task
                        }
                    state.copy(task = shown, speech = availability)
                }
            }
        }

        companion object {
            /** Entries listed in the picker; the search narrows them down. */
            const val MAX_MATCHES = 50
        }
    }
