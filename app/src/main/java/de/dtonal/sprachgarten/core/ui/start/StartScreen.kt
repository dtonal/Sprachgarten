package de.dtonal.sprachgarten.core.ui.start

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.session.LearningProgress
import de.dtonal.sprachgarten.core.ui.speech.SpeechHint
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.util.Locale

/** What the learner can do on the start screen. */
data class StartActions(
    val onSelectBudget: (Int) -> Unit,
    val onStartSession: () -> Unit,
    val onShowLicenses: () -> Unit,
)

/**
 * Start screen: progress in the language taught (doc-2 #11), choice of the session duration and
 * session start (doc-2 #10). Deliberately without streaks, points or rankings (doc-2, non-goals).
 */
@Composable
fun StartScreen(
    state: StartUiState,
    actions: StartActions,
    modifier: Modifier = Modifier,
) {
    // The texts of the app are German only, so is the name of the language.
    val language = remember(state.locale) { state.locale.getDisplayLanguage(Locale.GERMAN) }
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(text = language, style = MaterialTheme.typography.titleMedium)
            }
            ProgressCard(progress = state.progress)
            BudgetChoice(
                budgetsMinutes = state.budgetsMinutes,
                selectedMinutes = state.selectedBudgetMinutes,
                onSelect = actions.onSelectBudget,
            )
            Button(onClick = actions.onStartSession, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.start_session))
            }
            SpeechHint(availability = state.speech, locale = state.locale)
            // The lexicon licenses require naming the sources (doc-6).
            TextButton(onClick = actions.onShowLicenses) {
                Text(stringResource(R.string.show_licenses))
            }
        }
    }
}

@Composable
private fun ProgressCard(
    progress: LearningProgress?,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.start_progress_heading), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ProgressFigure(
                    count = progress?.inTraining,
                    label = stringResource(R.string.start_progress_in_training),
                    modifier = Modifier.weight(1f),
                )
                ProgressFigure(
                    count = progress?.mastered,
                    label = stringResource(R.string.start_progress_mastered),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** One count with its label; a dash until counted. */
@Composable
private fun ProgressFigure(
    count: Int?,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = count?.toString() ?: stringResource(R.string.start_progress_unknown),
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun BudgetChoice(
    budgetsMinutes: List<Int>,
    selectedMinutes: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.start_budget_heading), style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            budgetsMinutes.forEachIndexed { index, minutes ->
                SegmentedButton(
                    selected = minutes == selectedMinutes,
                    onClick = { onSelect(minutes) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = budgetsMinutes.size),
                ) {
                    Text(stringResource(R.string.start_budget_minutes, minutes))
                }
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
                    budgetsMinutes = listOf(5, 10, 20),
                    selectedBudgetMinutes = 10,
                    progress = LearningProgress(inTraining = 42, mastered = 17),
                    speech = SpeechAvailability.MISSING_DATA,
                ),
            actions = StartActions(onSelectBudget = {}, onStartSession = {}, onShowLicenses = {}),
        )
    }
}
