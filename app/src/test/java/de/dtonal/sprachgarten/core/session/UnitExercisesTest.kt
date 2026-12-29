package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import de.dtonal.sprachgarten.core.learner.CheckedGapSentence
import de.dtonal.sprachgarten.core.learner.FormTask
import de.dtonal.sprachgarten.core.learner.GapSentenceDraft
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.learner.UnitAnswerGrader
import de.dtonal.sprachgarten.core.model.AiSentenceRef
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.SentenceSource
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.core.model.UnitType
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class UnitExercisesTest {
    private val unit = GrammarUnit("u", "es", "Agreement", UnitType.AGREEMENT, UnitLadder.AGREEMENT, "A1", 1)
    private val entry = LexiconEntry("w", EntryKind.WORD, "rojo", null, 1, meanings = listOf("red"))
    private val cells =
        listOf("rojo", "rojos", "roja", "rojas").mapIndexed {
            i,
            text,
            ->
            FormCell("c$i", text, setOf("u"))
        }
    private val exercises =
        UnitExercises(
            listOf(unit),
            mapOf("w" to entry),
            mapOf("w" to cells),
            setOf("w"),
            Random(1),
            SpanishLanguageModule,
        )

    @Test
    fun `puzzles accept moved names and ordinary sentence starts and interchangeable articles`() {
        val grader = UnitAnswerGrader(LadderRules.DEFAULT)

        fun checkOrder(
            original: String,
            alternative: String,
            expected: String,
            given: String,
        ) {
            val example = sentence(original).copy(alternativeOrders = listOf(alternative))
            val puzzle = checkNotNull(example.puzzle(SpanishLanguageModule, false, Random(1)))
            assertEquals(expected.split(' '), puzzle.orders.first())
            assertEquals(AnswerResult.CORRECT, grader.gradePuzzle(puzzle.orders, given.split(' ')).result)
        }

        checkOrder("¿Marta es de Bilbao?", "¿Es Marta de Bilbao?", "Marta es de Bilbao", "es Marta de Bilbao")
        checkOrder("¿Inés es de Bilbao?", "¿Es Inés de Bilbao?", "Inés es de Bilbao", "es Inés de Bilbao")
        checkOrder("Nadie habla en clase.", "En clase nadie habla.", "nadie habla en clase", "en clase nadie habla")
        val door = checkNotNull(sentence("¿La puerta? La abro yo.").puzzle(SpanishLanguageModule, false, Random(1)))
        assertEquals(2, door.tiles.count { it == "la" })
        val swapped = door.orders.first().toMutableList()
        java.util.Collections.swap(swapped, 0, 2)
        assertEquals(AnswerResult.CORRECT, grader.gradePuzzle(door.orders, swapped).result)
    }

    @Test
    fun `tiles hide sentence boundaries and preserve accents and repeated words`() {
        assertEquals(
            listOf("Ana", "pregunta", "vienes", "a", "casa"),
            SpanishLanguageModule.sentenceTiles("Ana pregunta: «¿Vienes a casa?»"),
        )
        assertEquals(listOf("cómo", "está", "Ana"), SpanishLanguageModule.sentenceTiles("¿Cómo está Ana ?"))
        assertEquals(listOf("qué", "bien"), SpanishLanguageModule.sentenceTiles("¡ Qué bien…!"))
        val example =
            sentence("Hoy no trabajo aquí.").copy(
                wrongVariants = listOf("Hoy no no trabajo aquí."),
                alternativeOrders = listOf("No trabajo aquí hoy."),
            )
        repeat(50) {
            val puzzle = checkNotNull(example.puzzle(SpanishLanguageModule, true, Random(it)))
            assertEquals(2, puzzle.tiles.count { tile -> tile == "no" })
            assertEquals(listOf("no", "trabajo", "aquí", "hoy"), puzzle.orders.last())
        }
    }

    @Test
    fun `syntax mixes unit sentences and entry examples without a preferred source`() {
        val syntax = unit.copy(type = UnitType.SYNTAX, ladder = UnitLadder.SYNTAX)
        val example = ExampleSentence("El coche es [[rojo]].", "Example", units = setOf(unit.id))
        val word = entry.copy(examples = listOf(example))
        val pool = listOf(sentence("Hoy trabajo en casa."))
        val sources =
            (1..32).map { seed ->
                val picker =
                    UnitExercises(
                        listOf(syntax),
                        mapOf("w" to word),
                        emptyMap(),
                        emptySet(),
                        Random(seed),
                        SpanishLanguageModule,
                    )
                picker.select(syntax, setOf(unit.id), pool, emptyList(), 2..2, false).single().source
            }
        assertEquals(setOf(SentenceSource.UNIT_SENTENCE, SentenceSource.ENTRY_EXAMPLE), sources.toSet())
    }

    private fun sentence(text: String) = UnitSentence(text, "Example", setOf("u"))

    @Test
    fun `agreement check offers sentence choice short phrase and a different gap`() {
        val sentences =
            listOf(sentence("Unas flores [[rojas]]."), sentence("Un libro [[rojo]]."), sentence("Una casa [[roja]]."))
        val items = exercises.select(unit, emptySet(), sentences, emptyList(), 1..3, true)
        assertEquals(3, items.size)
        assertEquals(cells.map { it.form }.toSet(), items.first().options.toSet())
        assertTrue(items[1].phrase!!.endsWith("_____."))
        assertTrue(items[2].gap != items[0].gap)
        assertTrue(items.all { it.form.agreement && it.form.entry == entry })
    }

    @Test
    fun `shared endings do not imply a gender or mix up singular and plural`() {
        val shared = listOf("joven", "jóvenes", "joven", "jóvenes").mapIndexed { i, text -> cells[i].copy(form = text) }
        val word = entry.copy(lemma = "joven")
        val picker =
            UnitExercises(
                listOf(unit),
                mapOf("w" to word),
                mapOf("w" to shared),
                setOf("w"),
                language = SpanishLanguageModule,
            )
        val sentences = listOf(sentence("Mi madre es muy [[joven]]."))
        val item = picker.select(unit, setOf("u"), sentences, emptyList(), 2..2, false).single()
        assertEquals("madre es muy _____.", item.phrase)
        assertEquals("joven", item.form.expectedForm)
        assertEquals(null, item.form.expectedCell)
    }

    @Test
    fun `gap hints do not reveal any normalized accepted answer`() {
        val word = entry.copy(alternatives = listOf("colorado"))
        val picker =
            UnitExercises(
                listOf(unit),
                mapOf("w" to word),
                mapOf("w" to cells),
                setOf("w"),
                language = SpanishLanguageModule,
            )

        fun hint(
            text: String,
            others: List<String>,
            stage: Int,
        ): String? {
            val sentences = listOf(sentence(text).copy(otherForms = others))
            return picker
                .select(
                    unit,
                    setOf("u"),
                    sentences,
                    emptyList(),
                    stage..stage,
                    false,
                ).single()
                .lemmaHint(SpanishLanguageModule)
        }
        for (stage in 2..3) {
            assertEquals(null, hint("Un libro [[Rojo]].", emptyList(), stage))
            assertEquals(null, hint("Libros [[rojos]].", listOf(" COLORADO! "), stage))
            assertEquals("rojo", hint("Libros [[rojos]].", emptyList(), stage))
        }
    }

    @Test
    fun `contrast check excludes locked sentences and never reuses a failed item`() {
        val contrast = unit.copy(ladder = UnitLadder.CONTRAST, type = UnitType.FORM)
        val sentences =
            listOf(
                sentence("Hoy [[he hablado]].").copy(contrastForm = "hablé"),
                sentence("Ayer [[hablé]].").copy(contrastForm = "he hablado"),
                sentence("Ya [[hablé]].").copy(contrastForm = "he hablado", units = setOf("u", "locked")),
            )
        val items = exercises.select(contrast, emptySet(), sentences, emptyList(), 1..2, true)
        assertEquals(2, items.size)
        assertEquals(setOf("hablé", "he hablado"), items[0].options.toSet())
        assertTrue(items[1].options.isEmpty())
        assertEquals(setOf(0, 1), items.map { it.index }.toSet())
        exercises.remember(contrast, items.first())
        val next = exercises.select(contrast, setOf("u"), sentences, emptyList(), 1..1, false).single()
        assertEquals(items.last().index, next.index)
    }

    @Test
    fun `missing sentences fall back to typing while keeping the assessed stage`() {
        val form = unit.copy(ladder = UnitLadder.FORM, type = UnitType.FORM)
        val item = exercises.select(form, setOf("u"), emptyList(), emptyList(), 3..3, false).single()
        assertEquals(3, item.stage)
        assertTrue(item.options.isEmpty())
        assertEquals(null, item.sentence)
        assertTrue(exercises.select(form, emptySet(), emptyList(), emptyList(), 1..3, true).isEmpty())
    }

    @Test
    fun pooledAgreementGapIsUsedOnlyOnce() {
        val ref = AiSentenceRef("content", 42)
        val target = AiTarget(AiTargetKind.UNIT, unit.id)
        val draft = GapSentenceDraft(target, "Es [[rojo]].", "Es ist rot.", units = setOf(unit.id))
        val extra = mapOf(ref to CheckedGapSentence(draft, "w", "c0"))

        fun select() = exercises.select(unit, setOf("u"), emptyList(), emptyList(), 3..3, false, extra).single()
        val item = select()
        assertEquals(ref, item.aiSentence)
        assertEquals(null, item.index)
        assertEquals(SentenceSource.AI_SENTENCE, item.source)
        exercises.remember(unit, item)
        assertEquals(null, select().aiSentence)
    }

    @Test
    fun `a wrong form choice names both forms with their cells, a form of another word only as text`() {
        val grader = UnitAnswerGrader(LadderRules.DEFAULT)
        val hablar = LexiconEntry("h", EntryKind.WORD, "hablar", null, 1, meanings = listOf("sprechen"))
        val table = listOf(FormCell("pres.1sg", "hablo", setOf("u")), FormCell("indef.3sg", "habló", setOf("u")))
        val form = FormTask("habló", expectedCell = "indef.3sg", entry = hablar, wordCells = table)
        val item = UnitExercise(1, form, options = listOf("habló", "hablo", "es"))
        val language = SpanishLanguageModule

        val confused = grader.gradeFormChoice(form, "hablo")
        assertEquals(
            FormContrast(
                FormLabel("hablo", "hablar", "yo · Präsens"),
                FormLabel("habló", "hablar", "él / ella / usted · Indefinido"),
            ),
            item.formContrast("hablo", confused, language),
        )
        val other = grader.gradeFormChoice(form, "es")
        assertEquals(FormLabel("es"), item.formContrast("es", other, language)?.chosen)
        assertNull(item.formContrast("habló", grader.gradeFormChoice(form, "habló"), language))
        assertNull(item.copy(options = emptyList()).formContrast("hablo", confused, language))
    }
}
