package de.dtonal.sprachgarten.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import javax.inject.Singleton

/** Provides the configuration of the ladder rules (doc-4 R11) and the FSRS scheduler (doc-3 E10). */
@Module
@InstallIn(SingletonComponent::class)
object LearnerRulesModule {
    @Provides
    fun ladderRules(): LadderRules = LadderRules.DEFAULT

    @Provides
    @Singleton
    fun fsrsScheduler(): FsrsScheduler = FsrsScheduler()
}
