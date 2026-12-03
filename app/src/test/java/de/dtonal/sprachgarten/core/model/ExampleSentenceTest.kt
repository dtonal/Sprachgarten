package de.dtonal.sprachgarten.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ExampleSentenceTest {
    private val sentence = ExampleSentence("Ayer [[hablé]] con mi madre.", "Gestern sprach ich mit meiner Mutter.")

    @Test
    fun `form is the marked text`() {
        assertEquals("hablé", sentence.form)
    }

    @Test
    fun `plain text drops the marking`() {
        assertEquals("Ayer hablé con mi madre.", sentence.plainText)
    }

    @Test
    fun `gap replaces the marked form`() {
        assertEquals("Ayer ___ con mi madre.", sentence.withGap("___"))
    }

    @Test
    fun `sentence without marking is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { ExampleSentence("Ayer hablé.", "Gestern sprach ich.") }
    }

    @Test
    fun `sentence with two markings is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            ExampleSentence("[[Ayer]] [[hablé]].", "Gestern sprach ich.")
        }
    }
}
