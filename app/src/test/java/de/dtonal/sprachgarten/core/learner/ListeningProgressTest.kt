package de.dtonal.sprachgarten.core.learner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListeningProgressTest {
    @Test
    fun `starts at the first sentence with nothing heard`() {
        val progress = ListeningProgress(sentenceCount = 3)

        assertEquals(0, progress.current)
        assertEquals(0, progress.heardCount)
        assertFalse(progress.hasPrevious)
        assertTrue(progress.hasNext)
        assertFalse(progress.slow)
    }

    @Test
    fun `next and previous stay within the text`() {
        val progress = ListeningProgress(sentenceCount = 2)

        val last = progress.next().next()
        assertEquals(1, last.current)
        assertFalse(last.hasNext)
        assertEquals(0, last.previous().previous().current)
    }

    @Test
    fun `counts each sentence heard once, also when heard again`() {
        val progress =
            ListeningProgress(sentenceCount = 4)
                .played()
                .next()
                .played()
                .previous()
                .played()

        assertEquals(setOf(0, 1), progress.heard)
        assertEquals(2, progress.heardCount)
    }

    @Test
    fun `skipping a sentence does not count it as heard`() {
        val progress = ListeningProgress(sentenceCount = 3).next().next().played()

        assertEquals(1, progress.heardCount)
    }

    @Test
    fun `the slower rate can be switched on and off`() {
        val progress = ListeningProgress(sentenceCount = 1)

        assertTrue(progress.toggleSlow().slow)
        assertFalse(progress.toggleSlow().toggleSlow().slow)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `a text without sentences cannot be heard`() {
        ListeningProgress(sentenceCount = 0)
    }
}
