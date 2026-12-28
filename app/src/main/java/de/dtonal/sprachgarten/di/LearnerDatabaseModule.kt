package de.dtonal.sprachgarten.di

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.learner.AiRequestLogRepository
import de.dtonal.sprachgarten.core.data.learner.AnkiNoteLinkRepository
import de.dtonal.sprachgarten.core.data.learner.AnswerLogRepository
import de.dtonal.sprachgarten.core.data.learner.EntryHoldRepository
import de.dtonal.sprachgarten.core.data.learner.LearnerDatabase
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.NewWordDosageRepository
import de.dtonal.sprachgarten.core.data.learner.PhotoLessonLogRepository
import de.dtonal.sprachgarten.core.data.learner.ReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.RoomAiRequestLogRepository
import de.dtonal.sprachgarten.core.data.learner.RoomAnkiNoteLinkRepository
import de.dtonal.sprachgarten.core.data.learner.RoomAnswerLogRepository
import de.dtonal.sprachgarten.core.data.learner.RoomEntryHoldRepository
import de.dtonal.sprachgarten.core.data.learner.RoomLearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.RoomNewWordDosageRepository
import de.dtonal.sprachgarten.core.data.learner.RoomPhotoLessonLogRepository
import de.dtonal.sprachgarten.core.data.learner.RoomReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.RoomSessionRepository
import de.dtonal.sprachgarten.core.data.learner.RoomTextReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.RoomUnitProgressRepository
import de.dtonal.sprachgarten.core.data.learner.SessionRepository
import de.dtonal.sprachgarten.core.data.learner.TextReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.data.personal.PersonalDatabase
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.VocabularyRepository
import javax.inject.Singleton

/** Provides the learner database (doc-3 E7) and binds its repositories. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class LearnerDatabaseModule {
    @Binds
    abstract fun trainingVocabulary(impl: VocabularyRepository): TrainingVocabulary

    @Binds
    abstract fun learningProgress(impl: RoomLearningProgressRepository): LearningProgressRepository

    @Binds
    abstract fun unitProgress(impl: RoomUnitProgressRepository): UnitProgressRepository

    @Binds
    abstract fun answerLog(impl: RoomAnswerLogRepository): AnswerLogRepository

    @Binds
    abstract fun sessions(impl: RoomSessionRepository): SessionRepository

    @Binds
    abstract fun newWordDosage(impl: RoomNewWordDosageRepository): NewWordDosageRepository

    @Binds
    abstract fun aiRequestLog(impl: RoomAiRequestLogRepository): AiRequestLogRepository

    @Binds
    abstract fun entryHolds(impl: RoomEntryHoldRepository): EntryHoldRepository

    @Binds
    abstract fun readingLog(impl: RoomReadingLogRepository): ReadingLogRepository

    @Binds
    abstract fun photoLessonLog(impl: RoomPhotoLessonLogRepository): PhotoLessonLogRepository

    @Binds
    abstract fun textReadingLog(impl: RoomTextReadingLogRepository): TextReadingLogRepository

    @Binds
    abstract fun ankiNoteLinks(impl: RoomAnkiNoteLinkRepository): AnkiNoteLinkRepository

    companion object {
        @Provides
        @Singleton
        fun personalDatabase(
            @ApplicationContext context: Context,
        ): PersonalDatabase = PersonalDatabase.open(context)

        @Provides
        @Singleton
        fun learnerDatabase(
            @ApplicationContext context: Context,
        ): LearnerDatabase = LearnerDatabase.open(context)
    }
}
