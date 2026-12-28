package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.session.PhotoExerciseKind
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

/** The log of photo lessons in the learner database (doc-13 P10.4). */
internal class PhotoLessonLogRepositoryTest : LearnerDatabaseTest() {
    private lateinit var log: PhotoLessonLogRepository
    private val t0 = Instant.parse("2026-12-27T10:00:00Z")

    @Before
    fun createRepository() {
        log = RoomPhotoLessonLogRepository(database)
        // A taking over refers to the request that delivered its lesson.
        listOf(7, 8).forEach { id ->
            database.openHelper.writableDatabase.execSQL(
                "INSERT INTO ai_request (id, requested_at, kind, occasion, language, model, effort, prompt_version, " +
                    "format_version, input_tokens, output_tokens, duration_millis, outcome, delivered, accepted) " +
                    "VALUES ($id, 0, 'PHOTO_LESSON', 'ON_DEMAND', 'es', 'fake', 'none', 1, 1, 1, 1, 1, 'SUCCESS', 1, 1)",
            )
        }
    }

    private val reserved = PhotoWordDecision(0, "es-000110", true, reserved = true, known = false, false, false)
    private val known = PhotoWordDecision(1, "es-000200", true, reserved = false, known = true, false, false)
    private val deselected = PhotoWordDecision(2, "es-000300", false, reserved = false, known = false, false, false)
    private val collectedAndOwn =
        PhotoWordDecision(3, "personal:es:2f1c", true, reserved = true, known = false, collected = true, ownWord = true)
    private val notFound = PhotoWordDecision(4, null, true, reserved = false, known = false, collected = true, false)

    private fun take(
        lessonId: String,
        takenAt: Instant,
        words: List<PhotoWordDecision>,
        requestId: Long = 7,
    ) = PhotoLessonTake(lessonId = lessonId, requestId = requestId, takenAt = takenAt, words = words)

    @Test
    fun `a taking over keeps the decision on every word`() =
        runTest {
            val take =
                PhotoLessonTake(
                    lessonId = "lesson-1",
                    requestId = 7,
                    takenAt = t0,
                    words = listOf(reserved, known, deselected, collectedAndOwn, notFound),
                )

            val stored = log.recordTake(take)

            assertTrue(stored.id > 0)
            assertEquals(listOf(take.copy(id = stored.id)), log.takes())
        }

    @Test
    fun `catching up adds a further taking over, oldest first`() =
        runTest {
            val first = log.recordTake(take("lesson-1", t0, listOf(deselected)))
            val other = log.recordTake(take("lesson-2", t0.plusSeconds(60), emptyList(), requestId = 8))
            val later =
                log.recordTake(
                    PhotoLessonTake(
                        lessonId = "lesson-1",
                        requestId = 7,
                        takenAt = t0.plusSeconds(3600),
                        words = listOf(deselected.copy(practised = true, reserved = true)),
                    ),
                )

            assertEquals(listOf(first, other, later), log.takes())
        }

    @Test
    fun `the latest taking over of a lesson counts and comes with its words`() =
        runTest {
            assertEquals(null, log.latestTake("lesson-1"))
            log.recordTake(take("lesson-1", t0, listOf(deselected)))
            val other = log.recordTake(take("lesson-2", t0.plusSeconds(60), listOf(known), requestId = 8))
            val later = log.recordTake(take("lesson-1", t0.plusSeconds(3600), listOf(reserved, collectedAndOwn)))

            assertEquals(later, log.latestTake("lesson-1"))
            assertEquals(other, log.latestTake("lesson-2"))
            assertEquals(null, log.latestTake("lesson-3"))
        }

    @Test
    fun `answers belong to their lesson and stay out of the answer log of the training`() =
        runTest {
            val recognize =
                PhotoLessonAnswer(
                    "lesson-1",
                    0,
                    "es-000110",
                    PhotoExerciseKind.RECOGNIZE,
                    AnswerResult.CORRECT,
                    2_500,
                    t0,
                )
            val recall =
                PhotoLessonAnswer(
                    "lesson-1",
                    4,
                    null,
                    PhotoExerciseKind.RECALL,
                    AnswerResult.NEAR_MISS,
                    6_000,
                    t0.plusSeconds(20),
                )
            val sentence =
                PhotoLessonAnswer(
                    "lesson-2",
                    0,
                    "es-000400",
                    PhotoExerciseKind.SENTENCE,
                    AnswerResult.WRONG,
                    9_000,
                    t0.plusSeconds(40),
                )

            log.recordAnswer(recognize)
            log.recordAnswer(recall)
            log.recordAnswer(sentence)

            assertEquals(listOf(recognize, recall), log.answers("lesson-1"))
            assertEquals(listOf(sentence), log.answers("lesson-2"))
            assertEquals(emptyList<AnswerLogEntity>(), database.answerLogDao().latest(100))
        }
}
