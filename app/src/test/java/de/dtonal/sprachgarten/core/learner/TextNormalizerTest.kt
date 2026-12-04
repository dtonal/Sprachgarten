package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import de.dtonal.sprachgarten.lang.sv.SwedishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Test

class TextNormalizerTest {
    private fun es(text: String) = TextNormalizer.normalize(text, SpanishLanguageModule, null)

    @Test
    fun `trims, collapses spaces and lowercases`() {
        assertEquals("la casa", es("  La   CASA "))
    }

    @Test
    fun `removes punctuation but keeps accents`() {
        assertEquals("qué tal", es("¿Qué tal?"))
        assertEquals("que tal", es("Que tal!"))
        assertEquals("hola amigo", es("«Hola», amigo…".replace("…", ".")))
    }

    @Test
    fun `keeps hyphens inside words and drops dashes`() {
        assertEquals("e-mail", es("e-mail"))
        assertEquals("sí no", es("sí – no"))
        assertEquals("sí no", es("sí - no"))
    }

    @Test
    fun `composes to NFC`() {
        assertEquals("café", es("café"))
    }

    @Test
    fun `applies the language module, here optional att before Swedish verbs`() {
        assertEquals("prata", TextNormalizer.normalize("Att prata", SwedishLanguageModule, PartOfSpeech.VERB))
        assertEquals("att prata", TextNormalizer.normalize("Att prata", SwedishLanguageModule, PartOfSpeech.NOUN))
    }

    @Test
    fun `Damerau-Levenshtein counts a swap of neighbours as one step`() {
        assertEquals(0, damerauLevenshtein("casa", "casa"))
        assertEquals(1, damerauLevenshtein("trabjar", "trabajar"))
        assertEquals(1, damerauLevenshtein("trabjaar", "trabajar"))
        assertEquals(1, damerauLevenshtein("pero", "perro"))
        assertEquals(2, damerauLevenshtein("kitten", "sittin"))
        assertEquals(4, damerauLevenshtein("", "casa"))
    }
}
