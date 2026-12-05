package de.dtonal.sprachgarten.core.ui.start

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.ui.speech.SpeechHint
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.util.Locale

@Composable
fun StartScreen(
    state: StartUiState,
    onSpeakWord: () -> Unit,
    onSpeakSentence: () -> Unit,
    trainingBudgetMinutes: Int,
    onStartTraining: () -> Unit,
    onShowLicenses: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canSpeak = state.speech?.canSpeak != false
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
            )
            state.word?.let { word ->
                Text(text = word, style = MaterialTheme.typography.titleLarge)
                OutlinedButton(onClick = onSpeakWord, enabled = canSpeak) {
                    Text(stringResource(R.string.speak_word))
                }
            }
            state.sentence?.let { sentence ->
                Text(text = sentence, textAlign = TextAlign.Center)
                OutlinedButton(onClick = onSpeakSentence, enabled = canSpeak) {
                    Text(stringResource(R.string.speak_sentence))
                }
            }
            SpeechHint(availability = state.speech, locale = state.locale)
            // Preliminary entry to the training (SG-26); SG-27 replaces it with the choice of duration.
            Button(onClick = onStartTraining) {
                Text(
                    pluralStringResource(
                        R.plurals.training_start_preliminary,
                        trainingBudgetMinutes,
                        trainingBudgetMinutes,
                    ),
                )
            }
            // The lexicon licenses require naming the sources (doc-6); SG-27 keeps this entry.
            TextButton(onClick = onShowLicenses) {
                Text(stringResource(R.string.show_licenses))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StartScreenPreview() {
    SprachgartenTheme {
        StartScreen(
            state =
                StartUiState(
                    locale = Locale.forLanguageTag("es-ES"),
                    word = "la casa",
                    sentence = "Mi casa es pequeña.",
                    speech = SpeechAvailability.MISSING_DATA,
                ),
            onSpeakWord = {},
            onSpeakSentence = {},
            trainingBudgetMinutes = 5,
            onStartTraining = {},
            onShowLicenses = {},
        )
    }
}
