package de.dtonal.sprachgarten.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.session.SessionRules
import java.time.Clock

/** Provides the configuration of the session rules (doc-8 S9) and the clock for planning sessions. */
@Module
@InstallIn(SingletonComponent::class)
object SessionModule {
    @Provides
    fun sessionRules(): SessionRules = SessionRules.DEFAULT

    /** Current time in the device's time zone; the learning day follows local time (doc-8). */
    @Provides
    fun clock(): Clock = Clock.systemDefaultZone()
}
