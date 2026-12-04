package de.dtonal.sprachgarten.core.data.lexicon

import android.content.Context
import java.io.File

/**
 * Keeps the installed lexicon file in step with the lexicon asset of the installed app.
 *
 * Room copies a prepackaged database only when the file does not exist yet. A new lexicon version
 * comes with an app update (doc-3 E7), so the installed copy is deleted whenever the app
 * installation has changed since it was copied; Room then copies the new asset on the next open.
 * The learner database is a different file and is never touched.
 *
 * A marker file next to the database records the installation the copy belongs to. It is not
 * backed up, like the lexicon itself (doc-3 E9).
 */
internal class LexiconInstaller(
    private val databaseFile: File,
) {
    private val markerFile = File(databaseFile.path + MARKER_SUFFIX)

    /**
     * Deletes the installed lexicon if it was copied for another [installation] than the current
     * one and records [installation]. Call it before the database is opened. Returns true if an
     * old copy was deleted.
     */
    fun prepare(installation: String): Boolean {
        if (markerFile.isFile && markerFile.readText() == installation) return false
        val replaced = databaseFile.exists()
        databaseFiles().forEach { file ->
            check(!file.exists() || file.delete()) { "Cannot delete outdated lexicon file $file" }
        }
        databaseFile.parentFile?.mkdirs()
        // Written after deleting: if the app stops in between, the file is missing and Room copies
        // the asset anyway.
        markerFile.writeText(installation)
        return replaced
    }

    private fun databaseFiles(): List<File> =
        listOf("", "-wal", "-shm", "-journal").map { File(databaseFile.path + it) }

    companion object {
        const val MARKER_SUFFIX = ".installation"

        /**
         * Identifies the installed app: changes with every update, including reinstalls of the same
         * version (`adb install -r`).
         */
        fun currentInstallation(context: Context): String {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            return "${info.longVersionCode}:${info.lastUpdateTime}"
        }
    }
}
