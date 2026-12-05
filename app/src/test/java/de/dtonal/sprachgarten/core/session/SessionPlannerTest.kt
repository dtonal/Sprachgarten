package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionPlannerTest {
    private val rules = SessionRules.DEFAULT
    private val planner = SessionPlanner(rules)

    private fun dueEntries(
        count: Int,
        stage: Int,
        firstRank: Int = 1_000,
    ) = List(count) { PlanningEntry(esId(firstRank + it), stage, retrievability = 0.5 + it / 1_000.0) }

    private fun input(
        budgetMinutes: Int = 10,
        due: List<PlanningEntry> = emptyList(),
        notDue: List<PlanningEntry> = emptyList(),
        unknown: Int = 100,
        newWordsPer10Min: Int = 5,
        newWordsToday: Int = 0,
    ) = PlanningInput(
        budgetMinutes = budgetMinutes,
        due = due,
        notDue = notDue,
        unknownByRank = List(unknown) { esId(it + 1) },
        newWordsPer10Min = newWordsPer10Min,
        newWordsToday = newWordsToday,
    )

    @Test
    fun `first session plans new words by rank and rounds half up`() {
        val plan = planner.plan(input(budgetMinutes = 5))

        // 5 new words per 10 minutes for 5 minutes: 2.5, rounded to 3 (S4.3).
        assertEquals(listOf(esId(1), esId(2), esId(3)), plan.exercises.map { it.entryId })
        assertTrue(plan.exercises.all { it.occasion == ExerciseOccasion.NEW_WORD && it.newWordContact == 1 })
        assertEquals(3, plan.plannedNewWords)
        assertEquals(0, plan.plannedDueCount)
        // The next 15 unknown entries refill the places of words known already (S4.4).
        assertEquals((4..18).map(::esId), plan.reserveNewWords)
    }

    @Test
    fun `new words scale with the budget`() {
        assertEquals(5, planner.plan(input(budgetMinutes = 10)).plannedNewWords)
        assertEquals(10, planner.plan(input(budgetMinutes = 20)).plannedNewWords)
        assertEquals(20, planner.plan(input(budgetMinutes = 20, newWordsPer10Min = 10)).plannedNewWords)
    }

    @Test
    fun `normal day mixes new words into the first two thirds and sorts reviews by risk`() {
        val due = dueEntries(10, stage = 2).shuffled(kotlin.random.Random(3))

        val plan = planner.plan(input(budgetMinutes = 10, due = due))

        assertEquals(10, plan.plannedDueCount)
        assertEquals(0, plan.unplannedDueCount)
        assertEquals(5, plan.plannedNewWords)
        val newPositions =
            plan.exercises
                .withIndex()
                .filter { it.value.occasion == ExerciseOccasion.NEW_WORD }
                .map { it.index }
        // 15 exercises, new words spread over the first 10 places (S2.2).
        assertEquals(listOf(0, 2, 4, 6, 8), newPositions)
        val dueOrder = plan.exercises.filter { it.occasion == ExerciseOccasion.DUE }.map { it.entryId }
        assertEquals(due.sortedBy { it.retrievability }.map { it.entryId }, dueOrder)
        assertEquals(
            (1..5).map(::esId),
            plan.exercises.filter { it.occasion == ExerciseOccasion.NEW_WORD }.map { it.entryId },
        )
    }

    @Test
    fun `backlog after a pause plans the riskiest reviews and no new words`() {
        val due = dueEntries(40, stage = 3)
        val notDue = listOf(PlanningEntry(esId(5_000), 4, retrievability = 0.95))

        val plan = planner.plan(input(budgetMinutes = 5, due = due, notDue = notDue))

        // 300 s minus 15 % reserve = 255 s, 15 s per typing exercise: 17 reviews (S1, S3).
        assertEquals(17, plan.plannedDueCount)
        assertEquals(23, plan.unplannedDueCount)
        assertEquals(0, plan.plannedNewWords)
        assertEquals(due.take(17).map { it.entryId }, plan.exercises.map { it.entryId })
        assertTrue(plan.reserveNewWords.isEmpty())
        // Budget left over: due reviews that did not fit come before entries not due yet (S7).
        assertEquals(due.drop(17).map { it.entryId } + esId(5_000), plan.pullForward.map { it.entryId })
        assertEquals(ExerciseOccasion.PULLED_FORWARD, plan.pullForward.last().occasion)
        assertEquals(ExerciseOccasion.DUE, plan.pullForward.first().occasion)
    }

    @Test
    fun `new words get at most the room left after the reviews`() {
        // 14 typing reviews: 210 s, below 80 % of 300 s; 45 s left for one new word of 31 s.
        val plan = planner.plan(input(budgetMinutes = 5, due = dueEntries(14, stage = 3)))

        assertEquals(14, plan.plannedDueCount)
        assertEquals(1, plan.plannedNewWords)
    }

    @Test
    fun `new words are blocked when due reviews fill 80 percent of the budget`() {
        // 16 typing reviews: 240 s, exactly 80 % of 300 s (S3).
        val plan = planner.plan(input(budgetMinutes = 5, due = dueEntries(16, stage = 3)))

        assertEquals(0, plan.plannedNewWords)
    }

    @Test
    fun `daily limit counts new words of earlier sessions`() {
        assertEquals(2, planner.plan(input(budgetMinutes = 20, newWordsToday = 18)).plannedNewWords)
        assertEquals(0, planner.plan(input(budgetMinutes = 20, newWordsToday = 25)).plannedNewWords)
    }

    @Test
    fun `new words are limited by the unknown entries left`() {
        val plan = planner.plan(input(unknown = 2))

        assertEquals(2, plan.plannedNewWords)
        assertTrue(plan.reserveNewWords.isEmpty())
    }

    @Test
    fun `controller value 0 plans no new words and no reserve`() {
        val plan = planner.plan(input(newWordsPer10Min = 0))

        assertEquals(0, plan.plannedNewWords)
        assertTrue(plan.reserveNewWords.isEmpty())
    }

    @Test
    fun `not due entries are pulled forward with the lowest retrievability first`() {
        val notDue =
            listOf(
                PlanningEntry(esId(10), 3, retrievability = 0.97),
                PlanningEntry(esId(11), 3, retrievability = 0.91),
            )

        val plan = planner.plan(input(notDue = notDue))

        assertEquals(listOf(esId(11), esId(10)), plan.pullForward.map { it.entryId })
    }

    @Test
    fun `budget that is not offered is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { planner.plan(input(budgetMinutes = 7)) }
    }

    @Test
    fun `estimated durations follow the stage`() {
        assertEquals(8, rules.estimatedSeconds(1))
        assertEquals(8, rules.estimatedSeconds(2))
        assertEquals(15, rules.estimatedSeconds(3))
        assertEquals(15, rules.estimatedSeconds(4))
        assertEquals(31, rules.estimatedSecondsNewWord)
    }
}
