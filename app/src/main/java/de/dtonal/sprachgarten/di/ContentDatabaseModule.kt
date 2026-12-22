package de.dtonal.sprachgarten.di

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.content.ContentDatabase
import de.dtonal.sprachgarten.core.data.content.RoomSentencePoolRepository
import de.dtonal.sprachgarten.core.data.content.SentencePoolRepository
import javax.inject.Singleton

/** Provides the content database (doc-12 I12) and binds the sentence pool. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class ContentDatabaseModule {
    @Binds
    abstract fun sentencePool(impl: RoomSentencePoolRepository): SentencePoolRepository

    companion object {
        @Provides
        @Singleton
        fun contentDatabase(
            @ApplicationContext context: Context,
        ): ContentDatabase = ContentDatabase.open(context)
    }
}
