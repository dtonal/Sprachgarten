package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.AnswerGrader
import de.dtonal.sprachgarten.core.learner.AnswerLexicon
import de.dtonal.sprachgarten.core.learner.DistractorPicker
import de.dtonal.sprachgarten.core.learner.ExerciseRules
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.learner.SentenceVisibility
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.lang.api.LanguageModule
import javax.inject.Inject
import kotlin.random.Random

/**
 * Another entry named in the feedback to a wrong answer (doc-17 D3): the distractor chosen in
 * stages 1 and 2, or the other word typed in stage 3.
 *
 * @property word display form, e.g. *el perro*
 * @property wordSpeech the word as speech output reads it
 * @property meaning German main meaning
 */
data class OtherWord(
    val entryId: String,
    val word: String,
    val wordSpeech: String,
    val meaning: String,
) {
    companion object {
        fun of(
            entry: LexiconEntry,
            language: LanguageModule,
        ) = OtherWord(
            entryId = entry.id,
            word = language.displayForm(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles),
            wordSpeech = language.speechText(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles),
            meaning = entry.mainMeaning,
        )
    }
}

/**
 * One exercise as the training screens show it (doc-2 #6, doc-4 R7–R9): what is asked, how it is
 * answered and what the solution is.
 */
sealed interface ExerciseTask {
    val exercise: Exercise
    val entry: LexiconEntry

    /** Stage the answer is graded as (doc-4 R2). */
    val stage: Int

    /** Final stage of the entry (doc-4 R2), needed to record the answer. */
    val finalStage: Int

    /** The entry in its display form, e.g. *la casa*; part of the solution shown after the answer. */
    val word: String

    /** The entry as speech output reads it (`LanguageModule.speechText`). */
    val wordSpeech: String

    /**
     * Stages 1 and 2: choose the German meaning from [options] (doc-4 R9).
     *
     * @property listening stage 2 only, null in stage 1: whether the word is only heard or, without
     *   a voice or with the sound switched off, shown like stage 1 and still graded as stage 2
     *   (doc-4 R2)
     * @property offersKnownAlready "kenne ich schon" is offered: stage 1, first contact (doc-4 R4)
     * @property distractors the entries behind the wrong [options], to name a chosen one (doc-17 D3)
     */
    data class Choice(
        override val exercise: Exercise,
        override val entry: LexiconEntry,
        override val stage: Int,
        override val finalStage: Int,
        override val word: String,
        override val wordSpeech: String,
        val options: List<String>,
        val listening: ListeningMode?,
        val offersKnownAlready: Boolean,
        val distractors: List<OtherWord> = emptyList(),
    ) : ExerciseTask {
        /** The correct option, the main meaning of the entry. */
        val correctOption: String get() = entry.mainMeaning

        /** Stage 2 with sound: the word is only heard, not shown before the answer. */
        val audioOnly: Boolean get() = listening == ListeningMode.HEARD

        /**
         * This task shown like stage 1 for [reason], if it is only heard so far (doc-4 R2). A task
         * already shown keeps its mode: the word has been seen, hearing it only would not help.
         */
        fun withoutSound(reason: ListeningMode): Choice {
            require(reason != ListeningMode.HEARD) { "$reason is not a reason to show the word." }
            return if (audioOnly) copy(listening = reason) else this
        }
    }

    /**
     * Stage 3: type the word for the German main meaning (doc-4 R7.1).
     *
     * @property hint distinguishes entries with the same main meaning, e.g. "schnell (Adverb)"
     * @property withArticle nouns are typed with their article (doc-4 R7.2)
     * @property replacesGap shown instead of stage 4 because none of the entry's gap sentences is
     *   visible yet; graded as stage 4 (doc-11 G11.4), like stage 2 without sound (doc-4 R2)
     */
    data class Recall(
        override val exercise: Exercise,
        override val entry: LexiconEntry,
        override val stage: Int,
        override val finalStage: Int,
        override val word: String,
        override val wordSpeech: String,
        val meaning: String,
        val hint: String?,
        val withArticle: Boolean,
        val replacesGap: Boolean = false,
    ) : ExerciseTask

    /**
     * Stage 4: type the form that fills the gap of [sentence] (doc-4 R8). The sentence is read aloud
     * only after the answer, the audio would give the solution away (R8.1).
     *
     * @property sentenceIndex index of [sentence] in the entry's examples, logged with the answer
     * @property hint base form shown next to the gap, null if it equals the form (R8.1)
     * @property wordCells form table of the entry (doc-11 G15.1), empty if it has none; another form
     *   from it is a near miss (doc-11 G14.4)
     */
    data class Gap(
        override val exercise: Exercise,
        override val entry: LexiconEntry,
        override val stage: Int,
        override val finalStage: Int,
        override val word: String,
        override val wordSpeech: String,
        val sentenceIndex: Int,
        val sentence: ExampleSentence,
        val hint: String?,
        val wordCells: List<FormCell> = emptyList(),
    ) : ExerciseTask
}

/**
 * Turns an exercise of the session into the task shown on screen and grades the answer to it
 * (doc-4). Pure logic without storage; the caller passes the entry and its learning progress.
 */
class ExerciseBuilder
    @Inject
    constructor(
        private val rules: LadderRules,
        private val exerciseRules: ExerciseRules,
        private val distractors: DistractorPicker,
        private val grader: AnswerGrader,
    ) {
        /**
         * The task for [exercise] on [entry] with its current [progress] (null for an unknown entry).
         *
         * @param candidates entries of the same language, the pool for distractors (R9)
         * @param speechAvailable whether a voice can read the language; without one stage 2 is shown
         *   like stage 1 (R2)
         * @param soundOff the learner has switched the sound off (SG-51); stage 2 is shown like
         *   stage 1 as without a voice (R2)
         * @param lastSentenceIndex sentence of [entry] shown last in this session, avoided in stage 4
         *   if the entry has another one (R8.1)
         * @param visibility which sentences may be shown (doc-11 G11.2); stage 4 without a visible
         *   gap sentence shows the stage-3 exercise and grades it as stage 4 (G11.4)
         * @param wordCells form table of [entry], used to grade the gap (doc-11 G14.4)
         */
        fun build(
            exercise: Exercise,
            entry: LexiconEntry,
            progress: EntryProgress?,
            language: LanguageModule,
            candidates: Collection<LexiconEntry>,
            speechAvailable: Boolean,
            soundOff: Boolean,
            lastSentenceIndex: Int?,
            visibility: SentenceVisibility,
            wordCells: List<FormCell> = emptyList(),
            random: Random = Random.Default,
            extraSentences: List<ExampleSentence> = emptyList(),
        ): ExerciseTask {
            require(exercise.entryId == entry.id) { "Exercise for ${exercise.entryId}, not ${entry.id}." }
            val finalStage = exerciseRules.finalStage(entry, language)
            // Effective stage like LadderPolicy (doc-11 G16.3): never ask above the final stage.
            val stage = rules.effectiveStage(progress?.stage, finalStage)
            val word = language.displayForm(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles)
            val wordSpeech = language.speechText(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles)
            val choices =
                if (extraSentences.isEmpty()) {
                    entry
                } else {
                    entry.copy(
                        examples = entry.examples + extraSentences,
                    )
                }
            val sentenceIndex =
                if (stage > STAGE_RECALL) {
                    exerciseRules.pickSentence(choices, language, lastSentenceIndex, visibility, random)
                } else {
                    null
                }

            return when {
                stage <= STAGE_LISTEN -> {
                    val picked = distractors.pick(entry, candidates, language, random)
                    ExerciseTask.Choice(
                        exercise = exercise,
                        entry = entry,
                        stage = stage,
                        finalStage = finalStage,
                        word = word,
                        wordSpeech = wordSpeech,
                        options = distractors.options(entry, picked, random),
                        listening = if (stage == STAGE_LISTEN) listening(speechAvailable, soundOff) else null,
                        offersKnownAlready =
                            stage == STAGE_RECOGNIZE && progress == null && exercise.newWordContact == 1,
                        distractors = picked.map { OtherWord.of(it, language) },
                    )
                }

                // doc-11 G11.4: stage 4 without a visible sentence asks like stage 3.
                stage == STAGE_RECALL || sentenceIndex == null -> {
                    ExerciseTask.Recall(
                        exercise = exercise,
                        entry = entry,
                        stage = stage,
                        finalStage = finalStage,
                        word = word,
                        wordSpeech = wordSpeech,
                        meaning = entry.mainMeaning,
                        hint = entry.hint,
                        withArticle =
                            entry.isNoun && language.acceptedArticles(entry.genders, entry.articles).isNotEmpty(),
                        replacesGap = stage > STAGE_RECALL,
                    )
                }

                else -> {
                    ExerciseTask.Gap(
                        exercise = exercise,
                        entry = entry,
                        stage = stage,
                        finalStage = finalStage,
                        word = word,
                        wordSpeech = wordSpeech,
                        sentenceIndex = sentenceIndex,
                        sentence = choices.examples[sentenceIndex],
                        hint = exerciseRules.gapHint(entry, choices.examples[sentenceIndex], language),
                        wordCells = wordCells,
                    )
                }
            }
        }

        /**
         * Grades [input] to [task]: the chosen option in stages 1 and 2, the typed text in stages 3
         * and 4 (R6–R9). The substitute for stage 4 is graded like the stage-3 exercise it shows; it
         * counts as stage 4 through [ExerciseTask.stage] (doc-11 G11.4). "Kenne ich schon" is not
         * graded here, it is [Grade.KNOWN_ALREADY].
         */
        fun grade(
            task: ExerciseTask,
            input: String,
            lexicon: AnswerLexicon,
        ): Grade =
            when (task) {
                is ExerciseTask.Choice -> grader.gradeChoice(task.entry, input)
                is ExerciseTask.Recall -> grader.gradeRecall(task.entry, input, lexicon)
                is ExerciseTask.Gap -> grader.gradeGap(task.entry, task.sentence, input, lexicon, task.wordCells)
            }

        /**
         * The other words behind a wrong answer to [task] (doc-17 D3): in stages 1 and 2 the entry
         * whose meaning was chosen, in stage 3 the entries the typed text names (doc-4 R6.2 step 3).
         * Empty for any other answer and in the gap of stage 4. Only explains, never changes [grade].
         */
        fun confusedWith(
            task: ExerciseTask,
            input: String,
            grade: Grade,
            lexicon: AnswerLexicon,
        ): List<OtherWord> {
            if (grade.result != AnswerResult.WRONG) return emptyList()
            return when (task) {
                is ExerciseTask.Choice -> {
                    task.distractors.filter { it.meaning == input }
                }

                is ExerciseTask.Recall -> {
                    grader
                        .otherEntries(task.entry, input, lexicon)
                        .map { OtherWord.of(it, lexicon.language) }
                        .distinctBy { it.word to it.meaning }
                }

                is ExerciseTask.Gap -> {
                    emptyList()
                }
            }
        }

        /** The learner's choice comes first: with the sound off, a voice would not be used anyway. */
        private fun listening(
            speechAvailable: Boolean,
            soundOff: Boolean,
        ): ListeningMode =
            when {
                soundOff -> ListeningMode.SOUND_OFF
                !speechAvailable -> ListeningMode.NO_VOICE
                else -> ListeningMode.HEARD
            }

        private companion object {
            // The four stages of the ladder (doc-2 #6, doc-4 R2).
            const val STAGE_RECOGNIZE = 1
            const val STAGE_LISTEN = 2
            const val STAGE_RECALL = 3
        }
    }
