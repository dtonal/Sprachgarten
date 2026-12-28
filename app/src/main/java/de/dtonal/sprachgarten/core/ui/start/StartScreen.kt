package de.dtonal.sprachgarten.core.ui.start

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.data.app.TrainingEffects
import de.dtonal.sprachgarten.core.model.ThemeMode
import de.dtonal.sprachgarten.core.session.LearningProgress
import de.dtonal.sprachgarten.core.ui.appearance.AppearanceChoice
import de.dtonal.sprachgarten.core.ui.garden.Blossom
import de.dtonal.sprachgarten.core.ui.garden.GardenBed
import de.dtonal.sprachgarten.core.ui.garden.Sprout
import de.dtonal.sprachgarten.core.ui.garden.bedPlants
import de.dtonal.sprachgarten.core.ui.speech.SpeechHint
import de.dtonal.sprachgarten.ui.theme.LeafShape
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.util.Locale

/** What the learner can do on the start screen. */
data class StartActions(
    val onSelectBudget: (Int) -> Unit,
    val onSetSoundOff: (Boolean) -> Unit,
    val onStartSession: () -> Unit,
    val onShowWords: () -> Unit,
    val onShowLicenses: () -> Unit,
    val onSearch: () -> Unit = {},
    val onRules: () -> Unit = {},
    val onShowAiSettings: () -> Unit = {},
    val onShowAnkiSettings: () -> Unit = {},
    val onShowAnkiReview: () -> Unit = {},
    val onShowReading: () -> Unit = {},
    val onShowPhoto: () -> Unit = {},
    val onSelectThemeMode: (ThemeMode) -> Unit = {},
    val onShowGarden: () -> Unit = {},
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
    themeMode: ThemeMode = ThemeMode.DEFAULT,
    effects: TrainingEffects = TrainingEffects(),
    soundsAvailable: Boolean = false,
    effectsLoaded: Boolean = true,
    onEffectsChange: (TrainingEffects) -> Unit = {},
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
                Sprout(size = 48.dp)
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = language,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ProgressCard(
                progress = state.progress,
                onShowWords = actions.onShowWords,
                onShowGarden = actions.onShowGarden,
            )
            if (state.ankiPending > 0) {
                FilledTonalButton(onClick = actions.onShowAnkiReview) {
                    Text(pluralStringResource(R.plurals.anki_review_waiting, state.ankiPending, state.ankiPending))
                }
            }
            TextButton(onClick = actions.onSearch) { Text(stringResource(R.string.v_title)) }
            TextButton(onClick = actions.onRules) { Text(stringResource(R.string.grammar)) }
            TextButton(onClick = actions.onShowReading) { Text(stringResource(R.string.reading_title)) }
            TextButton(onClick = actions.onShowPhoto) { Text(stringResource(R.string.photo_title)) }
            BudgetChoice(
                budgetsMinutes = state.budgetsMinutes,
                selectedMinutes = state.selectedBudgetMinutes,
                onSelect = actions.onSelectBudget,
            )
            SoundOffSwitch(soundOff = state.soundOff, onSetSoundOff = actions.onSetSoundOff)
            Button(
                onClick = actions.onStartSession,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
            ) {
                Text(stringResource(R.string.start_session), style = MaterialTheme.typography.titleMedium)
            }
            SpeechHint(availability = state.speech, locale = state.locale)
            TextButton(onClick = actions.onShowAiSettings) {
                Text(stringResource(R.string.show_ai_settings))
            }
            TextButton(onClick = actions.onShowAnkiSettings) {
                Text(stringResource(R.string.show_anki_settings))
            }
            if (effectsLoaded) {
                if (soundsAvailable) {
                    EffectSwitch(stringResource(R.string.garden_sounds), effects.sounds) {
                        onEffectsChange(effects.copy(sounds = it))
                    }
                }
                EffectSwitch(stringResource(R.string.garden_animations), effects.animations) {
                    onEffectsChange(effects.copy(animations = it))
                }
            }
            AppearanceChoice(mode = themeMode, onSelect = actions.onSelectThemeMode)
            // The lexicon licenses require naming the sources (doc-6).
            TextButton(onClick = actions.onShowLicenses) {
                Text(stringResource(R.string.show_licenses))
            }
        }
    }
}

/**
 * The progress as a garden bed (doc-9): the same two counts as numbers, with a bed that pictures
 * them, and the ways to the words behind them (SG-50) and to the garden view (SG-109). No
 * streaks, points or rankings (doc-2, non-goals).
 */
@Composable
private fun ProgressCard(
    progress: LearningProgress?,
    onShowWords: () -> Unit,
    onShowGarden: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = LeafShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.start_progress_heading), style = MaterialTheme.typography.titleLarge)
            GardenBed(
                plants =
                    remember(progress) {
                        bedPlants(inTraining = progress?.inTraining ?: 0, mastered = progress?.mastered ?: 0)
                    },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ProgressFigure(
                    count = progress?.inTraining,
                    label = stringResource(R.string.start_progress_in_training),
                    icon = { Sprout(size = 28.dp) },
                    modifier = Modifier.weight(1f),
                )
                ProgressFigure(
                    count = progress?.mastered,
                    label = stringResource(R.string.start_progress_mastered),
                    icon = { Blossom(size = 28.dp) },
                    modifier = Modifier.weight(1f),
                )
            }
            // The garden view is also reached by swiping sideways (SG-109).
            Row(modifier = Modifier.align(Alignment.End)) {
                TextButton(onClick = onShowGarden) { Text(stringResource(R.string.garden_open)) }
                TextButton(onClick = onShowWords) { Text(stringResource(R.string.start_show_words)) }
            }
        }
    }
}

/** One count with its plant and label; a dash until counted. */
@Composable
private fun ProgressFigure(
    count: Int?,
    label: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Column {
            Text(
                text = count?.toString() ?: stringResource(R.string.start_progress_unknown),
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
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

@Composable
internal fun EffectSwitch(
    label: String,
    enabled: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().toggleable(enabled, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Switch(checked = enabled, onCheckedChange = null)
    }
}

/** "Ohne Ton" for the next sessions (SG-51); the whole row toggles it. */
@Composable
private fun SoundOffSwitch(
    soundOff: Boolean,
    onSetSoundOff: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .toggleable(value = soundOff, role = Role.Switch, onValueChange = onSetSoundOff),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.sound_off), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.start_sound_off_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // The row handles the click, so the switch itself only shows the state.
        Switch(checked = soundOff, onCheckedChange = null)
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StartScreenPreview() {
    SprachgartenTheme {
        StartScreen(
            state =
                StartUiState(
                    locale = Locale.forLanguageTag("es-ES"),
                    budgetsMinutes = listOf(5, 10, 20, 30),
                    selectedBudgetMinutes = 10,
                    progress = LearningProgress(inTraining = 42, mastered = 17),
                    speech = SpeechAvailability.MISSING_DATA,
                ),
            actions =
                StartActions(
                    onSelectBudget = {},
                    onSetSoundOff = {},
                    onStartSession = {},
                    onShowWords = {},
                    onShowLicenses = {},
                ),
        )
    }
}
