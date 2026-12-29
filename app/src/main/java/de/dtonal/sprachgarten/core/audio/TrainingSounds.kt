package de.dtonal.sprachgarten.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.core.data.app.TrainingEffectsRepository
import de.dtonal.sprachgarten.core.model.AnswerResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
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

/**
 * The cues follow the media volume like the speech (SG-108.1). As sonification they went to the
 * system stream, which "Do not disturb", silent and vibrate mode mute while media stays audible.
 */
internal fun cueAttributes(): AudioAttributes =
    AudioAttributes
        .Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

/** Cues play only with loaded samples, sound on and the cue switch on. */
internal fun cuesAudible(
    ready: Boolean,
    soundOff: Boolean,
    cuesOn: Boolean?,
): Boolean = ready && !soundOff && cuesOn == true

/** Why the samples are not usable, or null if all of them loaded; the cues then stay silent. */
internal fun loadProblem(
    files: Set<String>,
    ids: Collection<Int>?,
    decoded: Collection<Int>?,
): String? {
    val missing = TrainingCue.entries.map { "${it.name.lowercase()}.wav" }.filterNot { it in files }
    return when {
        missing.isNotEmpty() -> "missing assets $missing"
        ids == null -> null
        0 in ids -> "SoundPool could not open a sample"
        decoded == null -> "decoding timed out"
        decoded.toSet() != ids.toSet() -> "decoding failed"
        else -> null
    }
}

/** Small offline samples. Speech always has priority, advancing discards a deferred cue. */
@Singleton
class TrainingSounds
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val setting: SoundSetting,
        private val effects: TrainingEffectsRepository,
    ) {
        private val queue = CueQueue()
        private val preparation = Mutex()
        private val ready = MutableStateFlow(false)
        val available = ready.asStateFlow()
        private var pool: SoundPool? = null
        private var samples = emptyMap<TrainingCue, Int>()

        suspend fun prepare() =
            withContext(Dispatchers.IO) {
                preparation.withLock {
                    if (ready.value) return@withLock
                    try {
                        val files =
                            context.assets
                                .list("training")
                                .orEmpty()
                                .toSet()
                        val missing = loadProblem(files, ids = null, decoded = null)
                        if (missing != null) Log.w(TAG, "Training cues stay silent: $missing") else loadSamples()
                    } catch (e: IOException) {
                        // Optional samples must never prevent training or speech.
                        Log.w(TAG, "Training cues stay silent: assets not readable", e)
                    }
                }
            }

        private val TrainingCue.fileName get() = "${name.lowercase()}.wav"

        private suspend fun loadSamples() {
            val candidate =
                SoundPool
                    .Builder()
                    .setMaxStreams(1)
                    .setAudioAttributes(cueAttributes())
                    .build()
            val decoded = Channel<Int>(TrainingCue.entries.size)
            try {
                candidate.setOnLoadCompleteListener { _, id, status ->
                    decoded.trySend(if (status == 0) id else 0)
                }
                val ids =
                    TrainingCue.entries.associateWith { cue ->
                        context.assets.openFd("training/${cue.fileName}").use { candidate.load(it, 1) }
                    }
                val completed =
                    if (0 in ids.values) {
                        null
                    } else {
                        withTimeoutOrNull(LOAD_TIMEOUT_MILLIS) { List(ids.size) { decoded.receive() } }
                    }
                val problem = loadProblem(TrainingCue.entries.map { it.fileName }.toSet(), ids.values, completed)
                if (problem != null) {
                    Log.w(TAG, "Training cues stay silent: $problem")
                    return
                }
                pool = candidate
                samples = ids
                ready.value = true
            } finally {
                candidate.setOnLoadCompleteListener(null)
                if (pool !== candidate) candidate.release()
            }
        }

        private var stream = 0

        /** Plays [cue] now or after the current speech; true only if a stream started right away. */
        @Synchronized
        fun play(cue: TrainingCue): Boolean {
            if (!cuesAudible(ready.value, setting.soundOff.value, effects.effects.value?.sounds)) return false
            val requested = queue.request(cue) ?: return false
            val sample = samples[requested] ?: return false
            stream = pool?.play(sample, 0.35f, 0.35f, 1, 0, 1f) ?: 0
            return stream != 0
        }

        @Synchronized
        fun stop() {
            queue.cancel()
            if (stream != 0) pool?.stop(stream)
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

        private companion object {
            const val TAG = "TrainingSounds"

            /**
             * SoundPool reports decoded samples on the main looper (the listener is set off a looper
             * thread), so during a cold start the reports wait until the first frames are done, in the
             * emulator up to 5 s after decoding finished (SG-108). The limit only guards against reports
             * that never come; the main thread blocked this long would be an ANR anyway.
             */
            const val LOAD_TIMEOUT_MILLIS = 30_000L
        }
    }
