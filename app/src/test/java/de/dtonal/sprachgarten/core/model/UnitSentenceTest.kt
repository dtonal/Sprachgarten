package de.dtonal.sprachgarten.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class UnitSentenceTest {
    @Test
    fun `a marked sentence has its form and plain text`() {
        val sentence = UnitSentence("Ayer [[cené]] con Pedro.", "Gestern aß ich mit Pedro.", setOf("es.satz.aussage"))

        assertEquals("cené", sentence.form)
        assertEquals("Ayer cené con Pedro.", sentence.plainText)
    }

    @Test
    fun `a sentence without marking has no form`() {
        val sentence = UnitSentence("Hoy cocino yo.", "Heute koche ich.", setOf("es.satz.aussage"))

        assertNull(sentence.form)
        assertEquals("Hoy cocino yo.", sentence.plainText)
    }

    @Test
    fun `a sentence with two markings is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            UnitSentence("[[Hoy]] [[cocino]] yo.", "Heute koche ich.", emptySet())
        }
    }
}
