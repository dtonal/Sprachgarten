package de.dtonal.sprachgarten.core.data.photo

import java.io.ByteArrayOutputStream

/**
 * Removes metadata from a JPEG (doc-13 P9.1): all application segments except the JFIF header
 * (APP1 with EXIF and XMP, APP2 to APP15, e.g. ICC profile, MPF, Photoshop data) and comments.
 * The image data stays byte for byte. Encoding a bitmap again already writes no EXIF or XMP, but
 * may add an ICC profile; this filter is the second line of defence, so what leaves the device does
 * not depend on the encoder. Without the profile the image counts as sRGB, which it is after
 * [PhotoPreparer].
 */
object JpegMetadata {
    /**
     * [jpeg] without metadata segments. Throws [IllegalArgumentException] if it is no JPEG or its
     * header is cut off.
     */
    fun strip(jpeg: ByteArray): ByteArray {
        val out = ByteArrayOutputStream(jpeg.size)
        out.write(jpeg, 0, 2)
        val end =
            forEachSegment(jpeg) { marker, start, length ->
                if (!isMetadata(marker, jpeg, start)) out.write(jpeg, start, length)
            }
        // From the start of scan on: entropy coded data and the rest of the file, unchanged.
        out.write(jpeg, end, jpeg.size - end)
        return out.toByteArray()
    }

    /**
     * Names of the metadata segments in [jpeg] in their order, e.g. `APP1 Exif` or `COM`; empty if
     * there are none. For tests and checks.
     */
    fun metadataSegments(jpeg: ByteArray): List<String> {
        val found = mutableListOf<String>()
        forEachSegment(jpeg) { marker, start, _ ->
            if (isMetadata(marker, jpeg, start)) found += describe(marker, jpeg, start)
        }
        return found
    }

    /**
     * Calls [action] with marker, start and length of every segment of the header, from SOI up to
     * the start of scan. Returns the offset of the start of scan marker.
     */
    private inline fun forEachSegment(
        jpeg: ByteArray,
        action: (marker: Int, start: Int, length: Int) -> Unit,
    ): Int {
        require(jpeg.size >= 4 && jpeg.byte(0) == MARKER_PREFIX && jpeg.byte(1) == SOI) { "Not a JPEG." }
        var pos = 2
        while (true) {
            require(pos + 1 < jpeg.size) { "JPEG ends before the start of scan." }
            require(jpeg.byte(pos) == MARKER_PREFIX) { "Expected a marker at offset $pos." }
            // Fill bytes: any number of 0xFF in front of a marker.
            var markerPos = pos + 1
            while (markerPos < jpeg.size && jpeg.byte(markerPos) == MARKER_PREFIX) markerPos++
            require(markerPos < jpeg.size) { "JPEG ends before the start of scan." }
            val marker = jpeg.byte(markerPos)
            if (marker == SOS || marker == EOI) return pos
            if (marker in STANDALONE) {
                action(marker, pos, markerPos + 1 - pos)
                pos = markerPos + 1
                continue
            }
            require(markerPos + 2 < jpeg.size) { "Segment length cut off at offset $markerPos." }
            val length = (jpeg.byte(markerPos + 1) shl 8) or jpeg.byte(markerPos + 2)
            require(length >= 2) { "Invalid segment length at offset $markerPos." }
            val segmentEnd = markerPos + 1 + length
            require(segmentEnd <= jpeg.size) { "Segment cut off at offset $markerPos." }
            action(marker, pos, segmentEnd - pos)
            pos = segmentEnd
        }
    }

    private fun isMetadata(
        marker: Int,
        jpeg: ByteArray,
        start: Int,
    ): Boolean =
        when (marker) {
            COM -> true
            APP0 -> !payloadStartsWith(jpeg, start, JFIF)
            in APP1..APP15 -> true
            else -> false
        }

    private fun describe(
        marker: Int,
        jpeg: ByteArray,
        start: Int,
    ): String {
        if (marker == COM) return "COM"
        val name = "APP${marker - APP0}"
        val identifier = identifier(jpeg, start)
        return if (identifier.isEmpty()) name else "$name $identifier"
    }

    /** The zero terminated identifier at the start of an application segment, e.g. `Exif`. */
    private fun identifier(
        jpeg: ByteArray,
        start: Int,
    ): String {
        val payload = payloadStart(jpeg, start)
        val segmentEnd = payload - 2 + ((jpeg.byte(payload - 2) shl 8) or jpeg.byte(payload - 1))
        val text = StringBuilder()
        var i = payload
        while (i < segmentEnd && i < payload + MAX_IDENTIFIER && jpeg[i] != 0.toByte()) {
            val c = jpeg.byte(i)
            text.append(if (c in PRINTABLE) c.toChar() else '?')
            i++
        }
        return text.toString()
    }

    private fun payloadStartsWith(
        jpeg: ByteArray,
        start: Int,
        prefix: ByteArray,
    ): Boolean {
        val payload = payloadStart(jpeg, start)
        if (payload + prefix.size > jpeg.size) return false
        return prefix.indices.all { jpeg[payload + it] == prefix[it] }
    }

    /** Offset after marker and length of the segment at [start], skipping fill bytes. */
    private fun payloadStart(
        jpeg: ByteArray,
        start: Int,
    ): Int {
        var markerPos = start + 1
        while (jpeg.byte(markerPos) == MARKER_PREFIX) markerPos++
        return markerPos + 3
    }

    private fun ByteArray.byte(index: Int): Int = this[index].toInt() and 0xFF

    private const val MARKER_PREFIX = 0xFF
    private const val SOI = 0xD8
    private const val EOI = 0xD9
    private const val SOS = 0xDA
    private const val COM = 0xFE
    private const val APP0 = 0xE0
    private const val APP1 = 0xE1
    private const val APP15 = 0xEF
    private const val MAX_IDENTIFIER = 32

    /** Markers without a length: TEM and the restart markers RST0 to RST7. */
    private val STANDALONE = setOf(0x01) + (0xD0..0xD7)
    private val PRINTABLE = 0x20..0x7E
    private val JFIF = byteArrayOf('J'.code.toByte(), 'F'.code.toByte(), 'I'.code.toByte(), 'F'.code.toByte(), 0)
}
