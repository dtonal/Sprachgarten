package de.dtonal.sprachgarten.core.ui.reading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.learner.ListeningProgress
import de.dtonal.sprachgarten.ui.theme.LeafShape

/** What the learner can do in "Erst hören" (SG-127, doc-12 I3.8, doc-15 T4.4). */
data class ListeningActions(
    val onPrevious: () -> Unit,
    val onRepeat: () -> Unit,
    val onNext: () -> Unit,
    val onToggleSlow: () -> Unit,
    val onReveal: () -> Unit,
)

/**
 * "Erst hören" of a story or a reading text: the text stays hidden, only the place in it shows.
 * Back, again and next play the sentence at once; "Langsamer" applies from the next sentence played;
 * "Text aufdecken" leads to the normal reading view. No points, no pressure.
 */
@Composable
internal fun ListeningPanel(
    progress: ListeningProgress,
    actions: ListeningActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            stringResource(R.string.listen_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = LeafShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    stringResource(R.string.listen_sentence_of, progress.current + 1, progress.sentenceCount),
                    style = MaterialTheme.typography.titleLarge,
                )
                LinearProgressIndicator(
                    progress = { (progress.current + 1).toFloat() / progress.sentenceCount },
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(onClick = actions.onRepeat, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                    val heard = progress.current in progress.heard
                    Text(stringResource(if (heard) R.string.listen_repeat else R.string.listen_play))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = actions.onPrevious,
                        enabled = progress.hasPrevious,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.listen_previous))
                    }
                    OutlinedButton(
                        onClick = actions.onNext,
                        enabled = progress.hasNext,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.listen_next))
                    }
                }
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = progress.slow,
                                onValueChange = { actions.onToggleSlow() },
                                role = Role.Switch,
                            ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.listen_slow), modifier = Modifier.weight(1f))
                    Switch(checked = progress.slow, onCheckedChange = null)
                }
            }
        }
        FilledTonalButton(onClick = actions.onReveal, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.listen_reveal))
        }
    }
}
