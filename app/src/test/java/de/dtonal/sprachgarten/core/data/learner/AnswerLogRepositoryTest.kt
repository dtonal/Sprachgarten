package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.ListeningMode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

internal class AnswerLogRepositoryTest : LearnerDatabaseTest() {
    private lateinit var progressRepository: LearningProgressRepository
    private lateinit var answerLog: AnswerLogRepository
    private lateinit var sessions: SessionRepository

    @Before
    fun createRepositories() {
        progressRepository = RoomLearningProgressRepository(database)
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
}
