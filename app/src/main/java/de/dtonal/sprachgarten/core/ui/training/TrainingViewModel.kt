package de.dtonal.sprachgarten.core.ui.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.audio.SoundSetting
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechError
import de.dtonal.sprachgarten.core.audio.SpeechOutput
import de.dtonal.sprachgarten.core.audio.TrainingCue
import de.dtonal.sprachgarten.core.audio.TrainingSounds
import de.dtonal.sprachgarten.core.data.content.AiContentTrigger
import de.dtonal.sprachgarten.core.data.content.PooledGapSentence
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AnswerLogRepository
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.TrainingSentences
import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import de.dtonal.sprachgarten.core.learner.AnswerLexicon
import de.dtonal.sprachgarten.core.learner.AnswerRecorder
import de.dtonal.sprachgarten.core.learner.CheckedGapSentence
import de.dtonal.sprachgarten.core.learner.FormIndex
import de.dtonal.sprachgarten.core.learner.GivenAnswer
import de.dtonal.sprachgarten.core.learner.GivenUnitAnswer
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.learner.SentenceVisibility
import de.dtonal.sprachgarten.core.learner.UnitAnswerGrader
import de.dtonal.sprachgarten.core.learner.UnitAnswerRecorder
import de.dtonal.sprachgarten.core.learner.UnitLadderPolicy
import de.dtonal.sprachgarten.core.learner.trainingEntry
import de.dtonal.sprachgarten.core.model.AiSentenceRef
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.ExerciseKind
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.core.model.SessionEndReason
import de.dtonal.sprachgarten.core.model.UnitCard
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.session.ActiveTimeTracker
import de.dtonal.sprachgarten.core.session.Exercise
import de.dtonal.sprachgarten.core.session.ExerciseBuilder
import de.dtonal.sprachgarten.core.session.ExerciseTask
import de.dtonal.sprachgarten.core.session.FormContrast
import de.dtonal.sprachgarten.core.session.OtherWord
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.session.SessionStarter
import de.dtonal.sprachgarten.core.session.SessionSummary
import de.dtonal.sprachgarten.core.session.SummaryWord
import de.dtonal.sprachgarten.core.session.TrainingSession
import de.dtonal.sprachgarten.core.session.UnitExercise
import de.dtonal.sprachgarten.core.session.UnitExercises
import de.dtonal.sprachgarten.core.session.WordHolds
import de.dtonal.sprachgarten.core.session.formContrast
import de.dtonal.sprachgarten.core.ui.LearningLanguage
import de.dtonal.sprachgarten.lang.api.LanguageModule
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.Locale
import javax.inject.Inject

data class GrammarTopic(
    val name: String,
    val card: UnitCard,
    val progress: UnitProgress,
) {
    val mastered: Boolean get() = progress.status == LearningStatus.MASTERED

    fun dueNow(now: Instant): Boolean = progress.card.due <= now
}

/** What the training shows: nothing, the start of a session, one exercise or the end. */
sealed interface TrainingUiState {
    data class Rules(
        val cards: List<GrammarTopic>,
        val now: Instant,
    ) : TrainingUiState

    data class Grammar(
        val unit: GrammarUnit,
        val card: UnitCard,
        val locale: Locale,
        val specialCharacters: List<String>,
        val item: UnitExercise?,
        val checkSize: Int,
        val checking: Boolean = false,
        val review: Boolean = false,
        val feedback: Feedback? = null,
        val cell: String? = null,
        val lemmaHint: String? = null,
        val soundOff: Boolean = false,
    ) : TrainingUiState

    /** No session running. */
    data object Idle : TrainingUiState

    /** The session is being planned. */
    data object Starting : TrainingUiState

    /**
     * One exercise, the only question on screen (SG-2).
     *
     * @property feedback the graded answer, null while the exercise waits for one
     * @property specialCharacters extra keys for typing in the language taught
     * @property speech null until checked; anything but available shows a hint
     * @property speechError the engine failed while speaking (SG-38): shows a hint, and until the
     *   voice is checked again the exercises are not only heard
     * @property soundOff the learner has switched the sound off (SG-51): nothing is played
     *   automatically, reading aloud on request stays possible
     */
    data class Question(
        val task: ExerciseTask,
        val locale: Locale,
        val specialCharacters: List<String>,
        val feedback: Feedback? = null,
        val speech: SpeechAvailability? = null,
        val soundOff: Boolean = false,
        val speechError: SpeechError? = null,
    ) : TrainingUiState {
        /** Whether the learner can have something read aloud now (doc-4 R8.1: stage 4 only afterwards). */
        val canReadAloud: Boolean
            get() =
                speech?.canSpeak != false &&
                    when (task) {
                        is ExerciseTask.Choice -> true
                        is ExerciseTask.Recall, is ExerciseTask.Gap -> feedback != null
                    }
    }

    /**
     * The session has ended with its summary (doc-8 S6, S7). A session ended early without any
     * answer goes straight back to [Idle] instead.
     *
     * @property finishedForToday nothing was left to practise ("Fertig für heute", S7)
     */
    data class Finished(
        val reason: SessionEndReason,
        val finishedForToday: Boolean,
        val summary: SessionSummary,
    ) : TrainingUiState {
        /** Answers given in this session. */
        val answered: Int get() = summary.answers
    }
}

/**
 * The graded answer to an exercise (doc-4 R1).
 *
 * @property input the chosen option or the typed text
 * @property others after a wrong answer of the word ladder, the other words chosen or typed
 *   (doc-17 D3)
 * @property forms after a wrong form choice of a grammar unit, chosen and sought form with their
 *   cells (doc-17 D3, doc-11 G14.3)
 */
data class Feedback(
    val input: String,
    val grade: Grade,
    val ai: Boolean = false,
    val bloom: Boolean = false,
    val others: List<OtherWord> = emptyList(),
    val forms: FormContrast? = null,
)

/**
 * Runs one training session at a time (doc-8): plans it, hands out its exercises one by one
 * (SG-25), grades and stores each answer at once (doc-4, SG-23) and ends it after the time budget,
 * by the learner or after too long in the background (S1, S6).
 */
@HiltViewModel
class TrainingViewModel
    @Inject
    constructor(
        private val starter: SessionStarter,
        private val builder: ExerciseBuilder,
        private val unitRecorder: UnitAnswerRecorder,
        private val unitGrader: UnitAnswerGrader,
        private val unitPolicy: UnitLadderPolicy,
        private val answerLog: AnswerLogRepository,
        private val recorder: AnswerRecorder,
        private val progress: LearningProgressRepository,
        private val unitProgress: UnitProgressRepository,
        private val lexicon: LexiconRepository,
        private val speech: SpeechOutput,
        private val soundSetting: SoundSetting,
        private val rules: SessionRules,
        private val clock: Clock,
        languageModules: LanguageModules,
        private val aiContent: AiContentTrigger,
        private val sentences: TrainingSentences? = null,
        private val holds: WordHolds? = null,
        private val sounds: TrainingSounds? = null,
    ) : ViewModel() {
        private val language: LanguageModule = languageModules[LearningLanguage.TAG]

        private val mutableState = MutableStateFlow<TrainingUiState>(TrainingUiState.Idle)
        val state: StateFlow<TrainingUiState> = mutableState.asStateFlow()

        private var run: Run? = null
        private var foreground = true

        init {
            viewModelScope.launch { speech.errors.collect(::showSpeechError) }
        }

        /** Everything a running session needs; dropped when it ends. */
        private class Run(
            val session: TrainingSession,
            val tracker: ActiveTimeTracker,
            val entries: Map<String, LexiconEntry>,
            val personalEntries: Map<String, LexiconEntry>,
            val answerLexicon: AnswerLexicon,
            val grammarUnits: List<GrammarUnit>,
        ) {
            private val streak = LessonStreak()

            fun feedback(
                input: String,
                grade: Grade,
                others: List<OtherWord> = emptyList(),
                forms: FormContrast? = null,
            ) = Feedback(input, grade, pending != null, streak.record(grade.result), others, forms)

            var index: FormIndex? = null
            var selected: PooledGapSentence? = null
            var pending: Pending? = null
            val lastAi = mutableMapOf<String, String>()

            fun accept() {
                pending?.accept?.invoke()
                pending = null
                selected = null
            }

            var materials: UnitExercises? = null
            var checkItems = emptyList<UnitExercise>()
            val checkAnswers = mutableListOf<GivenUnitAnswer>()
            var availability: SpeechAvailability? = null
            val lastSentence = mutableMapOf<String, Int>()
            val summary = session.summary
            var shownAt: Instant = Instant.EPOCH

            /** True while an answer or the next exercise is being processed, so a second tap is ignored. */
            var busy = false

            /** The answer being stored, if any; the end waits for it so the summary includes it. */
            var recording: Job? = null

            /**
             * The last error while speaking, until the voice is checked again (SG-38). Kept here, not
             * only on screen, so an error that arrives while the next exercise is built is not lost.
             */
            var speechError: SpeechError? = null
        }

        /** Plans a session of [budgetMinutes] and shows its first exercise. Ignored while one runs. */
        fun start(budgetMinutes: Int) {
            if (mutableState.value != TrainingUiState.Idle) return
            mutableState.value = TrainingUiState.Starting
            viewModelScope.launch {
                val all = lexicon.entriesByRank(language.locale.language)
                val grammarUnits = lexicon.grammarUnits(language.locale.language)
                val availability = speech.availability(language.locale)
                val session =
                    starter.start(
                        language.locale.language,
                        budgetMinutes,
                    )
                val index =
                    if (session.personal.values.any { it.examples.isNotEmpty() }) {
                        withContext(
                            Dispatchers.Default,
                        ) { FormIndex(all, lexicon.formTables(all.map { it.id }), language) }
                    } else {
                        null
                    }
                val known =
                    if (index == null) {
                        emptySet()
                    } else {
                        progress
                            .allProgress()
                            .filter { it.status == LearningStatus.IN_TRAINING || it.status == LearningStatus.MASTERED }
                            .mapTo(mutableSetOf()) { it.entryId }
                    }
                val personal =
                    session.personal.mapValues { (id, word) ->
                        word.trainingEntry(id, index, grammarUnits, known)
                    }
                val started =
                    Run(
                        session = session,
                        tracker = ActiveTimeTracker(clock.instant(), rules),
                        entries = all.associateBy { it.id },
                        personalEntries = personal,
                        answerLexicon = AnswerLexicon(all + personal.values, language),
                        grammarUnits = grammarUnits,
                    )
                run = started
                showNext(started, availability)
            }
        }

        fun showRules() {
            if (mutableState.value != TrainingUiState.Idle) return
            mutableState.value = TrainingUiState.Starting
            viewModelScope.launch {
                val unlocked = unitProgress.allProgress().associateBy { it.unitId }
                val cards =
                    lexicon
                        .grammarUnits(language.locale.language)
                        .filter { it.id in unlocked }
                        .mapNotNull { unit ->
                            lexicon.unitCard(unit.id)?.let { GrammarTopic(unit.name, it, unlocked.getValue(unit.id)) }
                        }
                mutableState.value = TrainingUiState.Rules(cards, clock.instant())
            }
        }

        fun readExample(text: String) = speak(text)

        /**
         * Reads a word of the feedback aloud on request (doc-17 D3), the sought or the confused one;
         * also with the sound off, like reading aloud (doc-4 R2).
         */
        fun readWord(text: String) {
            val question = mutableState.value as? TrainingUiState.Question ?: return
            if (question.feedback == null || question.speech?.canSpeak == false) return
            speak(text)
        }

        private class Pending(
            val sentence: PooledGapSentence,
            val answerId: Long,
            val entry: EntryProgress? = null,
            val unit: UnitProgress? = null,
            val accept: () -> Unit,
        )

        private fun PooledGapSentence.ref() = AiSentenceRef(id, requestId)

        private suspend fun extras(
            current: Run,
            target: AiTarget,
            existing: List<String>,
        ): List<PooledGapSentence> =
            sentences
                ?.visible(target, existing, current.grammarUnits) {
                    current.index?.let { return@visible it }
                    val forms = lexicon.formTables(current.entries.keys)
                    FormIndex(
                        current.entries.values + current.personalEntries.values,
                        forms + current.session.personal.mapValues { it.value.forms },
                        language,
                    ).also { current.index = it }
                }.orEmpty()

        fun report(reason: AiReportReason?) {
            val current = run ?: return
            val pending = current.pending ?: return
            if (current.busy) return
            current.busy = true
            current.recording =
                viewModelScope.launch {
                    checkNotNull(sentences).report(
                        pending.sentence,
                        pending.answerId,
                        reason,
                        pending.entry,
                        pending.unit,
                    )
                    current.pending = null
                    current.session.discardReported()
                    speech.stop()
                    showNext(current, current.availability)
                }
        }

        private suspend fun showUnit(
            current: Run,
            exercise: Exercise,
            unit: GrammarUnit,
        ): Boolean {
            val card = lexicon.unitCard(unit.id) ?: return false
            val unlocked = unitProgress.allProgress().associateBy { it.unitId }
            val materials =
                current.materials ?: UnitExercises(
                    current.grammarUnits,
                    current.entries,
                    lexicon.formTables(current.entries.keys),
                    progress
                        .allProgress()
                        .filter {
                            it.stage >= rules.unitKnownWordMinStage &&
                                it.status != LearningStatus.IGNORED
                        }.map { it.entryId }
                        .toSet(),
                    language = language,
                ).also { current.materials = it }
            val stage = unlocked[unit.id]?.stage ?: 1
            val own = lexicon.unitSentences(unit.id)
            val extra =
                if (!exercise.isIntro && unit.ladder != UnitLadder.SYNTAX &&
                    (unit.ladder == UnitLadder.CONTRAST || stage == 3)
                ) {
                    extras(current, AiTarget(AiTargetKind.UNIT, unit.id), own.map { it.text })
                } else {
                    emptyList()
                }
            val items =
                if (exercise.isIntro && !current.session.canCheck) {
                    emptyList()
                } else {
                    materials.select(
                        unit,
                        unlocked.keys,
                        own,
                        answerLog.forUnit(unit.id),
                        if (exercise.isIntro) 1..unitPolicy.checkLength(unit.ladder) else stage..stage,
                        exercise.isIntro,
                        extra.associate { item ->
                            item.ref() to CheckedGapSentence(item.sentence, item.entryId, item.cell)
                        },
                    )
                }
            if (!exercise.isIntro && items.isEmpty()) return false
            if (run !== current) return true
            current.selected = extra.firstOrNull { it.ref() == items.singleOrNull()?.aiSentence }
            current.checkAnswers.clear()
            current.checkItems = if (exercise.isIntro) items else emptyList()
            display(
                current,
                TrainingUiState.Grammar(
                    unit,
                    card,
                    language.locale,
                    language.specialCharacters,
                    item = if (exercise.isIntro) null else items.single(),
                    checkSize = current.checkItems.size,
                ),
            )
            return true
        }

        private fun display(
            current: Run,
            state: TrainingUiState.Grammar,
        ) {
            if (run !== current) return
            current.shownAt = clock.instant()
            current.busy = false
            mutableState.value =
                state.copy(
                    lemmaHint = state.item?.lemmaHint(language),
                    cell =
                        state.item
                            ?.form
                            ?.expectedCell
                            ?.let(language::cellLabel),
                    soundOff = soundSetting.soundOff.value,
                )
        }

        fun introduce(check: Boolean) {
            val current = run ?: return
            val state = mutableState.value as? TrainingUiState.Grammar ?: return
            if (current.busy || state.item != null || state.review) return
            if (check) {
                val first = current.checkItems.firstOrNull() ?: return
                display(current, state.copy(item = first, checking = true))
                return
            }
            current.busy = true
            current.recording =
                viewModelScope.launch {
                    unitRecorder.unlock(state.unit.id, clock.instant())
                    current.session.onIntroduction()
                    showNext(current, current.availability)
                }
        }

        private fun answerUnit(
            current: Run,
            state: TrainingUiState.Grammar,
            input: String,
        ) {
            val item = state.item ?: return
            if (state.feedback != null || current.busy) return
            current.busy = true
            current.recording =
                viewModelScope.launch {
                    val choice = item.options.isNotEmpty()
                    val grade =
                        if (item.puzzle != null) {
                            unitGrader.gradePuzzle(item.puzzle.orders, input.split(' '))
                        } else if (state.unit.ladder == UnitLadder.SYNTAX) {
                            unitGrader.gradeSentenceChoice(item.form.expectedForm, input)
                        } else if (choice) {
                            unitGrader.gradeFormChoice(item.form, input)
                        } else {
                            unitGrader.gradeTypedForm(item.form, input, current.answerLexicon)
                        }
                    val now = clock.instant()
                    val exercise = checkNotNull(current.session.current)
                    val answer =
                        GivenUnitAnswer(
                            unitId = state.unit.id,
                            ladder = state.unit.ladder,
                            exerciseStage = item.stage,
                            exerciseKind =
                                when {
                                    item.puzzle != null -> ExerciseKind.SENTENCE_PUZZLE
                                    state.unit.ladder == UnitLadder.SYNTAX -> ExerciseKind.SENTENCE_CHOICE
                                    choice -> ExerciseKind.CHOICE
                                    else -> ExerciseKind.TYPING
                                },
                            entryId = item.form.entry?.id,
                            sentenceSource = item.source,
                            aiSentence = item.aiSentence,
                            sentenceIndex = item.index,
                            expectedCell = item.form.expectedCell,
                            input = input,
                            grade = grade,
                            responseTimeMillis = Duration.between(current.shownAt, now).toMillis().coerceAtLeast(0),
                            answeredAt = now,
                            sessionId = current.session.sessionId,
                            occasion = if (state.checking) ExerciseOccasion.CHECK else exercise.occasion,
                            contact = exercise.unitContact,
                        )
                    checkNotNull(current.materials).remember(state.unit, item)
                    if (state.checking) {
                        current.checkAnswers += answer
                        if (grade.result == AnswerResult.WRONG || current.checkAnswers.size == state.checkSize) {
                            unitRecorder.recordCheck(current.checkAnswers)
                            current.session.onIntroduction(current.checkAnswers.map { it.grade.result })
                        }
                    } else {
                        val selected = current.selected
                        val before = selected?.let { unitProgress.progress(state.unit.id) }
                        val (record, _) = unitRecorder.record(answer, starter::isLaterLearningDay)
                        if (selected == null) {
                            current.session.onAnswer(grade.result)
                        } else {
                            current.pending =
                                Pending(selected, record.id, unit = checkNotNull(before)) {
                                    current.session.onAnswer(grade.result)
                                }
                        }
                    }
                    if (run !== current) return@launch
                    val forms =
                        if (choice && state.unit.ladder != UnitLadder.SYNTAX) {
                            item.formContrast(input, grade, language)
                        } else {
                            null
                        }
                    val feedback = current.feedback(input, grade, forms = forms)
                    display(current, state.copy(feedback = feedback))
                    playFeedback(feedback, item.sentence?.plainText)
                }
        }

        private fun advanceUnit(
            current: Run,
            state: TrainingUiState.Grammar,
        ) {
            if (current.busy || (state.feedback == null && !state.review)) return
            if (state.checking && state.feedback?.grade?.result == AnswerResult.WRONG) {
                display(current, state.copy(item = null, checking = false, review = true, feedback = null))
            } else if (state.checking && current.checkAnswers.size < state.checkSize) {
                display(current, state.copy(item = current.checkItems[current.checkAnswers.size], feedback = null))
            } else {
                current.busy = true
                viewModelScope.launch { showNext(current, current.availability) }
            }
        }

        /** The learner chose [option] in stage 1 or 2. */
        fun choose(option: String) = answer(option)

        /** The learner typed [input] in stage 3 or 4. */
        fun submit(input: String) = answer(input)

        /** "Kenne ich schon" in stage 1 (doc-4 R4): stored at once, the next exercise follows without feedback. */
        fun knownAlready() {
            val current = run ?: return
            val question = waitingQuestion() ?: return
            val task = question.task
            if (task !is ExerciseTask.Choice || !task.offersKnownAlready || current.busy) return
            current.busy = true
            current.recording =
                viewModelScope.launch {
                    record(current, task, input = "", grade = Grade.KNOWN_ALREADY)
                    showNext(current, question.speech)
                }
        }

        /** Pause lengths offered in the menu of a word exercise, in days (doc-8 S2.3). */
        val pauseDurationsDays: List<Int> get() = holds?.pauseDurationsDays.orEmpty()

        /** The learner pauses the word on screen for [days] (doc-4 R5.1); the next exercise follows. */
        fun pauseWord(days: Int) = holdWord { pause(it, days) }

        /** The learner blocks the word on screen (doc-4 R5.1); the next exercise follows. */
        fun blockWord() = holdWord { block(it) }

        /**
         * Takes the word on screen out of the training, before or after its answer (doc-8 S2.3): an
         * unanswered exercise is dropped without a rating, a given answer stays stored, and the word
         * gets no further exercise in this session.
         */
        private fun holdWord(store: suspend WordHolds.(String) -> Unit) {
            val current = run ?: return
            val wordHolds = holds ?: return
            val question = mutableState.value as? TrainingUiState.Question ?: return
            if (current.busy) return
            current.busy = true
            val entryId = question.task.entry.id
            current.recording =
                viewModelScope.launch {
                    wordHolds.store(entryId)
                    // A reviewed AI sentence counts now, before its repetitions are dropped.
                    current.accept()
                    current.session.hold(entryId)
                    speech.stop()
                    showNext(current, question.speech)
                }
        }

        /** After the feedback: the next exercise, or the end once the time is up (S1). */
        fun next() {
            sounds?.stop()
            val current = run ?: return
            (mutableState.value as? TrainingUiState.Grammar)?.let { return advanceUnit(current, it) }
            val question = mutableState.value as? TrainingUiState.Question ?: return
            if (question.feedback == null || current.busy) return
            current.busy = true
            viewModelScope.launch { showNext(current, question.speech) }
        }

        /** Reads the word aloud, in stage 4 after the answer the whole sentence (R8.1). */
        fun readAloud() {
            val question = mutableState.value as? TrainingUiState.Question ?: return
            if (!question.canReadAloud) return
            val text =
                when (val task = question.task) {
                    is ExerciseTask.Gap -> task.sentence.plainText
                    else -> task.wordSpeech
                }
            speak(text)
        }

        /**
         * The learner switches the sound off or on again (SG-51). Switched off, whatever is being
         * spoken stops, and a stage-2 exercise only heard so far is shown like stage 1 (doc-4 R2).
         * Switched on, an exercise already shown stays as it is; the following ones are heard again.
         */
        fun setSoundOff(off: Boolean) {
            soundSetting.setSoundOff(off)
            if (off) speech.stop()
            mutableState.update { (it as? TrainingUiState.Grammar)?.copy(soundOff = off) ?: it }
            mutableState.update { state ->
                if (state !is TrainingUiState.Question) return@update state
                val task = state.task
                val shown =
                    if (off && task is ExerciseTask.Choice) task.withoutSound(ListeningMode.SOUND_OFF) else task
                state.copy(task = shown, soundOff = off)
            }
        }

        /** The learner ends the session (S6); an unanswered exercise is dropped. */
        fun end() {
            val current = run ?: return
            viewModelScope.launch {
                // An answer tapped just before is stored either way (S6) and belongs in the summary.
                current.recording?.join()
                finish(current, SessionEndReason.ENDED_BY_LEARNER)
            }
        }

        /** Leaves the end of a session. */
        fun close() {
            if (mutableState.value is TrainingUiState.Finished ||
                mutableState.value is TrainingUiState.Rules
            ) {
                speech.stop()
                mutableState.value = TrainingUiState.Idle
            }
        }

        /** The app went to the background; its time does not count (S1). */
        fun onBackground() {
            foreground = false
            speech.stop()
            run?.tracker?.onBackground(clock.instant())
        }

        /**
         * The app came back; after more than the timeout in the background the session ends (S6).
         * Otherwise the voice is checked again, since it may have been installed or removed
         * meanwhile (SG-37); the following exercises use the new result. An error while speaking
         * is forgotten then: the learner may have fixed its cause in the settings (SG-38).
         */
        fun onForeground() {
            foreground = true
            val current = run ?: return
            if (!current.tracker.onForeground(clock.instant())) {
                viewModelScope.launch {
                    current.recording?.join()
                    finish(current, SessionEndReason.BACKGROUND_TIMEOUT)
                }
                return
            }
            viewModelScope.launch {
                val availability = speech.availability(language.locale)
                current.speechError = null
                mutableState.update { state -> (state as? TrainingUiState.Question)?.copy(speechError = null) ?: state }
                showSpeech(availability)
            }
        }

        override fun onCleared() {
            speech.stop()
        }

        private fun answer(input: String) {
            val current = run ?: return
            (mutableState.value as? TrainingUiState.Grammar)?.let { return answerUnit(current, it, input) }
            val question = waitingQuestion() ?: return
            if (current.busy) return
            current.busy = true
            current.recording =
                viewModelScope.launch {
                    val task = question.task
                    val grade = builder.grade(task, input, current.answerLexicon)
                    record(current, task, input, grade)
                    if (run !== current) return@launch
                    // On the current state: the sound may have been switched or the voice checked
                    // while the answer was stored (SG-51).
                    val others = builder.confusedWith(task, input, grade, current.answerLexicon)
                    val feedback = current.feedback(input, grade, others)
                    mutableState.update { state ->
                        (state as? TrainingUiState.Question ?: question).copy(feedback = feedback)
                    }
                    current.busy = false
                    // The sentence gave the solution away before; now it is read aloud (R8.1).
                    playFeedback(feedback, (task as? ExerciseTask.Gap)?.sentence?.plainText)
                }
        }

        private suspend fun record(
            current: Run,
            task: ExerciseTask,
            input: String,
            grade: Grade,
        ) {
            val now = clock.instant()
            val before = progress.progress(task.entry.id)
            val selected = current.selected
            val (record, after) =
                recorder.record(
                    GivenAnswer(
                        entryId = task.entry.id,
                        finalStage = task.finalStage,
                        exerciseStage = task.stage,
                        sentenceIndex = (task as? ExerciseTask.Gap)?.sentenceIndex?.takeIf { selected == null },
                        aiSentence = selected?.ref(),
                        input = input,
                        grade = grade,
                        responseTimeMillis = Duration.between(current.shownAt, now).toMillis().coerceAtLeast(0),
                        answeredAt = now,
                        sessionId = current.session.sessionId,
                        occasion = task.exercise.occasion,
                        newWordContact = task.exercise.newWordContact,
                        listeningMode = (task as? ExerciseTask.Choice)?.listening,
                    ),
                )

            fun accept() {
                current.summary.add(
                    word = SummaryWord(task.entry.id, task.word, task.entry.mainMeaning),
                    result = grade.result,
                    newWordContact = task.exercise.newWordContact,
                    statusBefore = before?.status ?: LearningStatus.UNKNOWN,
                    statusAfter = after.status,
                )
                // The answer is stored either way (S6); a session ended meanwhile takes no more answers.
                if (current.session.isEnded) return
                current.session.onAnswer(grade.result)
            }
            if (selected == null) {
                if (task is ExerciseTask.Gap) {
                    current.lastAi.remove(task.entry.id)
                    current.lastSentence[task.entry.id] = task.sentenceIndex
                }
                accept()
            } else {
                current.lastSentence.remove(task.entry.id)
                current.lastAi[task.entry.id] = selected.id
                current.pending = Pending(selected, record.id, entry = checkNotNull(before), accept = ::accept)
            }
        }

        private suspend fun showNext(
            current: Run,
            availability: SpeechAvailability?,
        ) {
            if (run !== current) return
            current.accept()
            current.availability = availability
            var exercise = current.session.next(current.tracker.activeMillis(clock.instant()))
            while (exercise != null && exercise.unit != null) {
                if (showUnit(current, exercise, checkNotNull(exercise.unit))) return
                current.session.skipUnavailableUnit()
                exercise = current.session.next(current.tracker.activeMillis(clock.instant()))
            }
            if (exercise == null) {
                finish(current, checkNotNull(current.session.endReason))
                return
            }
            // Private entries can be targets, but never distractors or grammar material.
            if (run !== current) return
            val entry =
                checkNotNull(current.entries[exercise.entryId] ?: current.personalEntries[exercise.entryId]) {
                    "Entry ${exercise.entryId} is not active."
                }
            val prior = progress.progress(entry.id)
            val extra =
                if (prior?.stage == 4) {
                    extras(current, AiTarget(AiTargetKind.ENTRY, entry.id), entry.examples.map { it.text })
                } else {
                    emptyList()
                }
            val lastExtra = extra.indexOfFirst { it.id == current.lastAi[entry.id] }
            val task =
                builder.build(
                    exercise = exercise,
                    entry = entry,
                    progress = prior,
                    language = language,
                    candidates = current.entries.values,
                    // After an error while speaking, nothing is only heard until the next check (SG-38).
                    speechAvailable = availability?.canSpeak == true && current.speechError == null,
                    soundOff = soundSetting.soundOff.value,
                    lastSentenceIndex =
                        if (lastExtra < 0) current.lastSentence[entry.id] else entry.examples.size + lastExtra,
                    extraSentences =
                        extra.map {
                            it.sentence.run { ExampleSentence(text, translation, otherForms, units) }
                        },
                    // Read for every exercise: units may be unlocked during the session (doc-11 G13.4).
                    visibility =
                        SentenceVisibility(
                            current.grammarUnits,
                            unitProgress.allProgress().map { it.unitId }.toSet(),
                        ),
                    wordCells = lexicon.formTables(listOf(entry.id))[entry.id].orEmpty(),
                )
            if (run !== current) return
            current.selected =
                (task as? ExerciseTask.Gap)?.let {
                    extra.getOrNull(it.sentenceIndex - entry.examples.size)
                }
            current.shownAt = clock.instant()
            current.busy = false
            mutableState.value =
                TrainingUiState.Question(
                    task = task,
                    locale = language.locale,
                    specialCharacters = language.specialCharacters,
                    speech = availability,
                    soundOff = soundSetting.soundOff.value,
                    speechError = current.speechError,
                )
            // Stage 1 is seen and heard, stage 2 only heard (doc-2 #6).
            if (task is ExerciseTask.Choice) speakAutomatically(task.wordSpeech)
        }

        private suspend fun finish(
            current: Run,
            reason: SessionEndReason,
        ) {
            if (run !== current) return
            current.accept()
            run = null
            speech.stop()
            starter.finish(current.session, reason, current.tracker.activeMillis(clock.instant()))
            // Gap sentences for the next sessions, in the background (doc-12 I4.1).
            aiContent.onOccasion(LearningLanguage.TAG, AiRequestOccasion.SESSION_END)
            val summary = current.summary.summary()
            val endReason = checkNotNull(current.session.endReason)
            if (foreground && endReason == SessionEndReason.COMPLETED) sounds?.play(TrainingCue.FINISH)
            // Ended early without an answer, there is nothing to sum up (S6).
            mutableState.value =
                if (summary.isEmpty && endReason != SessionEndReason.COMPLETED) {
                    TrainingUiState.Idle
                } else {
                    TrainingUiState.Finished(
                        reason = endReason,
                        finishedForToday = current.session.finishedForToday,
                        summary = summary,
                    )
                }
        }

        private fun waitingQuestion(): TrainingUiState.Question? =
            (mutableState.value as? TrainingUiState.Question)?.takeIf { it.feedback == null }

        /** Speaks [text] unless the learner has switched the sound off (SG-51). */
        private fun speakAutomatically(text: String) {
            if (!soundSetting.soundOff.value) speak(text)
        }

        private fun playFeedback(
            feedback: Feedback,
            sentence: String?,
        ) {
            if (!foreground || soundSetting.soundOff.value) return
            val cue = TrainingCue.answer(feedback.grade.result, feedback.bloom)
            viewModelScope.launch {
                if (sentence != null) showSpeech(speech.speak(sentence, language.locale))
                val shown =
                    when (val state = mutableState.value) {
                        is TrainingUiState.Question -> state.feedback
                        is TrainingUiState.Grammar -> state.feedback
                        else -> null
                    }
                if (foreground && cue != null && shown === feedback) sounds?.play(cue)
            }
        }

        private fun speak(text: String) {
            viewModelScope.launch { showSpeech(speech.speak(text, language.locale)) }
        }

        /**
         * Shows that the engine failed while speaking (SG-38). Nothing was heard, so a stage-2
         * exercise only heard so far is shown like stage 1 (doc-4 R2). Outside a session the error
         * is dropped: the next session checks the voice anyway.
         */
        private fun showSpeechError(error: SpeechError) {
            val current = run ?: return
            current.speechError = error
            mutableState.update { state ->
                if (state !is TrainingUiState.Question) return@update state
                val task = state.task
                val shown = if (task is ExerciseTask.Choice) task.withoutSound(ListeningMode.NO_VOICE) else task
                state.copy(task = shown, speechError = error)
            }
        }

        /** Shows the latest [availability] with the exercise on screen, if any. */
        private fun showSpeech(availability: SpeechAvailability) {
            run?.availability = availability
            mutableState.update { state ->
                if (state !is TrainingUiState.Question) return@update state
                val task = state.task
                // Without sound stage 2 cannot be heard; it is shown like stage 1 instead (doc-4 R2).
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
