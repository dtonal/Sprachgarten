package de.dtonal.sprachgarten.core.data.ai

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject

/** Encrypts the API key before it is stored (doc-3 E16). */
interface KeyCipher {
    /** The encrypted [plain] text, with everything [decrypt] needs. */
    fun encrypt(plain: ByteArray): ByteArray

    /** Throws if [encrypted] does not come from [encrypt] with the same key. */
    fun decrypt(encrypted: ByteArray): ByteArray
}

/**
 * [KeyCipher] with AES-GCM and a key from the Android Keystore (doc-3 E16): the key material never
 * leaves the Keystore, so the stored text is useless without this device. It is created on first
 * use and lost with the app data; then the stored API key can no longer be decrypted and counts
 * as missing.
 */
class AndroidKeystoreCipher
    @Inject
    constructor() : KeyCipher {
        override fun encrypt(plain: ByteArray): ByteArray {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            val iv = cipher.iv
            check(iv.size == IV_BYTES) { "Unexpected IV length ${iv.size}" }
            return iv + cipher.doFinal(plain)
        }

        override fun decrypt(encrypted: ByteArray): ByteArray {
            require(encrypted.size > IV_BYTES) { "Encrypted text too short" }
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(TAG_BITS, encrypted, 0, IV_BYTES))
            return cipher.doFinal(encrypted, IV_BYTES, encrypted.size - IV_BYTES)
        }

        @Synchronized
        private fun secretKey(): SecretKey {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            (keyStore.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
            val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            generator.init(
                KeyGenParameterSpec
                    .Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(KEY_BITS)
                    .build(),
            )
            return generator.generateKey()
        }

        private companion object {
            const val ANDROID_KEYSTORE = "AndroidKeyStore"
            const val ALIAS = "sprachgarten-ai-api-key"
            const val TRANSFORMATION = "AES/GCM/NoPadding"
            const val KEY_BITS = 256
            const val IV_BYTES = 12
            const val TAG_BITS = 128
        }
    }
