package de.dtonal.sprachgarten.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.ai.AiQuotaStore
import de.dtonal.sprachgarten.core.ai.AiRequestQuota
import de.dtonal.sprachgarten.core.ai.ApiKeyStore
import de.dtonal.sprachgarten.core.ai.ClaudeSettings
import de.dtonal.sprachgarten.core.data.ai.AndroidKeystoreCipher
import de.dtonal.sprachgarten.core.data.ai.EncryptedApiKeyStore
import de.dtonal.sprachgarten.core.data.ai.KeyCipher
import de.dtonal.sprachgarten.core.data.ai.PreferencesAiQuotaStore
import de.dtonal.sprachgarten.core.session.SessionRules
import java.time.Clock
import javax.inject.Singleton

/**
 * Key, daily limit and settings of the AI connection (doc-3 E16). Which [de.dtonal.sprachgarten.core.ai.AiClient]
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

    companion object {
        @Provides
        fun aiLimits(): AiLimits = AiLimits()

        @Provides
        fun claudeSettings(): ClaudeSettings = ClaudeSettings()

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
