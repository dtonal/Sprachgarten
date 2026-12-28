package de.dtonal.sprachgarten.core.data.photo

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.core.ai.AiImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * The target file of a photo from the camera app, with the content URI the camera app writes to
 * (doc-13 P1 step 3). The file lies in the app's cache, so the photo never reaches the gallery.
 */
data class CameraTarget(
    val file: File,
    val uri: Uri,
)

/**
 * A photo ready to send: the scaled down copy without metadata (doc-13 P9.1) and the file it lies in
 * until it is deleted (P9.2).
 */
data class PendingPhoto(
    val file: File,
    val image: AiImage,
    val size: PixelSize,
)

/** Where a photo waits on the device until it is processed (doc-13 P9.2). */
interface PhotoStore {
    /** A new target for the camera app. */
    suspend fun newCameraTarget(): CameraTarget

    /**
     * Prepares the photo at [source] (P9.1) and keeps the scaled down copy in the cache. A photo
     * from the camera, [target], is deleted right after scaling, whether it could be read or not; a
     * photo from the gallery stays there unchanged. Null if the photo cannot be read.
     *
     * @param maxEdgePx the long side at most: `photoMaxImageEdgePx` for a photo lesson, by default,
     *   or `readingMaxImageEdgePx` for a reading text (doc-15 T2.1)
     */
    suspend fun prepare(
        source: Uri,
        target: CameraTarget?,
        maxEdgePx: Int = PhotoImageSettings.PHOTO_MAX_EDGE_PX,
    ): PendingPhoto?

    /** Deletes the copy of [photo]; runs to the end even if the caller is cancelled. */
    suspend fun delete(photo: PendingPhoto)

    /** Deletes the target of a photo the camera app did not take. */
    suspend fun discard(target: CameraTarget)

    /** Deletes every photo left over, e.g. after a crash (on app start, P9.2). */
    suspend fun clear()
}

/** [PhotoStore] in the cache folder [PhotoFolder.FOLDER], shared with the camera app by the FileProvider. */
class CachePhotoStore
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val preparer: PhotoPreparer,
    ) : PhotoStore {
        private val folder by lazy { PhotoFolder(File(context.cacheDir, PhotoFolder.FOLDER)) }

        override suspend fun newCameraTarget(): CameraTarget =
            io {
                val file = folder.newCaptureFile()
                CameraTarget(file, FileProvider.getUriForFile(context, "${context.packageName}.files", file))
            }

        override suspend fun prepare(
            source: Uri,
            target: CameraTarget?,
            maxEdgePx: Int,
        ): PendingPhoto? {
            val prepared =
                try {
                    preparer.prepare(source, maxEdgePx)
                } finally {
                    target?.let { discard(it) }
                }
            return prepared?.let { io { PendingPhoto(folder.writePrepared(it.image.data), it.image, it.size) } }
        }

        override suspend fun delete(photo: PendingPhoto) {
            io { folder.delete(photo.file) }
        }

        override suspend fun discard(target: CameraTarget) {
            io { folder.delete(target.file) }
        }

        override suspend fun clear() = io { folder.clear() }

        private suspend fun <T> io(block: () -> T): T = withContext(NonCancellable + Dispatchers.IO) { block() }
    }
