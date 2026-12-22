package de.dtonal.sprachgarten.core.data.ai

import android.content.Context
import android.util.Base64
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.ai.ApiKeyStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.ProviderException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [ApiKeyStore] in its own preferences file, the key encrypted with [KeyCipher] (doc-3 E16).
 *
 * The file is not backed up: the backup rules only include the learner database (doc-3 E9), a
 * test checks that [FILE_NAME] stays out. After a reinstall or on a new device the developer enters
 * a new key.
 */
@Singleton
class EncryptedApiKeyStore
    @Inject
    constructor(
        @ApplicationContext context: Context,
        private val cipher: KeyCipher,
    ) : ApiKeyStore {
        private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

        // Read on first use, not in the constructor, so injecting the store reads nothing on the main thread.
        private val mutableState by lazy { MutableStateFlow(storedState()) }
        override val state: StateFlow<ApiKeyState> get() = mutableState.asStateFlow()

        override suspend fun read(): String? = withContext(Dispatchers.IO) { decryptStored() }

        override suspend fun save(key: String) {
            val normalized = ApiKeyStore.normalize(key)
            require(normalized.isNotEmpty()) { "The key must not be blank." }
            withContext(Dispatchers.IO) {
                val encrypted =
                    try {
                        cipher.encrypt(normalized.toByteArray(Charsets.UTF_8))
                    } catch (e: GeneralSecurityException) {
                        throw ApiKeyStore.KeyStorageException(e)
                    } catch (e: ProviderException) {
                        throw ApiKeyStore.KeyStorageException(e)
                    }
                val written =
                    preferences.edit().run {
                        putString(KEY_ENCRYPTED, Base64.encodeToString(encrypted, Base64.NO_WRAP))
                        putBoolean(KEY_REJECTED, false)
                        commit()
                    }
                if (!written) throw ApiKeyStore.KeyStorageException(IOException("Preferences not written"))
                mutableState.value = ApiKeyState.SET
            }
        }

        override suspend fun clear() {
            withContext(Dispatchers.IO) { forget() }
        }

        override suspend fun markRejected(key: String) {
            withContext(Dispatchers.IO) {
                if (decryptStored() == ApiKeyStore.normalize(key)) {
                    preferences.edit(commit = true) { putBoolean(KEY_REJECTED, true) }
                    mutableState.value = ApiKeyState.REJECTED
                }
            }
        }

        private fun decryptStored(): String? {
            val stored = preferences.getString(KEY_ENCRYPTED, null) ?: return null
            return try {
                cipher.decrypt(Base64.decode(stored, Base64.NO_WRAP)).toString(Charsets.UTF_8)
            } catch (e: GeneralSecurityException) {
                // Wrong tag, or the Keystore key is gone (e.g. app data restored elsewhere): this
                // text will never decrypt again, so the key counts as missing.
                forget()
                null
            } catch (e: IllegalArgumentException) {
                forget()
                null
            } catch (e: ProviderException) {
                // A failure inside the Keystore may pass; keep the key and try again next time.
                null
            }
        }

        private fun forget() {
            preferences.edit(commit = true) { clear() }
            mutableState.value = ApiKeyState.MISSING
        }

        private fun storedState(): ApiKeyState =
            when {
                !preferences.contains(KEY_ENCRYPTED) -> ApiKeyState.MISSING
                preferences.getBoolean(KEY_REJECTED, false) -> ApiKeyState.REJECTED
                else -> ApiKeyState.SET
            }

        companion object {
            /** Preferences file of the key; keep it out of the backup rules. */
            const val FILE_NAME = "ai_api_key"
            private const val KEY_ENCRYPTED = "encrypted_key"
            private const val KEY_REJECTED = "rejected"
        }
    }
