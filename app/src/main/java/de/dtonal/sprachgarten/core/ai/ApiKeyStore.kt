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
    /** Reading it the first time may read from the disk; [AiService] does that off the main thread. */
    val state: StateFlow<ApiKeyState>

    /** The key, or null if none is set or it cannot be decrypted. */
    suspend fun read(): String?

    /**
     * Stores [key] in place of the previous one; whitespace from copying is removed (SG-14.1).
     * Throws [KeyStorageException] if it cannot be encrypted or written.
     */
    suspend fun save(key: String)

    suspend fun clear()

    /** Marks the stored key as rejected, but only if it is still [key], the one that was sent. */
    suspend fun markRejected(key: String)

    /** The key could not be stored, e.g. because the Keystore failed. */
    class KeyStorageException(
        cause: Throwable,
    ) : Exception(cause)

    companion object {
        /** The key as stored: without line breaks or spaces that came along when copying it. */
        fun normalize(key: String): String = key.filterNot { it.isWhitespace() }
    }
}
