package de.dtonal.sprachgarten.core.data.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.ai.AiImageMediaType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream
import java.io.File

/** Decoding and encoding with the real Android graphics code of Robolectric (native mode). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class PhotoPreparerTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val preparer = PhotoPreparer(context, PhotoImageSettings(maxEdgePx = 1568, jpegQuality = 85))

    @Test
    fun `a photo is turned by its orientation, scaled down and sent without metadata`() =
        runTest {
            // Landscape as stored, portrait as seen: orientation 6 turns it 90 degrees clockwise.
            val original = photoWithMetadata(width = 3000, height = 2000, orientation = 6)
            // The encoder of the test photo adds an ICC profile of its own; it goes as well.
            val before = JpegMetadata.metadataSegments(original)
            assertTrue(
                before.toString(),
                before.containsAll(listOf("APP1 Exif", "APP1 http://ns.adobe.com/xap/1.0/", "COM")),
            )

            val prepared = checkNotNull(preparer.prepare(write(original)))

            assertEquals(PixelSize(1045, 1568), prepared.size)
            assertEquals(AiImageMediaType.JPEG, prepared.image.mediaType)
            val sent = prepared.image.data
            assertEquals(emptyList<String>(), JpegMetadata.metadataSegments(sent))
            assertTrue("GPS text left in the image", !String(sent, Charsets.ISO_8859_1).contains("GPS"))
            val decoded = BitmapFactory.decodeByteArray(sent, 0, sent.size)
            assertEquals(1045, decoded.width)
            assertEquals(1568, decoded.height)
            // Turned clockwise: the bottom left quarter (blue) is now top left, the top left (red) top right.
            assertColor(Color.BLUE, decoded.getPixel(decoded.width / 4, decoded.height / 4))
            assertColor(Color.RED, decoded.getPixel(decoded.width * 3 / 4, decoded.height / 4))
        }

    @Test
    fun `a reading text asks for its own edge of 2048 pixels, also without metadata`() =
        runTest {
            val original = photoWithMetadata(width = 3000, height = 2000, orientation = 1)

            val prepared = checkNotNull(preparer.prepare(write(original), maxEdgePx = 2048))

            assertEquals(PixelSize(2048, 1365), prepared.size)
            assertEquals(emptyList<String>(), JpegMetadata.metadataSegments(prepared.image.data))
            assertEquals(PixelSize(1568, 1045), checkNotNull(preparer.prepare(write(original))).size)
        }

    @Test
    fun `a small photo keeps its size`() =
        runTest {
            val prepared =
                checkNotNull(preparer.prepare(write(photoWithMetadata(width = 800, height = 600, orientation = 1))))

            assertEquals(PixelSize(800, 600), prepared.size)
            assertEquals(emptyList<String>(), JpegMetadata.metadataSegments(prepared.image.data))
        }

    @Test
    fun `a file that is no image or does not exist brings no photo`() =
        runTest {
            assertNull(preparer.prepare(write("kein Bild".toByteArray())))
            assertNull(preparer.prepare(Uri.fromFile(File(context.cacheDir, "missing.jpg"))))
        }

    private fun write(bytes: ByteArray): Uri {
        val file = File.createTempFile("photo", ".jpg", context.cacheDir)
        file.writeBytes(bytes)
        return Uri.fromFile(file)
    }

    private fun assertColor(
        expected: Int,
        actual: Int,
    ) {
        val close =
            listOf(Color::red, Color::green, Color::blue).all { channel ->
                kotlin.math.abs(channel(expected) - channel(actual)) < COLOR_TOLERANCE
            }
        assertTrue("Expected ${Integer.toHexString(expected)}, got ${Integer.toHexString(actual)}", close)
    }

    /**
     * A JPEG of four coloured quarters (red, green / blue, yellow) with EXIF (orientation, maker),
     * XMP with a location and a comment, as a camera could write them.
     */
    private fun photoWithMetadata(
        width: Int,
        height: Int,
        orientation: Int,
    ): ByteArray {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint()
        val quarters = listOf(Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW)
        quarters.forEachIndexed { i, color ->
            paint.color = color
            val left = (i % 2) * width / 2f
            val top = (i / 2) * height / 2f
            canvas.drawRect(left, top, left + width / 2f, top + height / 2f, paint)
        }
        val encoded = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }.toByteArray()
        val metadata =
            segment(0xE1, exif(orientation)) +
                segment(
                    0xE1,
                    "http://ns.adobe.com/xap/1.0/\u0000<exif:GPSLatitude>52,30.5N</exif:GPSLatitude>".toByteArray(),
                ) +
                segment(0xFE, "GPS 52.5 13.4".toByteArray())
        // Right after SOI, in front of everything the encoder wrote.
        return encoded.copyOfRange(0, 2) + metadata + encoded.copyOfRange(2, encoded.size)
    }

    /** EXIF in big endian with orientation and maker (`Make`) in the first IFD. */
    private fun exif(orientation: Int): ByteArray {
        val make = "Pixel 8\u0000".toByteArray()
        val out = ByteArrayOutputStream()
        out.write("Exif\u0000\u0000".toByteArray())
        val tiff = java.nio.ByteBuffer.allocate(TIFF_HEADER + 2 + 2 * IFD_ENTRY + 4 + make.size)
        tiff.put("MM".toByteArray()).putShort(0x2A).putInt(TIFF_HEADER)
        tiff.putShort(2)
        tiff
            .putShort(0x010F)
            .putShort(TYPE_ASCII)
            .putInt(make.size)
            .putInt(TIFF_HEADER + 2 + 2 * IFD_ENTRY + 4)
        tiff
            .putShort(0x0112)
            .putShort(TYPE_SHORT)
            .putInt(1)
            .putShort(orientation.toShort())
            .putShort(0)
        tiff.putInt(0)
        tiff.put(make)
        out.write(tiff.array())
        return out.toByteArray()
    }

    private fun segment(
        marker: Int,
        payload: ByteArray,
    ): ByteArray {
        val length = payload.size + 2
        return byteArrayOf(0xFF.toByte(), marker.toByte(), (length shr 8).toByte(), length.toByte()) + payload
    }

    private companion object {
        const val TIFF_HEADER = 8
        const val IFD_ENTRY = 12
        const val TYPE_ASCII: Short = 2
        const val TYPE_SHORT: Short = 3
        const val COLOR_TOLERANCE = 40
    }
}
