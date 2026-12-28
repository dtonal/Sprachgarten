package de.dtonal.sprachgarten.core.data.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ColorSpace
import android.graphics.ImageDecoder
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.core.ai.AiImage
import de.dtonal.sprachgarten.core.ai.AiImageMediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** A photo ready to send: a JPEG without metadata and its size after turning and scaling. */
data class PreparedPhoto(
    val image: AiImage,
    val size: PixelSize,
)

/**
 * Prepares a photo before it leaves the device (doc-13 P2.1, P9.1, doc-3 E16): decodes it, turns it
 * by the orientation in its metadata, scales it down to [PhotoImageSettings.maxEdgePx] at the long
 * side (or to the edge the caller asks for, e.g. `readingMaxImageEdgePx` for a reading text, doc-15
 * T2.1), encodes it again as JPEG and removes any metadata segment that is left ([JpegMetadata]).
 * Location, time and device from EXIF and XMP stay on the device.
 *
 * [ImageDecoder] applies the EXIF orientation itself and scales while decoding, so a large photo is
 * never decoded at full size. The result is in sRGB, the colour space the service expects.
 */
@Singleton
class PhotoPreparer(
    private val context: Context,
    private val settings: PhotoImageSettings,
) {
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : this(context, PhotoImageSettings())

    /**
     * The prepared photo at [uri], at most [maxEdgePx] at the long side, or null if it cannot be read
     * or is no image.
     */
    suspend fun prepare(
        uri: Uri,
        maxEdgePx: Int = settings.maxEdgePx,
    ): PreparedPhoto? =
        withContext(Dispatchers.IO) {
            require(maxEdgePx > 0) { "maxEdgePx must be positive." }
            val bitmap =
                try {
                    decode(ImageDecoder.createSource(context.contentResolver, uri), maxEdgePx)
                } catch (e: IOException) {
                    // Also ImageDecoder.DecodeException: no image or a broken file.
                    null
                } catch (e: SecurityException) {
                    // The permission for a picked photo is gone.
                    null
                } ?: return@withContext null
            try {
                PreparedPhoto(AiImage(encode(bitmap), AiImageMediaType.JPEG), PixelSize(bitmap.width, bitmap.height))
            } finally {
                bitmap.recycle()
            }
        }

    private fun decode(
        source: ImageDecoder.Source,
        maxEdgePx: Int,
    ): Bitmap =
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            // The size of the header is already turned by the orientation.
            val target = PixelSize(info.size.width, info.size.height).fitInto(maxEdgePx)
            decoder.setTargetSize(target.width, target.height)
            decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
            // A software bitmap, so it can be compressed and recycled at once.
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }

    private fun encode(bitmap: Bitmap): ByteArray {
        val out = ByteArrayOutputStream()
        check(bitmap.compress(Bitmap.CompressFormat.JPEG, settings.jpegQuality, out)) { "JPEG encoding failed." }
        return JpegMetadata.strip(out.toByteArray())
    }
}
