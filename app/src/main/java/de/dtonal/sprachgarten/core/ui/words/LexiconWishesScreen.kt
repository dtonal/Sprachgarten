package de.dtonal.sprachgarten.core.ui.words

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.learner.LexiconWish
import de.dtonal.sprachgarten.core.learner.WishOrigin
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** What the user can do with the lexicon wishes. */
internal data class LexiconWishesActions(
    val onDelete: (String) -> Unit,
    val onTakeOver: (LexiconWish) -> Unit,
    val onExport: () -> Unit,
    val onConsumeShare: () -> Unit,
    val onBack: () -> Unit,
)

/**
 * Words from photos the lexicon lacks (doc-13 P5.2): lemma, meaning, number of finds and date. A
 * wish can be deleted or taken over as own word; the export hands the list to the share sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LexiconWishesScreen(
    state: LexiconWishesState,
    actions: LexiconWishesActions,
    modifier: Modifier = Modifier,
) {
    state.share?.let { file -> ShareEffect(file, actions.onConsumeShare) }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.wishes_title)) },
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
        // Until loaded only a failure is shown, so a failed first load does not leave the screen blank.
        val wishes = state.wishes ?: emptyList<LexiconWish>().takeIf { state.message != null } ?: return@Scaffold
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = 24.dp,
                    end = 24.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.wishes_explanation),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            state.message?.let { message -> item { Text(stringResource(message)) } }
            if (wishes.isEmpty()) {
                if (state.wishes != null) {
                    item { Text(stringResource(R.string.wishes_empty), style = MaterialTheme.typography.titleMedium) }
                }
            } else {
                item { ExportRow(wishes, busy = state.busy, onExport = actions.onExport) }
                items(wishes, key = { it.id }) { wish ->
                    WishRow(
                        wish = wish,
                        busy = state.busy,
                        onDelete = { actions.onDelete(wish.id) },
                        onTakeOver = { actions.onTakeOver(wish) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ExportRow(
    wishes: List<LexiconWish>,
    busy: Boolean,
    onExport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val lastExport = wishes.mapNotNull { it.lastExportedAt }.maxOrNull()
        Text(
            text =
                if (lastExport == null) {
                    stringResource(R.string.wishes_never_exported)
                } else {
                    stringResource(R.string.wishes_last_export, date(lastExport))
                },
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onExport, enabled = !busy) { Text(stringResource(R.string.wishes_export)) }
    }
}

/** One wish: lemma, meaning, finds and last date; take over as own word unless done, delete. */
@Composable
private fun WishRow(
    wish: LexiconWish,
    busy: Boolean,
    onDelete: () -> Unit,
    onTakeOver: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
            Text(text = wish.lemma, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = wish.meaning,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.wishes_finds, wish.finds, date(wish.lastSeen)),
                style = MaterialTheme.typography.labelMedium,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (wish.personalWordId == null) {
                    TextButton(onClick = onTakeOver, enabled = !busy) {
                        Text(stringResource(R.string.wishes_take_over))
                    }
                } else {
                    Text(
                        text = stringResource(R.string.wishes_taken_over),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                val description = stringResource(R.string.wishes_delete_description, wish.lemma)
                TextButton(
                    onClick = onDelete,
                    enabled = !busy,
                    modifier = Modifier.semantics { contentDescription = description },
                ) {
                    Text(stringResource(R.string.wishes_delete))
                }
            }
        }
    }
}

@Composable
private fun date(instant: Instant): String {
    val format = DateTimeFormatter.ofPattern(stringResource(R.string.words_date_pattern))
    return instant.atZone(ZoneId.systemDefault()).toLocalDate().format(format)
}

/** Opens the share sheet of Android for [file] once; the app itself uploads nothing (P5.3). */
@Composable
private fun ShareEffect(
    file: File,
    onConsumeShare: () -> Unit,
) {
    val context = LocalContext.current
    val title = stringResource(R.string.wishes_share_title)
    val currentOnShared by rememberUpdatedState(onConsumeShare)
    LaunchedEffect(file) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        val send =
            Intent(Intent.ACTION_SEND)
                .setType("application/json")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            context.startActivity(Intent.createChooser(send, title))
        } catch (_: ActivityNotFoundException) {
            // Nothing can receive the file; the list stays as it is.
        }
        currentOnShared()
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LexiconWishesScreenPreview() {
    val now = Instant.parse("2026-12-23T10:00:00Z")
    SprachgartenTheme {
        LexiconWishesScreen(
            state =
                LexiconWishesState(
                    wishes =
                        listOf(
                            LexiconWish(
                                "1",
                                "es",
                                "el churro",
                                PartOfSpeech.NOUN,
                                null,
                                "der Churro",
                                null,
                                WishOrigin.PHOTO,
                                now,
                                now,
                                3,
                                null,
                                null,
                            ),
                            LexiconWish(
                                "2",
                                "es",
                                "la ensaimada",
                                PartOfSpeech.NOUN,
                                null,
                                "die Ensaimada",
                                null,
                                WishOrigin.PHOTO,
                                now,
                                now,
                                1,
                                now,
                                "personal:es:x",
                            ),
                        ),
                ),
            actions = LexiconWishesActions({}, {}, {}, {}, {}),
        )
    }
}
