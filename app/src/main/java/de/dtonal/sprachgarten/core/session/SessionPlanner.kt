package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.GrammarUnit
import javax.inject.Inject
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * A learned entry as the planner sees it.
 *
 * @property stage current ladder stage, decides the estimated duration (doc-8 S1)
 * @property retrievability FSRS probability of recall at planning time (doc-8, Begriffe)
 */
data class PlanningEntry(
    val entryId: String,
    val stage: Int,
    val retrievability: Double,
    val unit: GrammarUnit? = null,
) {
    fun exercise(occasion: ExerciseOccasion) = Exercise(entryId, occasion, unit = unit)

    fun seconds(rules: SessionRules): Int {
        val ladder = unit?.ladder ?: return rules.estimatedSeconds(stage)
        return rules.unitSeconds(ladder, stage)
    }
}

/**
 * Everything the planner needs, collected by [SessionStarter].
 *
 * @property due due reviews, without ignored, deprecated and missing entries
 * @property notDue learned entries that are not due yet and were not answered on this learning
 *   day, without ignored, deprecated and missing entries; candidates for pulling forward (S7)
 * @property unknownByRank active entries without progress, reservations first, then by frequency (S2.1)
 * @property newWordsToday new words of this learning day so far (S4.3)
 */
data class PlanningInput(
    val budgetMinutes: Int,
    val due: List<PlanningEntry>,
    val notDue: List<PlanningEntry>,
    val unknownByRank: List<String>,
    val newWordsPer10Min: Int,
    val newWordsToday: Int,
    val grammar: UnitPlanning? = null,
)

/** One exercise of a session; [newWordContact] counts the contacts of a new word from 1 (doc-8 S8). */
data class Exercise(
    val entryId: String,
    val occasion: ExerciseOccasion,
    val newWordContact: Int? = null,
    val unit: GrammarUnit? = null,
    val unitContact: Int? = null,
) {
    val isIntro: Boolean get() = occasion == ExerciseOccasion.NEW_UNIT && unitContact == null
    internal val key get() = (unit != null) to entryId

    init {
        require(unit == null || (unit.id == entryId && newWordContact == null))
        require(occasion != ExerciseOccasion.NEW_UNIT || unit != null)
        require(unitContact == null || occasion == ExerciseOccasion.NEW_UNIT)
        require((occasion == ExerciseOccasion.NEW_WORD) == (newWordContact != null)) {
            "Exactly new words carry a contact number: $occasion $newWordContact"
        }
    }
}

/**
 * The plan of a session at its start.
 *
 * @property exercises planned exercises in order (S2)
 * @property reserveNewWords next unknown entries by rank that refill the place of a new word
 *   answered with "kenne ich schon" (S4.4)
 * @property pullForward exercises for budget left over once the plan is done (S7): due entries that
 *   did not fit, then entries that are not due yet, each with the lowest retrievability first
 */
data class SessionPlan(
    val exercises: List<Exercise>,
    val reserveNewWords: List<String>,
    val pullForward: List<Exercise>,
    val plannedDueCount: Int,
    val unplannedDueCount: Int,
    val plannedNewWords: Int,
    val grammar: UnitPlanning? = null,
)

/** Turns a time budget into a session plan (doc-8 S1–S4, S7). Pure logic without storage. */
class SessionPlanner
    @Inject
    constructor(
        private val rules: SessionRules,
    ) {
        fun plan(input: PlanningInput): SessionPlan {
            require(
                input.budgetMinutes in rules.sessionBudgetsMinutes,
            ) { "Budget ${input.budgetMinutes} is not offered." }
            val budgetSeconds = input.budgetMinutes * SECONDS_PER_MINUTE
            val plannableSeconds = budgetSeconds * (1 - rules.plannedReserveShare)

            // S2.1, S3: due reviews with the highest risk of forgetting first, as many as fit.
            val dueByRisk = input.due.sortedWith(BY_RISK)
            var dueSeconds = 0
            val plannedDue =
                dueByRisk.takeWhile {
                    val seconds = it.seconds(rules)
                    (dueSeconds + seconds <= plannableSeconds).also { fits -> if (fits) dueSeconds += seconds }
                }
            val unplannedDue = dueByRisk.drop(plannedDue.size)

            var left = plannableSeconds - dueSeconds
            val grammar = input.grammar
            val introductions = mutableListOf<Exercise>()
            val dueTotal = input.due.sumOf { it.seconds(rules) }
            if (grammar != null && dueTotal < rules.newWordsBlockedDueShare * budgetSeconds) {
                for (unit in grammar.candidates(rules).take(grammar.slots(rules))) {
                    val cost = rules.introductionSeconds(unit)
                    if (cost > left) break
                    left -= cost
                    introductions += Exercise(unit.id, ExerciseOccasion.NEW_UNIT, unit = unit)
                }
            }
            val newWordCount = newWordCount(input, budgetSeconds, left)
            val newWords = input.unknownByRank.take(newWordCount)

            val mixed =
                mix(
                    due = plannedDue.map { it.exercise(ExerciseOccasion.DUE) },
                    new = newWords.map { Exercise(it, ExerciseOccasion.NEW_WORD, newWordContact = 1) },
                ).toMutableList()
            val position = minOf(rules.unitIntroAfterExercises, mixed.size / 3)
            mixed.addAll(position, introductions)
            return SessionPlan(
                exercises = mixed,
                grammar = grammar,
                reserveNewWords =
                    if (newWordCount == 0) {
                        emptyList()
                    } else {
                        input.unknownByRank.drop(newWordCount).take(rules.maxKnownAlreadyPerSession)
                    },
                pullForward =
                    unplannedDue.map { it.exercise(ExerciseOccasion.DUE) } +
                        input.notDue.sortedWith(BY_RISK).map { it.exercise(ExerciseOccasion.PULLED_FORWARD) },
                plannedDueCount = plannedDue.size,
                unplannedDueCount = unplannedDue.size,
                plannedNewWords = newWords.size,
            )
        }

        /** Number of new words: the minimum of dosage, daily limit, room and supply (S3, S4.3). */
        private fun newWordCount(
            input: PlanningInput,
            budgetSeconds: Int,
            secondsLeft: Double,
        ): Int {
            val allDueSeconds = input.due.sumOf { it.seconds(rules) }
            if (allDueSeconds >= rules.newWordsBlockedDueShare * budgetSeconds) return 0

            val byDosage = roundHalfUp(input.newWordsPer10Min * input.budgetMinutes / MINUTES_PER_DOSAGE)
            val byDay = rules.maxNewWordsPerDay - input.newWordsToday
            val byRoom = floor(secondsLeft / rules.estimatedSecondsNewWord).toInt()
            return minOf(byDosage, byDay, byRoom, input.unknownByRank.size).coerceAtLeast(0)
        }

        /**
         * Spreads [new] evenly over the first `newWordsSpreadShare` of the list and fills the places in
         * between and after with [due], keeping the order of both (S2.2).
         */
        private fun mix(
            due: List<Exercise>,
            new: List<Exercise>,
        ): List<Exercise> {
            if (new.isEmpty()) return due
            val total = due.size + new.size
            val spread = (total * rules.newWordsSpreadShare).roundToInt().coerceIn(new.size, total)
            val newPositions = new.indices.associateBy { it * spread / new.size }
            val dueIterator = due.iterator()
            return List(total) { position -> newPositions[position]?.let { new[it] } ?: dueIterator.next() }
        }

        private companion object {
            const val SECONDS_PER_MINUTE = 60
            const val MINUTES_PER_DOSAGE = 10.0

            val BY_RISK = compareBy<PlanningEntry>({ it.retrievability }, { it.entryId })

            /** Commercial rounding: halves are rounded up (S4.3). */
            fun roundHalfUp(value: Double): Int = floor(value + 0.5).toInt()
        }
    }
