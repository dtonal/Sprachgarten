package de.dtonal.sprachgarten.core.ui.words

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.session.LearnedWord
import de.dtonal.sprachgarten.core.ui.garden.Blossom
import de.dtonal.sprachgarten.core.ui.garden.Sprout
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * The words with learning progress (SG-50): each with the form shown in the exercises, its German
 * main meaning and its status, filterable by status. The app curates, not the learner (doc-2), so
 * the only action is to bring a paused or blocked word back into the training (SG-75, doc-4 R5.1).
 * The top bar leads to the lexicon wishes (SG-94, doc-13 P5.2).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordsScreen(
    state: WordsUiState,
    onSelectFilter: (WordFilter) -> Unit,
    onRelease: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onSelectWord: (LearnedWord?) -> Unit = {},
    onShowWishes: () -> Unit = {},
) {
    state.details?.let { WordDetailDialog(it, onClose = { onSelectWord(null) }) }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.words_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.navigate_back),
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onShowWishes) { Text(stringResource(R.string.words_show_wishes)) }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
        ) {
            val words = state.words
            when {
                words == null -> {
                    Unit
                }

                words.isEmpty() -> {
                    EmptyGarden(modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()))
                }

                else -> {
                    FilterRow(state = state, onSelectFilter = onSelectFilter)
                    WordList(
                        words = state.shownWords,
                        onSelectWord = onSelectWord,
                        onRelease = onRelease,
                        contentPadding =
                            PaddingValues(
                                start = 24.dp,
                                end = 24.dp,
                                top = 8.dp,
                                bottom = innerPadding.calculateBottomPadding() + 24.dp,
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterRow(
    state: WordsUiState,
    onSelectFilter: (WordFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WordFilter.entries.forEach { filter ->
            FilterChip(
                selected = filter == state.filter,
                onClick = { onSelectFilter(filter) },
                label = { Text(stringResource(filter.label, state.counts.getValue(filter))) },
            )
        }
    }
}

@Composable
private fun WordList(
    words: List<LearnedWord>,
    onSelectWord: (LearnedWord) -> Unit,
    onRelease: (String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    if (words.isEmpty()) {
        Text(
            text = stringResource(R.string.words_none_with_status),
            modifier = modifier.padding(24.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    // Lazy, so the list stays smooth with several hundred words.
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(words, key = {
            it.entryId
        }) { word -> WordRow(word, onClick = { onSelectWord(word) }, onRelease = { onRelease(word.entryId) }) }
    }
}

/** One word on a small bed: plant, word and meaning, and the status as text; a held word can be brought back. */
@Composable
private fun WordRow(
    word: LearnedWord,
    onClick: () -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mastered = word.hold == null && word.status == LearningStatus.MASTERED
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color =
            if (mastered) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Decorative only (doc-9): the status is also given as text.
            if (mastered) Blossom(size = 28.dp) else Sprout(size = 28.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = word.word, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = word.meaning,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (word.hold != null) {
                    Text(text = holdText(word), style = MaterialTheme.typography.labelMedium)
                }
            }
            if (word.hold == null) {
                Text(
                    text =
                        stringResource(
                            if (mastered) R.string.words_status_mastered else R.string.words_status_in_training,
                        ),
                    style = MaterialTheme.typography.labelMedium,
                )
            } else {
                val description = stringResource(R.string.words_release_description, word.word)
                TextButton(onClick = onRelease, modifier = Modifier.semantics { contentDescription = description }) {
                    Text(stringResource(R.string.words_release))
                }
            }
        }
    }
}

/** "gesperrt" or "pausiert, zurück am 30.12.2026". */
@Composable
internal fun holdText(word: LearnedWord): String {
    val returnsOn = word.returnsOn
    return if (word.hold == HoldKind.PAUSED && returnsOn != null) {
        val format = DateTimeFormatter.ofPattern(stringResource(R.string.words_date_pattern))
        stringResource(R.string.words_status_paused_until, returnsOn.format(format))
    } else {
        stringResource(R.string.words_status_blocked)
    }
}

/** Shown before the first answer: nothing has grown yet. */
@Composable
private fun EmptyGarden(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Sprout(size = 72.dp)
            Text(
                text = stringResource(R.string.words_empty),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@get:StringRes
private val WordFilter.label: Int
    get() =
        when (this) {
            WordFilter.ALL -> R.string.words_filter_all
            WordFilter.IN_TRAINING -> R.string.words_filter_in_training
            WordFilter.MASTERED -> R.string.words_filter_mastered
            WordFilter.PAUSED -> R.string.words_filter_paused
            WordFilter.BLOCKED -> R.string.words_filter_blocked
        }

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WordsScreenPreview() {
    SprachgartenTheme {
        WordsScreen(
            state =
                WordsUiState(
                    words =
                        listOf(
                            LearnedWord("es-000002", "la casa", "Haus", LearningStatus.MASTERED),
                            LearnedWord("es-000001", "hablar", "sprechen", LearningStatus.IN_TRAINING),
                            LearnedWord("es-000003", "por favor", "bitte", LearningStatus.IN_TRAINING),
                            LearnedWord(
                                "es-000004",
                                "el ayuntamiento",
                                "Rathaus",
                                LearningStatus.IN_TRAINING,
                                HoldKind.PAUSED,
                                LocalDate.of(2027, 1, 22),
                            ),
                            LearnedWord(
                                "es-000005",
                                "el bisabuelo",
                                "Urgroßvater",
                                LearningStatus.UNKNOWN,
                                HoldKind.BLOCKED,
                            ),
                        ),
                ),
            onSelectFilter = {},
            onRelease = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WordsScreenEmptyPreview() {
    SprachgartenTheme {
        WordsScreen(state = WordsUiState(words = emptyList()), onSelectFilter = {}, onRelease = {}, onBack = {})
    }
}
