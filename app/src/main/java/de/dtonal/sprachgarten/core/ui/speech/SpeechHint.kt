package de.dtonal.sprachgarten.core.ui.speech

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import java.util.Locale

/**
 * Explains why speech output does not work as intended for [locale] and how to fix it. Shows
 * nothing if [availability] is null (not checked yet) or [SpeechAvailability.AVAILABLE]. The
 * training goes on without sound in any case.
 */
@Composable
fun SpeechHint(
    availability: SpeechAvailability?,
    locale: Locale,
    modifier: Modifier = Modifier,
) {
    val language = remember(locale) { locale.getDisplayName(Locale.getDefault()) }
    val text =
        when (availability) {
            null, SpeechAvailability.AVAILABLE -> return
            SpeechAvailability.OTHER_VARIANT -> stringResource(R.string.speech_hint_other_variant, language)
            SpeechAvailability.MISSING_DATA -> stringResource(R.string.speech_hint_missing_data, language)
            SpeechAvailability.NOT_SUPPORTED -> stringResource(R.string.speech_hint_not_supported, language)
            SpeechAvailability.UNAVAILABLE -> stringResource(R.string.speech_hint_unavailable)
        }
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
    )
}
