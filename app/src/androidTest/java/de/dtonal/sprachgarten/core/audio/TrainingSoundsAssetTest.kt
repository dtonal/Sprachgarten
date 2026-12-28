package de.dtonal.sprachgarten.core.audio

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.dtonal.sprachgarten.core.data.app.TrainingEffectsRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The five training cues ship in the APK (SG-108) and decode on a device. Without a complete set
 * the sound switch stays hidden, so a missing or broken file would silently disable all cues.
 */
@RunWith(AndroidJUnit4::class)
internal class TrainingSoundsAssetTest {
    @Test
    fun allFiveCuesAreShippedAndDecode() =
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val files =
                context.assets
                    .list("training")
                    .orEmpty()
                    .toSet()
            TrainingCue.entries.forEach { cue ->
                val name = "${cue.name.lowercase()}.wav"
                assertTrue("$name missing", name in files)
                // SoundPool needs an uncompressed asset to open it as a file descriptor.
                context.assets.openFd("training/$name").use { assertTrue(name, it.length > 0) }
            }

            val sounds = TrainingSounds(context, SoundSetting(), TrainingEffectsRepository(context))
            sounds.prepare()

            assertTrue("Cues did not decode", sounds.available.value)
        }
}
