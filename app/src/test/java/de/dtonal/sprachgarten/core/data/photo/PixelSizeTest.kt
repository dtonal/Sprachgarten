package de.dtonal.sprachgarten.core.data.photo

import org.junit.Assert.assertEquals
import org.junit.Test

internal class PixelSizeTest {
    @Test
    fun `a landscape photo is scaled to the long side, keeping the ratio`() =
        assertEquals(PixelSize(1568, 1176), PixelSize(4032, 3024).fitInto(1568))

    @Test
    fun `a portrait photo is scaled by its height`() =
        assertEquals(PixelSize(1176, 1568), PixelSize(3024, 4032).fitInto(1568))

    @Test
    fun `a small photo is not scaled up`() = assertEquals(PixelSize(800, 600), PixelSize(800, 600).fitInto(1568))

    @Test
    fun `a photo exactly at the limit stays as it is`() =
        assertEquals(PixelSize(1568, 1000), PixelSize(1568, 1000).fitInto(1568))

    @Test
    fun `a very narrow image keeps at least one pixel`() =
        assertEquals(PixelSize(1568, 1), PixelSize(100_000, 10).fitInto(1568))

    @Test
    fun `the default settings follow doc-13 P12`() {
        val settings = PhotoImageSettings()

        assertEquals(1568, settings.maxEdgePx)
        assertEquals(85, settings.jpegQuality)
    }
}
