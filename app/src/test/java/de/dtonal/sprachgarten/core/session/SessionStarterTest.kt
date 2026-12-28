package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.learner.UnitLadderPolicy
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.NewWordDosage
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.SessionEndReason
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.core.model.UnitType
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
    private val unitProgress = FakeUnitProgress()
    private val progress = FakeProgress()
    private val answerLog = FakeAnswerLog(progress)
    private val sessions = FakeSessions()
    private val dosage = FakeDosage()
    private val clock = Clock.fixed(NOW, ZoneId.of("Europe/Berlin"))
    private val holds = FakeHolds()

    private fun starter(
        at: Clock = clock,
        catalog: FakeLexicon = lexicon,
        words: TrainingWords = TrainingWords(),
    ) = SessionStarter(
        vocabulary = TrainingVocabulary { words },
        unitProgress = unitProgress,
        ladder = UnitLadderPolicy(LadderRules.DEFAULT, FsrsScheduler(random = { 0.5 })),
        progressRepository = progress,
        answerLog = answerLog,
        lexicon = catalog,
        dosageRepository = dosage,
        sessionRepository = sessions,
        controller = NewWordDosageController(rules),
        planner = SessionPlanner(rules),
        scheduler = FsrsScheduler(random = { 0.5 }),
        rules = rules,
        clock = at,
        holds = holds,
    )

    private val own = "personal:es:test"
    private val word = PersonalWord("por favor", null, listOf("bitte"))
    private val words =
        TrainingWords(mapOf(own to word), listOf("missing", esId(3), own, esId(8), esId(8), esId(9), esId(10)))

    @Test
    fun `reservations survive abort and supply replacements in order`() =
        runTest {
            val starter = starter(words = words)
            val first = starter.start("es", 5)
            assertEquals(listOf(own, esId(8), esId(9)), first.pending.map { it.entryId })
            starter.finish(first, SessionEndReason.ENDED_BY_LEARNER, 0)
            val second = starter.start("es", 5)
            assertEquals(own, second.next(0)?.entryId)
            second.onAnswer(AnswerResult.KNOWN_ALREADY)
            assertEquals(esId(10), second.next(0)?.entryId)
        }

    @Test
    fun `reservations respect daily limit and overload`() =
        runTest {
            repeat(rules.maxNewWordsPerDay - 1) {
                progress.log +=
                    answer(it + 1L, entryId = esId(30 + it), stageBefore = null)
            }
            assertEquals(listOf(own), starter(words = words).start("es", 5).pending.map { it.entryId })
            for (i in 1..50) learned(i, NOW.minusSeconds(600))
            assertTrue(starter(words = words).start("es", 5).pending.none { it.occasion == ExerciseOccasion.NEW_WORD })
        }

    @Test
    fun `only reserved or learned private words participate and suppress identical new lexicon words`() =
        runTest {
            val overlap =
                lexiconEntry(
                    esId(1),
                    rank = 1,
                ).copy(lemma = word.lemma, partOfSpeech = null, meanings = word.meanings)
            val unreserved = words.copy(reserved = emptyList())
            assertEquals(listOf(esId(1)), unreserved.candidates(listOf(overlap), emptySet()))
            assertEquals(listOf(own), words.candidates(listOf(overlap), emptySet()))
            assertTrue(unreserved.candidates(listOf(overlap), setOf(own)).isEmpty())
            progress.stored[own] = learned(5, NOW.minusSeconds(5)).copy(entryId = own)
            val session = starter(words = unreserved).start("es", 5)
            assertTrue(session.pending.any { it.entryId == own && it.occasion == ExerciseOccasion.DUE })
        }

    @Test
    fun `day threshold uses four local time even on daylight saving change`() {
        val before = Instant.parse("2026-03-29T01:59:59Z")
        assertTrue(starter().isLaterLearningDay(before, before.plusSeconds(1)))
        assertTrue(!starter().isLaterLearningDay(before, before))
    }

    @Test
    fun `checks leave the daily word quota and pull forward untouched`() =
        runTest {
            val word = learned(1, NOW.plusSeconds(600))
            repeat(20) {
                progress.log +=
                    answer(it.toLong(), entryId = word.entryId, stageBefore = null).copy(
                        unitId = "u",
                        occasion = ExerciseOccasion.CHECK,
                        contact = null,
                    )
            }
            val session = starter().start("es", 5)
            assertEquals(3, session.pending.size)
            val shown = generateSequence { session.next(0)?.also { session.onAnswer(AnswerResult.CORRECT) } }
            assertEquals(word.entryId, shown.last().entryId)
        }

    @Test
    fun `mixed accuracy gates new units from twenty and failed check counts once`() =
        runTest {
            val unit = GrammarUnit("u", "es", "Frage", UnitType.SYNTAX, UnitLadder.SYNTAX, "A1", 1)
            val material = List(5) { UnitSentence("Test $it", "Test", setOf("u"), wrongVariants = listOf("a", "b")) }
            val catalog = FakeLexicon(emptyList(), units = listOf(unit), sentences = mapOf("u" to material))
            val starter = starter(catalog = catalog)
            repeat(19) { progress.log += answer(it.toLong(), AnswerResult.WRONG) }
            val session = starter.start("es", 5)
            assertTrue(session.next(0)!!.isIntro)
            session.onIntroduction(listOf(AnswerResult.WRONG))
            assertEquals(listOf("Frage"), session.summary.summary().newUnits)
            assertEquals(listOf("Frage"), session.summary.summary().unitsNeedingPractice)
            starter.finish(session, SessionEndReason.ENDED_BY_LEARNER, 100)
            val record = sessions.stored.single()
            assertEquals(1, record.newUnits)
            assertEquals(1, record.unitChecks)
            assertEquals(0, record.passedUnitChecks)
            progress.log += answer(20).copy(unitId = "another")
            assertTrue(starter.start("es", 5).pending.isEmpty())
        }

    @Test
    fun `unfinished session keeps introductions without a first answer`() =
        runTest {
            val session = starter().start("es", 5)
            val state = UnitProgress("u", 1, LearningStatus.IN_TRAINING, FsrsCard.new(NOW), NOW.plusSeconds(5))
            unitProgress.unlock(state)
            starter(Clock.fixed(NOW.plusSeconds(60), clock.zone)).start("es", 5)
            assertEquals(1, sessions.get(session.sessionId)!!.newUnits)
        }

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
    fun `a 30 minute session accepts the last answer and stops at the time limit`() =
        runTest {
            val session = starter().start("es", budgetMinutes = 30, random = Random(1))
            val budgetMillis = 30 * 60_000L

            assertEquals(30, sessions.stored.single().budgetMinutes)
            assertTrue(session.next(budgetMillis - 1) != null)
            session.onAnswer(AnswerResult.CORRECT)
            assertNull(session.next(budgetMillis))
        }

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
    fun `paused and blocked words are neither due, pulled forward nor new words`() =
        runTest {
            val overdue = NOW.minus(Duration.ofDays(2))
            learned(10, overdue)
            learned(11, overdue)
            learned(12, NOW.plus(Duration.ofDays(3)))
            holds.hold(EntryHold(esId(11), HoldKind.BLOCKED, NOW.minusSeconds(60), null))
            holds.hold(EntryHold(esId(12), HoldKind.PAUSED, NOW.minusSeconds(60), NOW.plus(Duration.ofDays(7))))
            holds.hold(EntryHold(esId(1), HoldKind.BLOCKED, NOW.minusSeconds(60), null))

            val session = starter().start("es", budgetMinutes = 20, random = Random(1))

            val shown = generateSequence { session.next(0)?.also { session.onAnswer(AnswerResult.CORRECT) } }.toList()
            val ids = shown.map { it.entryId }.toSet()
            assertTrue(esId(10) in ids)
            assertTrue(ids.none { it in setOf(esId(11), esId(12), esId(1)) })
            // The blocked unknown word leaves a gap that the next word by rank fills (S2.3).
            assertEquals(esId(2), shown.first { it.occasion == ExerciseOccasion.NEW_WORD }.entryId)
            assertEquals(1, sessions.stored.single().plannedDueCount)
        }

    @Test
    fun `an ended pause brings the word back with unchanged progress`() =
        runTest {
            val overdue = NOW.minus(Duration.ofDays(20))
            val stored = learned(10, overdue)
            holds.hold(EntryHold(esId(10), HoldKind.PAUSED, overdue, NOW.minusSeconds(1)))

            val session = starter().start("es", budgetMinutes = 5, random = Random(1))

            assertTrue(Exercise(esId(10), ExerciseOccasion.DUE) in session.pending)
            assertEquals(stored, progress.stored.getValue(esId(10)))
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
