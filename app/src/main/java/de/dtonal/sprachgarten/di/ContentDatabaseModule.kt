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
import de.dtonal.sprachgarten.core.data.content.PhotoLessonArchiveRepository
import de.dtonal.sprachgarten.core.data.content.ReadingTextArchiveRepository
import de.dtonal.sprachgarten.core.data.content.RoomPhotoLessonArchiveRepository
import de.dtonal.sprachgarten.core.data.content.RoomReadingTextArchiveRepository
import de.dtonal.sprachgarten.core.data.content.RoomSentencePoolRepository
import de.dtonal.sprachgarten.core.data.content.RoomStoryArchiveRepository
import de.dtonal.sprachgarten.core.data.content.SentencePoolRepository
import de.dtonal.sprachgarten.core.data.content.StoryArchiveRepository
import de.dtonal.sprachgarten.core.session.PhotoLessonRules
import de.dtonal.sprachgarten.core.session.StoryRules
import javax.inject.Singleton

/**
 * Provides the content database (doc-12 I12), binds the sentence pool, the archives of stories, photo
 * lessons and reading texts and the background generation.
 */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class ContentDatabaseModule {
    @Binds
    abstract fun sentencePool(impl: RoomSentencePoolRepository): SentencePoolRepository

    @Binds
    abstract fun storyArchive(impl: RoomStoryArchiveRepository): StoryArchiveRepository

    @Binds
    abstract fun photoLessonArchive(impl: RoomPhotoLessonArchiveRepository): PhotoLessonArchiveRepository

    @Binds
    abstract fun readingTextArchive(impl: RoomReadingTextArchiveRepository): ReadingTextArchiveRepository

    @Binds
    abstract fun aiContentTrigger(impl: GapSentenceScheduler): AiContentTrigger

    companion object {
        /** Start values of doc-12 I13 for "Lesen". */
        @Provides
        fun storyRules(): StoryRules = StoryRules.DEFAULT

        /** Start values of doc-13 P12 for photo lessons. */
        @Provides
        fun photoLessonRules(): PhotoLessonRules = PhotoLessonRules.DEFAULT

        @Provides
        @Singleton
        fun contentDatabase(
            @ApplicationContext context: Context,
        ): ContentDatabase = ContentDatabase.open(context)
    }
}
