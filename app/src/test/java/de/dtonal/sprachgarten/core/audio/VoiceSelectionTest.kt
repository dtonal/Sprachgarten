package de.dtonal.sprachgarten.core.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

internal class VoiceSelectionTest {
    private val esES = Locale.forLanguageTag("es-ES")
    private val esUS = Locale.forLanguageTag("es-US")

    @Test
    fun `offline voice of the exact variant is chosen`() {
        val voices =
            listOf(
                VoiceCandidate("us-local", esUS, usableOffline = true, quality = 400),
                VoiceCandidate("es-local", esES, usableOffline = true, quality = 300),
            )

        assertEquals(VoiceChoice(SpeechAvailability.AVAILABLE, "es-local"), chooseVoice(voices, esES))
    }

    @Test
    fun `best quality wins among voices of the same variant`() {
        val voices =
            listOf(
                VoiceCandidate("es-low", esES, usableOffline = true, quality = 200),
                VoiceCandidate("es-high", esES, usableOffline = true, quality = 400),
            )

        assertEquals("es-high", chooseVoice(voices, esES)?.voiceName)
    }

    @Test
    fun `network voice does not count, another offline variant does`() {
        val voices =
            listOf(
                VoiceCandidate("es-network", esES, usableOffline = false, quality = 500),
                VoiceCandidate("us-local", esUS, usableOffline = true),
            )

        assertEquals(VoiceChoice(SpeechAvailability.OTHER_VARIANT, "us-local"), chooseVoice(voices, esES))
    }

    @Test
    fun `only network or not installed voices mean missing data`() {
        val voices =
            listOf(
                VoiceCandidate("es-network", esES, usableOffline = false),
                VoiceCandidate("us-not-installed", esUS, usableOffline = false),
            )

        assertEquals(VoiceChoice(SpeechAvailability.MISSING_DATA), chooseVoice(voices, esES))
    }

    @Test
    fun `no voice for the language leaves the decision to the engine`() {
        val voices = listOf(VoiceCandidate("sv-local", Locale.forLanguageTag("sv-SE"), usableOffline = true))

        assertNull(chooseVoice(voices, esES))
        assertNull(chooseVoice(emptyList(), esES))
    }
}
