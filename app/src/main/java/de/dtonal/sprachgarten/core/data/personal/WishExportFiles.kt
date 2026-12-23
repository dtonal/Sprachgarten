package de.dtonal.sprachgarten.core.data.personal

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Clock
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * Writes the export file of the lexicon wishes (doc-13 P5.3) to the app's cache, where the share
 * sheet can read it through the FileProvider (`res/xml/file_paths.xml`). The cache is not backed up;
 * an older export file is replaced, so at most one lies there.
 */
internal class WishExportFiles
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val clock: Clock,
    ) {
        suspend fun write(json: String): File =
            withContext(Dispatchers.IO) {
                val folder = File(context.cacheDir, FOLDER).apply { mkdirs() }
                folder.listFiles()?.forEach { it.delete() }
                val stamp = LocalDateTime.now(clock).format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm"))
                File(folder, "lexikon-wuensche-$stamp.json").apply { writeText(json) }
            }

        companion object {
            /** Folder in the cache; `res/xml/file_paths.xml` shares only this one. */
            const val FOLDER = "exports"
        }
    }
