package de.dtonal.sprachgarten.core.data.photo

/**
 * How a photo is prepared before it goes to the AI service (doc-13 P2.1, P9.1, P12).
 *
 * @property maxEdgePx the long side at most, in pixels (`photoMaxImageEdgePx`)
 * @property jpegQuality quality of the new JPEG, 0 to 100 (`photoJpegQuality`)
 */
data class PhotoImageSettings(
    val maxEdgePx: Int = PHOTO_MAX_EDGE_PX,
    val jpegQuality: Int = 85,
) {
    init {
        require(maxEdgePx > 0) { "maxEdgePx must be positive." }
        require(jpegQuality in 0..100) { "jpegQuality must be between 0 and 100." }
    }

    companion object {
        /** `photoMaxImageEdgePx` of a photo lesson (doc-13 P12). */
        const val PHOTO_MAX_EDGE_PX = 1568
    }
}

/** Width and height of an image in pixels. */
data class PixelSize(
    val width: Int,
    val height: Int,
) {
    init {
        require(width > 0 && height > 0) { "An image needs a positive size." }
    }

    /**
     * This size scaled down so the long side is at most [maxEdge], keeping the aspect ratio; never
     * scaled up. Each side stays at least one pixel.
     */
    fun fitInto(maxEdge: Int): PixelSize {
        val longSide = maxOf(width, height)
        if (longSide <= maxEdge) return this
        val scale = maxEdge.toDouble() / longSide
        return PixelSize(
            width = Math.round(width * scale).toInt().coerceIn(1, maxEdge),
            height = Math.round(height * scale).toInt().coerceIn(1, maxEdge),
        )
    }
}
