package de.dtonal.sprachgarten.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.anki.AnkiDroid
import de.dtonal.sprachgarten.core.data.anki.AnkiImportTrigger
import de.dtonal.sprachgarten.core.data.anki.AnkiImporter
import de.dtonal.sprachgarten.core.data.anki.AnkiReview
import de.dtonal.sprachgarten.core.data.anki.AnkiSettingsStore
import de.dtonal.sprachgarten.core.data.anki.AnkiVocabulary
import de.dtonal.sprachgarten.core.data.anki.ContentResolverAnkiDroid
import de.dtonal.sprachgarten.core.data.anki.IndexAnkiVocabulary
import de.dtonal.sprachgarten.core.data.anki.PreferencesAnkiSettingsStore

/** Access to AnkiDroid, the settings and the takeover itself (doc-3 E21, SG-81.1, SG-81.2). */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class AnkiModule {
    @Binds
    abstract fun ankiDroid(impl: ContentResolverAnkiDroid): AnkiDroid

    @Binds
    abstract fun ankiSettingsStore(impl: PreferencesAnkiSettingsStore): AnkiSettingsStore

    @Binds
    abstract fun ankiImportTrigger(impl: AnkiImporter): AnkiImportTrigger

    @Binds
    abstract fun ankiReview(impl: AnkiImporter): AnkiReview

    @Binds
    abstract fun ankiVocabulary(impl: IndexAnkiVocabulary): AnkiVocabulary
}
