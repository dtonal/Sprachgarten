package de.dtonal.sprachgarten.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.ai.AiClient
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import javax.inject.Singleton

/**
 * The debug build, and with it the emulator, always uses the fake and never calls the Claude API,
 * whatever key is entered (doc-3 E16). Keys from [FakeAiClient.FAILURE_KEYS] try the error cases.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object AiClientModule {
    @Provides
    @Singleton
    fun aiClient(): AiClient = FakeAiClient(delayMillis = SIMULATED_DELAY_MILLIS)

    /** Long enough to see the waiting state in the settings. */
    private const val SIMULATED_DELAY_MILLIS = 1_000L
}
