package de.dtonal.sprachgarten.di

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.content.AiContentTrigger
import de.dtonal.sprachgarten.core.data.content.ContentDatabase
import de.dtonal.sprachgarten.core.data.content.GapSentenceScheduler
import de.dtonal.sprachgarten.core.data.content.RoomSentencePoolRepository
import de.dtonal.sprachgarten.core.data.content.SentencePoolRepository
import javax.inject.Singleton

/** Provides the content database (doc-12 I12), binds the sentence pool and the background generation. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class ContentDatabaseModule {
    @Binds
    abstract fun sentencePool(impl: RoomSentencePoolRepository): SentencePoolRepository

    @Binds
    abstract fun aiContentTrigger(impl: GapSentenceScheduler): AiContentTrigger

    companion object {
        @Provides
        @Singleton
        fun contentDatabase(
            @ApplicationContext context: Context,
        ): ContentDatabase = ContentDatabase.open(context)
    }
}
