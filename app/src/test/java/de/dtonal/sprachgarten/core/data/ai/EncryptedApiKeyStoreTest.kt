package de.dtonal.sprachgarten.core.data.ai

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.security.GeneralSecurityException

/**
 * Robolectric has no Android Keystore, so a stand-in cipher takes its place here; the Keystore
 * cipher itself is tested on the device (AndroidKeystoreCipherTest).
 */
@RunWith(RobolectricTestRunner::class)
internal class EncryptedApiKeyStoreTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val cipher = XorCipher()

    @Test
    fun `without a stored key the state is missing`() =
        runTest {
            val store = store()

            assertEquals(ApiKeyState.MISSING, store.state.value)
            assertNull(store.read())
        }

    @Test
    fun `a saved key is stored encrypted and read back without whitespace`() =
        runTest {
            store().save("  sk-ant-api03-abc\ndef \n")

            val store = store()
            assertEquals(ApiKeyState.SET, store.state.value)
            assertEquals("sk-ant-api03-abcdef", store.read())
            val file =
                context
                    .getSharedPreferences(
                        EncryptedApiKeyStore.FILE_NAME,
                        Context.MODE_PRIVATE,
                    ).all.values
                    .joinToString()
            assertFalse("The key is stored in plain text: $file", file.contains("sk-ant"))
        }

    @Test
    fun `a rejected key stays rejected until a new key is saved`() =
        runTest {
            val store = store()
            store.save("sk-ant-old")

            store.markRejected()
            assertEquals(ApiKeyState.REJECTED, store().state.value)

            store.save("sk-ant-new")
            assertEquals(ApiKeyState.SET, store().state.value)
        }

    @Test
    fun `marking without a key changes nothing`() =
        runTest {
            val store = store()

            store.markRejected()

            assertEquals(ApiKeyState.MISSING, store.state.value)
        }

    @Test
    fun `clearing removes the key`() =
        runTest {
            val store = store()
            store.save("sk-ant-abc")

            store.clear()

            assertEquals(ApiKeyState.MISSING, store.state.value)
            assertNull(store().read())
        }

    @Test
    fun `a key that can no longer be decrypted counts as missing`() =
        runTest {
            store().save("sk-ant-abc")
            cipher.broken = true

            val store = store()
            assertNull(store.read())
            assertEquals(ApiKeyState.MISSING, store.state.value)
        }

    @Test(expected = IllegalArgumentException::class)
    fun `a blank key is refused`() =
        runTest {
            store().save(" \n")
        }

    private fun store() = EncryptedApiKeyStore(context, cipher)

    private class XorCipher : KeyCipher {
        var broken = false

        override fun encrypt(plain: ByteArray) = plain.map { (it.toInt() xor MASK).toByte() }.toByteArray()

        override fun decrypt(encrypted: ByteArray): ByteArray {
            if (broken) throw GeneralSecurityException("Key gone")
            return encrypt(encrypted)
        }

        private companion object {
            const val MASK = 0x5A
        }
    }
}
