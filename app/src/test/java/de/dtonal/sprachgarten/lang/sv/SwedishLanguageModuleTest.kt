package de.dtonal.sprachgarten.lang.sv

import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.api.ArticleSplit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.util.Locale

class SwedishLanguageModuleTest {
    private val module = SwedishLanguageModule

    @Test
    fun `language tag and locale are Standard Swedish`() {
        assertEquals("sv-SE", module.languageTag)
        assertEquals(Locale.forLanguageTag("sv-SE"), module.locale)
    }

    @Test
    fun `offers the Swedish letters a German keyboard lacks`() {
        assertEquals(listOf("å", "ä", "ö", "é"), module.specialCharacters)
        module.specialCharacters.forEach { assertNotEquals(it, module.foldAccents(it)) }
    }

    @Test
    fun `folds Swedish letters and e acute`() {
        assertEquals("aaoe", module.foldAccents("åäöé"))
        assertEquals("AAOE", module.foldAccents("ÅÄÖÉ"))
        assertEquals("far", module.foldAccents("får"))
        assertEquals("ide", module.foldAccents("idé"))
    }

    @Test
    fun `does not fold letters of other languages`() {
        assertEquals("ñü", module.foldAccents("ñü"))
    }

    @Test
    fun `accepts the indefinite article for the gender`() {
        assertEquals(listOf("en"), module.acceptedArticles(listOf(Gender.COMMON)))
        assertEquals(listOf("ett"), module.acceptedArticles(listOf(Gender.NEUTER)))
        assertEquals(listOf("en", "ett"), module.acceptedArticles(listOf(Gender.COMMON, Gender.NEUTER)))
    }

    @Test
    fun `explicit articles from the lexicon replace the derived ones`() {
        assertEquals(listOf("ett"), module.acceptedArticles(listOf(Gender.COMMON), listOf("ett")))
        assertEquals("ett test", module.displayForm("test", PartOfSpeech.NOUN, listOf(Gender.COMMON), listOf("ett")))
    }

    @Test
    fun `ignores genders that Swedish does not have`() {
        assertEquals(emptyList<String>(), module.acceptedArticles(listOf(Gender.FEMININE)))
    }

    @Test
    fun `display form and speech text of nouns use the indefinite article`() {
        assertEquals("ett hus", module.displayForm("hus", PartOfSpeech.NOUN, listOf(Gender.NEUTER)))
        assertEquals("en bil", module.displayForm("bil", PartOfSpeech.NOUN, listOf(Gender.COMMON)))
        assertEquals("ett hus", module.speechText("hus", PartOfSpeech.NOUN, listOf(Gender.NEUTER)))
    }

    @Test
    fun `verbs and phrases are shown as the lemma without att`() {
        assertEquals("prata", module.displayForm("prata", PartOfSpeech.VERB))
        assertEquals("tycka om", module.displayForm("tycka om", PartOfSpeech.VERB))
        assertEquals("hur mår du", module.speechText("hur mår du", null))
    }

    @Test
    fun `splits en and ett off the start of an answer`() {
        assertEquals(ArticleSplit("en", "bil"), module.splitLeadingArticle("en bil"))
        assertEquals(ArticleSplit("ett", "hus"), module.splitLeadingArticle("ett hus"))
    }

    @Test
    fun `keeps answers without article unchanged`() {
        assertEquals(ArticleSplit(null, "hus"), module.splitLeadingArticle("hus"))
        assertEquals(ArticleSplit(null, "enkel"), module.splitLeadingArticle("enkel"))
        assertEquals(ArticleSplit(null, "en"), module.splitLeadingArticle("en"))
    }

    @Test
    fun `removes an optional att before verbs`() {
        assertEquals("prata", module.normalizeAnswer("att prata", PartOfSpeech.VERB))
        assertEquals("tycka om", module.normalizeAnswer("att tycka om", PartOfSpeech.VERB))
        assertEquals("prata", module.normalizeAnswer("prata", PartOfSpeech.VERB))
    }

    @Test
    fun `keeps att in other words and when it is the whole answer`() {
        assertEquals("att", module.normalizeAnswer("att", PartOfSpeech.VERB))
        assertEquals("attack", module.normalizeAnswer("attack", PartOfSpeech.NOUN))
        assertEquals("att göra", module.normalizeAnswer("att göra", PartOfSpeech.NOUN))
        assertEquals("att göra", module.normalizeAnswer("att göra", null))
    }
}
