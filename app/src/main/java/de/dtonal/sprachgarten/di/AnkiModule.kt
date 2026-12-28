package de.dtonal.sprachgarten.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.anki.AnkiDroid
import de.dtonal.sprachgarten.core.data.anki.AnkiSettingsStore
import de.dtonal.sprachgarten.core.data.anki.ContentResolverAnkiDroid
import de.dtonal.sprachgarten.core.data.anki.PreferencesAnkiSettingsStore

/** Access to AnkiDroid and the settings of the takeover (doc-3 E21, SG-81.1). */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class AnkiModule {
    @Binds
    abstract fun ankiDroid(impl: ContentResolverAnkiDroid): AnkiDroid

    @Binds
    abstract fun ankiSettingsStore(impl: PreferencesAnkiSettingsStore): AnkiSettingsStore
}
