package de.dtonal.sprachgarten.core.data.lexicon

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.UnitCard
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.core.model.UnitType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Grammar units, intro cards, sentences per unit and form tables (doc-11 G15.1, SG-57). */
@RunWith(RobolectricTestRunner::class)
internal class LexiconGrammarRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var database: LexiconDatabase
    private lateinit var repository: LexiconRepository

    @Before
    fun openLexicon() {
        val source =
            LexiconFile(context).build(
                name = "grammar-source.db",
                version = 1,
                entries = listOf(entryRow("es-000001", "hablar", rank = 1, pos = "verb", genders = "[]")),
                examples = listOf(exampleRow("es-000001", 0, "Yo [[hablo]].", units = """["$BASE","es.praes.ar"]""")),
                grammar =
                    GrammarRows(
                        // Inserted out of order: the position decides.
                        units =
                            listOf(
                                unitRow("es.kontrast", 4, ladder = "contrast", prerequisites = """["es.praes.ar"]"""),
                                unitRow(BASE, 1, type = "syntax"),
                                unitRow("es.praes.ar", 2, prerequisites = """["$BASE"]""", core = true),
                                unitRow("es.nomen.genus-artikel", 3, type = "agreement"),
                                unitRow("sv.satz.aussage", 1, type = "syntax"),
                            ),
                        deprecated = listOf(DeprecatedUnitEntity("es.alt", "es")),
                        cards =
                            listOf(
                                UnitCardEntity(
                                    "es.praes.ar",
                                    "Endung statt -ar.",
                                    """["yo","hablar"]""",
                                    """[["yo","hablo"],["tú","hablas"]]""",
                                ),
                                UnitCardEntity(BASE, "Subjekt darf fehlen.", "[]", "[]"),
                            ),
                        cardExamples =
                            listOf(
                                UnitCardExampleEntity(
                                    "es.praes.ar",
                                    1,
                                    "[[Trabajamos]] mucho.",
                                    "Wir arbeiten viel.",
                                    """["$BASE","es.praes.ar"]""",
                                ),
                                UnitCardExampleEntity(
                                    "es.praes.ar",
                                    0,
                                    "Hablo español.",
                                    "Ich spreche Spanisch.",
                                    """["$BASE","es.praes.ar"]""",
                                ),
                            ),
                        sentences =
                            listOf(
                                UnitSentenceEntity(
                                    unitId = "es.kontrast",
                                    position = 1,
                                    text = "Ayer [[cené]] con Pedro.",
                                    translation = "Gestern habe ich mit Pedro gegessen.",
                                    units = """["$BASE","es.kontrast"]""",
                                    otherForms = "[]",
                                    contrastForm = "he cenado",
                                    wrongVariants = "[]",
                                    altOrders = "[]",
                                ),
                                UnitSentenceEntity(
                                    unitId = "es.kontrast",
                                    position = 0,
                                    text = "Hoy he cenado.",
                                    translation = "Heute habe ich gegessen.",
                                    units = """["$BASE"]""",
                                    otherForms = """["he comido"]""",
                                    contrastForm = null,
                                    wrongVariants = """["Hoy cenado he."]""",
                                    altOrders = """["He cenado hoy."]""",
                                ),
                            ),
                        formCells =
                            listOf(
                                FormCellEntity("es-000001", "pres.1sg", "hablo", """["es.praes.ar"]"""),
                                FormCellEntity("es-000001", "indef.1pl", "hablamos", """["es.indef.regular"]"""),
                                FormCellEntity("es-000002", "sg", "casa", """["es.nomen.genus-artikel"]"""),
                            ),
                    ),
            )
        database = LexiconDatabase.open(context, "grammar-lexicon.db", "install-1", source)
        repository = RoomLexiconRepository(database, Dispatchers.Unconfined)
    }

    @After
    fun close() {
        database.close()
    }

    @Test
    fun `grammar units come in the order of the progression, per language`() =
        runTest {
            val units = repository.grammarUnits("es")

            assertEquals(listOf(BASE, "es.praes.ar", "es.nomen.genus-artikel", "es.kontrast"), units.map { it.id })
            assertEquals(
                GrammarUnit(
                    id = "es.kontrast",
                    language = "es",
                    name = "Einheit es.kontrast",
                    type = UnitType.FORM,
                    ladder = UnitLadder.CONTRAST,
                    level = "A1",
                    position = 4,
                    prerequisites = listOf("es.praes.ar"),
                ),
                units.last(),
            )
            assertEquals(UnitType.AGREEMENT, units[2].type)
            assertEquals(listOf("es.praes.ar"), units.filter { it.core }.map { it.id })
            assertEquals(UnitLadder.SYNTAX, units[0].ladder)
            assertEquals(listOf("sv.satz.aussage"), repository.grammarUnits("sv").map { it.id })
        }

    @Test
    fun `deprecated units are told apart from unknown ones`() =
        runTest {
            assertEquals(setOf("es.alt"), repository.deprecatedUnits(listOf("es.alt", "es.nada", BASE)))
        }

    @Test
    fun `an intro card has its table and its examples in order`() =
        runTest {
            assertEquals(
                UnitCard(
                    unitId = "es.praes.ar",
                    rule = "Endung statt -ar.",
                    tableHeader = listOf("yo", "hablar"),
                    tableRows = listOf(listOf("yo", "hablo"), listOf("tú", "hablas")),
                    examples =
                        listOf(
                            UnitSentence("Hablo español.", "Ich spreche Spanisch.", setOf(BASE, "es.praes.ar")),
                            UnitSentence("[[Trabajamos]] mucho.", "Wir arbeiten viel.", setOf(BASE, "es.praes.ar")),
                        ),
                ),
                repository.unitCard("es.praes.ar"),
            )
            assertEquals(UnitCard(BASE, "Subjekt darf fehlen."), repository.unitCard(BASE))
            assertNull(repository.unitCard("es.nada"))
        }

    @Test
    fun `sentences per unit keep their order and every field`() =
        runTest {
            assertEquals(
                listOf(
                    UnitSentence(
                        text = "Hoy he cenado.",
                        translation = "Heute habe ich gegessen.",
                        units = setOf(BASE),
                        otherForms = listOf("he comido"),
                        wrongVariants = listOf("Hoy cenado he."),
                        alternativeOrders = listOf("He cenado hoy."),
                    ),
                    UnitSentence(
                        text = "Ayer [[cené]] con Pedro.",
                        translation = "Gestern habe ich mit Pedro gegessen.",
                        units = setOf(BASE, "es.kontrast"),
                        contrastForm = "he cenado",
                    ),
                ),
                repository.unitSentences("es.kontrast"),
            )
            assertEquals(emptyList<UnitSentence>(), repository.unitSentences(BASE))
        }

    @Test
    fun `form tables are grouped by entry with cells ordered by name`() =
        runTest {
            assertEquals(
                mapOf(
                    "es-000001" to
                        listOf(
                            FormCell("indef.1pl", "hablamos", setOf("es.indef.regular")),
                            FormCell("pres.1sg", "hablo", setOf("es.praes.ar")),
                        ),
                ),
                repository.formTables(listOf("es-000001", "es-000009")),
            )
        }

    @Test
    fun `example sentences carry their units`() =
        runTest {
            assertEquals(
                listOf(ExampleSentence("Yo [[hablo]].", "Übersetzung", units = setOf(BASE, "es.praes.ar"))),
                repository.entry("es-000001")!!.examples,
            )
        }

    private companion object {
        const val BASE = "es.satz.aussage"
    }
}
