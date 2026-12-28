package de.dtonal.sprachgarten.core.audio

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.dtonal.sprachgarten.core.data.app.TrainingEffects
import de.dtonal.sprachgarten.core.data.app.TrainingEffectsRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The five training cues ship in the APK (SG-108), decode on a device and each one starts playing.
 * Without a complete set the sound switch stays hidden, so a missing or broken file would silently
 * disable all cues.
 */
@RunWith(AndroidJUnit4::class)
internal class TrainingSoundsAssetTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val setting = SoundSetting()
    private val effects = TrainingEffectsRepository(context)
    private val sounds = TrainingSounds(context, setting, effects)
    private lateinit var stored: TrainingEffects

    @Before
    fun prepare() =
        runBlocking {
            effects.load()
            stored = checkNotNull(effects.effects.value)
            effects.save(TrainingEffects(animations = true, sounds = true))
            sounds.prepare()
        }

    @After
    fun restore() {
        sounds.reset()
        effects.save(stored)
    }

    @Test
    fun allFiveCuesAreShippedAndDecode() {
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
        assertTrue("Cues did not decode", sounds.available.value)
    }

    @Test
    fun everyCueStartsPlaying() {
        TrainingCue.entries.forEach { cue ->
            sounds.reset()
            assertTrue("$cue did not start", sounds.play(cue))
        }
    }

    @Test
    fun bothSwitchesSilenceTheCues() {
        setting.setSoundOff(true)
        assertFalse(sounds.play(TrainingCue.SPROUT))
        setting.setSoundOff(false)

        effects.save(TrainingEffects(animations = true, sounds = false))
        assertFalse(sounds.play(TrainingCue.SPROUT))
        effects.save(TrainingEffects(animations = false, sounds = true))
        assertTrue(sounds.play(TrainingCue.SPROUT))
    }

    @Test
    fun noCueStartsDuringSpeech() {
        // Which cue follows the voice is covered by TrainingSoundsTest (CueQueue).
        sounds.speechStarted("word")
        assertFalse(sounds.play(TrainingCue.GLOW))
        sounds.speechEnded("word")
        assertTrue(sounds.play(TrainingCue.SHAKE))
    }
}
