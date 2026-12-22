package de.dtonal.sprachgarten.core.ai

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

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
 *
 * Key store and daily count are read and written on [ioDispatcher], never on the caller's thread.
 */
class AiService(
    private val client: AiClient,
    private val keyStore: ApiKeyStore,
    private val quota: AiRequestQuota,
    private val ioDispatcher: CoroutineDispatcher,
) {
    private val mutableStatus = MutableStateFlow<AiStatus?>(null)

    /** Null until counted the first time through [refreshStatus] or a request. */
    val status: StateFlow<AiStatus?> = mutableStatus.asStateFlow()

    /** Who answers, to name it before a request on demand (doc-3 E20). */
    val provider: AiProvider get() = client.provider

    /** Whether a key is set, so background work can skip early without sending (doc-12 I9). */
    val keyState: ApiKeyState get() = keyStore.state.value

    suspend fun send(request: AiRequest): AiResult {
        val (key, failure) =
            withContext(ioDispatcher) {
                when (keyStore.state.value) {
                    ApiKeyState.MISSING -> {
                        null to AiError.NO_KEY
                    }

                    ApiKeyState.REJECTED -> {
                        null to AiError.KEY_REJECTED
                    }

                    ApiKeyState.SET -> {
                        val key = keyStore.read()
                        when {
                            key == null -> null to AiError.NO_KEY
                            !quota.tryAcquire() -> null to AiError.DAILY_LIMIT_REACHED
                            else -> key to null
                        }
                    }
                }
            }
        if (key == null) {
            refreshStatus()
            return AiResult.Failure(failure ?: AiError.NO_KEY)
        }
        val result = client.send(request, key)
        // Only the key that was sent is marked: a new key saved meanwhile stays as it is.
        if ((result as? AiResult.Failure)?.error == AiError.KEY_REJECTED) keyStore.markRejected(key)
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
    suspend fun refreshStatus() {
        mutableStatus.value =
            withContext(ioDispatcher) {
                AiStatus(keyState = keyStore.state.value, usedToday = quota.usedToday(), dailyLimit = quota.dailyLimit)
            }
    }
}
