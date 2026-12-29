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

    private val house =
        SearchWord("es-1", "casa", PartOfSpeech.NOUN, listOf("das Haus", "das Zuhause"), articles = listOf("la"))

    @Test
    fun germanMeaningsAreFoundWithoutTheirArticle() {
        val words = listOf(house)
        for (query in listOf("Haus", "haus", " HAUS ", "Hau", "h", "Zuhause", "das Haus", "DAS hau", "das  Haus")) {
            assertEquals(query, house, words.search(query).single().word)
        }
        // The hit shows the stored meaning, article included.
        assertEquals("das Haus", words.search("Haus").single().matched)
        assertEquals(0, words.search("Haus").single().rank)
        assertEquals(2, words.search("Hau").single().rank)
        assertTrue(words.search("as Haus").isEmpty())
        assertTrue(words.search("Hause").isEmpty())
    }

    @Test
    fun wholeMatchWithoutArticleRanksLikeOneWithArticle() {
        val pet = SearchWord("es-2", "mascota", PartOfSpeech.NOUN, listOf("das Haustier"))
        val home = SearchWord("es-3", "hogar", PartOfSpeech.NOUN, listOf("Haus"))
        val words = listOf(pet, house, home)
        val hits = words.search("Haus")
        assertEquals(listOf(0, 0, 2), hits.map { it.rank })
        assertEquals(pet, hits.last().word)
        assertEquals(listOf(house, pet), words.search("das Haus").map { it.word })
    }

    @Test
    fun articleIsOnlyIgnoredAtTheStartOfGermanMeanings() {
        val that = SearchWord("es-4", "eso", PartOfSpeech.PRONOUN, listOf("das"))
        val hand = SearchWord("es-5", "mano", PartOfSpeech.NOUN, listOf("die Hand"), articles = listOf("la"))
        val sentence = SearchWord("es-6", "es la casa", null, listOf("es ist das Haus"))
        val spanish = SearchWord("es-7", "das tres", null, listOf("du gibst drei"))
        val words = listOf(that, hand, sentence, spanish)
        // A lone article stays a meaning of its own and still matches as a whole.
        assertEquals(that, words.search("das").first().word)
        assertEquals(0, words.search("das").first().rank)
        // "die" is a prefix of "die Hand", never a whole match.
        assertEquals(2, words.search("die").single { it.word == hand }.rank)
        // Only a leading article is dropped.
        assertTrue(words.search("Haus").none { it.word == sentence })
        // Spanish lemmas keep their text: "das tres" is not found as "tres".
        assertTrue(words.search("tres").isEmpty())
        assertEquals(spanish, words.search("das tres").single().word)
        // Spanish articles still work, and Spanish words do not lose a leading "la".
        assertEquals(hand, words.search("la mano").single().word)
        assertTrue(words.search("mano").isNotEmpty())
    }
}
