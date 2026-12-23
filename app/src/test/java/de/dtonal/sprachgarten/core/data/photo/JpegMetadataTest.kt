package de.dtonal.sprachgarten.core.data.photo

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayOutputStream

internal class JpegMetadataTest {
    @Test
    fun `finds EXIF, XMP, other application segments and comments`() =
        assertEquals(
            listOf("APP1 Exif", "APP1 http://ns.adobe.com/xap/1.0/", "APP2 ICC_PROFILE", "APP13 Photoshop 3.0", "COM"),
            JpegMetadata.metadataSegments(photoWithMetadata()),
        )

    @Test
    fun `strip removes every metadata segment and keeps JFIF, tables and image data`() {
        val stripped = JpegMetadata.strip(photoWithMetadata())

        assertEquals(emptyList<String>(), JpegMetadata.metadataSegments(stripped))
        assertArrayEquals(jpeg(JFIF, QUANT_TABLE, FRAME, scan = SCAN_DATA), stripped)
    }

    @Test
    fun `a JPEG without metadata stays byte for byte the same`() {
        val clean = jpeg(JFIF, QUANT_TABLE, FRAME, scan = SCAN_DATA)

        assertArrayEquals(clean, JpegMetadata.strip(clean))
    }

    @Test
    fun `an APP0 segment other than JFIF counts as metadata`() {
        val withJfxx =
            jpeg(JFIF, segment(0xE0, "JFXX\u0000".toByteArray() + byteArrayOf(0x10)), FRAME, scan = SCAN_DATA)

        assertEquals(listOf("APP0 JFXX"), JpegMetadata.metadataSegments(withJfxx))
        assertArrayEquals(jpeg(JFIF, FRAME, scan = SCAN_DATA), JpegMetadata.strip(withJfxx))
    }

    @Test
    fun `fill bytes in front of a marker are allowed`() {
        val withFill = jpeg(JFIF, byteArrayOf(0xFF.toByte()) + EXIF, FRAME, scan = SCAN_DATA)

        assertEquals(listOf("APP1 Exif"), JpegMetadata.metadataSegments(withFill))
        assertArrayEquals(jpeg(JFIF, FRAME, scan = SCAN_DATA), JpegMetadata.strip(withFill))
    }

    @Test
    fun `metadata-like bytes in the image data are left alone`() {
        // 0xFF 0xE1 after the start of scan is image data, not a segment.
        val scan = SCAN_DATA + byteArrayOf(0xFF.toByte(), 0xE1.toByte(), 0, 4, 1, 2)
        val photo = jpeg(JFIF, FRAME, scan = scan)

        assertArrayEquals(photo, JpegMetadata.strip(photo))
    }

    @Test
    fun `no JPEG or a cut off header is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { JpegMetadata.strip("GIF89a".toByteArray()) }
        val cutOff = jpeg(JFIF, EXIF, scan = SCAN_DATA).copyOf(2 + JFIF.size + 6)
        assertThrows(IllegalArgumentException::class.java) { JpegMetadata.strip(cutOff) }
    }

    private fun photoWithMetadata(): ByteArray =
        jpeg(JFIF, EXIF, XMP, ICC, QUANT_TABLE, PHOTOSHOP, COMMENT, FRAME, scan = SCAN_DATA)

    private companion object {
        val JFIF = segment(0xE0, "JFIF\u0000".toByteArray() + byteArrayOf(1, 1, 0, 0, 1, 0, 1, 0, 0))

        /** EXIF with orientation, maker and GPS latitude reference as plain text bytes. */
        val EXIF = segment(0xE1, "Exif\u0000\u0000MM\u0000*Make=Pixel;GPSLatitude=52.5".toByteArray())
        val XMP =
            segment(
                0xE1,
                "http://ns.adobe.com/xap/1.0/\u0000<exif:GPSLatitude>52,30N</exif:GPSLatitude>".toByteArray(),
            )
        val ICC = segment(0xE2, "ICC_PROFILE\u0000\u0001\u0001profile".toByteArray())
        val PHOTOSHOP = segment(0xED, "Photoshop 3.0\u00008BIM".toByteArray())
        val COMMENT = segment(0xFE, "Aufgenommen in Berlin".toByteArray())
        val QUANT_TABLE = segment(0xDB, ByteArray(65) { it.toByte() })
        val FRAME = segment(0xC0, byteArrayOf(8, 0, 2, 0, 2, 1, 1, 0x11, 0))

        /** Start of scan with its header, entropy coded data with a stuffed 0xFF 0x00, end of image. */
        val SCAN_DATA =
            segment(0xDA, byteArrayOf(1, 1, 0, 0, 0x3F, 0)) +
                byteArrayOf(0x12, 0xFF.toByte(), 0x00, 0x34, 0xFF.toByte(), 0xD9.toByte())

        fun segment(
            marker: Int,
            payload: ByteArray,
        ): ByteArray {
            val length = payload.size + 2
            return byteArrayOf(0xFF.toByte(), marker.toByte(), (length shr 8).toByte(), length.toByte()) + payload
        }

        fun jpeg(
            vararg segments: ByteArray,
            scan: ByteArray,
        ): ByteArray {
            val out = ByteArrayOutputStream()
            out.write(byteArrayOf(0xFF.toByte(), 0xD8.toByte()))
            segments.forEach { out.write(it) }
            out.write(scan)
            return out.toByteArray()
        }
    }
}
