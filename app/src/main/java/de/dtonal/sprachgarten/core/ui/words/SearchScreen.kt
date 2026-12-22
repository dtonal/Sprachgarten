package de.dtonal.sprachgarten.core.ui.words

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.SearchHit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchScreen(
    state: SearchState,
    onSearch: (String) -> Unit,
    onEdit: (Boolean) -> Unit,
    onToggle: (String) -> Unit,
    onSave: (PersonalWord, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.imePadding(), topBar = {
        TopAppBar(
            title = { Text(stringResource(if (state.editing) R.string.v_add else R.string.v_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.navigate_back))
                }
            },
        )
    }) { padding ->
        Column(
            Modifier.padding(padding).padding(horizontal = 16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (state.editing) {
                WordEditor(state, onSave)
            } else {
                OutlinedTextField(
                    value = state.query,
                    enabled = !state.busy,
                    onValueChange = onSearch,
                    label = { Text(stringResource(R.string.v_query)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(
                    onClick = { onEdit(true) },
                    enabled = !state.busy,
                ) { Text(stringResource(R.string.v_add)) }
                state.message?.let { Text(stringResource(it)) }
                if (state.missing) Text(stringResource(R.string.v_missing))
                if (state.query.isBlank()) {
                    Text(
                        stringResource(R.string.v_queue),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                if (state.hits.isEmpty() && !state.busy) {
                    Text(stringResource(if (state.query.isBlank()) R.string.v_none else R.string.v_empty))
                }
                androidx.compose.runtime.key(state.query) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.hits, key = { it.word.id }) { hit -> HitCard(hit, state, onToggle) }
                    }
                }
            }
        }
    }
}

@Composable
private fun HitCard(
    hit: SearchHit,
    state: SearchState,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val word = hit.word
    val status = state.statuses[word.id] ?: LearningStatus.UNKNOWN
    val reserved = word.id in state.reserved
    val label =
        when (status) {
            LearningStatus.UNKNOWN -> if (reserved) R.string.v_marked else R.string.v_new
            LearningStatus.IN_TRAINING -> R.string.words_status_in_training
            LearningStatus.MASTERED -> R.string.words_status_mastered
            LearningStatus.IGNORED -> R.string.v_ignored
        }
    val parts = stringArrayResource(R.array.v_parts)
    Card(modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                word.lemma,
                style = MaterialTheme.typography.titleLarge,
            )
            if (hit.matched != word.lemma) Text(stringResource(R.string.v_match, hit.matched))
            Text(word.meanings.joinToString())
            word.hint?.let { Text(it) }
            Text(
                stringResource(
                    R.string.v_detail,
                    parts[word.pos?.ordinal ?: parts.lastIndex],
                    stringResource(if (word.personal) R.string.v_personal else R.string.v_lexicon),
                    stringResource(label),
                ),
                style = MaterialTheme.typography.bodySmall,
            )
            if (word.id in state.overlaps) Text(stringResource(R.string.v_overlap))
            if (reserved || status == LearningStatus.UNKNOWN) {
                TextButton(
                    onClick = { onToggle(word.id) },
                    enabled = !state.busy,
                ) {
                    Text(stringResource(if (reserved) R.string.v_cancel else R.string.v_reserve))
                }
            }
        }
    }
}
