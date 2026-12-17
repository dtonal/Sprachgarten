package de.dtonal.sprachgarten.core.audio

import android.speech.tts.TextToSpeech
import org.junit.Assert.assertEquals
import org.junit.Test

internal class SpeechErrorTest {
    @Test
    fun `missing or slow network means the voice needs the network`() {
        assertEquals(SpeechError.NEEDS_NETWORK, speechErrorOf(TextToSpeech.ERROR_NETWORK))
        assertEquals(SpeechError.NEEDS_NETWORK, speechErrorOf(TextToSpeech.ERROR_NETWORK_TIMEOUT))
    }

    @Test
    fun `voice data not installed yet is told apart`() {
        assertEquals(SpeechError.NOT_INSTALLED_YET, speechErrorOf(TextToSpeech.ERROR_NOT_INSTALLED_YET))
    }

    @Test
    fun `other errors of the engine mean it failed`() {
        listOf(
            TextToSpeech.ERROR,
            TextToSpeech.ERROR_SYNTHESIS,
            TextToSpeech.ERROR_SERVICE,
            TextToSpeech.ERROR_OUTPUT,
            TextToSpeech.ERROR_INVALID_REQUEST,
            -42,
        ).forEach { assertEquals("code $it", SpeechError.FAILED, speechErrorOf(it)) }
    }
}
