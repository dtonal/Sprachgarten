package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.NewWordDosage
import de.dtonal.sprachgarten.core.model.SessionEndReason
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.core.srs.FsrsState
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlin.random.Random

class SessionStarterTest {
    private val rules = SessionRules.DEFAULT
    private val deprecatedId = esId(3)
    private val lexicon =
        FakeLexicon(
            (1..60).map { lexiconEntry(esId(it), rank = it).copy(deprecated = it == 3) } +
                lexiconEntry("sv-000001", rank = 1),
        )
    private val progress = FakeProgress()
    private val answerLog = FakeAnswerLog(progress)
    private val sessions = FakeSessions()
    private val dosage = FakeDosage()
    private val clock = Clock.fixed(NOW, ZoneId.of("Europe/Berlin"))

    private fun starter(at: Clock = clock) =
        SessionStarter(
            progressRepository = progress,
            answerLog = answerLog,
            lexicon = lexicon,
            dosageRepository = dosage,
            sessionRepository = sessions,
            controller = NewWordDosageController(rules),
            planner = SessionPlanner(rules),
            scheduler = FsrsScheduler(random = { 0.5 }),
            rules = rules,
            clock = at,
        )

    private fun learned(
        rank: Int,
        due: Instant,
        status: LearningStatus = LearningStatus.IN_TRAINING,
        stage: Int = 3,
    ) = EntryProgress(
        entryId = esId(rank),
        stage = stage,
        status = status,
        card =
            FsrsCard(
                state = FsrsState.REVIEW,
                step = null,
                stability = 10.0,
                difficulty = 5.0,
                due = due,
                lastReview = due.minus(Duration.ofDays(10)),
            ),
    ).also { progress.stored[it.entryId] = it }

    @Test
    fun `first session plans the most frequent active words and records the session`() =
        runTest {
            val session = starter().start("es", budgetMinutes = 5, random = Random(1))

            val planned = session.pending
            // Rank 3 is deprecated and skipped; the Swedish entry belongs to another language (S2.1).
            assertEquals(listOf(esId(1), esId(2), esId(4)), planned.map { it.entryId })
            assertTrue(planned.all { it.occasion == ExerciseOccasion.NEW_WORD })

            assertEquals(NewWordDosage(5, null, null), dosage.value)
            val record = sessions.stored.single()
            assertEquals(session.sessionId, record.id)
            assertEquals(NOW, record.startedAt)
            assertEquals(5, record.budgetMinutes)
            assertEquals(
                listOf(0, 0, 3),
                listOf(record.plannedDueCount, record.unplannedDueCount, record.plannedNewWords),
            )
            assertEquals(5 to 5, record.newWordsPer10MinBefore to record.newWordsPer10MinAfter)
            assertEquals(rules.sessionRulesVersion, record.sessionRulesVersion)
            assertNull(record.endedAt)
        }

    @Test
    fun `ignored and deprecated entries are never planned`() =
        runTest {
            val overdue = NOW.minus(Duration.ofDays(2))
            learned(10, overdue)
            learned(11, overdue, status = LearningStatus.IGNORED)
            progress.stored[deprecatedId] = learned(10, overdue).copy(entryId = deprecatedId)

            val session = starter().start("es", budgetMinutes = 5, random = Random(1))

            val ids = session.pending.map { it.entryId }
            assertTrue(esId(10) in ids)
            assertTrue(esId(11) !in ids && deprecatedId !in ids)
            assertEquals(1, sessions.stored.single().plannedDueCount)
        }

    @Test
    fun `entries answered today are not pulled forward`() =
        runTest {
            learned(20, NOW.plus(Duration.ofDays(3)))
            learned(21, NOW.plus(Duration.ofDays(3)))
            progress.log += answer(1, entryId = esId(21))

            val session = starter().start("es", budgetMinutes = 5, random = Random(1))
            val shown = generateSequence { session.next(0)?.also { session.onAnswer(AnswerResult.CORRECT) } }.toList()

            val pulled = shown.filter { it.occasion == ExerciseOccasion.PULLED_FORWARD }.map { it.entryId }
            assertEquals(listOf(esId(20)), pulled)
            assertTrue(session.finishedForToday)
        }

    @Test
    fun `aborted session counts for the daily limit and the accuracy of the next session`() =
        runTest {
            val starter = starter()
            val first = starter.start("es", budgetMinutes = 20, random = Random(1))
            // 18 first contacts and 30 correct repetitions, then the learner stops (S6).
            repeat(18) {
                progress.log +=
                    answer(it + 1L, entryId = esId(30 + it), stageBefore = null, sessionId = first.sessionId)
            }
            repeat(30) { progress.log += answer(19L + it, entryId = esId(30 + it % 18), sessionId = first.sessionId) }
            starter.finish(first, SessionEndReason.ENDED_BY_LEARNER, activeMillis = 240_000)

            val ended = sessions.get(first.sessionId)!!
            assertEquals(SessionEndReason.ENDED_BY_LEARNER, ended.endReason)
            assertEquals(240_000L, ended.activeMillis)
            assertEquals(NOW, ended.endedAt)

            val second = starter.start("es", budgetMinutes = 20, random = Random(1))

            // 20 per day minus 18 already today (S4.3).
            assertEquals(2, sessions.get(second.sessionId)!!.plannedNewWords)
            // All 30 evaluable answers correct: the controller goes up by one (S4.2).
            assertEquals(6, dosage.value!!.newWordsPer10Min)
            assertEquals(48L, dosage.value!!.lastAdjustmentAnswerId)
            assertEquals(
                5 to 6,
                sessions.get(second.sessionId)!!.let {
                    it.newWordsPer10MinBefore to
                        it.newWordsPer10MinAfter
                },
            )
        }

    @Test
    fun `a new learning day resets the daily limit`() =
        runTest {
            repeat(20) { progress.log += answer(it + 1L, entryId = esId(30 + it), stageBefore = null) }
            dosage.value = NewWordDosage(5, NOW, lastAdjustmentAnswerId = 20)
            val nextDay = Clock.fixed(NOW.plus(Duration.ofDays(1)), clock.zone)

            starter().start("es", budgetMinutes = 10, random = Random(1))
            starter(nextDay).start("es", budgetMinutes = 10, random = Random(1))

            assertEquals(listOf(0, 5), sessions.stored.map { it.plannedNewWords })
        }

    @Test
    fun `sessions left without an end are closed before the next one is planned`() =
        runTest {
            val starter = starter()
            // The app process was killed during both sessions (S6); only the first one has answers.
            val killed = starter.start("es", budgetMinutes = 5, random = Random(1))
            val lastAnswerAt = NOW.plusSeconds(90)
            progress.log += answer(1, sessionId = killed.sessionId, answeredAt = NOW.plusSeconds(30))
            progress.log += answer(2, sessionId = killed.sessionId, answeredAt = lastAnswerAt)
            val later = Clock.fixed(NOW.plus(Duration.ofHours(2)), clock.zone)
            val killedWithoutAnswers = starter(later).start("es", budgetMinutes = 5, random = Random(1))

            val next = starter(later).start("es", budgetMinutes = 10, random = Random(1))

            val first = sessions.get(killed.sessionId)!!
            assertEquals(lastAnswerAt to SessionEndReason.BACKGROUND_TIMEOUT, first.endedAt to first.endReason)
            assertNull(first.activeMillis)
            val second = sessions.get(killedWithoutAnswers.sessionId)!!
            assertEquals(second.startedAt to SessionEndReason.BACKGROUND_TIMEOUT, second.endedAt to second.endReason)
            assertEquals(listOf(next.sessionId), sessions.unfinished().map { it.id })
        }
}
