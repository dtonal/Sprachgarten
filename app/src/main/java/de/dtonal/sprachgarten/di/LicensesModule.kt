package de.dtonal.sprachgarten.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.licenses.AboutLibrariesLicenseRepository
import de.dtonal.sprachgarten.core.data.licenses.LibraryLicenseRepository

/** Binds the licenses of the shipped libraries (SG-32). */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class LicensesModule {
    @Binds
    abstract fun libraryLicenses(impl: AboutLibrariesLicenseRepository): LibraryLicenseRepository
}
