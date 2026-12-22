package de.dtonal.sprachgarten.core.ai

import kotlinx.coroutines.flow.StateFlow

/** State of the API key on this device; the only thing the app shows of it (doc-3 E16). */
enum class ApiKeyState {
    MISSING,
    SET,

    /** Set, but the service answered with HTTP 401. Stays until a new key is saved or removed. */
    REJECTED,
}

/**
 * The API key of this device (doc-3 E16, Schlüsselverwaltung): entered on the device, stored only
 * there and encrypted, never shown again and not backed up. Only [AiService] reads it.
 */
interface ApiKeyStore {
    val state: StateFlow<ApiKeyState>

    /** The key, or null if none is set or it can no longer be decrypted. */
    suspend fun read(): String?

    /** Stores [key] in place of the previous one; whitespace from copying is removed (SG-14.1). */
    suspend fun save(key: String)

    suspend fun clear()

    suspend fun markRejected()

    companion object {
        /** The key as stored: without line breaks or spaces that came along when copying it. */
        fun normalize(key: String): String = key.filterNot { it.isWhitespace() }
    }
}
