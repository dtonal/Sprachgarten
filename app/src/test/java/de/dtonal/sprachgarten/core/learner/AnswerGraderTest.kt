package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerCategory.ARTICLE_MISSING
import de.dtonal.sprachgarten.core.model.AnswerCategory.ARTICLE_WRONG
import de.dtonal.sprachgarten.core.model.AnswerCategory.DIACRITIC
import de.dtonal.sprachgarten.core.model.AnswerCategory.LEMMA_INSTEAD_OF_FORM
import de.dtonal.sprachgarten.core.model.AnswerCategory.TYPO
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import de.dtonal.sprachgarten.lang.sv.SwedishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AnswerGraderTest {
    private val grader = AnswerGrader(LadderRules.DEFAULT)
    private val es = AnswerLexicon(Es.all, SpanishLanguageModule)
    private val sv = AnswerLexicon(Sv.all, SwedishLanguageModule)

    private fun nearMiss(vararg categories: AnswerCategory) = Grade(AnswerResult.NEAR_MISS, categories.toSet())

    @Test
    fun `categories belong to near misses and wrong answers only`() {
        Grade(AnswerResult.WRONG, setOf(AnswerCategory.WORD_ORDER))
        Grade(AnswerResult.WRONG, setOf(AnswerCategory.FORM_CONFUSION), "pres.1sg")
        assertThrows(IllegalArgumentException::class.java) { Grade(AnswerResult.NEAR_MISS) }
        assertThrows(IllegalArgumentException::class.java) { Grade(AnswerResult.CORRECT, setOf(TYPO)) }
        assertThrows(IllegalArgumentException::class.java) { Grade(AnswerResult.WRONG, setOf(TYPO), "pres.1sg") }
    }

    // Stages 1 and 2

    @Test
    fun `choice is correct only for the main meaning`() {
        assertEquals(Grade.CORRECT, grader.gradeChoice(Es.casa, "das Haus"))
        assertEquals(Grade.WRONG, grader.gradeChoice(Es.casa, "der Hund"))
    }

    // Stage 3: R6.1 normalization

    @Test
    fun `case, spaces and punctuation are no errors`() {
        assertEquals(Grade.CORRECT, grader.gradeRecall(Es.casa, "  La  Casa ", es))
        assertEquals(Grade.CORRECT, grader.gradeRecall(Es.queTal, "Qué tal", es))
    }

    @Test
    fun `missing accent in a phrase is a near miss`() {
        assertEquals(nearMiss(DIACRITIC), grader.gradeRecall(Es.queTal, "que tal", es))
    }

    // Stage 3: R7 articles and alternatives

    @Test
    fun `every accepted article for the gender is correct`() {
        listOf("la casa", "una casa").forEach { assertEquals(it, Grade.CORRECT, grader.gradeRecall(Es.casa, it, es)) }
        listOf("el estudiante", "la estudiante", "un estudiante").forEach {
            assertEquals(it, Grade.CORRECT, grader.gradeRecall(Es.estudiante, it, es))
        }
        assertEquals(Grade.CORRECT, grader.gradeRecall(Sv.hus, "ett hus", sv))
    }

    @Test
    fun `lexicon exceptions replace the articles of the gender`() {
        assertEquals(Grade.CORRECT, grader.gradeRecall(Es.agua, "el agua", es))
        assertEquals(nearMiss(ARTICLE_WRONG), grader.gradeRecall(Es.agua, "la agua", es))
    }

    @Test
    fun `missing or wrong article is a near miss`() {
        assertEquals(nearMiss(ARTICLE_MISSING), grader.gradeRecall(Es.casa, "casa", es))
        assertEquals(nearMiss(ARTICLE_WRONG), grader.gradeRecall(Es.casa, "el casa", es))
        assertEquals(nearMiss(ARTICLE_WRONG), grader.gradeRecall(Es.casa, "las casa", es))
        assertEquals(nearMiss(ARTICLE_WRONG), grader.gradeRecall(Sv.hus, "en hus", sv))
    }

    @Test
    fun `article is optional when configured`() {
        val lenient = AnswerGrader(LadderRules(articleRequired = false))

        assertEquals(Grade.CORRECT, lenient.gradeRecall(Es.casa, "casa", es))
        assertEquals(nearMiss(ARTICLE_WRONG), lenient.gradeRecall(Es.casa, "el casa", es))
    }

    @Test
    fun `deviations combine`() {
        assertEquals(nearMiss(DIACRITIC, ARTICLE_MISSING), grader.gradeRecall(Es.cafe, "cafe", es))
        assertEquals(nearMiss(TYPO, ARTICLE_WRONG), grader.gradeRecall(Es.perro, "la perrro", es))
    }

    @Test
    fun `alternative spellings are correct`() {
        assertEquals(Grade.CORRECT, grader.gradeRecall(Es.video, "el video", es))
        assertEquals(Grade.CORRECT, grader.gradeRecall(Es.video, "el vídeo", es))
    }

    // Stage 3: R6.3 tolerance

    @Test
    fun `missing accent is a near miss, not a typo`() {
        assertEquals(nearMiss(DIACRITIC), grader.gradeRecall(Es.cafe, "el cafe", es))
        assertEquals(nearMiss(DIACRITIC), grader.gradeRecall(Sv.far, "ett far", sv))
    }

    @Test
    fun `missing accent is wrong when configured`() {
        val strict = AnswerGrader(LadderRules(diacriticIsNearMiss = false))

        assertEquals(Grade.WRONG, strict.gradeRecall(Es.cafe, "el cafe", es))
    }

    @Test
    fun `typo tolerance grows with the length of the answer`() {
        assertEquals(nearMiss(TYPO), grader.gradeRecall(Es.trabajar, "trabjar", es))
        assertEquals(nearMiss(TYPO), grader.gradeRecall(Es.trabajar, "trabaajr", es))
        assertEquals(Grade.WRONG, grader.gradeRecall(Es.trabajar, "trbjar", es))
        // Up to 4 letters no typo is tolerated.
        assertEquals(Grade.WRONG, grader.gradeRecall(Es.casa, "la cas", es))
        assertEquals(nearMiss(TYPO), grader.gradeRecall(Es.tenerGanas, "tener gans de", es))
    }

    @Test
    fun `typo and accent error together log both categories`() {
        // "trabájr": the accent folds away, the missing letter is the only typo (distance 1).
        assertEquals(nearMiss(TYPO, DIACRITIC), grader.gradeRecall(Es.trabajar, "trabájr", es))
        assertEquals(nearMiss(TYPO, DIACRITIC), grader.gradeGap(Es.hablar, ayer, "hble", es))
    }

    @Test
    fun `typo with an accent error is wrong when accent errors are`() {
        val strict = AnswerGrader(LadderRules(diacriticIsNearMiss = false))

        assertEquals(Grade.WRONG, strict.gradeRecall(Es.trabajar, "trabájr", es))
        assertEquals(nearMiss(TYPO), strict.gradeRecall(Es.trabajar, "trabjar", es))
    }

    // Stage 3: R6.2 order

    @Test
    fun `another real word is wrong even if it is one letter away`() {
        assertEquals(Grade.WRONG, grader.gradeRecall(Es.perro, "el pero", es))
        assertEquals(Grade.WRONG, grader.gradeRecall(Es.pero, "perro", es))
        assertEquals(Grade.WRONG, grader.gradeRecall(Es.si, "si", es))
        assertEquals(Grade.WRONG, grader.gradeRecall(Sv.tack, "tak", sv))
    }

    @Test
    fun `a synonym entry is another matching word`() {
        assertEquals(Grade.OTHER_MATCHING_WORD, grader.gradeRecall(Es.coche, "el auto", es))
        assertEquals(Grade.OTHER_MATCHING_WORD, grader.gradeRecall(Es.coche, "auto", es))
    }

    // Stage 3: ambiguous German meanings (doc-4 R7.3, SG-23.1)

    private val tener =
        word("es-000015", "tener", PartOfSpeech.VERB, listOf("haben", "besitzen")).copy(hint = "Besitz")
    private val haber =
        word("es-000013", "haber", PartOfSpeech.VERB, listOf("haben", "es gibt")).copy(hint = "Hilfsverb")

    /** An own word as the training session sees it, without synonyms (E20). */
    private fun own(
        lemma: String,
        meanings: List<String>,
        hint: String? = null,
    ): LexiconEntry =
        PersonalWord(lemma, PartOfSpeech.VERB, meanings, hint = hint)
            .validated()
            .trainingEntry("personal:es:$lemma", null, emptyList(), emptySet())

    private fun lexicon(vararg entries: LexiconEntry) = AnswerLexicon(Es.all + entries, SpanishLanguageModule)

    @Test
    fun `distinguishing hints stay binding`() {
        val lexicon = lexicon(tener, haber)

        assertEquals(Grade.CORRECT, grader.gradeRecall(tener, "tener", lexicon))
        assertEquals(Grade.CORRECT, grader.gradeRecall(haber, "haber", lexicon))
        assertEquals(Grade.WRONG, grader.gradeRecall(tener, "haber", lexicon))
        assertEquals(Grade.WRONG, grader.gradeRecall(haber, "tener", lexicon))
    }

    @Test
    fun `an ambiguous meaning accepts the other fitting word in both directions with own words`() {
        val ownTener = own("tener", listOf("haben"))
        val ownHaber = own("haber", listOf("haben"))
        val lexicon = lexicon(ownTener, ownHaber)

        assertEquals(Grade.CORRECT, grader.gradeRecall(ownTener, "tener", lexicon))
        assertEquals(Grade.OTHER_MATCHING_WORD, grader.gradeRecall(ownTener, "haber", lexicon))
        assertEquals(Grade.CORRECT, grader.gradeRecall(ownHaber, "haber", lexicon))
        assertEquals(Grade.OTHER_MATCHING_WORD, grader.gradeRecall(ownHaber, "tener", lexicon))
    }

    @Test
    fun `a hint on one side only leaves the meaning ambiguous in a mixed vocabulary`() {
        val ownHaber = own("haber", listOf("haben"))
        val lexicon = lexicon(tener, ownHaber)

        assertEquals(Grade.OTHER_MATCHING_WORD, grader.gradeRecall(tener, "haber", lexicon))
        assertEquals(Grade.OTHER_MATCHING_WORD, grader.gradeRecall(ownHaber, "tener", lexicon))
        assertEquals(Grade.CORRECT, grader.gradeRecall(ownHaber, "haber", lexicon))
    }

    @Test
    fun `equal hints do not tell words apart`() {
        val ownHaber = own("haber", listOf("haben"), hint = "besitz")
        val lexicon = lexicon(tener, ownHaber)

        assertEquals(Grade.OTHER_MATCHING_WORD, grader.gradeRecall(tener, "haber", lexicon))
        assertEquals(Grade.OTHER_MATCHING_WORD, grader.gradeRecall(ownHaber, "tener", lexicon))
    }

    @Test
    fun `an own word fits if the asked meaning is one of its meanings`() {
        val poseer = own("poseer", listOf("besitzen"))
        val lexicon = lexicon(tener, haber, poseer)

        // tener has "besitzen" as a further meaning, so it fits the task of poseer.
        assertEquals(Grade.OTHER_MATCHING_WORD, grader.gradeRecall(poseer, "tener", lexicon))
        // poseer does not mean "haben", so it does not fit the task of tener.
        assertEquals(Grade.WRONG, grader.gradeRecall(tener, "poseer", lexicon))
    }

    @Test
    fun `unfitting answers stay wrong and gap sentences stay binding`() {
        val ownHaber = own("haber", listOf("haben"))
        val tenerGap =
            tener.copy(examples = listOf(ExampleSentence("Yo [[tengo]] un perro.", "Ich habe einen Hund.")))
        val lexicon = lexicon(tenerGap, ownHaber)

        assertEquals(Grade.WRONG, grader.gradeRecall(tenerGap, "hablar", lexicon))
        assertEquals(Grade.WRONG, grader.gradeRecall(ownHaber, "trabajar", lexicon))
        assertEquals(Grade.WRONG, grader.gradeGap(tenerGap, tenerGap.examples[0], "haber", lexicon))
    }

    @Test
    fun `empty and unrelated input is wrong`() {
        assertEquals(Grade.WRONG, grader.gradeRecall(Es.casa, "   ", es))
        assertEquals(Grade.WRONG, grader.gradeRecall(Es.casa, "¿?", es))
        assertEquals(Grade.WRONG, grader.gradeRecall(Es.casa, "la mesa", es))
    }

    @Test
    fun `optional att before a Swedish verb is ignored`() {
        assertEquals(Grade.CORRECT, grader.gradeRecall(Sv.prata, "att prata", sv))
        assertEquals(Grade.CORRECT, grader.gradeRecall(Sv.prata, "prata", sv))
    }

    @Test
    fun `phrases are checked without article`() {
        assertEquals(Grade.CORRECT, grader.gradeRecall(Sv.hurMarDu, "Hur mår du", sv))
        assertEquals(nearMiss(DIACRITIC), grader.gradeRecall(Sv.hurMarDu, "hur mar du", sv))
        assertEquals(Grade.CORRECT, grader.gradeRecall(Es.tenerGanas, "tener ganas de", es))
    }

    // Stage 4: R8.2

    private val ayer = Es.hablar.examples[0]
    private val manana = Es.hablar.examples[1]

    @Test
    fun `the form in the sentence is correct`() {
        assertEquals(Grade.CORRECT, grader.gradeGap(Es.hablar, ayer, "hablé", es))
        assertEquals(Grade.CORRECT, grader.gradeGap(Es.trabajar, Es.trabajar.examples[0], "Trabaja", es))
        assertEquals(Grade.CORRECT, grader.gradeGap(Es.tenerGanas, Es.tenerGanas.examples[0], "tengo ganas de", es))
    }

    @Test
    fun `other fitting forms are correct`() {
        assertEquals(Grade.CORRECT, grader.gradeGap(Es.hablar, manana, "hablaré", es))
    }

    @Test
    fun `form tolerance as in stage 3`() {
        assertEquals(nearMiss(DIACRITIC), grader.gradeGap(Es.hablar, ayer, "hable", es))
        assertEquals(nearMiss(TYPO), grader.gradeGap(Es.trabajar, Es.trabajar.examples[0], "trabja", es))
    }

    @Test
    fun `lemma instead of the form is a near miss`() {
        assertEquals(nearMiss(LEMMA_INSTEAD_OF_FORM), grader.gradeGap(Es.hablar, ayer, "hablar", es))
        assertEquals(
            nearMiss(LEMMA_INSTEAD_OF_FORM),
            grader.gradeGap(Es.tenerGanas, Es.tenerGanas.examples[0], "tener ganas de", es),
        )
    }

    @Test
    fun `a gap form equal to the lemma is no lemma instead of the form`() {
        val pero =
            Es.pero.copy(
                examples = listOf(ExampleSentence("Es caro, [[pero]] bonito.", "Es ist teuer, aber schön.")),
            )

        assertEquals(nearMiss(DIACRITIC), grader.gradeGap(pero, pero.examples[0], "péro", es))
    }

    @Test
    fun `lemma instead of the form is wrong when configured, with its category`() {
        val strict = AnswerGrader(LadderRules(lemmaInsteadOfFormIsNearMiss = false))

        assertEquals(
            Grade(AnswerResult.WRONG, setOf(LEMMA_INSTEAD_OF_FORM)),
            strict.gradeGap(Es.hablar, ayer, "hablar", es),
        )
    }

    // Stage 4: doc-11 G14.4

    private val hablarCells =
        listOf(
            FormCell("pres.1sg", "hablo", setOf("es.praes.ar")),
            FormCell("pres.1pl", "hablamos", setOf("es.praes.ar")),
            FormCell("indef.1sg", "hablé", setOf("es.indef.ar")),
            FormCell("indef.3sg", "habló", setOf("es.indef.ar")),
        )

    @Test
    fun `another form of the same word in the gap is a near miss`() {
        assertEquals(
            Grade(AnswerResult.NEAR_MISS, setOf(AnswerCategory.OTHER_FORM_OF_WORD), "pres.1pl"),
            grader.gradeGap(Es.hablar, ayer, "hablamos", es, hablarCells),
        )
        // Without the form table the same input is simply wrong.
        assertEquals(Grade.WRONG, grader.gradeGap(Es.hablar, ayer, "hablamos", es))
    }

    @Test
    fun `the expected form and its tolerance win over another cell`() {
        assertEquals(Grade.CORRECT, grader.gradeGap(Es.hablar, ayer, "hablé", es, hablarCells))
        // hable is no cell; it is hablé without the accent.
        assertEquals(nearMiss(DIACRITIC), grader.gradeGap(Es.hablar, ayer, "hable", es, hablarCells))
    }

    @Test
    fun `another form is wrong with its category when configured`() {
        val strict = AnswerGrader(LadderRules(otherFormOfWordIsNearMiss = false))

        assertEquals(
            Grade(AnswerResult.WRONG, setOf(AnswerCategory.OTHER_FORM_OF_WORD), "pres.1sg"),
            strict.gradeGap(Es.hablar, ayer, "hablo", es, hablarCells),
        )
    }

    @Test
    fun `a form of the word that is also another entry is no other entry`() {
        val homonym = word("es-000099", "hablo", PartOfSpeech.NOUN, listOf("Sprechweise"))
        val lexicon = AnswerLexicon(Es.all + homonym, SpanishLanguageModule)

        assertEquals(AnswerResult.NEAR_MISS, grader.gradeGap(Es.hablar, ayer, "hablo", lexicon, hablarCells).result)
    }

    @Test
    fun `synonyms and other words in the gap are wrong`() {
        assertEquals(Grade.WRONG, grader.gradeGap(Es.hablar, ayer, "trabajar", es))
        assertEquals(Grade.WRONG, grader.gradeGap(Es.hablar, ayer, "", es))
    }
}
