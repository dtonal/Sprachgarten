package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.SessionEndReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TrainingSessionTest {
    private val rules = SessionRules.DEFAULT

    private fun due(rank: Int) = Exercise(esId(rank), ExerciseOccasion.DUE)

    private fun new(rank: Int) = Exercise(esId(rank), ExerciseOccasion.NEW_WORD, 1)

    private fun session(
        exercises: List<Exercise>,
        reserve: List<String> = emptyList(),
        pullForward: List<Exercise> = emptyList(),
        seed: Int = 1,
    ) = TrainingSession(
        sessionId = 1,
        budgetMinutes = 10,
        plan = SessionPlan(exercises, reserve, pullForward, 0, 0, 0),
        rules = rules,
        random = Random(seed),
    )

    /** Runs [session] to its end, answering with [answer], and returns the exercises shown. */
    private fun run(
        session: TrainingSession,
        answer: (Exercise) -> AnswerResult = { AnswerResult.CORRECT },
    ): List<Exercise> {
        val shown = mutableListOf<Exercise>()
        while (true) {
            val exercise = session.next(activeMillis = 0) ?: return shown
            shown += exercise
            session.onAnswer(answer(exercise))
        }
    }

    private fun List<Exercise>.positionsOf(rank: Int) =
        withIndex()
            .filter {
                it.value.entryId == esId(rank)
            }.map { it.index }

    @Test
    fun `new word gets three contacts with 3 to 5 other exercises in between`() {
        repeat(20) { seed ->
            val shown = run(session(listOf(new(1)) + (100..111).map(::due), seed = seed))

            val contacts = shown.filter { it.entryId == esId(1) }
            assertEquals(listOf(1, 2, 3), contacts.map { it.newWordContact })
            assertTrue(contacts.all { it.occasion == ExerciseOccasion.NEW_WORD })
            shown.positionsOf(1).zipWithNext { a, b -> assertTrue("gap ${b - a - 1}", b - a - 1 in 3..5) }
        }
    }

    @Test
    fun `new word gets its next contact also after a wrong answer, but no more than three`() {
        val shown = run(session(listOf(new(1)) + (100..111).map(::due))) { AnswerResult.WRONG }

        val contacts = shown.filter { it.entryId == esId(1) }
        assertEquals(listOf(1, 2, 3), contacts.map { it.newWordContact })
    }

    @Test
    fun `wrong answer is repeated at most twice`() {
        val shown =
            run(session((100..115).map(::due))) {
                if (it.entryId ==
                    esId(100)
                ) {
                    AnswerResult.WRONG
                } else {
                    AnswerResult.CORRECT
                }
            }

        val repeats = shown.filter { it.entryId == esId(100) }
        assertEquals(
            listOf(ExerciseOccasion.DUE, ExerciseOccasion.AFTER_WRONG, ExerciseOccasion.AFTER_WRONG),
            repeats.map { it.occasion },
        )
    }

    @Test
    fun `correct answer on the repetition ends the repetitions`() {
        var wrongGiven = false
        val shown =
            run(session((100..115).map(::due))) {
                if (it.entryId == esId(100) && !wrongGiven) {
                    wrongGiven = true
                    AnswerResult.WRONG
                } else {
                    AnswerResult.CORRECT
                }
            }

        assertEquals(2, shown.count { it.entryId == esId(100) })
    }

    @Test
    fun `other matching word is repeated once on the same stage`() {
        val shown =
            run(session((100..115).map(::due))) {
                if (it.entryId == esId(100)) AnswerResult.OTHER_MATCHING_WORD else AnswerResult.CORRECT
            }

        assertEquals(
            listOf(ExerciseOccasion.DUE, ExerciseOccasion.AFTER_OTHER_MATCHING_WORD),
            shown.filter { it.entryId == esId(100) }.map { it.occasion },
        )
    }

    @Test
    fun `known already ends the contacts and the next unknown word takes its place`() {
        val session = session(listOf(new(1), due(100), due(101)), reserve = listOf(esId(2), esId(3)))

        assertEquals(new(1), session.next(0))
        session.onAnswer(AnswerResult.KNOWN_ALREADY)

        assertEquals(new(2), session.next(0))
        session.onAnswer(AnswerResult.KNOWN_ALREADY)
        assertEquals(new(3), session.next(0))
        session.onAnswer(AnswerResult.CORRECT)

        val rest = run(session)
        assertFalse(rest.any { it.entryId == esId(1) || it.entryId == esId(2) })
        assertEquals(2, rest.count { it.entryId == esId(3) })
    }

    @Test
    fun `known already refills at most 15 places per session`() {
        val reserve = (2..30).map(::esId)
        val shown = run(session(listOf(new(1)), reserve = reserve)) { AnswerResult.KNOWN_ALREADY }

        assertEquals(16, shown.size)
    }

    @Test
    fun `repetition comes as late as possible when few exercises are left`() {
        val session = session(listOf(due(100), due(101)))

        session.next(0)
        session.onAnswer(AnswerResult.WRONG)

        assertEquals(listOf(due(101), Exercise(esId(100), ExerciseOccasion.AFTER_WRONG)), session.pending)
    }

    @Test
    fun `session ends when the active time is used up, after the current exercise`() {
        val session = session((100..110).map(::due))
        val budgetMillis = 10 * 60_000L

        assertEquals(due(100), session.next(budgetMillis - 1))
        // Time runs out while answering: the answer still counts, then no new exercise starts.
        session.onAnswer(AnswerResult.WRONG)

        assertNull(session.next(budgetMillis))
        assertEquals(SessionEndReason.COMPLETED, session.endReason)
        assertFalse(session.finishedForToday)
    }

    @Test
    fun `budget left over pulls entries forward, skipping those answered in the session`() {
        val pullForward =
            listOf(
                Exercise(esId(100), ExerciseOccasion.PULLED_FORWARD),
                Exercise(esId(200), ExerciseOccasion.PULLED_FORWARD),
            )

        val session = session(listOf(due(100)), pullForward = pullForward)
        val shown = run(session)

        assertEquals(listOf(due(100), pullForward[1]), shown)
        assertTrue(session.finishedForToday)
        assertEquals(SessionEndReason.COMPLETED, session.endReason)
    }

    @Test
    fun `aborted session drops planned exercises and pending repetitions`() {
        val session = session((100..110).map(::due))
        session.next(0)
        session.onAnswer(AnswerResult.WRONG)
        session.next(0)

        session.end(SessionEndReason.ENDED_BY_LEARNER)

        assertNull(session.current)
        assertNull(session.next(0))
        assertEquals(SessionEndReason.ENDED_BY_LEARNER, session.endReason)
        // A later end does not overwrite the first reason.
        session.end(SessionEndReason.BACKGROUND_TIMEOUT)
        assertEquals(SessionEndReason.ENDED_BY_LEARNER, session.endReason)
    }

    @Test
    fun `current exercise must be answered before the next one`() {
        val session = session(listOf(due(100), due(101)))
        session.next(0)

        assertThrows(IllegalStateException::class.java) { session.next(0) }
    }

    @Test
    fun `known already is only accepted on the first contact of a new word`() {
        val session = session(listOf(due(100)))
        session.next(0)

        assertThrows(IllegalArgumentException::class.java) { session.onAnswer(AnswerResult.KNOWN_ALREADY) }
    }

    @Test
    fun reportedAnswerAddsNeitherRepeatNorSummaryEntry() {
        val training = session(listOf(due(1), due(2)))
        assertEquals(due(1), training.next(0))
        training.discardReported()
        assertEquals(listOf(due(2)), training.pending)
        assertEquals(0, training.summary.summary().answers)
    }

    @Test
    fun `a word held before its answer is dropped with its later exercises`() {
        val training = session(listOf(due(1), due(2), due(3)), pullForward = listOf(due(1), due(4)))
        assertEquals(due(1), training.next(0))

        training.hold(esId(1))

        assertNull(training.current)
        assertEquals(listOf(due(2), due(3), due(4)), run(training))
        assertEquals(0, training.summary.summary().answers)
    }

    @Test
    fun `a word held after a wrong answer gets no repetition`() {
        val training = session(listOf(due(1)) + (2..6).map(::due))
        training.next(0)
        training.onAnswer(AnswerResult.WRONG)
        assertTrue(training.pending.any { it.entryId == esId(1) })

        training.hold(esId(1))

        assertTrue(run(training).none { it.entryId == esId(1) })
    }

    @Test
    fun `a new word held on its first contact leaves its place to the next unknown word`() {
        val training = session(listOf(new(1), due(2)), reserve = listOf(esId(7), esId(8)))
        training.next(0)

        training.hold(esId(1))

        assertEquals(new(7), training.pending.first())
        assertTrue(run(training).none { it.entryId == esId(1) })
    }

    @Test
    fun `a new word held on a later contact takes no place from the reserve`() {
        val training = session(listOf(new(1)) + (2..5).map(::due), reserve = listOf(esId(7)))
        training.next(0)
        training.onAnswer(AnswerResult.CORRECT)
        while (training.next(0) != Exercise(esId(1), ExerciseOccasion.NEW_WORD, 2)) {
            training.onAnswer(AnswerResult.CORRECT)
        }

        training.hold(esId(1))

        assertTrue(run(training).none { it.entryId == esId(1) || it.entryId == esId(7) })
    }
}
