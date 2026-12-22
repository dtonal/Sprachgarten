package de.dtonal.sprachgarten.core.data.content

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import de.dtonal.sprachgarten.core.learner.CheckedGapSentence
import de.dtonal.sprachgarten.core.learner.GapSentenceDraft
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.w3c.dom.Element
import java.io.File
import java.time.Instant
import javax.xml.parsers.DocumentBuilderFactory

/** The content database as a cache (doc-12 I12): sentence pool, no backup, rebuilt on changes. */
@RunWith(RobolectricTestRunner::class)
internal class ContentDatabaseTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val opened = mutableListOf<ContentDatabase>()

    private val casa = AiTarget(AiTargetKind.ENTRY, "es-000110")
    private val indef = AiTarget(AiTargetKind.UNIT, "es.indef.regular")
    private val createdAt = Instant.parse("2026-12-22T10:00:00Z")

    private fun open() = ContentDatabase.open(context).also { opened += it }

    @After
    fun close() {
        opened.forEach { it.close() }
        context.deleteDatabase(ContentDatabase.FILE_NAME)
    }

    private fun checked(
        target: AiTarget,
        text: String,
    ) = CheckedGapSentence(
        GapSentenceDraft(
            target = target,
            text = text,
            translation = "Übersetzung",
            otherForms = listOf("hablamos"),
            contrastForm = null,
            units = setOf("es.satz.aussage", "es.indef.regular"),
            names = listOf("Ana"),
        ),
        entryId = "es-000101",
        cell = "indef.1sg",
    )

    @Test
    fun `stored sentences come back with ids, counts and their request`() =
        runBlocking {
            val pool = RoomSentencePoolRepository(open())

            val added =
                pool.add(
                    "es",
                    listOf(checked(indef, "Ayer [[hablé]] con Ana."), checked(casa, "Mi [[casa]] es pequeña.")),
                    requestId = 7,
                    createdAt = createdAt,
                )
            pool.add("es", listOf(checked(indef, "Ana [[habló]] mucho.")), requestId = 8, createdAt = createdAt)

            assertEquals(mapOf(indef to 2, casa to 1), pool.counts("es"))
            assertEquals(emptyMap<AiTarget, Int>(), pool.counts("sv"))
            val stored = pool.sentences(listOf(indef)).getValue(indef)
            assertEquals(listOf("Ayer [[hablé]] con Ana.", "Ana [[habló]] mucho."), stored.map { it.sentence.text })
            assertEquals(added.first(), stored.first())
            assertEquals(checked(indef, "Ayer [[hablé]] con Ana.").sentence, stored.first().sentence)
            assertEquals(7L, stored.first().requestId)
            assertEquals(createdAt, stored.first().createdAt)
            assertEquals(36, stored.first().id.length)
        }

    @Test
    fun `a deleted sentence is gone`() =
        runBlocking {
            val pool = RoomSentencePoolRepository(open())
            val added = pool.add("es", listOf(checked(casa, "Mi [[casa]] es pequeña.")), 1, createdAt)

            pool.delete(added.single().id)

            assertEquals(emptyMap<AiTarget, List<PooledGapSentence>>(), pool.sentences(listOf(casa)))
        }

    @Test
    fun `a file of a newer version is dropped and created again`() = assertRebuiltFrom(ContentDatabase.VERSION + 1)

    @Test
    fun `a file of an older version is dropped and created again`() = assertRebuiltFrom(ContentDatabase.VERSION - 1)

    private fun assertRebuiltFrom(version: Int) =
        runBlocking {
            val file = context.getDatabasePath(ContentDatabase.FILE_NAME)
            file.parentFile?.mkdirs()
            SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
                db.execSQL("CREATE TABLE gap_sentence (id TEXT PRIMARY KEY, old_column TEXT)")
                db.execSQL("INSERT INTO gap_sentence VALUES ('x', 'old')")
                db.version = version
            }

            val pool = RoomSentencePoolRepository(open())

            assertEquals(emptyMap<AiTarget, Int>(), pool.counts("es"))
            pool.add("es", listOf(checked(casa, "Mi [[casa]] es pequeña.")), 1, createdAt)
            assertEquals(mapOf(casa to 1), pool.counts("es"))
        }

    @Test
    fun `the backup rules leave the content database out`() {
        listOf("data_extraction_rules.xml", "backup_rules.xml").forEach { name ->
            val document =
                DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                    File("src/main/res/xml/$name"),
                )
            assertEquals("$name must not use exclude rules", 0, document.getElementsByTagName("exclude").length)
            val includes = document.getElementsByTagName("include")
            val paths = (0 until includes.length).map { (includes.item(it) as Element).getAttribute("path") }

            assertTrue("$name includes nothing", paths.isNotEmpty())
            assertTrue("$name includes the content database", paths.none { it.startsWith("content") })
        }
    }
}
