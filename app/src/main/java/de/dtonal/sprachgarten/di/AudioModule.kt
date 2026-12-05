package de.dtonal.sprachgarten.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.audio.SpeechOutput
import de.dtonal.sprachgarten.core.audio.SystemSpeechOutput

/** Binds the speech output; in the MVP the system text-to-speech (doc-3 E13). */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class AudioModule {
    @Binds
    abstract fun speechOutput(impl: SystemSpeechOutput): SpeechOutput
}
