package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.AnswerGrader
import de.dtonal.sprachgarten.core.learner.AnswerLexicon
import de.dtonal.sprachgarten.core.learner.DistractorPicker
import de.dtonal.sprachgarten.core.learner.ExerciseRules
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.lang.api.LanguageModule
import javax.inject.Inject
import kotlin.random.Random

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
    ) : ExerciseTask

    /**
     * Stage 4: type the form that fills the gap of [sentence] (doc-4 R8). The sentence is read aloud
     * only after the answer, the audio would give the solution away (R8.1).
     *
     * @property sentenceIndex index of [sentence] in the entry's examples, logged with the answer
     * @property hint base form shown next to the gap, null if it equals the form (R8.1)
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
            random: Random = Random.Default,
        ): ExerciseTask {
            require(exercise.entryId == entry.id) { "Exercise for ${exercise.entryId}, not ${entry.id}." }
            val finalStage = exerciseRules.finalStage(entry, language)
            // Like LadderPolicy: a lexicon update can lower the final stage, never ask above it.
            val stage = progress?.stage?.coerceIn(rules.minStage, finalStage) ?: rules.minStage
            val word = language.displayForm(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles)
            val wordSpeech = language.speechText(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles)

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
                    )
                }

                stage == STAGE_RECALL -> {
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
                    )
                }

                else -> {
                    val index =
                        checkNotNull(exerciseRules.pickSentence(entry, language, lastSentenceIndex, random)) {
                            "Final stage $finalStage of ${entry.id} needs a usable sentence."
                        }
                    ExerciseTask.Gap(
                        exercise = exercise,
                        entry = entry,
                        stage = stage,
                        finalStage = finalStage,
                        word = word,
                        wordSpeech = wordSpeech,
                        sentenceIndex = index,
                        sentence = entry.examples[index],
                        hint = exerciseRules.gapHint(entry, entry.examples[index], language),
                    )
                }
            }
        }

        /**
         * Grades [input] to [task]: the chosen option in stages 1 and 2, the typed text in stages 3
         * and 4 (R6–R9). "Kenne ich schon" is not graded here, it is [Grade.KNOWN_ALREADY].
         */
        fun grade(
            task: ExerciseTask,
            input: String,
            lexicon: AnswerLexicon,
        ): Grade =
            when (task) {
                is ExerciseTask.Choice -> grader.gradeChoice(task.entry, input)
                is ExerciseTask.Recall -> grader.gradeRecall(task.entry, input, lexicon)
                is ExerciseTask.Gap -> grader.gradeGap(task.entry, task.sentence, input, lexicon)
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
