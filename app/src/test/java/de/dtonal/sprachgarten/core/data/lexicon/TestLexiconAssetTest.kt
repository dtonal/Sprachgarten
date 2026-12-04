package de.dtonal.sprachgarten.core.data.lexicon

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.FileInputStream

/**
 * The lexicon file built by the lexicon tool (SG-10.5) from the test lexicon opens in Room and
 * reads as the exchange format says (doc-3 E8). Room checks the schema identity of the file on
 * open, so a file that does not match the compiled schema fails here.
 *
 * Reads the file from the repo, not from the merged assets: local.properties may replace the
 * asset with the real lexicon (tools/lexicon/README.md).
 */
@RunWith(RobolectricTestRunner::class)
internal class TestLexiconAssetTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var database: LexiconDatabase
    private lateinit var repository: LexiconRepository

    @Before
    fun openAsset() {
        val asset = File("testlexicon-assets/${LexiconDatabase.ASSET_PATH}")
        assertTrue("Build it with tools/lexicon/build_db.py --test-lexicon: $asset", asset.isFile)
        database = LexiconDatabase.open(context, "test-lexicon-asset.db", "install-1") { FileInputStream(asset) }
        repository = RoomLexiconRepository(database)
    }

    @After
    fun close() {
        database.close()
    }

    @Test
    fun `the file has a lexicon version and the schema version of the app`() =
        runTest {
            assertTrue(repository.version() >= 1)
            assertEquals(LexiconDatabase.VERSION, database.openHelper.readableDatabase.version)
        }

    @Test
    fun `only enriched entries of both languages are in the file`() =
        runTest {
            val spanish = repository.entriesByRank("es").map { it.id }
            val swedish = repository.entriesByRank("sv").map { it.id }

            assertEquals(26, spanish.size)
            assertEquals(15, swedish.size)
            // Raw entries (doc-7 F3) are left out, deprecated ones are kept as id only.
            assertTrue("es-000009" !in spanish && "sv-000006" !in swedish)
            assertEquals(
                mapOf("es-000010" to "es-000004", "sv-000007" to "sv-000005"),
                repository.deprecated(listOf("es-000009", "es-000010", "sv-000006", "sv-000007")),
            )
        }

    @Test
    fun `entries keep every field of the exchange format`() =
        runTest {
            val agua = repository.entry("es-000002")!!
            assertEquals(EntryKind.WORD, agua.kind)
            assertEquals(PartOfSpeech.NOUN, agua.partOfSpeech)
            assertEquals(listOf(Gender.FEMININE), agua.genders)
            assertEquals(listOf("el", "un"), agua.articles)
            assertEquals(listOf("essen-trinken"), agua.tags)
            assertEquals("A1", agua.level)

            val hablar = repository.entry("es-000001")!!
            assertEquals(
                listOf(
                    ExampleSentence("Ayer [[hablé]] con mi madre.", "Gestern habe ich mit meiner Mutter gesprochen."),
                    ExampleSentence(
                        "Mañana [[hablo]] con el jefe.",
                        "Morgen spreche ich mit dem Chef.",
                        listOf("hablaré"),
                    ),
                ),
                hablar.examples,
            )

            val coche = repository.entry("es-000004")!!
            assertEquals(setOf("es-000005"), coche.synonyms)
            assertEquals("In Lateinamerika meist: el carro", coche.usageNote)
            assertEquals(listOf("video"), repository.entry("es-000006")!!.alternatives)
            assertEquals("dauerhaft, Eigenschaft", repository.entry("es-000011")!!.hint)

            val greeting = repository.entry("sv-000004")!!
            assertEquals(EntryKind.PHRASE, greeting.kind)
            assertEquals(null, greeting.partOfSpeech)
            assertEquals(emptyList<ExampleSentence>(), greeting.examples)
            assertEquals(listOf(Gender.NEUTER), repository.entry("sv-000002")!!.genders)
        }

    @Test
    fun `sources are stored per language`() {
        val sources =
            database.openHelper.readableDatabase
                .query("SELECT language, position, name, license FROM lexicon_source ORDER BY language, position")
                .use { cursor ->
                    buildList {
                        while (cursor.moveToNext()) {
                            add(List(cursor.columnCount) { cursor.getString(it) })
                        }
                    }
                }

        // The Swedish test lexicon has no sources on purpose (SG-32: display without sources).
        assertEquals(listOf(listOf("es", "0", "Sprachgarten-Testlexikon", "Apache-2.0")), sources)
    }
}
