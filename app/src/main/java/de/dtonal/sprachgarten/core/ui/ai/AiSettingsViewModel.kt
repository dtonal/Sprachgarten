package de.dtonal.sprachgarten.core.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiRequest
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.ai.AiResult
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.AiStatus
import de.dtonal.sprachgarten.core.ai.ApiKeyStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Outcome of the connection test in the settings. */
sealed interface ConnectionTest {
    data object Idle : ConnectionTest

    data object Running : ConnectionTest

    data object Succeeded : ConnectionTest

    data class Failed(
        val error: AiError,
    ) : ConnectionTest
}

/**
 * What the AI settings show (doc-3 E16): the state of the key, never the key itself, the requests
 * of today and the connection test.
 *
 * @property status null until read
 * @property saving the key is being stored or removed
 * @property saveFailed the last key could not be stored
 */
data class AiSettingsUiState(
    val status: AiStatus? = null,
    val saving: Boolean = false,
    val saveFailed: Boolean = false,
    val test: ConnectionTest = ConnectionTest.Idle,
) {
    /** While the key changes or a test runs, the key cannot be changed again. */
    val keyLocked: Boolean get() = saving || test == ConnectionTest.Running
}

/**
 * AI settings (SG-74): enter or paste the API key of this device, remove it and test the
 * connection. The test is a real request and counts against the daily limit; on the devices it is
 * the first real request after entering the key.
 */
@HiltViewModel
class AiSettingsViewModel
    @Inject
    constructor(
        private val service: AiService,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(AiSettingsUiState())
        val state: StateFlow<AiSettingsUiState> = mutableState.asStateFlow()

        init {
            viewModelScope.launch {
                service.status.collect { status -> mutableState.update { it.copy(status = status) } }
            }
        }

        /** The settings open; a new learning day may have begun since. */
        fun refresh() {
            if (mutableState.value.test != ConnectionTest.Running) {
                mutableState.update { it.copy(test = ConnectionTest.Idle, saveFailed = false) }
            }
            viewModelScope.launch { service.refreshStatus() }
        }

        /** Stores [key] in place of the previous one; blank input is ignored. */
        fun saveKey(key: String) {
            if (ApiKeyStore.normalize(key).isEmpty() || mutableState.value.keyLocked) return
            changeKey { service.saveKey(key) }
        }

        fun removeKey() {
            if (mutableState.value.keyLocked) return
            changeKey { service.removeKey() }
        }

        fun testConnection() {
            if (mutableState.value.keyLocked) return
            mutableState.update { it.copy(test = ConnectionTest.Running) }
            viewModelScope.launch {
                val test =
                    when (val result = service.send(CONNECTION_TEST)) {
                        is AiResult.Success -> ConnectionTest.Succeeded
                        is AiResult.Failure -> ConnectionTest.Failed(result.error)
                    }
                mutableState.update { it.copy(test = test) }
            }
        }

        private fun changeKey(change: suspend () -> Unit) {
            mutableState.update { it.copy(saving = true, saveFailed = false, test = ConnectionTest.Idle) }
            viewModelScope.launch {
                val failed =
                    try {
                        change()
                        false
                    } catch (e: ApiKeyStore.KeyStorageException) {
                        true
                    }
                mutableState.update { it.copy(saving = false, saveFailed = failed) }
            }
        }

        internal companion object {
            /** As small as possible: one word back, no data of the learner (doc-3 E16). */
            val CONNECTION_TEST =
                AiRequest(
                    kind = AiRequestKind.CONNECTION_TEST,
                    instructions = "Answer with exactly the one word the user asks for, nothing else.",
                    input = "Reply with the Spanish word: listo",
                    maxOutputTokens = 1_024,
                )
        }
    }
