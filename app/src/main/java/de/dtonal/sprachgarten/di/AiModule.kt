package de.dtonal.sprachgarten.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.ai.AiAssets
import de.dtonal.sprachgarten.core.ai.AiClient
import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiQuotaStore
import de.dtonal.sprachgarten.core.ai.AiRequestQuota
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.ApiKeyStore
import de.dtonal.sprachgarten.core.ai.ClaudeSettings
import de.dtonal.sprachgarten.core.ai.NetworkStatus
import de.dtonal.sprachgarten.core.data.ai.AndroidKeystoreCipher
import de.dtonal.sprachgarten.core.data.ai.AndroidNetworkStatus
import de.dtonal.sprachgarten.core.data.ai.AssetAiAssets
import de.dtonal.sprachgarten.core.data.ai.EncryptedApiKeyStore
import de.dtonal.sprachgarten.core.data.ai.KeyCipher
import de.dtonal.sprachgarten.core.data.ai.PreferencesAiQuotaStore
import de.dtonal.sprachgarten.core.learner.ReadingRules
import de.dtonal.sprachgarten.core.session.SessionRules
import kotlinx.coroutines.Dispatchers
import java.time.Clock
import java.time.Duration
import javax.inject.Singleton

/**
 * Key, daily limit and settings of the AI connection (doc-3 E16). Which [AiClient]
 * runs is bound per build type in `AiClientModule`: the fake in the debug build, the Claude API in
 * the release build.
 */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class AiModule {
    @Binds
    abstract fun apiKeyStore(impl: EncryptedApiKeyStore): ApiKeyStore

    @Binds
    abstract fun keyCipher(impl: AndroidKeystoreCipher): KeyCipher

    @Binds
    abstract fun quotaStore(impl: PreferencesAiQuotaStore): AiQuotaStore

    @Binds
    abstract fun aiAssets(impl: AssetAiAssets): AiAssets

    @Binds
    abstract fun networkStatus(impl: AndroidNetworkStatus): NetworkStatus

    companion object {
        @Provides
        fun aiLimits(): AiLimits = AiLimits()

        /** The start values of "Text lesen" (doc-15 T11). */
        @Provides
        fun readingRules(): ReadingRules = ReadingRules.DEFAULT

        @Provides
        fun claudeSettings(reading: ReadingRules): ClaudeSettings =
            ClaudeSettings(readingRequestTimeout = Duration.ofSeconds(reading.readingRequestTimeoutSeconds.toLong()))

        @Provides
        fun aiPrompts(assets: AiAssets): AiPrompts = AiPrompts(assets)

        @Provides
        @Singleton
        fun aiService(
            client: AiClient,
            keyStore: ApiKeyStore,
            quota: AiRequestQuota,
        ): AiService = AiService(client, keyStore, quota, Dispatchers.IO)

        @Provides
        @Singleton
        fun requestQuota(
            store: AiQuotaStore,
            clock: Clock,
            rules: SessionRules,
            limits: AiLimits,
        ): AiRequestQuota = AiRequestQuota(store, clock, rules.dayStartHour, limits)
    }
}
