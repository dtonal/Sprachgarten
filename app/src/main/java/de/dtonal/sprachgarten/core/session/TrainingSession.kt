package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.SessionEndReason
import kotlin.random.Random

/**
 * A running session: hands out exercises one by one and inserts repetitions in the same session
 * (doc-8 S1, S4.4, S5–S7). Pure state without storage; answers are stored by the caller through
 * `AnswerRecorder` (doc-8 S6), the session end through [SessionStarter.finish].
 *
 * Usage: [next] gives the next exercise, [onAnswer] reports its result, until [next] returns null.
 * Not thread-safe.
 */
class TrainingSession(
    val sessionId: Long,
    val budgetMinutes: Int,
    plan: SessionPlan,
    private val rules: SessionRules,
    private val random: Random = Random.Default,
    internal val personal: Map<String, PersonalWord> = emptyMap(),
) {
    private val queue = plan.exercises.toMutableList()
    private val reserve = ArrayDeque(plan.reserveNewWords)
    private val pullForward = ArrayDeque(plan.pullForward)
    private val answered = mutableSetOf<Pair<Boolean, String>>()
    private val grammar = plan.grammar
    private val passed = mutableSetOf<String>()
    val summary = SessionSummaryCollector()
    private val introduced = mutableSetOf<String>()
    val newUnits get() = introduced.size
    var unitChecks = 0
        private set
    val passedUnitChecks get() = passed.size
    val canCheck get() = current?.isIntro == true && unitChecks < rules.maxUnitChecksPerSession

    /** Call after unlocking or committing a complete check through UnitAnswerRecorder. */
    fun onIntroduction(checkResults: List<AnswerResult> = emptyList()) {
        val intro = checkNotNull(current)
        require(intro.isIntro)
        val unit = checkNotNull(intro.unit)
        val checked = checkResults.isNotEmpty()
        require(!checked || canCheck)
        if (checked) {
            val length = checkNotNull(grammar).checkLength(unit)
            require(checkResults.size <= length)
            require(checkResults.dropLast(1).all { it.isPassing() })
            val last = checkResults.last()
            require(last == AnswerResult.WRONG || (last.isPassing() && checkResults.size == length))
            unitChecks++
        }
        checkResults.forEach { summary.unitAnswer(unit.name, it) }
        val success = checked && AnswerResult.WRONG !in checkResults
        summary.introduce(unit.name, success)
        current = null
        answered += intro.key
        if (success) {
            passed += unit.id
            val excluded = answered + queue.map { it.key }
            val next =
                grammar
                    ?.candidates(rules, passed, introduced)
                    ?.firstOrNull { (true to it.id) !in excluded }
            if (next != null) queue.add(0, Exercise(next.id, ExerciseOccasion.NEW_UNIT, unit = next))
        } else {
            introduced += unit.id
            insertRepetition(intro.copy(unitContact = 1))
        }
    }

    private fun AnswerResult.isPassing() = this == AnswerResult.CORRECT || this == AnswerResult.NEAR_MISS

    private val repeatsAfterWrong = mutableMapOf<Pair<Boolean, String>, Int>()
    private val repeatsAfterSynonym = mutableMapOf<String, Int>()
    private var knownAlreadyCount = 0

    /** The exercise handed out by [next] and not answered yet. */
    var current: Exercise? = null
        private set

    /** Why the session ended, null while it runs. */
    var endReason: SessionEndReason? = null
        private set

    /** True if the session ended because there was nothing left to practise ("Fertig für heute", S7). */
    var finishedForToday: Boolean = false
        private set

    val isEnded: Boolean get() = endReason != null

    /** Exercises still waiting, planned ones and repetitions; without pull-forward candidates. */
    val pending: List<Exercise> get() = queue.toList()

    private val budgetMillis = budgetMinutes * MILLIS_PER_MINUTE

    /**
     * The next exercise, or null if the session is over: the active time [activeMillis] has reached
     * the budget (S1) or there is nothing left to practise (S7). A started exercise is always
     * answered first (S1).
     */
    fun next(activeMillis: Long): Exercise? {
        check(current == null) { "Answer the current exercise first." }
        if (isEnded) return null
        if (activeMillis >= budgetMillis) {
            endReason = SessionEndReason.COMPLETED
            return null
        }
        val exercise = queue.removeFirstOrNull() ?: nextPulledForward()
        if (exercise == null) {
            endReason = SessionEndReason.COMPLETED
            finishedForToday = true
        }
        current = exercise
        return exercise
    }

    /** No unused material remains after a lexicon change or a failed check. */
    fun skipUnavailableUnit() {
        val exercise = checkNotNull(current)
        require(exercise.unit != null)
        answered += exercise.key
        current = null
    }

    /** I8.1: consume the exercise without counting it or scheduling another contact. */
    fun discardReported() {
        val key = checkNotNull(current).key
        answered += key
        queue.removeAll { it.key == key }
        current = null
    }

    /**
     * The learner paused or blocked word [entryId] (S2.3): it gets no further exercise in this
     * session. If it is the current exercise, that one is dropped unanswered; pending repetitions and
     * pull-forward of the word are dropped as well. A new word dropped on its first contact has not
     * taken a place yet, so the next unknown entry takes it, as after "kenne ich schon" (S4.4).
     */
    fun hold(entryId: String) {
        val key = false to entryId
        val exercise = current?.takeIf { it.key == key }
        if (exercise != null) current = null
        answered += key
        queue.removeAll { it.key == key }
        if (exercise?.newWordContact == 1) {
            reserve.removeFirstOrNull()?.let { queue.add(0, Exercise(it, ExerciseOccasion.NEW_WORD, 1)) }
        }
    }

    /** Applies the [result] of the current exercise to the rest of the session (S4.4, S5). */
    fun onAnswer(result: AnswerResult) {
        val exercise = checkNotNull(current) { "No exercise to answer." }
        require(!exercise.isIntro)
        exercise.unit?.let {
            require(result.isPassing() || result == AnswerResult.WRONG)
            summary.unitAnswer(it.name, result)
        }
        current = null
        answered += exercise.key
        val entryId = exercise.entryId
        val contact = exercise.newWordContact

        when {
            exercise.unitContact != null -> {
                if (exercise.unitContact < rules.maxContactsNewUnit) {
                    insertRepetition(
                        exercise.copy(unitContact = exercise.unitContact + 1),
                    )
                }
            }

            result == AnswerResult.KNOWN_ALREADY -> {
                require(contact == 1) { "\"Kenne ich schon\" is only offered on the first contact of a new word." }
                knownAlreadyCount++
                if (knownAlreadyCount <= rules.maxKnownAlreadyPerSession) {
                    reserve.removeFirstOrNull()?.let { queue.add(0, Exercise(it, ExerciseOccasion.NEW_WORD, 1)) }
                }
            }

            contact != null && contact < rules.maxContactsNewWord -> {
                insertRepetition(Exercise(entryId, ExerciseOccasion.NEW_WORD, contact + 1))
            }

            result == AnswerResult.WRONG && contact == null -> {
                if ((repeatsAfterWrong[exercise.key] ?: 0) < rules.maxRepeatsAfterWrong) {
                    repeatsAfterWrong[exercise.key] = (repeatsAfterWrong[exercise.key] ?: 0) + 1
                    insertRepetition(exercise.copy(occasion = ExerciseOccasion.AFTER_WRONG))
                }
            }

            result == AnswerResult.OTHER_MATCHING_WORD -> {
                if (count(repeatsAfterSynonym, entryId) < rules.maxRepeatsAfterSynonym) {
                    repeatsAfterSynonym[entryId] = count(repeatsAfterSynonym, entryId) + 1
                    insertRepetition(Exercise(entryId, ExerciseOccasion.AFTER_OTHER_MATCHING_WORD))
                }
            }

            // Correct and near miss end the repetitions; so does a wrong last contact of a new word (S5.2).
            else -> {
                Unit
            }
        }
    }

    /**
     * Ends the session early (S6): by the learner or after too long in the background. Exercises not
     * reached and pending repetitions are dropped; an unanswered current exercise is discarded.
     */
    fun end(reason: SessionEndReason) {
        if (isEnded) return
        endReason = reason
        current = null
    }

    /** After 3 to 5 other exercises, chosen at random; as late as possible if fewer are waiting (S5, S2.2). */
    private fun insertRepetition(exercise: Exercise) {
        val gap = random.nextInt(rules.relearnGapMin, rules.relearnGapMax + 1)
        queue.add(minOf(gap, queue.size), exercise)
    }

    /** Next pull-forward candidate not answered in this session (S7). */
    private fun nextPulledForward(): Exercise? {
        while (true) {
            val candidate = pullForward.removeFirstOrNull() ?: return null
            if (candidate.key !in answered) return candidate
        }
    }

    private fun count(
        counts: Map<String, Int>,
        entryId: String,
    ): Int = counts[entryId] ?: 0

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
    }
}
