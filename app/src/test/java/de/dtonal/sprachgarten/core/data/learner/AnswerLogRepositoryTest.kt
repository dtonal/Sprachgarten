package de.dtonal.sprachgarten.core.data.learner

import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.data.content.ContentDatabase
import de.dtonal.sprachgarten.core.data.content.RoomSentencePoolRepository
import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import de.dtonal.sprachgarten.core.learner.CheckedGapSentence
import de.dtonal.sprachgarten.core.learner.FormIndex
import de.dtonal.sprachgarten.core.learner.GapSentenceDraft
import de.dtonal.sprachgarten.core.model.AiSentenceRef
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.core.model.SentenceSource
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.model.UnitType
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock

internal class AnswerLogRepositoryTest : LearnerDatabaseTest() {
    private lateinit var progressRepository: LearningProgressRepository
    private lateinit var answerLog: AnswerLogRepository
    private lateinit var sessions: SessionRepository

    @Before
    fun createRepositories() {
        progressRepository = RoomLearningProgressRepository(database, Dispatchers.Unconfined)
        answerLog = RoomAnswerLogRepository(database)
        sessions = RoomSessionRepository(database)
    }

    private suspend fun record(answer: AnswerRecord): AnswerRecord =
        progressRepository.recordAnswer(progress(checkNotNull(answer.entryId)), answer)

    @Test
    fun `every field of an answer is stored`() =
        runTest {
            val sessionId = sessions.start(session()).id
            val full =
                answer("sv-000042", sessionId = sessionId).copy(
                    exerciseStage = 4,
                    sentenceIndex = 2,
                    input = "Huset",
                    stageBefore = null,
                    stabilityAfter = null,
                    rulesVersion = 3,
                    occasion = ExerciseOccasion.NEW_WORD,
                    contact = 2,
                )
            val listened =
                answer("sv-000043", sessionId = sessionId).copy(
                    exerciseStage = 2,
                    listeningMode = ListeningMode.SOUND_OFF,
                )

            val stored = record(full)
            val storedListened = record(listened)

            assertEquals(listOf(stored, storedListened), answerLog.forSession(sessionId))
            assertEquals(full.copy(id = stored.id), stored)
            assertEquals(listened.copy(id = storedListened.id), storedListened)
        }

    @Test
    fun `latest returns the newest answers first, up to the limit`() =
        runTest {
            val stored = (0L..4L).map { record(answer("es-%06d".format(it), answeredAt = T0.plusSeconds(it))) }

            assertEquals(stored.reversed().take(3), answerLog.latest(3))
        }

    @Test
    fun `since includes the start and returns answers oldest first`() =
        runTest {
            val stored = (0L..3L).map { record(answer("es-000001", answeredAt = T0.plusSeconds(it * 60))) }

            assertEquals(stored.drop(1), answerLog.since(T0.plusSeconds(60)))
        }

    @Test
    fun `answers are filtered by entry and by session`() =
        runTest {
            val first = sessions.start(session()).id
            val second = sessions.start(session(T0.plusSeconds(3_600))).id
            val a = record(answer("es-000001", sessionId = first))
            val b = record(answer("es-000002", sessionId = first))
            val c = record(answer("es-000001", sessionId = second))
            val outside = record(answer("es-000001", sessionId = null))

            assertEquals(listOf(a, c, outside), answerLog.forEntry("es-000001"))
            assertEquals(listOf(a, b), answerLog.forSession(first))
            assertEquals(listOf(c), answerLog.forSession(second))
        }

    @Test
    fun reportRestoresProgressAndExcludesTheAnswerFromEveryWindow() =
        runTest {
            val cache = ContentDatabase.inMemory(ApplicationProvider.getApplicationContext())
            try {
                val pool = RoomSentencePoolRepository(cache)
                val reports = RoomReadingLogRepository(database)
                val training =
                    TrainingSentences(
                        pool,
                        database,
                        reports,
                        progressRepository,
                        RoomUnitProgressRepository(database),
                        SessionRules.DEFAULT,
                        Clock.systemUTC(),
                    )
                val before = progress("es-000001", stage = 4)
                val target = AiTarget(AiTargetKind.ENTRY, before.entryId)
                val draft = GapSentenceDraft(target, "La [[casa]].", "Das Haus.")
                val item = pool.add("es", listOf(CheckedGapSentence(draft, before.entryId, null)), 12, T0).single()
                val sessionId = sessions.start(session()).id
                val stored =
                    record(
                        answer(before.entryId, sessionId = sessionId).copy(
                            sentenceSource = SentenceSource.AI_SENTENCE,
                            aiSentence = AiSentenceRef(item.id, item.requestId),
                            rulesVersion = 4,
                        ),
                    )
                assertEquals(stored, answerLog.latest(1).single())
                training.report(item, stored.id, AiReportReason.SOLUTION_WRONG, before, null)
                assertEquals(before, progressRepository.progress(before.entryId))
                val report = reports.reports().single()
                assertEquals(stored.id, report.answerId)
                assertEquals(item.id, report.contentId)
                assertEquals(draft.text, JSONObject(report.content).getString("text"))
                assertTrue(pool.sentences(listOf(target)).isEmpty())
                assertTrue(answerLog.latest(1).isEmpty())
                assertTrue(answerLog.forSession(sessionId).isEmpty())
                assertTrue(answerLog.since(T0).isEmpty())
                assertTrue(answerLog.forEntry(before.entryId).isEmpty())
                assertEquals(listOf(WordAnswer(stored, true)), answerLog.history(before.entryId))
            } finally {
                cache.close()
            }
        }

    @Test
    fun reportRestoresUnitAndPreservesOriginalAnswer() =
        runTest {
            val cache = ContentDatabase.inMemory(ApplicationProvider.getApplicationContext())
            try {
                val pool = RoomSentencePoolRepository(cache)
                val reports = RoomReadingLogRepository(database)
                val units = RoomUnitProgressRepository(database)
                val training =
                    TrainingSentences(
                        pool,
                        database,
                        reports,
                        progressRepository,
                        units,
                        SessionRules.DEFAULT,
                        Clock.systemUTC(),
                    )
                val card = progress("w").card
                val before = UnitProgress("u", 3, LearningStatus.IN_TRAINING, card, T0.minusSeconds(86400))
                val target = AiTarget(AiTargetKind.UNIT, before.unitId)
                val draft = GapSentenceDraft(target, "Es [[roja]].", "Sie ist rot.", units = setOf("u"))
                val item = pool.add("es", listOf(CheckedGapSentence(draft, "w", "f")), 13, T0).single()
                val record =
                    answer("w").copy(
                        unitId = "u",
                        sentenceSource = SentenceSource.AI_SENTENCE,
                        aiSentence = AiSentenceRef(item.id, item.requestId),
                        rulesVersion = 4,
                    )
                val after = before.copy(status = LearningStatus.MASTERED, settledAt = T0)
                val stored = units.recordAnswers(after, listOf(record)).single()
                assertEquals(stored, answerLog.forUnit("u").single())
                training.report(item, stored.id, null, null, before)
                assertEquals(before, units.progress("u"))
                assertTrue(answerLog.forUnit("u").isEmpty())
                assertEquals(null, reports.reports().single().reason)
                database.openHelper.readableDatabase.query("SELECT id FROM answer_log").use {
                    assertTrue(it.moveToFirst())
                    assertEquals(stored.id, it.getLong(0))
                }
            } finally {
                cache.close()
            }
        }

    @Test
    fun validAmbiguousSentenceSurvivesChangeInKnownWords() =
        runTest {
            val cache = ContentDatabase.inMemory(ApplicationProvider.getApplicationContext())
            try {
                val pool = RoomSentencePoolRepository(cache)
                val units = RoomUnitProgressRepository(database)
                val reports = RoomReadingLogRepository(database)
                val training =
                    TrainingSentences(
                        pool,
                        database,
                        reports,
                        progressRepository,
                        units,
                        SessionRules.DEFAULT,
                        Clock.systemUTC(),
                    )
                val unit = GrammarUnit("u", "es", "Form", UnitType.AGREEMENT, UnitLadder.AGREEMENT, "A1", 1)
                val words =
                    listOf("a", "b").map {
                        LexiconEntry(it, EntryKind.WORD, "rojo", null, 1, meanings = listOf("red"))
                    }
                val tables = words.associate { it.id to listOf(FormCell("f", "roja", setOf(unit.id))) }
                val index = FormIndex(words, tables, SpanishLanguageModule)
                val target = AiTarget(AiTargetKind.UNIT, unit.id)
                val draft =
                    GapSentenceDraft(
                        target,
                        "Ana, [[roja]].",
                        "Ana, rot.",
                        units = setOf("u"),
                        names = listOf("Ana"),
                    )
                val checked = CheckedGapSentence(draft, null, "f")
                val original = pool.add("es", listOf(checked), 14, T0).single()
                units.unlock(UnitProgress("u", 3, LearningStatus.IN_TRAINING, progress("a").card, T0))
                record(answer("a"))
                record(answer("b"))

                suspend fun visible() = training.visible(target, emptyList(), listOf(unit)) { index }.single()
                assertEquals(null, visible().entryId)
                progressRepository.recordAnswer(progress("a", stage = 1), answer("a"))
                val shown = visible()
                assertEquals(original.id, shown.id)
                assertEquals("b", shown.entryId)
                assertEquals(original, pool.sentences(listOf(target)).getValue(target).single())
            } finally {
                cache.close()
            }
        }
}
