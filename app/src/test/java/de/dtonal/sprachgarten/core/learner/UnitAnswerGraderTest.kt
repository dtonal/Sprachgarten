package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerCategory.AGREEMENT_CONFUSION
import de.dtonal.sprachgarten.core.model.AnswerCategory.DIACRITIC
import de.dtonal.sprachgarten.core.model.AnswerCategory.DISTRACTOR_TILE
import de.dtonal.sprachgarten.core.model.AnswerCategory.FORM_CONFUSION
import de.dtonal.sprachgarten.core.model.AnswerCategory.LEMMA_INSTEAD_OF_FORM
import de.dtonal.sprachgarten.core.model.AnswerCategory.TYPO
import de.dtonal.sprachgarten.core.model.AnswerCategory.WORD_ORDER
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UnitAnswerGraderTest {
    private val grader = UnitAnswerGrader(LadderRules.DEFAULT)
    private val es = AnswerLexicon(Es.all + Es.rojo, SpanishLanguageModule)

    private val hablarCells =
        listOf(
            FormCell("pres.1sg", "hablo", setOf("es.praes.ar")),
            FormCell("pres.3sg", "habla", setOf("es.praes.ar")),
            FormCell("pres.1pl", "hablamos", setOf("es.praes.ar")),
            FormCell("indef.1sg", "hablé", setOf("es.indef.ar")),
            FormCell("indef.3sg", "habló", setOf("es.indef.ar")),
            FormCell("indef.1pl", "hablamos", setOf("es.indef.ar")),
        )
    private val rojoCells =
        listOf(
            FormCell("m.sg", "rojo", setOf("es.adj.kongruenz")),
            FormCell("f.sg", "roja", setOf("es.adj.kongruenz")),
            FormCell("m.pl", "rojos", setOf("es.adj.kongruenz")),
            FormCell("f.pl", "rojas", setOf("es.adj.kongruenz")),
        )

    /** *hablar · yo · Indefinido* → *hablé* (doc-11 G9.1, form stage 2). */
    private val indef1sg = FormTask("hablé", expectedCell = "indef.1sg", entry = Es.hablar, wordCells = hablarCells)
    private val indef3sg = indef1sg.copy(expectedForm = "habló", expectedCell = "indef.3sg")

    private fun wrong(
        category: AnswerCategory,
        cell: String? = null,
    ) = Grade(AnswerResult.WRONG, setOf(category), cell)

    private fun nearMiss(vararg categories: AnswerCategory) = Grade(AnswerResult.NEAR_MISS, categories.toSet())

    // doc-11 G14.2

    @Test
    fun `step 1 the form of the cell or another fitting form is correct after normalization`() {
        assertEquals(Grade.CORRECT, grader.gradeTypedForm(indef1sg, " Hablé ", es))
        val inSentence =
            FormTask("hablé", otherForms = listOf("he hablado"), entry = Es.hablar, wordCells = hablarCells)
        assertEquals(Grade.CORRECT, grader.gradeTypedForm(inSentence, "he hablado", es))
    }

    @Test
    fun `step 2 another cell of the same word is a form confusion with the given cell`() {
        assertEquals(wrong(FORM_CONFUSION, "pres.1sg"), grader.gradeTypedForm(indef1sg, "hablo", es))
    }

    @Test
    fun `step 2 comes before the tolerance, so a tense marked by the accent is a form error`() {
        // hablo for habló differs only in the accent, but it is another cell (doc-11 G14.2 step 2).
        assertEquals(wrong(FORM_CONFUSION, "pres.1sg"), grader.gradeTypedForm(indef3sg, "hablo", es))
    }

    @Test
    fun `a form shared with the expected cell is correct, not a confusion`() {
        val indef1pl = indef1sg.copy(expectedForm = "hablamos", expectedCell = "indef.1pl")

        assertEquals(Grade.CORRECT, grader.gradeTypedForm(indef1pl, "hablamos", es))
    }

    @Test
    fun `agreement units name the confusion agreement`() {
        val task = FormTask("rojas", expectedCell = "f.pl", entry = Es.rojo, wordCells = rojoCells, agreement = true)

        assertEquals(wrong(AGREEMENT_CONFUSION, "f.sg"), grader.gradeTypedForm(task, "roja", es))
    }

    @Test
    fun `step 3 the lemma is wrong in a unit unless configured`() {
        assertEquals(wrong(LEMMA_INSTEAD_OF_FORM), grader.gradeTypedForm(indef1sg, "hablar", es))
        val lenient = UnitAnswerGrader(LadderRules(lemmaInsteadOfFormInUnitIsNearMiss = true))
        assertEquals(nearMiss(LEMMA_INSTEAD_OF_FORM), lenient.gradeTypedForm(indef1sg, "hablar", es))
    }

    @Test
    fun `step 3 a lemma that is a cell of the word is a form confusion`() {
        // rojo is lemma and the cell m.sg; step 2 comes first.
        val task = FormTask("rojas", expectedCell = "f.pl", entry = Es.rojo, wordCells = rojoCells, agreement = true)

        assertEquals(wrong(AGREEMENT_CONFUSION, "m.sg"), grader.gradeTypedForm(task, "rojo", es))
    }

    @Test
    fun `step 4 another entry is wrong without category`() {
        assertEquals(Grade.WRONG, grader.gradeTypedForm(indef1sg, "trabajar", es))
    }

    @Test
    fun `step 5 the tolerance gives a near miss`() {
        assertEquals(nearMiss(TYPO), grader.gradeTypedForm(indef3sg.copy(expectedForm = "hablamos"), "hablamso", es))
        assertEquals(nearMiss(DIACRITIC), grader.gradeTypedForm(indef1sg.copy(wordCells = emptyList()), "hable", es))
    }

    @Test
    fun `step 6 anything else and an empty answer are wrong`() {
        assertEquals(Grade.WRONG, grader.gradeTypedForm(indef1sg, "comí", es))
        assertEquals(Grade.WRONG, grader.gradeTypedForm(indef1sg, "  ", es))
    }

    @Test
    fun `without a word only the forms and the tolerance count`() {
        val sentence = FormTask("cené")

        assertEquals(Grade.CORRECT, grader.gradeTypedForm(sentence, "cené", es))
        assertEquals(nearMiss(DIACRITIC), grader.gradeTypedForm(sentence, "cene", es))
        assertEquals(Grade.WRONG, grader.gradeTypedForm(sentence, "casa", es))
    }

    @Test
    fun `the word given as a hint is never another entry`() {
        val homonym = word("es-000099", "hablo", PartOfSpeech.NOUN, listOf("Sprechweise"))
        val lexicon = AnswerLexicon(Es.all + homonym, SpanishLanguageModule)

        assertEquals(wrong(FORM_CONFUSION, "pres.1sg"), grader.gradeTypedForm(indef1sg, "hablo", lexicon))
    }

    // doc-11 G14.3

    @Test
    fun `a chosen form is correct or a confusion with the chosen cell`() {
        assertEquals(Grade.CORRECT, grader.gradeFormChoice(indef1sg, "hablé"))
        assertEquals(wrong(FORM_CONFUSION, "pres.3sg"), grader.gradeFormChoice(indef1sg, "habla"))
    }

    @Test
    fun `a chosen contrast form is a confusion without a cell`() {
        val contrast = FormTask("cené")

        assertEquals(wrong(FORM_CONFUSION), grader.gradeFormChoice(contrast, "he cenado"))
    }

    @Test
    fun `a chosen agreement form is an agreement confusion`() {
        val task = FormTask("rojas", expectedCell = "f.pl", wordCells = rojoCells, agreement = true)

        assertEquals(wrong(AGREEMENT_CONFUSION, "m.pl"), grader.gradeFormChoice(task, "rojos"))
    }

    @Test
    fun `a chosen sentence is correct or wrong without category`() {
        assertEquals(Grade.CORRECT, grader.gradeSentenceChoice("No hablo inglés.", "No hablo inglés."))
        assertEquals(Grade.WRONG, grader.gradeSentenceChoice("No hablo inglés.", "Hablo no inglés."))
    }

    private val noHablo = listOf("no", "hablo", "inglés.")

    @Test
    fun `a puzzle is correct in the order of the sentence or an allowed other order`() {
        val orders = listOf(listOf("hoy", "trabajo", "mucho."), listOf("trabajo", "mucho", "hoy."))

        assertEquals(Grade.CORRECT, grader.gradePuzzle(listOf(noHablo), noHablo))
        assertEquals(Grade.CORRECT, grader.gradePuzzle(orders, listOf("trabajo", "mucho", "hoy.")))
    }

    @Test
    fun `a puzzle in another order is a word order error`() {
        assertEquals(wrong(WORD_ORDER), grader.gradePuzzle(listOf(noHablo), listOf("hablo", "no", "inglés.")))
    }

    @Test
    fun `a puzzle with a distractor tile is a distractor error`() {
        assertEquals(
            wrong(DISTRACTOR_TILE),
            grader.gradePuzzle(listOf(noHablo), listOf("no", "hablo", "no", "inglés.")),
        )
        assertEquals(wrong(DISTRACTOR_TILE), grader.gradePuzzle(listOf(noHablo), listOf("no", "habla", "inglés.")))
    }

    @Test
    fun `missing tiles do not imply a word order error`() {
        val tiles = listOf("hoy", "voy", "a", "casa", "de", "Ana")
        assertEquals(Grade.WRONG, grader.gradePuzzle(listOf(tiles), tiles.take(3)))
        assertEquals(wrong(DISTRACTOR_TILE), grader.gradePuzzle(listOf(tiles), tiles.take(2) + "no"))
    }

    @Test
    fun `a puzzle needs a correct order`() {
        assertThrows(IllegalArgumentException::class.java) { grader.gradePuzzle(emptyList(), noHablo) }
    }
}
