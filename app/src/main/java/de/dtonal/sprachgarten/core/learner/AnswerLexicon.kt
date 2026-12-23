package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.lang.api.LanguageModule

/**
 * Lookup from a normalized answer to the entries of one language whose lemma or alternative it is
 * (doc-4 R6.2 steps 2 and 3), bundled and own words alike. Build it once per language and session,
 * not per answer.
 */
class AnswerLexicon(
    entries: Collection<LexiconEntry>,
    val language: LanguageModule,
) {
    private val entriesById: Map<String, LexiconEntry> = entries.associateBy { it.id }

    private val idsByForm: Map<String, Set<String>> =
        entries
            .flatMap { entry -> lemmaForms(entry, language).map { it to entry.id } }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, ids) -> ids.toSet() }

    /** Ids of all entries with lemma or alternative [normalizedForm]. */
    fun idsFor(normalizedForm: String): Set<String> = idsByForm[normalizedForm].orEmpty()

    /** The entry with [id], for its meanings and hint (doc-4 R7.3); null if it is not in the lookup. */
    fun entry(id: String): LexiconEntry? = entriesById[id]

    internal companion object {
        /** Normalized lemma and alternatives of [entry] (R7.1). */
        fun lemmaForms(
            entry: LexiconEntry,
            language: LanguageModule,
        ): Set<String> =
            (listOf(entry.lemma) + entry.alternatives)
                .map { TextNormalizer.normalize(it, language, entry.partOfSpeech) }
                .filter { it.isNotEmpty() }
                .toSet()
    }
}
