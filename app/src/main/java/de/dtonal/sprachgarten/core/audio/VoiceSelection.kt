package de.dtonal.sprachgarten.core.audio

import java.util.Locale

/**
 * A voice of the speech engine as far as choosing one matters.
 *
 * @property usableOffline its data is installed and it needs no network connection; the app works
 *   offline and has no internet permission (doc-3 E18)
 * @property quality higher is better
 */
internal data class VoiceCandidate(
    val name: String,
    val locale: Locale,
    val usableOffline: Boolean,
    val quality: Int = 0,
)

/** The voice to speak [Locale] with, or why there is none; [voiceName] is null unless it [canSpeak]. */
internal data class VoiceChoice(
    val availability: SpeechAvailability,
    val voiceName: String? = null,
) {
    val canSpeak: Boolean get() = availability.canSpeak
}

/**
 * Chooses the best voice for [locale] among [voices]: an offline voice of the exact variant, else
 * one of another variant of the language (doc-3 E14). A voice that needs the network or whose data
 * is not installed does not count, because the output must work offline. Returns null if the
 * engine has no voice for the language at all, so the caller can fall back to the engine's own
 * language check.
 */
internal fun chooseVoice(
    voices: Collection<VoiceCandidate>,
    locale: Locale,
): VoiceChoice? {
    val sameLanguage = voices.filter { it.locale.language == locale.language }
    if (sameLanguage.isEmpty()) return null
    val offline = sameLanguage.filter { it.usableOffline }.sortedByDescending { it.quality }
    offline.firstOrNull { it.locale.country == locale.country }?.let {
        return VoiceChoice(SpeechAvailability.AVAILABLE, it.name)
    }
    offline.firstOrNull()?.let { return VoiceChoice(SpeechAvailability.OTHER_VARIANT, it.name) }
    return VoiceChoice(SpeechAvailability.MISSING_DATA)
}
