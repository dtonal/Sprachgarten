package de.dtonal.sprachgarten.core.ui.anki

import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.data.anki.AnkiAvailability
import de.dtonal.sprachgarten.core.data.anki.AnkiDroidContract
import de.dtonal.sprachgarten.core.data.anki.AnkiFailure
import de.dtonal.sprachgarten.core.model.AnkiDeck
import de.dtonal.sprachgarten.ui.theme.LeafShape
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.text.DateFormat
import java.util.Date

/** What the learner can do in the AnkiDroid settings. */
data class AnkiSettingsActions(
    val onSetEnabled: (Boolean) -> Unit,
    val onRequestPermission: () -> Unit,
    val onPermissionAnswered: () -> Unit,
    val onChooseDeck: (Long, Boolean) -> Unit,
    val onImport: () -> Unit,
    val onBack: () -> Unit,
)

/**
 * Settings of the link to AnkiDroid (SG-81.1, doc-3 E21): switch, access to AnkiDroid and the
 * choice of decks. Without AnkiDroid, with an old version or without access a hint explains why
 * nothing is taken over; the rest of the app runs unchanged.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnkiSettingsScreen(
    state: AnkiSettingsUiState,
    actions: AnkiSettingsActions,
    modifier: Modifier = Modifier,
) {
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            actions.onPermissionAnswered()
        }
    LaunchedEffect(state.askPermission) {
        if (state.askPermission) permission.launch(AnkiDroidContract.PERMISSION)
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.anki_settings_title)) },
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
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = stringResource(R.string.anki_settings_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ToggleRow(
                label = stringResource(R.string.anki_enabled),
                checked = state.enabled,
                onChange = actions.onSetEnabled,
            )
            ImportFeedback(state, actions.onImport)
            if (!state.enabled) {
                Hint(stringResource(R.string.anki_hint_disabled))
            } else {
                when (state.availability) {
                    null -> {}

                    AnkiAvailability.NOT_INSTALLED -> {
                        Hint(stringResource(R.string.anki_hint_not_installed))
                    }

                    AnkiAvailability.TOO_OLD -> {
                        Hint(stringResource(R.string.anki_hint_too_old))
                    }

                    AnkiAvailability.NO_PERMISSION -> {
                        Hint(stringResource(R.string.anki_hint_no_permission)) {
                            OutlinedButton(onClick = actions.onRequestPermission) {
                                Text(stringResource(R.string.anki_grant_permission))
                            }
                        }
                    }

                    AnkiAvailability.READY -> {
                        DeckChoice(state = state, onChooseDeck = actions.onChooseDeck)
                    }
                }
            }
            Text(
                text = stringResource(R.string.anki_settings_privacy),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ImportFeedback(
    state: AnkiSettingsUiState,
    onImport: () -> Unit,
) {
    val status = state.takeover
    val last = status.last
    val summary =
        if (last == null) {
            stringResource(R.string.anki_import_schedule)
        } else {
            val formatter = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM)
            val time = formatter.format(Date.from(last.finished))
            with(last.counts) {
                stringResource(
                    R.string.anki_import_summary,
                    time,
                    imported,
                    reserved,
                    existing,
                    pending,
                    postponed,
                    suspendFailed,
                )
            }
        }
    Hint(summary) {
        if (status.running) {
            Text(stringResource(R.string.anki_import_running))
        } else if (state.enabled && state.availability == AnkiAvailability.READY && !state.decksFailed) {
            val error =
                when (status.failure) {
                    null -> null
                    AnkiFailure.NOT_INSTALLED -> R.string.anki_hint_not_installed
                    AnkiFailure.TOO_OLD -> R.string.anki_hint_too_old
                    AnkiFailure.NO_PERMISSION -> R.string.anki_hint_no_permission
                    else -> R.string.anki_hint_failed
                }
            if (error != null) Text(stringResource(error), color = MaterialTheme.colorScheme.error)
        }
        if (state.enabled && state.availability == AnkiAvailability.READY) {
            OutlinedButton(onClick = onImport, enabled = state.canImport) {
                Text(stringResource(R.string.anki_import_now))
            }
        }
    }
}

@Composable
private fun DeckChoice(
    state: AnkiSettingsUiState,
    onChooseDeck: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.anki_decks_heading), style = MaterialTheme.typography.titleMedium)
        val decks = state.decks
        when {
            state.decksFailed -> {
                Hint(stringResource(R.string.anki_hint_failed))
            }

            decks == null -> {}

            decks.isEmpty() -> {
                Hint(stringResource(R.string.anki_hint_no_decks))
            }

            else -> {
                decks.forEach { deck ->
                    val chosen = deck.id in state.chosenDeckIds
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .toggleable(chosen, role = Role.Checkbox) { onChooseDeck(deck.id, it) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = chosen, onCheckedChange = null)
                        Text(
                            text = deck.name,
                            modifier = Modifier.padding(start = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
                if (decks.none { it.id in state.chosenDeckIds }) {
                    Text(
                        text = stringResource(R.string.anki_hint_choose_deck),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun Hint(
    text: String,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = LeafShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text, style = MaterialTheme.typography.bodyMedium)
            action()
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AnkiSettingsScreenPreview() {
    SprachgartenTheme {
        AnkiSettingsScreen(
            state =
                AnkiSettingsUiState(
                    enabled = true,
                    availability = AnkiAvailability.READY,
                    decks = listOf(AnkiDeck(1, "Spanisch"), AnkiDeck(2, "Reise")),
                    chosenDeckIds = setOf(1),
                ),
            actions =
                AnkiSettingsActions(
                    onSetEnabled = {},
                    onRequestPermission = {},
                    onPermissionAnswered = {},
                    onChooseDeck = { _, _ -> },
                    onImport = {},
                    onBack = {},
                ),
        )
    }
}
