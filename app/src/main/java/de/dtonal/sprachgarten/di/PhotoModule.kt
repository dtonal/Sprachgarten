package de.dtonal.sprachgarten.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.dtonal.sprachgarten.core.data.content.PhotoWordLists
import de.dtonal.sprachgarten.core.data.personal.PersonalPhotoWordLists
import de.dtonal.sprachgarten.core.data.photo.CachePhotoStore
import de.dtonal.sprachgarten.core.data.photo.PhotoNotice
import de.dtonal.sprachgarten.core.data.photo.PhotoStore
import de.dtonal.sprachgarten.core.data.photo.PreferencesPhotoNotice
import de.dtonal.sprachgarten.core.data.photo.SharedTextReadingPreferences
import de.dtonal.sprachgarten.core.data.photo.TextReadingPreferences

/** The photo on its way to the service, the notice before the first photo (SG-95.3, doc-13 P9) and the word lists (SG-95.4). */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class PhotoModule {
    @Binds
    abstract fun photoStore(impl: CachePhotoStore): PhotoStore

    @Binds
    abstract fun photoNotice(impl: PreferencesPhotoNotice): PhotoNotice

    /** Mode of the area and the notice before the first reading text (SG-115, doc-15 T1, T6.4). */
    @Binds
    abstract fun textReadingPreferences(impl: SharedTextReadingPreferences): TextReadingPreferences

    /** Reservations and collection list for the result of a photo lesson (SG-95.4, doc-13 P3.3, P4.2). */
    @Binds
    abstract fun photoWordLists(impl: PersonalPhotoWordLists): PhotoWordLists
}
