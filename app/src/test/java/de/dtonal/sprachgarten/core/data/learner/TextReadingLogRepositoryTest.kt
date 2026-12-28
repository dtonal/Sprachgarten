package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.learner.ReadingWordAction
import de.dtonal.sprachgarten.core.learner.ReadingWordTarget
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

/** Reading data of reading texts in the learner database (doc-15 T9.2). */
internal class TextReadingLogRepositoryTest : LearnerDatabaseTest() {
    private lateinit var log: TextReadingLogRepository
    private val t0 = Instant.parse("2026-12-28T10:00:00Z")

    @Before
    fun createRepository() {
        log = RoomTextReadingLogRepository(database)
    }

    private fun opening(
        readingTextId: String = "reading-1",
        openedAt: Instant = t0,
    ) = TextReading(readingTextId = readingTextId, requestId = 9, openedAt = openedAt)

    @Test
    fun `an opening is stored and its counts are brought up to date`() =
        runTest {
            val opened = log.openReading(opening())
            val later =
                opened.copy(
                    activeMillis = 95_000,
                    scrolledToEnd = true,
                    translationsShown = 4,
                    allTranslationsShown = true,
                    readAlouds = 2,
                )

            log.updateReading(later)

            assertTrue(opened.id > 0)
            assertEquals(listOf(later), log.readings())
        }

    @Test
    fun `openings are kept one by one, oldest first`() =
        runTest {
            val first = log.openReading(opening())
            val other = log.openReading(opening(readingTextId = "reading-2", openedAt = t0.plusSeconds(60)))
            val again = log.openReading(opening(openedAt = t0.plusSeconds(3600)))

            assertEquals(listOf(first, other, again), log.readings())
        }

    @Test
    fun `a tap keeps the entry, the glossary number or nothing, and belongs to its opening`() =
        runTest {
            val reading = log.openReading(opening())
            val other = log.openReading(opening(readingTextId = "reading-2"))
            val taps =
                listOf(
                    TextReadingTap(reading.id, t0, ReadingWordTarget.Entry("es-000110")),
                    TextReadingTap(reading.id, t0.plusSeconds(5), ReadingWordTarget.Entry("personal:es:2f1c")),
                    TextReadingTap(reading.id, t0.plusSeconds(9), ReadingWordTarget.Glossary(3)),
                    TextReadingTap(reading.id, t0.plusSeconds(12), ReadingWordTarget.None),
                )
            val otherTap = TextReadingTap(other.id, t0, ReadingWordTarget.Glossary(0))

            taps.forEach { log.recordTap(it) }
            log.recordTap(otherTap)

            assertEquals(taps, log.taps(reading.id))
            assertEquals(listOf(otherTap), log.taps(other.id))
        }

    @Test
    fun `every kind of action is stored with its target and origin, by reading text`() =
        runTest {
            val actions =
                listOf(
                    action(ReadingWordTarget.Entry("es-000110"), ReadingWordAction.RESERVE, fromSuggestions = true),
                    action(ReadingWordTarget.Entry("es-000110"), ReadingWordAction.WITHDRAW_RESERVATION),
                    action(ReadingWordTarget.Glossary(2), ReadingWordAction.COLLECT, fromSuggestions = true),
                    action(ReadingWordTarget.Glossary(2), ReadingWordAction.WITHDRAW_FINDING),
                    action(ReadingWordTarget.Entry("personal:es:2f1c"), ReadingWordAction.TAKE_OVER_AS_OWN),
                    action(ReadingWordTarget.None, ReadingWordAction.TAKE_OVER_AS_OWN),
                )
            val otherText = action(ReadingWordTarget.Entry("es-000200"), ReadingWordAction.RESERVE, "reading-2")

            actions.forEach { log.recordAction(it) }
            log.recordAction(otherText)

            assertEquals(ReadingWordAction.entries.toSet(), actions.map { it.action }.toSet())
            assertEquals(actions, log.actions("reading-1"))
            assertEquals(listOf(otherText), log.actions("reading-2"))
        }

    @Test
    fun `the reading data have no column for text, form or meaning`() {
        // doc-15 T5.6, T9.2: a reading text comes from outside, so only ids, numbers and counts are stored.
        val tables = listOf("text_reading", "text_reading_tap", "text_reading_action", "ai_reading_request")
        val forbidden = setOf("form", "text", "lemma", "meaning", "translation", "sentence_text")

        tables.forEach { table ->
            val columns =
                database.openHelper.readableDatabase.query("PRAGMA table_info(`$table`)").use { cursor ->
                    buildList {
                        while (cursor.moveToNext()) add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
                    }
                }
            assertTrue("Table $table is missing", columns.isNotEmpty())
            assertEquals("Columns of $table", emptySet<String>(), columns.toSet() intersect forbidden)
        }
    }

    private fun action(
        target: ReadingWordTarget,
        kind: ReadingWordAction,
        readingTextId: String = "reading-1",
        fromSuggestions: Boolean = false,
    ) = TextReadingAction(readingTextId, t0, target, kind, fromSuggestions)
}
