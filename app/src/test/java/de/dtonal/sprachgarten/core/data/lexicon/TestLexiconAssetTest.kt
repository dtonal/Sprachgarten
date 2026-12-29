package de.dtonal.sprachgarten.core.data.lexicon

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.learner.SentenceVisibility
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconSource
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.UnitLadder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
        repository = RoomLexiconRepository(database, Dispatchers.Unconfined)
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
    fun `without an unlocked unit no Spanish sentence is visible, once its units are unlocked it is`() =
        runTest {
            // doc-11 G11.2, G16.2: right after the update no unit is unlocked.
            val units = repository.grammarUnits("es")
            val sentences = repository.entriesByRank("es").flatMap { it.examples }
            val nothingUnlocked = SentenceVisibility(units, emptySet())
            val allUnlocked = SentenceVisibility(units, units.map { it.id }.toSet())

            assertTrue(sentences.isNotEmpty())
            assertFalse(sentences.any { nothingUnlocked.isVisible(it.units) })
            assertTrue(sentences.any { allUnlocked.isVisible(it.units) })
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
                    ExampleSentence(
                        "Ayer [[hablé]] con mi madre.",
                        "Gestern habe ich mit meiner Mutter gesprochen.",
                        units = setOf("es.satz.aussage", "es.indef.regular", "es.det.possessiv"),
                    ),
                    ExampleSentence(
                        "Mañana [[hablo]] con el jefe.",
                        "Morgen spreche ich mit dem Chef.",
                        listOf("hablaré"),
                        setOf("es.satz.aussage", "es.praes.ar", "es.nomen.genus-artikel"),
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
    fun `only grammar units with a reviewed card are in the file, with card, sentences and forms`() =
        runTest {
            // The test grammar file has the draft card es.verb.ser, which stays out (doc-7 F10, P15).
            assertEquals(
                listOf("es.satz.aussage", "es.nomen.genus-artikel", "es.praes.ar", "es.indef.perf-kontrast"),
                repository.grammarUnits("es").map { it.id },
            )
            assertEquals(
                listOf(UnitLadder.SYNTAX, UnitLadder.AGREEMENT, UnitLadder.FORM, UnitLadder.CONTRAST),
                repository.grammarUnits("es").map { it.ladder },
            )
            // Core units come from the catalog (coreUnits, doc-11 G10.3); es.verb.ser has a draft card.
            assertEquals(listOf("es.praes.ar"), repository.grammarUnits("es").filter { it.core }.map { it.id })
            assertEquals(emptyList<GrammarUnit>(), repository.grammarUnits("sv"))
            assertNull(repository.unitCard("es.verb.ser"))

            val card = repository.unitCard("es.praes.ar")!!
            assertEquals(listOf("Person", "Endung", "hablar"), card.tableHeader)
            assertEquals(6, card.tableRows.size)
            assertEquals(2, card.examples.size)

            val contrast = repository.unitSentences("es.indef.perf-kontrast")
            assertEquals(
                listOf("he cenado", "trabajé", "hablé", "he hablado", "comí", "he comido"),
                contrast.map { it.contrastForm },
            )
            val syntax = repository.unitSentences("es.satz.aussage")
            assertEquals(listOf("Yo cocino hoy.", "Hoy yo cocino."), syntax[1].alternativeOrders)

            // The build generates the tables from inflection (SG-58); raw entries get none.
            val forms = repository.formTables(listOf("es-000001", "es-000009"))
            assertEquals(setOf("es-000001"), forms.keys)
            assertEquals(
                FormCell("indef.1sg", "hablé", setOf("es.indef.regular")),
                forms.getValue("es-000001").single { it.cell == "indef.1sg" },
            )
            assertEquals(
                FormCell("perf.3sg", "ha hablado", setOf("es.perf.regular")),
                forms.getValue("es-000001").single { it.cell == "perf.3sg" },
            )
        }

    @Test
    fun `swedish sentences have no units`() =
        runTest {
            val swedish = repository.entriesByRank("sv").flatMap { it.examples }

            assertTrue(swedish.isNotEmpty())
            assertTrue(swedish.all { it.units.isEmpty() })
        }

    @Test
    fun `sources are stored per language`() =
        runTest {
            // The Swedish test lexicon has no sources on purpose (SG-32: display without sources).
            assertEquals(
                listOf(
                    LexiconSource(
                        language = "es",
                        name = "Sprachgarten-Testlexikon",
                        license = "Apache-2.0",
                        url = null,
                        citation = "Selbst geschrieben für die Tests von Sprachgarten.",
                    ),
                ),
                repository.sources(),
            )
        }
}
