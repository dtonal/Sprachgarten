package de.dtonal.sprachgarten.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import de.dtonal.sprachgarten.lang.api.LanguageModule
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import de.dtonal.sprachgarten.lang.sv.SwedishLanguageModule

/**
 * Binds the concrete language modules into the set behind
 * [de.dtonal.sprachgarten.lang.api.LanguageModules]. This is the only place that knows them
 * (doc-3 E5); a new language is added here.
 */
@Module
@InstallIn(SingletonComponent::class)
object LanguageModuleBindings {
    @Provides
    @IntoSet
    fun spanish(): LanguageModule = SpanishLanguageModule

    @Provides
    @IntoSet
    fun swedish(): LanguageModule = SwedishLanguageModule
}
