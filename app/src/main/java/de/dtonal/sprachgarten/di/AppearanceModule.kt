package de.dtonal.sprachgarten.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.app.AppNightMode
import de.dtonal.sprachgarten.core.data.app.PreferencesThemeModeStore
import de.dtonal.sprachgarten.core.data.app.ThemeModeStore
import de.dtonal.sprachgarten.core.data.app.UiModeManagerNightMode

/** Storage of the appearance chosen in the app (SG-104) and its copy at the system (SG-104.1). */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class AppearanceModule {
    @Binds
    abstract fun themeModeStore(impl: PreferencesThemeModeStore): ThemeModeStore

    @Binds
    abstract fun appNightMode(impl: UiModeManagerNightMode): AppNightMode
}
