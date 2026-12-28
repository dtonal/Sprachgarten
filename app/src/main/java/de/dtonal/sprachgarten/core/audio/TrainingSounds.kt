package de.dtonal.sprachgarten.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.core.data.app.TrainingEffectsRepository
import de.dtonal.sprachgarten.core.model.AnswerResult
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

enum class TrainingCue {
    SPROUT,
    GLOW,
    SHAKE,
    BLOOM,
    FINISH,
    ;

    companion object {
        fun answer(
            result: AnswerResult,
            bloom: Boolean,
        ): TrainingCue? =
            when (result) {
                AnswerResult.CORRECT -> if (bloom) BLOOM else SPROUT
                AnswerResult.NEAR_MISS -> GLOW
                AnswerResult.WRONG -> SHAKE
                AnswerResult.OTHER_MATCHING_WORD, AnswerResult.KNOWN_ALREADY -> null
            }
    }
}

/** A replaced utterance can finish after its successor has started. */
internal class CueQueue {
    private var speaking: String? = null
    private var pending: TrainingCue? = null

    fun speechStarted(id: String) {
        speaking = id
        cancel()
    }

    fun request(cue: TrainingCue): TrainingCue? {
        if (speaking == null) return cue
        pending = cue
        return null
    }

    fun speechEnded(id: String?): TrainingCue? {
        if (id == null || speaking != id) return null
        speaking = null
        return pending.also { cancel() }
    }

    fun cancel() {
        pending = null
    }

    fun reset() {
        cancel()
        speaking = null
    }
}

/** Small offline samples. Speech always has priority, advancing discards a deferred cue. */
@Singleton
class TrainingSounds
    @Inject
    constructor(
        @ApplicationContext context: Context,
        private val setting: SoundSetting,
        private val effects: TrainingEffectsRepository,
    ) {
        private val queue = CueQueue()
        private val pool =
            SoundPool
                .Builder()
                .setMaxStreams(1)
                .setAudioAttributes(
                    AudioAttributes
                        .Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                ).build()
        private val samples =
            TrainingCue.entries.associateWith { cue ->
                try {
                    context.assets.openFd("training/${cue.name.lowercase()}.wav").use { pool.load(it, 1) }
                } catch (_: IOException) {
                    // A missing sample must never prevent training or speech.
                    null
                }
            }

        // The switch is only useful once the full set ships in the APK (SG-108).
        val available = samples.values.all { it != null && it > 0 }
        private var stream = 0

        @Synchronized
        fun play(cue: TrainingCue) {
            if (!available || setting.soundOff.value || !effects.effects.value.sounds) return
            val ready = queue.request(cue) ?: return
            val sample = samples[ready] ?: return
            stream = pool.play(sample, 0.35f, 0.35f, 1, 0, 1f)
        }

        @Synchronized
        fun stop() {
            queue.cancel()
            if (stream != 0) pool.stop(stream)
            stream = 0
        }

        @Synchronized
        fun speechStarted(id: String) {
            stop()
            queue.speechStarted(id)
        }

        @Synchronized
        fun speechEnded(id: String?) {
            queue.speechEnded(id)?.let(::play)
        }

        @Synchronized
        fun reset() {
            stop()
            queue.reset()
        }
    }
