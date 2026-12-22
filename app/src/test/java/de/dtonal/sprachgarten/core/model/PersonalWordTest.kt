package de.dtonal.sprachgarten.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PersonalWordTest {
    private val noun = PersonalWord("casa", PartOfSpeech.NOUN, listOf("das Haus"), Gender.FEMININE, "la")

    @Test
    fun rejectsIncompleteAndConflictingFields() {
        val form = FormCell("pl", "casas", emptySet())
        listOf(
            noun.copy(lemma = " "),
            noun.copy(meanings = emptyList()),
            noun.copy(meanings = listOf("Haus")),
            noun.copy(meanings = listOf("das Haus", " ")),
            noun.copy(article = "el"),
            noun.copy(gender = Gender.COMMON),
            noun.copy(partOfSpeech = null),
            noun.copy(partOfSpeech = PartOfSpeech.VERB),
            noun.copy(alternatives = listOf("CASA")),
            noun.copy(forms = listOf(form, form.copy(cell = " PL "))),
            noun.copy(hint = " "),
        ).forEach { invalid -> assertThrows(IllegalArgumentException::class.java) { invalid.validated() } }
        assertEquals(noun, noun.validated())
        noun.copy(lemma = "agua", article = "el", meanings = listOf("das Wasser")).validated()
    }

    @Test
    fun comparisonPreservesAccentsAndNormalizesUnicode() {
        val phrase = PersonalWord("  Sí   señor ", null, listOf("Ja"))
        assertEquals(phrase.key(), phrase.copy(lemma = "SI\u0301 SEÑOR").key())
        assertNotEquals(phrase.key(), phrase.copy(lemma = "si señor").key())
        assertEquals("Sí señor", phrase.validated().lemma)
    }
}
