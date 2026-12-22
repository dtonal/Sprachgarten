package de.dtonal.sprachgarten.core.ai

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** What the settings show of the AI connection (doc-3 E16). */
data class AiStatus(
    val keyState: ApiKeyState,
    val usedToday: Int,
    val dailyLimit: Int,
) {
    val limitReached: Boolean get() = usedToday >= dailyLimit
}

/**
 * The way of the app to the AI service (doc-3 E16, doc-12 I9). Adds what every request needs:
 * a key on the device, the daily limit and marking the key as rejected after HTTP 401. Without a
 * key, with a rejected key or with the limit reached no request is sent.
 *
 * AI content adds to the training and never replaces it (doc-12): callers fall back to the lexicon
 * on every [AiResult.Failure], and the training never waits for this service.
 */
@Singleton
class AiService
    @Inject
    constructor(
        private val client: AiClient,
        private val keyStore: ApiKeyStore,
        private val quota: AiRequestQuota,
    ) {
        private val mutableStatus = MutableStateFlow(currentStatus())

        val status: StateFlow<AiStatus> = mutableStatus.asStateFlow()

        suspend fun send(request: AiRequest): AiResult {
            val failure =
                when (keyStore.state.value) {
                    ApiKeyState.MISSING -> AiError.NO_KEY
                    ApiKeyState.REJECTED -> AiError.KEY_REJECTED
                    ApiKeyState.SET -> null
                }
            if (failure != null) return AiResult.Failure(failure)
            val key = keyStore.read() ?: return AiResult.Failure(AiError.NO_KEY).also { refreshStatus() }
            if (!quota.tryAcquire()) return AiResult.Failure(AiError.DAILY_LIMIT_REACHED).also { refreshStatus() }
            val result = client.send(request, key)
            if ((result as? AiResult.Failure)?.error == AiError.KEY_REJECTED) keyStore.markRejected()
            refreshStatus()
            return result
        }

        /** Stores a new key; it counts as set until the service rejects it. */
        suspend fun saveKey(key: String) {
            keyStore.save(key)
            refreshStatus()
        }

        suspend fun removeKey() {
            keyStore.clear()
            refreshStatus()
        }

        /** Counts again, e.g. when the settings open on a new learning day. */
        fun refreshStatus() {
            mutableStatus.update { currentStatus() }
        }

        private fun currentStatus() =
            AiStatus(keyState = keyStore.state.value, usedToday = quota.usedToday(), dailyLimit = quota.dailyLimit)
    }
