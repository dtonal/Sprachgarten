package de.dtonal.sprachgarten.core.data.learner

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.lemonappdev.konsist.api.Konsist
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingStatus
import de.dtonal.sprachgarten.core.learner.ReadingWordTarget
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.time.Instant

/**
 * Guards the learner database against losing learning progress (doc-3 E7): every exported schema
 * version must reach the current one through real migrations, and nothing may fall back to
 * recreating the database.
 *
 * Old databases are built from the schemas exported to `app/schemas/` (Room's own
 * MigrationTestHelper only reads them from APK assets, which JVM tests do not have). Opening such a
 * database with Room runs the migrations and validates the resulting tables against the current
 * entities; a missing migration or a mismatch makes Room throw.
 */
@RunWith(RobolectricTestRunner::class)
internal class LearnerDatabaseMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private val schemaDir = File("schemas/${LearnerDatabase::class.java.name}")

    private val exportedVersions: List<Int> =
        schemaDir
            .listFiles { file -> file.extension == "json" }
            .orEmpty()
            .map { it.nameWithoutExtension.toInt() }
            .sorted()

    @Test
    fun `a schema is exported for every version up to the current one`() {
        assertEquals(
            "Commit the exported schemas in $schemaDir",
            (1..LearnerDatabase.VERSION).toList(),
            exportedVersions,
        )
    }

    @Test
    fun `there is exactly one migration for each step to the current version`() {
        val steps = LearnerDatabase.MIGRATIONS.map { it.startVersion to it.endVersion }
        val expected = (1 until LearnerDatabase.VERSION).map { it to it + 1 }

        assertEquals(expected, steps)
    }

    @Test
    fun `every exported version opens as the current schema and keeps its data`() {
        exportedVersions.forEach { version ->
            val name = "learner-v$version.db"
            createFromSchema(name, version)
            insertMarkerAnswer(name)

            val database = openWithRoom(name)
            // Columns added later (listening_mode, SG-51; unit columns, SG-61) are null for answers logged before.
            val markerKept =
                database.openHelper.writableDatabase
                    .query(
                        "SELECT COUNT(*) FROM answer_log WHERE entry_id = '$MARKER_ENTRY' AND listening_mode IS NULL " +
                            "AND unit_id IS NULL AND exercise_kind IS NULL AND sentence_source IS NULL " +
                            "AND expected_cell IS NULL AND given_cell IS NULL",
                    ).use { cursor -> cursor.moveToFirst() && cursor.getInt(0) == 1 }
            val markerProgressKept =
                database.openHelper.writableDatabase
                    .query("SELECT COUNT(*) FROM entry_progress WHERE entry_id = '$MARKER_ENTRY' AND stage = 4")
                    .use { cursor -> cursor.moveToFirst() && cursor.getInt(0) == 1 }
            database.close()

            assertTrue("Answers from schema version $version are lost", markerKept)
            // doc-11 G16.3: the stored stage stays as it is, even for a verb whose final stage is now 3.
            assertTrue("Progress from schema version $version is lost or changed", markerProgressKept)
        }
    }

    @Test
    fun `version 9 keeps its request log and takes photo details afterwards`() =
        runTest {
            val name = "learner-v9-photo.db"
            createFromSchema(name, 9)
            val path = context.getDatabasePath(name).path
            SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
                db.execSQL(
                    """
                    INSERT INTO ai_request (id, requested_at, kind, occasion, language, model, effort, prompt_version,
                        format_version, input_tokens, output_tokens, duration_millis, outcome, delivered, accepted)
                    VALUES (1, 0, 'STORY', 'ON_DEMAND', 'es', 'fake', 'none', 1, 1, 100, 50, 900, 'SUCCESS', 1, 1)
                    """.trimIndent(),
                )
            }

            val database = openWithRoom(name)
            val requests = RoomAiRequestLogRepository(database)
            val old = requests.since(Instant.EPOCH).single()
            val photo =
                requests.record(
                    old.copy(
                        id = 0,
                        kind = AiRequestKind.PHOTO_LESSON,
                        photo = AiPhotoRequestDetails(status = null),
                    ),
                )
            val lessons = RoomPhotoLessonLogRepository(database)
            val take =
                lessons.recordTake(
                    PhotoLessonTake(
                        lessonId = "lesson-1",
                        requestId = photo.id,
                        takenAt = Instant.EPOCH,
                        words = emptyList(),
                    ),
                )
            val stored = requests.since(Instant.EPOCH)
            val takes = lessons.takes()
            database.close()

            assertEquals(AiRequestKind.STORY, old.kind)
            assertEquals(null, old.photo)
            assertEquals(listOf(old, photo), stored)
            assertEquals(listOf(take), takes)
        }

    @Test
    fun `version 10 keeps its photo log and takes the reading data of reading texts afterwards`() =
        runTest {
            val name = "learner-v10-reading.db"
            createFromSchema(name, 10)
            val path = context.getDatabasePath(name).path
            SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
                db.execSQL(
                    """
                    INSERT INTO ai_request (id, requested_at, kind, occasion, language, model, effort, prompt_version,
                        format_version, input_tokens, output_tokens, duration_millis, outcome, delivered, accepted)
                    VALUES (1, 0, 'PHOTO_LESSON', 'ON_DEMAND', 'es', 'fake', 'none', 1, 1, 100, 50, 900, 'SUCCESS', 1, 1)
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    INSERT INTO ai_photo_request (request_id, status, words_from_text, words_from_image, texts,
                        sentences, sentences_from_photo, found_in_lexicon, found_own_words, ambiguous, not_found,
                        accepted_sentences)
                    VALUES (1, 'OK', 2, 1, 1, 3, 0, 2, 0, 0, 1, 3)
                    """.trimIndent(),
                )
                db.execSQL(
                    "INSERT INTO ai_report (id, reported_at, kind, content_id, request_id, content) " +
                        "VALUES (1, 0, 'PHOTO_LESSON', 'lesson-1', 1, '{}')",
                )
            }

            val database = openWithRoom(name)
            val requests = RoomAiRequestLogRepository(database)
            val old = requests.since(Instant.EPOCH).single()
            val reading =
                requests.record(
                    old.copy(
                        id = 0,
                        kind = AiRequestKind.TEXT_READING,
                        photo = null,
                        reading = AiReadingRequestDetails(source = ReadingSource.IMAGE, status = ReadingStatus.OK),
                    ),
                )
            val readings = RoomTextReadingLogRepository(database)
            val opened =
                readings.openReading(
                    TextReading(readingTextId = "reading-1", requestId = reading.id, openedAt = Instant.EPOCH),
                )
            val tap = TextReadingTap(opened.id, Instant.EPOCH, ReadingWordTarget.Glossary(2))
            readings.recordTap(tap)
            val reports = RoomReadingLogRepository(database)
            val report =
                reports.report(
                    AiReport(
                        reportedAt = Instant.EPOCH,
                        kind = AiReportKind.READING_TEXT,
                        contentId = "reading-1",
                        requestId = reading.id,
                        content = "{}",
                    ),
                )
            val stored = requests.since(Instant.EPOCH)
            val storedReports = reports.reports()
            val storedReadings = readings.readings()
            val storedTaps = readings.taps(opened.id)
            database.close()

            assertEquals(2, old.photo?.wordsFromText)
            assertEquals(null, old.reading)
            assertEquals(listOf(old, reading), stored)
            assertEquals(listOf(AiReportKind.PHOTO_LESSON, AiReportKind.READING_TEXT), storedReports.map { it.kind })
            assertEquals(report, storedReports.last())
            assertEquals(listOf(opened), storedReadings)
            assertEquals(listOf(tap), storedTaps)
        }

    @Test
    fun `version 12 keeps its openings as read without hearing first and takes listening afterwards`() =
        runTest {
            val name = "learner-v12-listening.db"
            createFromSchema(name, 12)
            val path = context.getDatabasePath(name).path
            SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
                db.execSQL(
                    "INSERT INTO story_reading (id, story_id, request_id, opened_at, active_millis, scrolled_to_end, " +
                        "translations_shown, read_alouds) VALUES (1, 'story-1', 1, 0, 5000, 1, 2, 3)",
                )
                db.execSQL(
                    "INSERT INTO text_reading (id, reading_text_id, request_id, opened_at, active_millis, " +
                        "scrolled_to_end, translations_shown, all_translations_shown, read_alouds) " +
                        "VALUES (1, 'reading-1', 2, 0, 7000, 0, 1, 1, 0)",
                )
            }

            val database = openWithRoom(name)
            val stories = RoomReadingLogRepository(database)
            val texts = RoomTextReadingLogRepository(database)
            val oldStory = stories.readings().single()
            val oldText = texts.readings().single()
            val heardStory =
                stories.openReading(
                    StoryReading(storyId = "story-2", requestId = 3, openedAt = Instant.EPOCH, listenedFirst = true),
                )
            stories.updateReading(heardStory.copy(revealedAfterSentences = 4))
            val heardText =
                texts.openReading(
                    TextReading(
                        readingTextId = "reading-2",
                        requestId = 4,
                        openedAt = Instant.EPOCH,
                        listenedFirst = true,
                    ),
                )
            val storedStories = stories.readings()
            val storedTexts = texts.readings()
            database.close()

            assertEquals(
                StoryReading(1, "story-1", 1, Instant.EPOCH, 5000, true, 2, 3, listenedFirst = false),
                oldStory,
            )
            assertEquals(null, oldStory.revealedAfterSentences)
            assertEquals(false, oldText.listenedFirst)
            assertEquals(null, oldText.revealedAfterSentences)
            assertEquals(7000L, oldText.activeMillis)
            assertEquals(listOf(oldStory, heardStory.copy(revealedAfterSentences = 4)), storedStories)
            assertEquals(listOf(oldText, heardText), storedTexts)
        }

    @Test
    fun `no production code allows a destructive migration`() {
        // Only the content database is a cache that may be rebuilt empty (doc-12 I12).
        val offenders =
            Konsist
                .scopeFromProduction()
                .files
                .filter { it.text.contains("fallbackToDestructiveMigration") }
                .filterNot { it.path.replace('\\', '/').endsWith("/core/data/content/ContentDatabase.kt") }
                .map { it.path }

        assertTrue("Destructive migration is not allowed (doc-3 E7): $offenders", offenders.isEmpty())
    }

    /** Creates database [name] exactly as Room would at [version], from the exported schema. */
    private fun createFromSchema(
        name: String,
        version: Int,
    ) {
        val schema = JSONObject(File(schemaDir, "$version.json").readText()).getJSONObject("database")
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        file.delete()
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            val entities = schema.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                val table = entity.getString("tableName")
                db.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
                val indices = entity.optJSONArray("indices") ?: continue
                for (j in 0 until indices.length()) {
                    db.execSQL(indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table))
                }
            }
            val setupQueries = schema.getJSONArray("setupQueries")
            for (i in 0 until setupQueries.length()) {
                db.execSQL(setupQueries.getString(i))
            }
            db.version = version
        }
    }

    /**
     * Inserts one answer and one progress on stage 4 with the columns of schema version 1. A migration may add columns (with
     * defaults) but must keep these, so the insert stays valid for every later version.
     */
    private fun insertMarkerAnswer(name: String) {
        SQLiteDatabase.openDatabase(context.getDatabasePath(name).path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
            db.execSQL(
                """
                INSERT INTO answer_log (entry_id, session_id, answered_at, exercise_stage, sentence_index, input,
                    result, near_miss_categories, response_time_millis, rating, stage_before, stage_after,
                    stability_after, rules_version, occasion, new_word_contact)
                VALUES ('$MARKER_ENTRY', NULL, 0, 1, NULL, '', 'CORRECT', '', 0, 'GOOD', NULL, 2, 1.0, 1, 'NEW_WORD', 1)
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT INTO entry_progress (entry_id, stage, status, fsrs_state, fsrs_step, stability, difficulty,
                    due_at, last_review_at)
                VALUES ('$MARKER_ENTRY', 4, 'MASTERED', 'REVIEW', NULL, 30.0, 5.0, 0, 0)
                """.trimIndent(),
            )
        }
    }

    private fun openWithRoom(name: String): LearnerDatabase {
        val database =
            Room
                .databaseBuilder(context, LearnerDatabase::class.java, name)
                .addMigrations(*LearnerDatabase.MIGRATIONS.toTypedArray())
                .allowMainThreadQueries()
                .build()
        // Opening runs the migrations and Room's schema validation.
        database.openHelper.writableDatabase
        return database
    }

    private companion object {
        const val MARKER_ENTRY = "es-999999"
    }
}
