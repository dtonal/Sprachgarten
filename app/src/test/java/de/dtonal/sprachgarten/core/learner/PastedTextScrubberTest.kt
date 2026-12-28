package de.dtonal.sprachgarten.core.learner

import org.junit.Assert.assertEquals
import org.junit.Test

/** Replacement of e-mail addresses and phone numbers before sending, doc-15 T6.2. */
class PastedTextScrubberTest {
    private fun scrub(text: String) = PastedTextScrubber.scrub(text)

    @Test
    fun `e-mail addresses become a placeholder`() {
        val result = scrub("Escríbeme a ana.garcia+menu@correo-ejemplo.es o a info@bar.com.mx.")

        assertEquals("Escríbeme a [E-Mail] o a [E-Mail].", result.text)
        assertEquals(2, result.emails)
        assertEquals(0, result.phones)
        assertEquals(2, result.replacements)
    }

    @Test
    fun `phone numbers in common spellings become a placeholder`() {
        val numbers =
            listOf(
                "912 345 678",
                "912345678",
                "+34 912 34 56 78",
                "+34912345678",
                "0034 600-123-456",
                "(91) 123 45 67",
                "+49 (0) 30 1234567",
                "030/1234567",
            )

        numbers.forEach { number ->
            val result = scrub("Reservas: $number, gracias.")
            assertEquals(number, "Reservas: [Telefon], gracias.", result.text)
            assertEquals(number, 1, result.phones)
        }
    }

    @Test
    fun `two numbers count twice`() {
        val result = scrub("Tel. 912 345 678 / 600 123 456")

        assertEquals("Tel. [Telefon] / [Telefon]", result.text)
        assertEquals(2, result.phones)
    }

    @Test
    fun `prices, dates, times, years and short numbers stay`() {
        val text = "Menú 12,50 €, 1.250 personas, el 28.12.2026 a las 14:30, desde 1998, mesa 12 de 20, C.P. 28013."

        val result = scrub(text)

        assertEquals(text, result.text)
        assertEquals(0, result.replacements)
    }

    @Test
    fun `numbers inside words stay`() {
        val text = "Código ABC123456789 y ref123456789x."

        assertEquals(text, scrub(text).text)
    }

    @Test
    fun `scrubbing again changes nothing`() {
        val once = scrub("Llama al 912 345 678 o escribe a ana@correo.es").text
        val twice = scrub(once)

        assertEquals(once, twice.text)
        assertEquals(0, twice.replacements)
    }
}
