package de.dtonal.sprachgarten.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VocabularySearchTest {
    private fun word(lemma: String) = SearchWord(lemma, lemma, null, listOf("Bedeutung"))

    @Test
    fun wholeMatchesBeforePrefixesAndExactBeforeFolded() {
        val words = listOf("símbolo", "silla", "sí", "si").map(::word)
        assertEquals(listOf("si", "sí", "silla", "símbolo"), words.search(" SI ").map { it.word.id })
        assertEquals(
            "sí",
            words
                .search("sí")
                .first()
                .word.id,
        )
        assertTrue(listOf(word("año")).search("ano").isEmpty())
        assertTrue(listOf(word("pingüino")).search("pinguino").isEmpty())
    }

    @Test
    fun bothSourcesAndAllStoredForms() {
        val noun =
            SearchWord(
                "es-1",
                "casa",
                PartOfSpeech.NOUN,
                listOf("das Haus", "Heim"),
                articles = listOf("la"),
                forms = listOf("casas"),
            )
        val phrase = SearchWord("personal:es:1", "por favor", null, listOf("bitte"), alternatives = listOf("porfa"))
        val words = listOf(noun, phrase)
        for (query in listOf("LA   casa", "casas", "das Hau", "HEIM", "casa")) {
            assertEquals(noun, words.search(query).single().word)
        }
        assertEquals("por favor", words.search(" por   f ").single().matched)
        assertEquals("porfa", words.search("porfa").single().matched)
        assertTrue(words.search("casita").isEmpty())
        assertTrue(words.search(" ").isEmpty())
    }
}
