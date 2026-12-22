package de.dtonal.sprachgarten.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.ai.AiClient
import de.dtonal.sprachgarten.core.ai.ClaudeAiClient
import de.dtonal.sprachgarten.core.ai.ClaudeSettings
import javax.inject.Singleton

/** The release build calls the Claude API with the key entered on the device (doc-3 E16). */
@Module
@InstallIn(SingletonComponent::class)
internal object AiClientModule {
    @Provides
    @Singleton
    fun aiClient(settings: ClaudeSettings): AiClient = ClaudeAiClient(settings)
}
