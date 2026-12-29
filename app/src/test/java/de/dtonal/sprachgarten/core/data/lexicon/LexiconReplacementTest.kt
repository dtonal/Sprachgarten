package de.dtonal.sprachgarten.core.data.lexicon

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.data.learner.LearnerDatabase
import de.dtonal.sprachgarten.core.data.learner.RoomLearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.answer
import de.dtonal.sprachgarten.core.data.learner.progress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import java.util.concurrent.Callable

/**
 * A new lexicon version arrives with an app update and replaces the installed one completely,
 * without touching the learner database (doc-3 E7).
 */
@RunWith(RobolectricTestRunner::class)
internal class LexiconReplacementTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val files = LexiconFile(context)

    private val version1: Callable<InputStream> by lazy {
        files.build(
            name = "asset-v1.db",
            version = 1,
            entries =
                listOf(
                    entryRow("es-000001", "video", rank = 900),
                    entryRow("es-000002", "carro", rank = 700),
                    entryRow("es-000003", "banco", rank = 500),
                ),
            examples = listOf(exampleRow("es-000003", 0, "El [[banco]] está cerrado.")),
        )
    }

    private val version2: Callable<InputStream> by lazy {
        files.build(
            name = "asset-v2.db",
            version = 2,
            entries =
                listOf(
                    // Corrected spelling keeps the id (doc-7 F4 rule 2).
                    entryRow("es-000001", "vídeo", rank = 850, alternatives = """["video"]"""),
                    entryRow("es-000004", "coche", rank = 300),
                ),
            // es-000002 is deprecated, es-000003 is missing.
            deprecated = listOf(DeprecatedEntryEntity("es-000002", "es", replacedBy = "es-000004")),
        )
    }

    @Test
    fun `first open copies the asset`() =
        runTest {
            val database = open("install-1", version1)
            val repository = RoomLexiconRepository(database, Dispatchers.Unconfined)

            assertEquals(1, repository.version())
            assertEquals(listOf("es-000003", "es-000002", "es-000001"), repository.entriesByRank("es").map { it.id })
            database.close()
        }

    @Test
    fun `without an app update the installed copy stays, as Room copies an asset only once`() =
        runTest {
            assertEquals(1, install("install-1", version1))

            val database = open("install-1", version2)

            assertEquals(1, RoomLexiconRepository(database, Dispatchers.Unconfined).version())
            database.close()
        }

    @Test
    fun `after an app update the new version replaces the old one completely`() =
        runTest {
            assertEquals(1, install("install-1", version1))

            val database = open("install-2", version2)
            val repository = RoomLexiconRepository(database, Dispatchers.Unconfined)

            assertEquals(2, repository.version())
            assertEquals(listOf("es-000004", "es-000001"), repository.entriesByRank("es").map { it.id })
            val video = repository.entry("es-000001")!!
            assertEquals("vídeo", video.lemma)
            assertEquals(850, video.rank)
            assertEquals(listOf("video"), video.alternatives)
            assertEquals(mapOf("es-000002" to "es-000004"), repository.deprecated(listOf("es-000002", "es-000003")))
            // Nothing of version 1 is left, examples of removed entries included.
            val leftovers =
                database.openHelper.readableDatabase
                    .query("SELECT COUNT(*) FROM example")
                    .use { cursor -> cursor.moveToFirst() && cursor.getInt(0) == 0 }
            assertTrue("Examples of version 1 are still there", leftovers)
            database.close()
        }

    @Test
    fun `replacing the lexicon leaves the learner database unchanged`() =
        runTest {
            val learner = LearnerDatabase.open(context)
            val learnerRepository = RoomLearningProgressRepository(learner, Dispatchers.Unconfined)
            listOf("es-000001", "es-000002", "es-000003").forEach {
                learnerRepository.recordAnswer(progress(it), answer(it))
            }
            val progressBefore = learnerRepository.allProgress()
            learner.close()
            assertEquals(1, install("install-1", version1))
            val learnerFilesBefore = learnerFileDigests()

            assertEquals(2, install("install-2", version2))

            assertEquals(learnerFilesBefore.keys, learnerFileDigests().keys)
            learnerFilesBefore.forEach { (name, digest) ->
                assertArrayEquals("$name changed", digest, learnerFileDigests().getValue(name))
            }
            val reopened = LearnerDatabase.open(context)
            assertEquals(progressBefore, RoomLearningProgressRepository(reopened, Dispatchers.Unconfined).allProgress())
            reopened.close()
        }

    @Test
    fun `progress for deprecated and missing entries is skipped, not deleted`() =
        runTest {
            val learner = LearnerDatabase.open(context)
            val learnerRepository = RoomLearningProgressRepository(learner, Dispatchers.Unconfined)
            listOf("es-000001", "es-000002", "es-000003").forEach {
                learnerRepository.recordAnswer(progress(it), answer(it))
            }
            assertEquals(1, install("install-1", version1))

            val database = open("install-2", version2)
            val learnedIds = learnerRepository.allProgress().map { it.entryId }
            val trainable = RoomLexiconRepository(database, Dispatchers.Unconfined).entries(learnedIds)

            assertEquals(setOf("es-000001"), trainable.keys)
            assertEquals(
                listOf("es-000001", "es-000002", "es-000003"),
                learnerRepository.allProgress().map { it.entryId }.sorted(),
            )
            database.close()
            learner.close()
        }

    @Test
    fun `the installer replaces nothing for the same installation and records a new one`() {
        val file = File(context.getDatabasePath("installer-test.db").path)
        val installer = LexiconInstaller(file)
        assertFalse("No copy yet, nothing to replace", installer.prepare("a"))
        file.writeText("copy")

        assertFalse(installer.prepare("a"))
        assertTrue(file.exists())
        assertTrue(installer.prepare("b"))
        assertFalse(file.exists())
    }

    private fun open(
        installation: String,
        source: Callable<InputStream>,
    ) = LexiconDatabase.open(context, LEXICON_FILE, installation, source)

    /** Opens the lexicon as the app would and reads from it: Room copies the asset only on first access. */
    private suspend fun install(
        installation: String,
        source: Callable<InputStream>,
    ): Int {
        val database = open(installation, source)
        val version = RoomLexiconRepository(database, Dispatchers.Unconfined).version()
        database.close()
        return version
    }

    /** Digest of every file that belongs to the learner database. */
    private fun learnerFileDigests(): Map<String, ByteArray> {
        val databaseDir = context.getDatabasePath(LearnerDatabase.FILE_NAME).parentFile!!
        return databaseDir
            .listFiles { file -> file.name.startsWith(LearnerDatabase.FILE_NAME) }
            .orEmpty()
            .associate { it.name to MessageDigest.getInstance("SHA-256").digest(it.readBytes()) }
            .also { assertTrue("Learner database file missing", LearnerDatabase.FILE_NAME in it) }
    }

    private companion object {
        const val LEXICON_FILE = "lexicon-replacement-test.db"
    }
}
