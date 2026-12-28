package de.dtonal.sprachgarten.core.ui.anki

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.data.anki.AnkiPendingCandidate
import de.dtonal.sprachgarten.core.data.anki.AnkiPendingNote
import de.dtonal.sprachgarten.core.data.anki.AnkiPendingReason
import de.dtonal.sprachgarten.core.model.AnkiNote
import de.dtonal.sprachgarten.ui.theme.LeafShape
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme

/** What the learner can do in the review list. */
data class AnkiReviewActions(
    val onSwap: (String) -> Unit,
    val onChoose: (String, String) -> Unit,
    val onOwnWord: (String) -> Unit,
    val onSkip: (String) -> Unit,
    val onBack: () -> Unit,
)

/**
 * The review list „Aus Anki: bitte prüfen“ (SG-81.3, doc-3 E21): notes from AnkiDroid the takeover
 * could not link on its own, with both fields, the side preset as Spanish and the entries that fit.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnkiReviewScreen(
    state: AnkiReviewUiState,
    actions: AnkiReviewActions,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.anki_review_title)) },
                navigationIcon = {
                    IconButton(onClick = actions.onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.navigate_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val notes = state.notes
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.anki_review_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            when {
                notes == null -> {
                    item { CircularProgressIndicator() }
                }

                state.failure != null -> {
                    item { Text(stringResource(R.string.anki_review_failed)) }
                }

                notes.isEmpty() -> {
                    item { Text(stringResource(R.string.anki_review_empty)) }
                }

                else -> {
                    items(notes, key = { it.guid }) { item ->
                        ReviewCard(item = item, busy = state.busy, actions = actions)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(
    item: AnkiReviewItem,
    busy: Boolean,
    actions: AnkiReviewActions,
) {
    Card(
        shape = LeafShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(item.reason.text()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (item.supported) {
                Side(label = stringResource(R.string.anki_review_spanish), text = item.spanish)
                Side(label = stringResource(R.string.anki_review_german), text = item.german)
                TextButton(onClick = { actions.onSwap(item.guid) }, enabled = !busy) {
                    Text(stringResource(R.string.anki_review_swap))
                }
                if (item.candidates.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.anki_review_candidates),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    item.candidates.forEach { candidate ->
                        OutlinedButton(
                            onClick = { actions.onChoose(item.guid, candidate.entryId) },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.anki_review_candidate, candidate.lemma, candidate.meaning))
                        }
                    }
                }
            } else {
                item.pending.fields.filter { it.isNotBlank() }.forEach {
                    Text(it, style = MaterialTheme.typography.bodyLarge)
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (item.supported) {
                    Button(onClick = { actions.onOwnWord(item.guid) }, enabled = !busy) {
                        Text(stringResource(R.string.anki_review_own_word))
                    }
                }
                TextButton(onClick = { actions.onSkip(item.guid) }, enabled = !busy) {
                    Text(stringResource(R.string.anki_review_skip))
                }
            }
        }
    }
}

@Composable
private fun Side(
    label: String,
    text: String,
) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(88.dp),
        )
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun AnkiPendingReason.text() =
    when (this) {
        AnkiPendingReason.AMBIGUOUS -> R.string.anki_review_reason_ambiguous
        AnkiPendingReason.ONE_SIDE -> R.string.anki_review_reason_one_side
        AnkiPendingReason.NO_MATCH -> R.string.anki_review_reason_no_match
        AnkiPendingReason.UNSUPPORTED -> R.string.anki_review_reason_unsupported
    }

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AnkiReviewScreenPreview() {
    fun note(
        id: Long,
        vararg fields: String,
    ) = AnkiNote(id, "guid-$id", 1, fields.toList(), emptyList())
    val notes =
        listOf(
            AnkiReviewItem(
                AnkiPendingNote(
                    note = note(1, "banco", "Bank"),
                    fields = listOf("banco", "Bank"),
                    reason = AnkiPendingReason.AMBIGUOUS,
                    spanishField = 0,
                    candidates =
                        listOf(
                            AnkiPendingCandidate("es-1", 0, "banco", "die Bank (Geld)"),
                            AnkiPendingCandidate("es-2", 0, "banco", "die Sitzbank"),
                        ),
                ),
            ),
            AnkiReviewItem(
                AnkiPendingNote(
                    note(2, "die Katze", "el gato"),
                    listOf("die Katze", "el gato"),
                    AnkiPendingReason.NO_MATCH,
                    1,
                    emptyList(),
                ),
            ),
        )
    SprachgartenTheme {
        AnkiReviewScreen(
            state = AnkiReviewUiState(notes = notes),
            actions = AnkiReviewActions({}, { _, _ -> }, {}, {}, {}),
        )
    }
}
