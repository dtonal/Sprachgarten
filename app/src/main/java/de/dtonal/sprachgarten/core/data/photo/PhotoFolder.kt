package de.dtonal.sprachgarten.core.data.photo

import java.io.File
import java.util.UUID

/**
 * The folder in the app's cache where a photo waits until it is processed (doc-13 P9.2). The camera
 * app writes its picture to a file in [captures], which the FileProvider shares
 * (`res/xml/file_paths.xml`); the scaled down copy that goes to the service lies in [prepared]. The
 * cache is not backed up. Nothing here stays longer than one photo: each file is deleted after use,
 * and [clear] removes whatever is left, e.g. after a crash.
 *
 * @param root the folder, normally [FOLDER] in the cache directory
 */
class PhotoFolder(
    private val root: File,
) {
    private val captures = File(root, CAPTURES)
    private val prepared = File(root, PREPARED)

    /** A new, not yet existing file for the camera app to write to. */
    fun newCaptureFile(): File = File(captures.apply { mkdirs() }, "${UUID.randomUUID()}.jpg")

    /** Writes the scaled down copy [jpeg] to a new file and returns it. */
    fun writePrepared(jpeg: ByteArray): File =
        File(prepared.apply { mkdirs() }, "${UUID.randomUUID()}.jpg").apply { writeBytes(jpeg) }

    /** Deletes [file] if it lies in this folder; true if it is gone afterwards. */
    fun delete(file: File): Boolean {
        if (!file.isInside(root)) return false
        return !file.exists() || file.delete()
    }

    /** Deletes every photo left in the folder (app start, doc-13 P9.2). */
    fun clear() {
        root.deleteRecursively()
    }

    /** Files lying in the folder now, for tests and checks. */
    fun files(): List<File> = root.walkTopDown().filter { it.isFile }.toList()

    private fun File.isInside(folder: File): Boolean = canonicalFile.startsWith(folder.canonicalFile)

    companion object {
        /** Folder in the cache directory. */
        const val FOLDER = "photos"

        /** Subfolder for the camera app; `res/xml/file_paths.xml` shares only this one. */
        const val CAPTURES = "capture"

        private const val PREPARED = "prepared"
    }
}
