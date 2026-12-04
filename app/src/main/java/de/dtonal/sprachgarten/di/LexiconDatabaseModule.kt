package de.dtonal.sprachgarten.di

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.lexicon.LexiconDatabase
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.lexicon.RoomLexiconRepository
import javax.inject.Singleton

/** Provides the lexicon database (doc-3 E7, E8) and binds its repository. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class LexiconDatabaseModule {
    @Binds
    abstract fun lexicon(impl: RoomLexiconRepository): LexiconRepository

    companion object {
        @Provides
        @Singleton
        fun lexiconDatabase(
            @ApplicationContext context: Context,
        ): LexiconDatabase = LexiconDatabase.open(context)
    }
}
