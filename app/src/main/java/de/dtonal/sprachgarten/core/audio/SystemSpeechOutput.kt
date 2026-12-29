package de.dtonal.sprachgarten.core.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [SpeechOutput] with the built-in Android text-to-speech (doc-3 E13). Speaks only with voices
 * installed on the device, so it works offline; the app has no internet permission (doc-3 E18).
 *
 * The engine is started on first use. If it fails to start, the next call tries again, so a voice
 * installed while the app runs is picked up without a restart.
 */
@Singleton
internal class SystemSpeechOutput
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val sounds: TrainingSounds,
    ) : SpeechOutput {
        private val mutex = Mutex()
        private var engine: TextToSpeech? = null
        private val utterances = AtomicInteger()

        // The engine calls the listener on its own thread; tryEmit never blocks it.
        private val mutableErrors =
            MutableSharedFlow<SpeechError>(
                extraBufferCapacity = ERROR_BUFFER,
                onBufferOverflow = BufferOverflow.DROP_OLDEST,
            )
        override val errors: Flow<SpeechError> = mutableErrors.asSharedFlow()

        override suspend fun availability(locale: Locale): SpeechAvailability =
            withEngine { tts -> voiceFor(tts, locale).availability }

        override suspend fun speak(
            text: String,
            locale: Locale,
            rate: SpeechRate,
        ): SpeechAvailability =
            withEngine { tts ->
                val choice = voiceFor(tts, locale)
                when {
                    !choice.canSpeak -> {
                        choice.availability
                    }

                    !select(tts, choice, locale) -> {
                        SpeechAvailability.UNAVAILABLE
                    }

                    !startSpeech(tts, text, rate) -> {
                        SpeechAvailability.UNAVAILABLE
                    }

                    else -> {
                        choice.availability
                    }
                }
            }

        private fun startSpeech(
            tts: TextToSpeech,
            text: String,
            rate: SpeechRate,
        ): Boolean {
            // The rate stays with the engine, so it is set for every text, also back to normal.
            tts.setSpeechRate(rate.factor)
            val id = nextUtteranceId()
            sounds.speechStarted(id)
            var started = false
            try {
                started = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.SUCCESS
                return started
            } finally {
                if (!started) sounds.speechEnded(id)
            }
        }

        override fun stop() {
            sounds.reset()
            engine?.stop()
        }

        /** Runs [block] on the main thread with a started engine; any failure means [UNAVAILABLE]. */
        private suspend fun withEngine(block: (TextToSpeech) -> SpeechAvailability): SpeechAvailability =
            withContext(Dispatchers.Main) {
                try {
                    startedEngine()?.let(block) ?: SpeechAvailability.UNAVAILABLE
                } catch (e: CancellationException) {
                    throw e
                } catch (_: RuntimeException) {
                    // The engine runs in another app; a broken engine must not crash the training.
                    SpeechAvailability.UNAVAILABLE
                }
            }

        private suspend fun startedEngine(): TextToSpeech? =
            mutex.withLock {
                engine ?: startEngine()?.also { engine = it }
            }

        private suspend fun startEngine(): TextToSpeech? {
            val status = CompletableDeferred<Int>()
            val tts = TextToSpeech(context) { status.complete(it) }
            return if (withTimeoutOrNull(START_TIMEOUT_MILLIS) { status.await() } == TextToSpeech.SUCCESS) {
                tts.setOnUtteranceProgressListener(ErrorListener())
                tts
            } else {
                tts.shutdown()
                null
            }
        }

        /**
         * The engine reports a language as available even if it only has a network voice for it,
         * which then fails silently offline. So the voices are checked first; only engines without
         * a voice list are asked for the language as a whole.
         */
        private fun voiceFor(
            tts: TextToSpeech,
            locale: Locale,
        ): VoiceChoice {
            val voices = tts.voices.orEmpty().map { it.toCandidate() }
            return chooseVoice(voices, locale) ?: VoiceChoice(speechAvailabilityOf(tts.isLanguageAvailable(locale)))
        }

        private fun select(
            tts: TextToSpeech,
            choice: VoiceChoice,
            locale: Locale,
        ): Boolean {
            val voice = choice.voiceName?.let { name -> tts.voices.orEmpty().find { it.name == name } }
            return if (voice != null) {
                tts.setVoice(voice) == TextToSpeech.SUCCESS
            } else {
                tts.setLanguage(locale) >= TextToSpeech.LANG_AVAILABLE
            }
        }

        /**
         * Pseudo voices that stand for "the engine's default voice of the language" (Google TTS:
         * `es-ES-language`) may resolve to a network voice, so they do not count as offline.
         */
        private fun Voice.toCandidate(): VoiceCandidate {
            val features = features.orEmpty()
            return VoiceCandidate(
                name = name,
                locale = locale,
                usableOffline =
                    !isNetworkConnectionRequired &&
                        TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in features &&
                        FEATURE_LEGACY_SET_LANGUAGE !in features,
                quality = quality,
            )
        }

        /**
         * Passes on errors during the synthesis (SG-38). An utterance replaced by the next one ends
         * with onStop, not onError, so it is no error here.
         */
        private inner class ErrorListener : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) = sounds.speechEnded(utteranceId)

            override fun onError(
                utteranceId: String?,
                errorCode: Int,
            ) {
                sounds.speechEnded(utteranceId)
                mutableErrors.tryEmit(speechErrorOf(errorCode))
            }

            @Deprecated("Replaced by onError(String, Int) in API 21; still abstract, so it must be implemented.")
            override fun onError(utteranceId: String?) {
                sounds.speechEnded(utteranceId)
                mutableErrors.tryEmit(SpeechError.FAILED)
            }
        }

        private fun nextUtteranceId(): String = "sprachgarten-${utterances.incrementAndGet()}"

        private companion object {
            const val START_TIMEOUT_MILLIS = 5_000L
            const val ERROR_BUFFER = 8

            /** Not public in the Android API; set by the framework on voices made for setLanguage. */
            const val FEATURE_LEGACY_SET_LANGUAGE = "legacySetLanguageVoice"
        }
    }

/**
 * Maps a result of [TextToSpeech.isLanguageAvailable] to [SpeechAvailability], for engines without
 * a voice list. A voice that only matches the language, not the country, speaks another variant
 * (doc-3 E14).
 */
internal fun speechAvailabilityOf(languageResult: Int): SpeechAvailability =
    when (languageResult) {
        TextToSpeech.LANG_COUNTRY_AVAILABLE, TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> SpeechAvailability.AVAILABLE
        TextToSpeech.LANG_AVAILABLE -> SpeechAvailability.OTHER_VARIANT
        TextToSpeech.LANG_MISSING_DATA -> SpeechAvailability.MISSING_DATA
        TextToSpeech.LANG_NOT_SUPPORTED -> SpeechAvailability.NOT_SUPPORTED
        else -> SpeechAvailability.UNAVAILABLE
    }

/** Maps an error code of [UtteranceProgressListener.onError] to [SpeechError] (SG-38). */
internal fun speechErrorOf(errorCode: Int): SpeechError =
    when (errorCode) {
        TextToSpeech.ERROR_NETWORK, TextToSpeech.ERROR_NETWORK_TIMEOUT -> SpeechError.NEEDS_NETWORK
        TextToSpeech.ERROR_NOT_INSTALLED_YET -> SpeechError.NOT_INSTALLED_YET
        else -> SpeechError.FAILED
    }
