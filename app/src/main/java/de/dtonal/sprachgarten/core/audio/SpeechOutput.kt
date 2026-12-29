package de.dtonal.sprachgarten.core.audio

import kotlinx.coroutines.flow.Flow
import java.util.Locale

/**
 * Speech output for words and sentences (doc-3 E13). The rest of the app only knows this
 * interface, never the provider behind it: in the MVP the system text-to-speech, later a cloud
 * service (doc-3 E16).
 *
 * The [Locale] comes from the language module (`LanguageModule.locale`, e.g. `es-ES`), so the
 * voice follows the language taught.
 */
interface SpeechOutput {
    /** Whether a voice for [locale] can be used right now. Never throws. */
    suspend fun availability(locale: Locale): SpeechAvailability

    /**
     * Speaks [text] in [locale] at [rate], replacing whatever is being spoken. Returns once the
     * output has started, not when it has finished. Speaks only if the result
     * [SpeechAvailability.canSpeak]; otherwise nothing is played and the result tells why. Never
     * throws.
     */
    suspend fun speak(
        text: String,
        locale: Locale,
        rate: SpeechRate = SpeechRate.NORMAL,
    ): SpeechAvailability

    /** Stops the current output, if any. */
    fun stop()

    /**
     * Errors the engine reports only while it speaks, after [speak] has already returned (SG-38),
     * e.g. a voice that needs the network while the device is offline. Nothing is heard then.
     * Not replayed: only errors after the start of collecting arrive.
     */
    val errors: Flow<SpeechError>
}

/**
 * How fast a text is spoken. [SLOW] helps to follow spoken sentences in "Erst hören" (SG-127,
 * doc-12 I3.8); [factor] is relative to the normal speed of the voice.
 */
enum class SpeechRate(
    val factor: Float,
) {
    NORMAL(1.0f),
    SLOW(0.7f),
}

/** Why a text was not spoken although [SpeechOutput.speak] had started it. */
enum class SpeechError {
    /** The voice needs an internet connection, which is missing or too slow. */
    NEEDS_NETWORK,

    /** The voice data is still being downloaded or installed. */
    NOT_INSTALLED_YET,

    /** Any other failure of the engine. */
    FAILED,
}

/** Whether speech output works for a locale; everything except [AVAILABLE] needs a hint. */
enum class SpeechAvailability {
    /** A voice for the exact variant, e.g. Spanish (Spain) for `es-ES`. */
    AVAILABLE,

    /** Only a voice for another variant of the language, e.g. Spanish (US) for `es-ES`. */
    OTHER_VARIANT,

    /** The language is supported, but its voice data is not installed on the device. */
    MISSING_DATA,

    /** The speech engine does not support the language at all. */
    NOT_SUPPORTED,

    /** No speech engine, or it failed to start or to speak. */
    UNAVAILABLE,
    ;

    /** True if text is spoken, even if in another variant of the language. */
    val canSpeak: Boolean get() = this == AVAILABLE || this == OTHER_VARIANT
}
