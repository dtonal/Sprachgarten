package de.dtonal.sprachgarten.core.audio

import android.speech.tts.TextToSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class SpeechAvailabilityTest {
    @Test
    fun `voice for language and country is available`() {
        assertEquals(SpeechAvailability.AVAILABLE, speechAvailabilityOf(TextToSpeech.LANG_COUNTRY_AVAILABLE))
        assertEquals(SpeechAvailability.AVAILABLE, speechAvailabilityOf(TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE))
    }

    @Test
    fun `voice for the language only speaks another variant`() {
        assertEquals(SpeechAvailability.OTHER_VARIANT, speechAvailabilityOf(TextToSpeech.LANG_AVAILABLE))
    }

    @Test
    fun `missing voice data and unsupported language are told apart`() {
        assertEquals(SpeechAvailability.MISSING_DATA, speechAvailabilityOf(TextToSpeech.LANG_MISSING_DATA))
        assertEquals(SpeechAvailability.NOT_SUPPORTED, speechAvailabilityOf(TextToSpeech.LANG_NOT_SUPPORTED))
    }

    @Test
    fun `unknown result means unavailable`() {
        assertEquals(SpeechAvailability.UNAVAILABLE, speechAvailabilityOf(-3))
        assertEquals(SpeechAvailability.UNAVAILABLE, speechAvailabilityOf(42))
    }

    @Test
    fun `only available voices speak`() {
        val speaking = SpeechAvailability.entries.filter { it.canSpeak }
        assertEquals(listOf(SpeechAvailability.AVAILABLE, SpeechAvailability.OTHER_VARIANT), speaking)
        assertTrue(SpeechAvailability.OTHER_VARIANT.canSpeak)
        assertFalse(SpeechAvailability.MISSING_DATA.canSpeak)
    }
}
