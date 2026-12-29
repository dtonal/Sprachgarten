package de.dtonal.sprachgarten.core.audio

import android.media.AudioAttributes
import android.media.AudioManager
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The cues must follow the media volume like the speech (SG-108.1). On a phone with "Do not
 * disturb" the system stream was muted, so sonification cues stayed silent while speech played.
 */
@RunWith(RobolectricTestRunner::class)
internal class TrainingCueAttributesTest {
    @Test
    fun cuesPlayOnTheMediaStream() {
        val attributes = cueAttributes()
        assertEquals(AudioAttributes.USAGE_GAME, attributes.usage)
        assertEquals(AudioManager.STREAM_MUSIC, attributes.volumeControlStream)
    }
}
