package de.dtonal.sprachgarten.core.audio

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * "Ohne Ton" (SG-51): the learner cannot listen right now, e.g. on the way without headphones.
 * Then nothing is played automatically and stage 2 is shown like stage 1 (doc-4 R2).
 *
 * Shared by the start screen and the training, so the switch shows the same in both. Deliberately
 * not stored: not being able to listen is temporary, so the setting lasts until the app is closed
 * and sound is on again after a restart (doc-4 R2).
 */
@Singleton
class SoundSetting
    @Inject
    constructor() {
        private val mutableSoundOff = MutableStateFlow(false)

        /** True while the learner has switched the sound off. */
        val soundOff: StateFlow<Boolean> = mutableSoundOff.asStateFlow()

        fun setSoundOff(off: Boolean) {
            mutableSoundOff.value = off
        }
    }
