package de.dtonal.sprachgarten.core.data.ai

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import java.security.GeneralSecurityException

/** The Keystore exists only on a device or emulator, so this cipher is tested there. */
@RunWith(AndroidJUnit4::class)
class AndroidKeystoreCipherTest {
    private val cipher = AndroidKeystoreCipher()

    @Test
    fun encryptedTextDecryptsToThePlainText() {
        val plain = "sk-ant-test-only".toByteArray()

        val encrypted = cipher.encrypt(plain)

        assertFalse(String(encrypted, Charsets.ISO_8859_1).contains("sk-ant"))
        assertArrayEquals(plain, cipher.decrypt(encrypted))
    }

    @Test
    fun theSameTextEncryptsDifferentlyEachTime() {
        val plain = "sk-ant-test-only".toByteArray()

        assertFalse(cipher.encrypt(plain).contentEquals(cipher.encrypt(plain)))
    }

    @Test(expected = GeneralSecurityException::class)
    fun aChangedTextDoesNotDecrypt() {
        val encrypted = cipher.encrypt("sk-ant-test-only".toByteArray())
        encrypted[encrypted.size - 1] = (encrypted[encrypted.size - 1].toInt() xor 1).toByte()

        cipher.decrypt(encrypted)
    }
}
