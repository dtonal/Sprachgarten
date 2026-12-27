package de.dtonal.sprachgarten.core.data.photo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** The photo folder in the cache and its cleaning up (doc-13 P9.2). */
class PhotoFolderTest {
    @get:Rule
    val temp = TemporaryFolder()

    private val root get() = File(temp.root, PhotoFolder.FOLDER)
    private val folder by lazy { PhotoFolder(root) }

    @Test
    fun `the camera writes into the shared subfolder, the scaled down copy lies beside it`() {
        val capture = folder.newCaptureFile()
        val copy = folder.writePrepared(byteArrayOf(1, 2, 3))

        assertEquals(File(root, PhotoFolder.CAPTURES), capture.parentFile)
        assertFalse("The camera app creates the file", capture.exists())
        assertTrue(copy.isFile)
        assertFalse(copy.parentFile == capture.parentFile)
        assertEquals(listOf(1, 2, 3), copy.readBytes().map { it.toInt() })
    }

    @Test
    fun `a photo is deleted on its own, a file outside the folder never`() {
        val copy = folder.writePrepared(byteArrayOf(1))
        val other = folder.writePrepared(byteArrayOf(2))
        val outside = temp.newFile("andere.jpg")

        assertTrue(folder.delete(copy))
        assertTrue("Deleting twice is fine", folder.delete(copy))
        assertFalse(folder.delete(outside))

        assertEquals(listOf(other), folder.files())
        assertTrue(outside.exists())
    }

    @Test
    fun `on app start every photo left over goes, from the camera as well as the copy`() {
        folder.newCaptureFile().writeBytes(byteArrayOf(1))
        folder.writePrepared(byteArrayOf(2))
        val outside = temp.newFile("andere.jpg")

        folder.clear()

        assertEquals(emptyList<File>(), folder.files())
        assertTrue(outside.exists())
        // Afterwards the folder works again.
        assertTrue(folder.writePrepared(byteArrayOf(3)).isFile)
    }

    @Test
    fun `cleaning up an empty or missing folder does nothing`() {
        folder.clear()

        assertEquals(emptyList<File>(), folder.files())
    }
}
