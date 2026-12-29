package de.dtonal.sprachgarten.core.ui

import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechError
import de.dtonal.sprachgarten.core.audio.SpeechOutput
import de.dtonal.sprachgarten.core.audio.SpeechRate
import kotlinx.coroutines.flow.MutableSharedFlow
import java.util.Locale

/** Speech output that records what it is asked to check and to speak. */
internal class FakeSpeechOutput : SpeechOutput {
    var availability = SpeechAvailability.AVAILABLE
    val checked = mutableListOf<Locale>()
    val spoken = mutableListOf<Pair<String, Locale>>()

    /** The rate of each text in [spoken]. */
    val rates = mutableListOf<SpeechRate>()
    var stopped = 0

    /** If set, speaking fails with this result while [availability] still reports a voice. */
    var speakResult: SpeechAvailability? = null

    override suspend fun availability(locale: Locale): SpeechAvailability {
        checked += locale
        return availability
    }

    override suspend fun speak(
        text: String,
        locale: Locale,
        rate: SpeechRate,
    ): SpeechAvailability {
        val result = speakResult ?: availability
        if (result.canSpeak) {
            spoken += text to locale
            rates += rate
        }
        return result
    }

    override fun stop() {
        stopped++
    }

    override val errors = MutableSharedFlow<SpeechError>(extraBufferCapacity = 8)

    /** The engine reports [error] while speaking, after [speak] has returned (SG-38). */
    fun failWhileSpeaking(error: SpeechError) {
        check(errors.tryEmit(error))
    }
}
