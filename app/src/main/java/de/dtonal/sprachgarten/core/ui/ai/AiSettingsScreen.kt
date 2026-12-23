package de.dtonal.sprachgarten.core.ui.ai

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiStatus
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.ui.theme.LeafShape
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme

/** What the learner can do in the AI settings. */
data class AiSettingsActions(
    val onSaveKey: (String) -> Unit,
    val onRemoveKey: () -> Unit,
    val onTestConnection: () -> Unit,
    val onBack: () -> Unit,
)

/**
 * AI settings (SG-74, doc-3 E16): state of the API key of this device, requests of today, entering
 * or pasting a new key, removing it and testing the connection. The key is never shown, not even
 * while typing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSettingsScreen(
    state: AiSettingsUiState,
    actions: AiSettingsActions,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ai_settings_title)) },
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
                text = stringResource(R.string.ai_settings_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.status?.let { status ->
                StatusCard(status = status)
                if (status.keyState != ApiKeyState.MISSING) {
                    ConnectionSection(
                        test = state.test,
                        enabled = !state.keyLocked,
                        onTest = actions.onTestConnection,
                    )
                }
                KeyInput(
                    keySet = status.keyState != ApiKeyState.MISSING,
                    locked = state.keyLocked,
                    saveFailed = state.saveFailed,
                    onSave = actions.onSaveKey,
                    onRemove = actions.onRemoveKey,
                )
            }
            Text(
                text = stringResource(R.string.ai_settings_privacy),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatusCard(
    status: AiStatus,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = LeafShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val (title, description) =
                when (status.keyState) {
                    ApiKeyState.SET -> R.string.ai_key_state_set to R.string.ai_key_state_set_description
                    ApiKeyState.MISSING -> R.string.ai_key_state_missing to R.string.ai_key_state_missing_description
                    ApiKeyState.REJECTED -> R.string.ai_key_state_rejected to R.string.ai_key_state_rejected_description
                }
            Text(stringResource(title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(description), style = MaterialTheme.typography.bodyMedium)
            Text(
                text =
                    stringResource(
                        R.string.ai_requests_today,
                        status.usedToday,
                        status.dailyLimit,
                        status.wordsUsedToday,
                        status.wordLimit,
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (status.limitReached) {
                Text(
                    text = stringResource(R.string.ai_limit_reached),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ConnectionSection(
    test: ConnectionTest,
    enabled: Boolean,
    onTest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onTest, enabled = enabled && test != ConnectionTest.Running) {
                Text(stringResource(R.string.ai_test_connection))
            }
            if (test == ConnectionTest.Running) CircularProgressIndicator(modifier = Modifier.size(24.dp))
        }
        val result =
            when (test) {
                ConnectionTest.Idle, ConnectionTest.Running -> {
                    null
                }

                ConnectionTest.Succeeded -> {
                    stringResource(R.string.ai_test_succeeded)
                }

                is ConnectionTest.Failed -> {
                    stringResource(
                        R.string.ai_test_failed,
                        stringResource(errorText(test.error)),
                    )
                }
            }
        result?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        Text(
            text = stringResource(R.string.ai_test_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Input for a new key; hidden while typing and emptied after saving, so it is never shown. */
@Composable
private fun KeyInput(
    keySet: Boolean,
    locked: Boolean,
    saveFailed: Boolean,
    onSave: (String) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Deliberately not saveable: the key must not end up in the saved instance state.
    var input by remember { mutableStateOf("") }
    var confirmRemove by remember { mutableStateOf(false) }
    val save = {
        onSave(input)
        input = ""
    }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(if (keySet) R.string.ai_key_replace_heading else R.string.ai_key_enter_heading),
            style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.ai_key_input_label)) },
            singleLine = true,
            enabled = !locked,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions =
                KeyboardOptions(
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
            keyboardActions = KeyboardActions(onDone = { if (!locked && input.isNotBlank()) save() }),
        )
        if (saveFailed) {
            Text(
                text = stringResource(R.string.ai_key_save_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = save, enabled = !locked && input.isNotBlank()) {
                Text(stringResource(R.string.ai_key_save))
            }
            if (keySet) {
                TextButton(onClick = { confirmRemove = true }, enabled = !locked) {
                    Text(stringResource(R.string.ai_key_remove))
                }
            }
        }
    }
    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(stringResource(R.string.ai_key_remove_title)) },
            text = { Text(stringResource(R.string.ai_key_remove_text)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = false
                    onRemove()
                }) { Text(stringResource(R.string.ai_key_remove)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) { Text(stringResource(R.string.ai_key_remove_cancel)) }
            },
        )
    }
}

private fun errorText(error: AiError): Int =
    when (error) {
        AiError.NO_KEY -> R.string.ai_error_no_key
        AiError.KEY_REJECTED -> R.string.ai_error_key_rejected
        AiError.DAILY_LIMIT_REACHED -> R.string.ai_error_daily_limit
        AiError.NO_NETWORK -> R.string.ai_error_no_network
        AiError.TIMEOUT -> R.string.ai_error_timeout
        AiError.RATE_LIMITED -> R.string.ai_error_rate_limited
        AiError.SERVICE_ERROR -> R.string.ai_error_service
        AiError.INVALID_RESPONSE -> R.string.ai_error_invalid_response
    }

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AiSettingsScreenPreview() {
    SprachgartenTheme {
        AiSettingsScreen(
            state =
                AiSettingsUiState(
                    status =
                        AiStatus(
                            keyState = ApiKeyState.SET,
                            usedToday = 3,
                            dailyLimit = 20,
                            wordsUsedToday = 0,
                            wordLimit = 100,
                        ),
                    test = ConnectionTest.Succeeded,
                ),
            actions = AiSettingsActions(onSaveKey = {}, onRemoveKey = {}, onTestConnection = {}, onBack = {}),
        )
    }
}
