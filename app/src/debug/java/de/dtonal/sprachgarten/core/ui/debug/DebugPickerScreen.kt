package de.dtonal.sprachgarten.core.ui.debug

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R

/** Callbacks of the debug picker. */
data class DebugPickerActions(
    val onSelectStage: (Int) -> Unit,
    val onSelectFeedback: (DebugFeedback) -> Unit,
    val onQueryChange: (String) -> Unit,
    val onStartRandom: () -> Unit,
    val onStartEntry: (String) -> Unit,
)

/** Debug mode (SG-44): choose stage, forced feedback and entry, then open the exercise. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugPickerScreen(
    state: DebugPickerState,
    stages: IntRange,
    actions: DebugPickerActions,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.debug_title)) }) },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Label(stringResource(R.string.debug_stage))
            ChipRow {
                stages.forEach { stage ->
                    FilterChip(
                        selected = state.stage == stage,
                        onClick = { actions.onSelectStage(stage) },
                        label = {
                            Text(
                                stringResource(R.string.debug_stage_chip, stage, stringResource(stageName(stage))),
                            )
                        },
                    )
                }
            }
            Label(stringResource(R.string.debug_feedback))
            ChipRow {
                DebugFeedback.entries.forEach { feedback ->
                    FilterChip(
                        selected = state.feedback == feedback,
                        onClick = { actions.onSelectFeedback(feedback) },
                        label = { Text(stringResource(feedbackName(feedback))) },
                    )
                }
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = actions.onQueryChange,
                label = { Text(stringResource(R.string.debug_search)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = actions.onStartRandom,
                enabled = !state.loading && state.candidateCount > 0,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.debug_start_random))
            }
            when {
                state.loading -> {
                    CircularProgressIndicator()
                }

                state.notFound -> {
                    Text(
                        stringResource(R.string.debug_not_found),
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                else -> {
                    Text(stringResource(R.string.debug_candidates, state.candidateCount, state.matches.size))
                }
            }
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(state.matches, key = { it.id }) { entry ->
                    ListItem(
                        headlineContent = { Text(entry.lemma) },
                        supportingContent = { Text(entry.mainMeaning) },
                        overlineContent = { Text(entry.id) },
                        modifier = Modifier.clickable { actions.onStartEntry(entry.id) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content()
    }
}

private fun stageName(stage: Int): Int =
    when (stage) {
        1 -> R.string.training_stage_recognize
        2 -> R.string.training_stage_listen
        3 -> R.string.training_stage_recall
        else -> R.string.training_stage_context
    }

private fun feedbackName(feedback: DebugFeedback): Int =
    when (feedback) {
        DebugFeedback.REAL -> R.string.debug_feedback_real
        DebugFeedback.CORRECT -> R.string.debug_feedback_correct
        DebugFeedback.NEAR_MISS -> R.string.debug_feedback_near_miss
        DebugFeedback.WRONG -> R.string.debug_feedback_wrong
        DebugFeedback.OTHER_MATCHING_WORD -> R.string.debug_feedback_other_matching_word
    }
