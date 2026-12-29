package de.dtonal.sprachgarten.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.DataDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Dispatchers injected into the data layer, so tests can replace them. */
@Module
@InstallIn(SingletonComponent::class)
internal object DispatcherModule {
    /** Mapping rows into models is CPU work; Room already runs the queries on its own executor. */
    @Provides
    @DataDispatcher
    fun dataDispatcher(): CoroutineDispatcher = Dispatchers.Default
}
