package de.dtonal.sprachgarten.lang.api

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Looks up the language module for a language tag. The modules are bound into a set in `di`, so
 * the core gets them without knowing the concrete language packages (doc-3 E5).
 */
@Singleton
class LanguageModules
    @Inject
    constructor(
        modules: Set<@JvmSuppressWildcards LanguageModule>,
    ) {
        private val byTag: Map<String, LanguageModule> =
            modules.groupBy { it.languageTag }.mapValues { (tag, sameTag) ->
                require(sameTag.size == 1) { "More than one language module for $tag" }
                sameTag.single()
            }

        /** Tags of all available languages, e.g. `es-ES` and `sv-SE`. */
        val languageTags: Set<String> get() = byTag.keys

        /** The module for [languageTag]; fails if no module is bound for it. */
        operator fun get(languageTag: String): LanguageModule =
            requireNotNull(byTag[languageTag]) { "No language module for $languageTag" }
    }
