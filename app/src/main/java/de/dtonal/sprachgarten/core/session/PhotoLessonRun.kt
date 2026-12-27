package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.CheckedPhotoLesson
import de.dtonal.sprachgarten.core.model.AnswerResult

/**
 * The values of a photo lesson (doc-13 P12): the exercise order (P7.2), the retry of a request (P8)
 * and the archive (P11). The logic reads only these names.
 *
 * @property photoRetryWrongOnce a word answered wrong comes once more at the end, with the same kind
 *   of exercise
 * @property photoExerciseGapMin other exercises between two exercises of the same word, as far as
 *   possible; the value of `relearnGapMin` (doc-8 S2.2)
 * @property photoAutoRetries automatic retries after an answer that is no valid JSON or does not fit
 *   the schema (doc-13 P8)
 * @property photoLessonArchiveSize lessons kept in the content database, opened last first (P11)
 */
data class PhotoLessonRules(
    val photoRetryWrongOnce: Boolean = true,
    val photoExerciseGapMin: Int = SessionRules.DEFAULT.relearnGapMin,
    val photoAutoRetries: Int = 1,
    val photoLessonArchiveSize: Int = 20,
) {
    init {
        require(photoExerciseGapMin >= 0) { "photoExerciseGapMin must not be negative." }
        require(photoAutoRetries >= 0) { "photoAutoRetries must not be negative." }
        require(photoLessonArchiveSize > 0) { "photoLessonArchiveSize must be positive." }
    }

    companion object {
        /** Start values from doc-13 P7.2 and P12. */
        val DEFAULT = PhotoLessonRules()
    }
}

/** Kinds of exercise of a photo lesson (doc-13 P7.1). */
enum class PhotoExerciseKind {
    /** Spanish lemma, choose the German meaning (like stage 1). */
    RECOGNIZE,

    /** German meaning, type the Spanish lemma (like stage 3). */
    RECALL,

    /** Gap sentence of the word (like stage 4). */
    SENTENCE,
}

/**
 * One exercise of a photo lesson.
 *
 * @property word number of the photo word in the lesson
 * @property retry the repetition at the end after a wrong answer (P7.2)
 */
data class PhotoExercise(
    val word: Int,
    val kind: PhotoExerciseKind,
    val retry: Boolean = false,
)

/** The order of the exercises of a photo lesson (doc-13 P7.2). */
object PhotoLessonPlanner {
    /** The plan for the words of [lesson] in [words], in the order of the lesson, deselected ones left out. */
    fun plan(
        lesson: CheckedPhotoLesson,
        words: Collection<Int> = lesson.words.map { it.number },
        rules: PhotoLessonRules = PhotoLessonRules.DEFAULT,
    ): List<PhotoExercise> {
        val practised = lesson.words.map { it.number }.filter { it in words }
        return plan(practised, practised.filterTo(mutableSetOf()) { lesson.sentenceOf(it) != null }, rules)
    }

    /**
     * First "Erkennen" for every word of [words] in their order, then "Abrufen" and sentences mixed:
     * between two exercises of the same word at least `photoExerciseGapMin` others as far as
     * possible, a sentence after the recall of its word. Next comes the first word in the order of
     * the lesson that keeps the gap; if none does, the word seen longest ago.
     *
     * @param withSentence words that have a sentence
     */
    fun plan(
        words: List<Int>,
        withSentence: Set<Int>,
        rules: PhotoLessonRules = PhotoLessonRules.DEFAULT,
    ): List<PhotoExercise> {
        val plan = words.distinct().mapTo(mutableListOf()) { PhotoExercise(it, PhotoExerciseKind.RECOGNIZE) }
        val lastAt = plan.withIndex().associateTo(mutableMapOf()) { (i, exercise) -> exercise.word to i }
        val pending =
            words.distinct().associateWithTo(LinkedHashMap()) { word ->
                ArrayDeque(
                    listOfNotNull(
                        PhotoExerciseKind.RECALL,
                        PhotoExerciseKind.SENTENCE.takeIf {
                            word in
                                withSentence
                        },
                    ),
                )
            }
        while (pending.isNotEmpty()) {
            // The first word in the order of the lesson with the gap; without one the word seen longest ago.
            val word =
                pending.keys.firstOrNull { plan.size - 1 - lastAt.getValue(it) >= rules.photoExerciseGapMin }
                    ?: pending.keys.minBy { lastAt.getValue(it) }
            val kinds = pending.getValue(word)
            plan += PhotoExercise(word, kinds.removeFirst())
            lastAt[word] = plan.lastIndex
            if (kinds.isEmpty()) pending.remove(word)
        }
        return plan
    }
}

/**
 * One run through a photo lesson (doc-13 P7): the exercises in the order of [PhotoLessonPlanner],
 * once more at the end for a word answered wrong. It holds no learning state; ending it early keeps
 * nothing, the next run starts from the beginning (P7.3).
 */
class PhotoLessonRun(
    plan: List<PhotoExercise>,
    private val rules: PhotoLessonRules = PhotoLessonRules.DEFAULT,
) {
    private val queue = ArrayDeque(plan)
    private val retried = mutableSetOf<Int>()
    private val answered = mutableSetOf<Int>()

    /** The exercise to show now; null when the lesson is done. */
    val current: PhotoExercise? get() = queue.firstOrNull()

    val isFinished: Boolean get() = queue.isEmpty()

    /** Words with at least one answer, for the line at the end ("8 Wörter geübt", P1). */
    val practisedWords: Set<Int> get() = answered.toSet()

    /**
     * Records the answer to [current] and moves on. A wrong answer puts the same exercise once at
     * the end (`photoRetryWrongOnce`); a word comes back at most once, also if a later exercise of
     * it is wrong as well.
     */
    fun onAnswer(result: AnswerResult) {
        val exercise = checkNotNull(queue.removeFirstOrNull()) { "The lesson is finished." }
        answered += exercise.word
        if (result == AnswerResult.WRONG && rules.photoRetryWrongOnce && retried.add(exercise.word)) {
            queue.addLast(exercise.copy(retry = true))
        }
    }

    /** A reported word disappears with its sentence from the run (P7.4). */
    fun remove(word: Int) {
        queue.removeAll { it.word == word }
        answered -= word
    }

    /** A reported sentence disappears alone (P7.4). */
    fun removeSentence(word: Int) {
        queue.removeAll { it.word == word && it.kind == PhotoExerciseKind.SENTENCE }
    }
}
