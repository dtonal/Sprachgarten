package de.dtonal.sprachgarten.core.data

import javax.inject.Qualifier

/**
 * Background dispatcher on which repositories turn database rows into models. Room runs suspend
 * queries off the main thread, but the mapping afterwards runs in the caller's context, which is
 * the main thread for view models; for the whole lexicon that is enough for an ANR (SG-154).
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DataDispatcher
