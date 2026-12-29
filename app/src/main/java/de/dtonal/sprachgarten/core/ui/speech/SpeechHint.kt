package de.dtonal.sprachgarten.core.ui.speech

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechError
import java.util.Locale

/**
 * Explains why speech output does not work as intended for [locale] and how to fix it. Shows
 * nothing if [availability] is null (not checked yet) or [SpeechAvailability.AVAILABLE] and there
 * is no [error]. An [error] while speaking (SG-38) comes first: the voice was there, but nothing
 * was heard. The training goes on without sound in any case.
 */
@Composable
fun SpeechHint(
    availability: SpeechAvailability?,
    locale: Locale,
    modifier: Modifier = Modifier,
    error: SpeechError? = null,
) {
    val language = remember(locale) { locale.getDisplayName(Locale.getDefault()) }
    val text =
        when (error) {
            SpeechError.NEEDS_NETWORK -> stringResource(R.string.speech_error_needs_network, language)
            SpeechError.NOT_INSTALLED_YET -> stringResource(R.string.speech_error_not_installed_yet, language)
            SpeechError.FAILED -> stringResource(R.string.speech_error_failed)
            null -> availabilityText(availability, language) ?: return
        }
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** The hint for [availability], or null if there is nothing to explain. */
@Composable
private fun availabilityText(
    availability: SpeechAvailability?,
    language: String,
): String? =
    when (availability) {
        null, SpeechAvailability.AVAILABLE -> null
        SpeechAvailability.OTHER_VARIANT -> stringResource(R.string.speech_hint_other_variant, language)
        SpeechAvailability.MISSING_DATA -> stringResource(R.string.speech_hint_missing_data, language)
        SpeechAvailability.NOT_SUPPORTED -> stringResource(R.string.speech_hint_not_supported, language)
        SpeechAvailability.UNAVAILABLE -> stringResource(R.string.speech_hint_unavailable)
    }

/**
 * Says briefly why "Erst hören" is not offered (SG-127, doc-12 I3.8): no voice for [locale] can
 * speak. Shows nothing while [availability] is unknown or a voice can speak.
 */
@Composable
fun ListenFirstUnavailableHint(
    availability: SpeechAvailability?,
    locale: Locale,
    modifier: Modifier = Modifier,
) {
    if (availability == null || availability.canSpeak) return
    val language = remember(locale) { locale.getDisplayLanguage(Locale.GERMAN) }
    Text(
        text = stringResource(R.string.listen_first_unavailable, language),
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}
