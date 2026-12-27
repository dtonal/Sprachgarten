package de.dtonal.sprachgarten.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.app.PreferencesThemeModeStore
import de.dtonal.sprachgarten.core.data.app.ThemeModeStore

/** Storage of the appearance chosen in the app (SG-104). */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class AppearanceModule {
    @Binds
    abstract fun themeModeStore(impl: PreferencesThemeModeStore): ThemeModeStore
}
