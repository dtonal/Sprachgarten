package de.dtonal.sprachgarten.lang.es

import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.api.ArticleSplit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale

class SpanishLanguageModuleTest {
    private val module = SpanishLanguageModule

    @Test
    fun `splits a sentence into lowercase words without punctuation`() {
        // doc-12 I7.2
        assertEquals(listOf("qué", "tal", "ana"), SpanishLanguageModule.words("¿Qué tal, Ana?"))
        assertEquals(listOf("hoy", "25", "casas"), SpanishLanguageModule.words(" Hoy 25 casas … "))
        assertEquals(emptyList<String>(), SpanishLanguageModule.words("¡ ! 12"))
    }

    @Test
    fun `language tag and locale are European Spanish`() {
        assertEquals("es-ES", module.languageTag)
        assertEquals(Locale.forLanguageTag("es-ES"), module.locale)
    }

    @Test
    fun `offers the Spanish letters a German keyboard lacks`() {
        assertEquals(listOf("ñ", "á", "é", "í", "ó", "ú", "ü"), module.specialCharacters)
        // Every extra key is a letter whose absence only makes an answer almost correct (doc-4 R6.3).
        module.specialCharacters.forEach { assertNotEquals(it, module.foldAccents(it)) }
    }

    @Test
    fun `folds Spanish accents, n tilde and diaeresis`() {
        assertEquals("aeiouun", module.foldAccents("áéíóúüñ"))
        assertEquals("AEIOUUN", module.foldAccents("ÁÉÍÓÚÜÑ"))
        assertEquals("cafe", module.foldAccents("café"))
        assertEquals("ano", module.foldAccents("año"))
        assertEquals("pinguino", module.foldAccents("pingüino"))
    }

    @Test
    fun `does not fold letters of other languages`() {
        assertEquals("får", module.foldAccents("får"))
        assertEquals("àç", module.foldAccents("àç"))
    }

    @Test
    fun `accepts definite and indefinite article for the gender`() {
        assertEquals(listOf("el", "un"), module.acceptedArticles(listOf(Gender.MASCULINE)))
        assertEquals(listOf("la", "una"), module.acceptedArticles(listOf(Gender.FEMININE)))
    }

    @Test
    fun `accepts articles of both genders for nouns with two genders`() {
        assertEquals(
            listOf("el", "un", "la", "una"),
            module.acceptedArticles(listOf(Gender.MASCULINE, Gender.FEMININE)),
        )
    }

    @Test
    fun `explicit articles from the lexicon replace the derived ones`() {
        assertEquals(listOf("el", "un"), module.acceptedArticles(listOf(Gender.FEMININE), listOf("el", "un")))
        assertEquals(listOf("las", "unas"), module.acceptedArticles(listOf(Gender.FEMININE), listOf("las", "unas")))
    }

    @Test
    fun `no articles without gender`() {
        assertEquals(emptyList<String>(), module.acceptedArticles(emptyList()))
        assertEquals(emptyList<String>(), module.displayArticles(emptyList()))
    }

    @Test
    fun `ignores genders that Spanish does not have`() {
        assertEquals(emptyList<String>(), module.acceptedArticles(listOf(Gender.NEUTER)))
    }

    @Test
    fun `display form of nouns uses the definite article`() {
        assertEquals("la casa", module.displayForm("casa", PartOfSpeech.NOUN, listOf(Gender.FEMININE)))
        assertEquals("el coche", module.displayForm("coche", PartOfSpeech.NOUN, listOf(Gender.MASCULINE)))
    }

    @Test
    fun `display form uses the first explicit article`() {
        assertEquals(
            "el agua",
            module.displayForm("agua", PartOfSpeech.NOUN, listOf(Gender.FEMININE), listOf("el", "un")),
        )
        assertEquals(
            "las gafas",
            module.displayForm("gafas", PartOfSpeech.NOUN, listOf(Gender.FEMININE), listOf("las", "unas")),
        )
    }

    @Test
    fun `display form and speech text of a noun with two genders`() {
        val genders = listOf(Gender.MASCULINE, Gender.FEMININE)
        assertEquals("el/la estudiante", module.displayForm("estudiante", PartOfSpeech.NOUN, genders))
        assertEquals("el estudiante, la estudiante", module.speechText("estudiante", PartOfSpeech.NOUN, genders))
    }

    @Test
    fun `speech text of a noun includes the article`() {
        assertEquals("la casa", module.speechText("casa", PartOfSpeech.NOUN, listOf(Gender.FEMININE)))
    }

    @Test
    fun `other words and phrases are shown and spoken as the lemma`() {
        assertEquals("hablar", module.displayForm("hablar", PartOfSpeech.VERB))
        assertEquals("tener ganas de", module.displayForm("tener ganas de", null))
        assertEquals("hablar", module.speechText("hablar", PartOfSpeech.VERB))
    }

    @Test
    fun `splits all Spanish articles off the start of an answer`() {
        listOf("el", "la", "los", "las", "un", "una", "unos", "unas").forEach { article ->
            assertEquals(ArticleSplit(article, "casa"), module.splitLeadingArticle("$article casa"))
        }
    }

    @Test
    fun `keeps answers without article unchanged`() {
        assertEquals(ArticleSplit(null, "casa"), module.splitLeadingArticle("casa"))
        assertEquals(ArticleSplit(null, "ella"), module.splitLeadingArticle("ella"))
        assertEquals(ArticleSplit(null, "la"), module.splitLeadingArticle("la"))
    }

    @Test
    fun `keeps multi-word nouns together after the article`() {
        assertEquals(ArticleSplit("el", "fin de semana"), module.splitLeadingArticle("el fin de semana"))
    }

    @Test
    fun `has no language-specific normalization`() {
        assertEquals("hablar", module.normalizeAnswer("hablar", PartOfSpeech.VERB))
        assertEquals("a ver", module.normalizeAnswer("a ver", null))
    }

    @Test
    fun `knows the strict units of the lexicon check`() {
        listOf("es.verb.ser", "es.praes.ar", "es.indef.regular", "es.det.possessiv", "es.satz.aussage").forEach {
            assertTrue(it, module.isStrictUnit(it))
        }
        listOf("es.adj.kongruenz", "es.verb.gustar", "es.pron.direkt", "es.satz.relativ").forEach {
            assertFalse(it, module.isStrictUnit(it))
        }
    }

    @Test
    fun `the strict units match the lexicon tool for every unit of the catalog`() {
        // The list mirrors tools/lexicon/lexicon_tools/es_unitcheck.py (doc-11 G12.2); both must stay equal.
        val tool = File("../tools/lexicon/lexicon_tools/es_unitcheck.py").readText()
        val units =
            Regex(
                """STRICT_UNITS = frozenset\(\s*\{(.*?)}""",
                RegexOption.DOT_MATCHES_ALL,
            ).find(tool)!!.groupValues[1]
        val prefixes = Regex("""STRICT_PREFIXES = \((.*?)\)""").find(tool)!!.groupValues[1]
        val quoted = Regex(""""([^"]+)"""")
        val strict = quoted.findAll(units).map { it.groupValues[1] }.toSet()
        val strictPrefixes = quoted.findAll(prefixes).map { it.groupValues[1] }.toList()
        val catalog = File("../tools/lexicon/grammar/es.catalog.json").readText()
        val ids = Regex(""""id": "(es\.[^"]+)"""").findAll(catalog).map { it.groupValues[1] }.toList()

        assertTrue(strict.isNotEmpty() && strictPrefixes.isNotEmpty() && ids.size > 40)
        ids.forEach { id ->
            assertEquals(id, id in strict || strictPrefixes.any { id.startsWith(it) }, module.isStrictUnit(id))
        }
    }
}
