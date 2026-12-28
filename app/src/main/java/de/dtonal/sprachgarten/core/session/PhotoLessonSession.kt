package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.learner.PhotoLessonPractice
import de.dtonal.sprachgarten.core.learner.gapHint
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.lang.api.LanguageModule
import kotlin.random.Random

/** One exercise of a photo lesson as the screen shows it (doc-13 P7.1). */
sealed interface PhotoTask {
    val exercise: PhotoExercise
    val entry: LexiconEntry

    /** The entry in its display form, e.g. *la mesa*; part of the solution shown after the answer. */
    val word: String

    /** The entry as speech output reads it. */
    val wordSpeech: String

    /** The word comes from the service only: the exercise shows "Erklärung von der KI" (P4.1). */
    val explainedByAi: Boolean

    /** "Erkennen": the Spanish base form, choose the German meaning from [options] (like stage 1). */
    data class Recognize(
        override val exercise: PhotoExercise,
        override val entry: LexiconEntry,
        override val word: String,
        override val wordSpeech: String,
        override val explainedByAi: Boolean,
        val options: List<String>,
    ) : PhotoTask {
        val correctOption: String get() = entry.mainMeaning
    }

    /**
     * "Abrufen": the German meaning, type the Spanish base form (like stage 3).
     *
     * @property withArticle a noun is typed with its article, if its gender is known (doc-4 R7.2)
     */
    data class Recall(
        override val exercise: PhotoExercise,
        override val entry: LexiconEntry,
        override val word: String,
        override val wordSpeech: String,
        override val explainedByAi: Boolean,
        val meaning: String,
        val hint: String?,
        val withArticle: Boolean,
    ) : PhotoTask

    /**
     * "Im Satz": the gap sentence of the word with translation and, if it differs from the form,
     * the base form as hint (like stage 4, doc-4 R8.1).
     */
    data class Sentence(
        override val exercise: PhotoExercise,
        override val entry: LexiconEntry,
        override val word: String,
        override val wordSpeech: String,
        override val explainedByAi: Boolean,
        val sentence: ExampleSentence,
        val hint: String?,
    ) : PhotoTask
}

/**
 * One practice of a photo lesson (doc-13 P7): the exercises of [PhotoLessonRun] as tasks, graded
 * offline after doc-4 R6. Holds no learning state and records nothing itself; the caller logs every
 * answer apart from the training (P10.4). Ending it early keeps nothing (P7.3).
 *
 * @param words the numbers of the words practised, in the order of the lesson
 */
class PhotoLessonSession(
    val practice: PhotoLessonPractice,
    private val language: LanguageModule,
    words: Collection<Int>,
    rules: PhotoLessonRules = PhotoLessonRules.DEFAULT,
    private val random: Random = Random.Default,
) {
    private val run = PhotoLessonRun(PhotoLessonPlanner.plan(practice.lesson, words, rules), rules)

    val isFinished: Boolean get() = run.isFinished

    /** Words with at least one answer that were not reported, for the line at the end (P1). */
    val practisedWords: Set<Int> get() = run.practisedWords

    /** The task of the exercise due now, built anew on each call; null when the lesson is done. */
    fun task(): PhotoTask? = run.current?.let(::task)

    /** Grades [input] to [task]: the chosen option for "Erkennen", the typed text otherwise. */
    fun grade(
        task: PhotoTask,
        input: String,
    ): Grade {
        val number = task.exercise.word
        return when (task) {
            is PhotoTask.Recognize -> practice.gradeRecognize(number, input)
            is PhotoTask.Recall -> practice.gradeRecall(number, input)
            is PhotoTask.Sentence -> checkNotNull(practice.gradeSentence(number, input)) { "No sentence for $number." }
        }
    }

    /** The answer to the exercise due now with [result]; a wrong one comes once more at the end (P7.2). */
    fun answer(result: AnswerResult) = run.onAnswer(result)

    /** A reported word goes with its sentence (P7.4). */
    fun removeWord(number: Int) = run.remove(number)

    /** A reported sentence goes alone (P7.4). */
    fun removeSentence(number: Int) = run.removeSentence(number)

    private fun task(exercise: PhotoExercise): PhotoTask {
        val number = exercise.word
        val entry = practice.entry(number)
        val word = language.displayForm(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles)
        val speech = language.speechText(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles)
        val ai = practice.isExplainedByAi(number)
        return when (exercise.kind) {
            PhotoExerciseKind.RECOGNIZE -> {
                PhotoTask.Recognize(exercise, entry, word, speech, ai, practice.options(number, random))
            }

            PhotoExerciseKind.RECALL -> {
                PhotoTask.Recall(
                    exercise = exercise,
                    entry = entry,
                    word = word,
                    wordSpeech = speech,
                    explainedByAi = ai,
                    meaning = entry.mainMeaning,
                    hint = entry.hint,
                    withArticle = entry.isNoun && language.acceptedArticles(entry.genders, entry.articles).isNotEmpty(),
                )
            }

            PhotoExerciseKind.SENTENCE -> {
                val sentence = checkNotNull(practice.lesson.sentenceOf(number)) { "No sentence for $number." }.sentence
                PhotoTask.Sentence(
                    exercise = exercise,
                    entry = entry,
                    word = word,
                    wordSpeech = speech,
                    explainedByAi = ai,
                    sentence = sentence,
                    hint = entry.gapHint(listOf(sentence.form) + sentence.otherForms, language),
                )
            }
        }
    }
}
