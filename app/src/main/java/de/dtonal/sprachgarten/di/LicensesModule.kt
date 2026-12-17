package de.dtonal.sprachgarten.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.app.AppVersionRepository
import de.dtonal.sprachgarten.core.data.app.PackageAppVersionRepository
import de.dtonal.sprachgarten.core.data.licenses.AboutLibrariesLicenseRepository
import de.dtonal.sprachgarten.core.data.licenses.LibraryLicenseRepository

/** Binds what the screen about the app shows: its version (SG-52) and the library licenses (SG-32). */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class LicensesModule {
    @Binds
    abstract fun libraryLicenses(impl: AboutLibrariesLicenseRepository): LibraryLicenseRepository

    @Binds
    abstract fun appVersion(impl: PackageAppVersionRepository): AppVersionRepository
}
