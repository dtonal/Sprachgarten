package de.dtonal.sprachgarten.core.learner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** What the reading view derives from the tokens of a sentence (doc-15 T4.1, T5.3). */
internal class ReadingDisplayTest {
    private fun tokens(
        text: String,
        words: Map<Int, Int> = emptyMap(),
    ): List<StoryToken> = text.split(" ").mapIndexed { index, token -> StoryToken(token, words[index]) }

    @Test
    fun `the place of an explanation is found word by word, without case and punctuation`() {
        val sentence = tokens("¿Se puede pedir media ración?")

        assertEquals(setOf(0, 1), ReadingDisplay.phraseTokens(sentence, "se puede"))
        assertEquals(setOf(4), ReadingDisplay.phraseTokens(sentence, "ración"))
        assertEquals(emptySet<Int>(), ReadingDisplay.phraseTokens(sentence, "puede media"))
        assertEquals(emptySet<Int>(), ReadingDisplay.phraseTokens(sentence, " "))
    }

    @Test
    fun `placeholders are not read aloud`() {
        assertEquals("Pregunta por en la barra.", ReadingDisplay.spoken("Pregunta por [Name] en la barra."))
        assertEquals("Llama al", ReadingDisplay.spoken("Llama al [Telefon]"))
    }

    @Test
    fun `the example marks the tapped word with punctuation outside`() {
        val sentence = tokens("¡Hay agua, y libros!", mapOf(1 to 0, 3 to 1))

        assertEquals("¡Hay [[agua]], y libros!", ReadingDisplay.markedExample(sentence, 0))
        assertEquals("¡Hay agua, y [[libros]]!", ReadingDisplay.markedExample(sentence, 1))
    }

    @Test
    fun `a word of several tokens in a row is marked as a whole`() {
        val sentence = tokens("Tengo ganas de comer.", mapOf(0 to 0, 1 to 0))

        assertEquals("[[Tengo ganas]] de comer.", ReadingDisplay.markedExample(sentence, 0))
    }

    @Test
    fun `no example with a placeholder, a word without tokens or tokens apart`() {
        assertNull(ReadingDisplay.markedExample(tokens("Pregunta por [Name].", mapOf(0 to 0)), 0))
        assertNull(ReadingDisplay.markedExample(tokens("Hay agua.", mapOf(1 to 0)), 1))
        assertNull(ReadingDisplay.markedExample(tokens("Me la llevo.", mapOf(0 to 0, 2 to 0)), 0))
    }
}
