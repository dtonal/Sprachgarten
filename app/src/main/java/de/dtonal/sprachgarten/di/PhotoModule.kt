package de.dtonal.sprachgarten.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.photo.CachePhotoStore
import de.dtonal.sprachgarten.core.data.photo.PhotoNotice
import de.dtonal.sprachgarten.core.data.photo.PhotoStore
import de.dtonal.sprachgarten.core.data.photo.PreferencesPhotoNotice

/** The photo on its way to the service and the notice before the first photo (SG-95.3, doc-13 P9). */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class PhotoModule {
    @Binds
    abstract fun photoStore(impl: CachePhotoStore): PhotoStore

    @Binds
    abstract fun photoNotice(impl: PreferencesPhotoNotice): PhotoNotice
}
