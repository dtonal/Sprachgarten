package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.SearchWord
import de.dtonal.sprachgarten.core.model.comparisonKey

/**
 * One way to read an Anki note: [entryId] with the Spanish text in field [spanishField] (0 or 1)
 * and the German text in the other one.
 */
data class AnkiCandidate(
    val entryId: String,
    val spanishField: Int,
)

/** Outcome of matching one Anki note against the vocabulary (doc-3 E21). */
sealed interface AnkiMatch {
    /** Exactly one pair of direction and entry fits on both sides: taken over without asking. */
    data class Unique(
        val candidate: AnkiCandidate,
    ) : AnkiMatch

    /** Several pairs fit on both sides; the learner chooses (SG-81.3). */
    data class Ambiguous(
        val candidates: List<AnkiCandidate>,
    ) : AnkiMatch

    /** Only one side of the note fits an entry; [candidates] are the entries it fits. */
    data class OneSide(
        val candidates: List<AnkiCandidate>,
    ) : AnkiMatch

    data object NoMatch : AnkiMatch

    /** Not a note with exactly two fields; it can only be skipped. */
    data object Unsupported : AnkiMatch
}

/**
 * Matches Anki notes against lexicon entries and own words (doc-3 E21): both directions are tried.
 * In a direction the Spanish field has to hit a lemma, alternative, stored form or phrase of an
 * entry (also with an accepted article) and the German field one of its German meanings.
 *
 * Text is compared like the search of doc-3 E20 (NFC, spaces, case) after removing HTML markup and
 * entities. On the German side commas, semicolons and slashes separate several meanings, and a
 * leading German article is ignored on both sides of the comparison.
 */
class AnkiNoteMatcher internal constructor(
    words: List<SearchWord>,
) {
    private val bySpanish: Map<String, Set<String>>
    private val byGerman: Map<String, Set<String>>

    init {
        val spanish = mutableMapOf<String, MutableSet<String>>()
        val german = mutableMapOf<String, MutableSet<String>>()
        words.forEach { word ->
            val terms = listOf(word.lemma) + word.articles.map { "$it ${word.lemma}" } + word.alternatives + word.forms
            terms.map { it.comparisonKey() }.filter { it.isNotEmpty() }.forEach {
                spanish.getOrPut(it) { mutableSetOf() } += word.id
            }
            // A meaning is found whole and by its parts, as the field of the note is split.
            word.meanings.flatMap { germanMeanings(it) + germanKey(it) }.filter { it.isNotEmpty() }.forEach {
                german.getOrPut(it) { mutableSetOf() } += word.id
            }
        }
        bySpanish = spanish
        byGerman = german
    }

    fun match(fields: List<String>): AnkiMatch {
        if (fields.size != 2) return AnkiMatch.Unsupported
        val texts = fields.map(::plainText)
        val full = mutableListOf<AnkiCandidate>()
        val partial = linkedSetOf<AnkiCandidate>()
        for (spanishField in 0..1) {
            val spanishHits = bySpanish[texts[spanishField].comparisonKey()].orEmpty()
            val germanHits =
                germanMeanings(texts[1 - spanishField])
                    .flatMap { byGerman[it].orEmpty() }
                    .toSet()
            spanishHits.intersect(germanHits).sorted().forEach { full += AnkiCandidate(it, spanishField) }
            (spanishHits + germanHits).sorted().forEach { partial += AnkiCandidate(it, spanishField) }
        }
        return when {
            full.size == 1 -> AnkiMatch.Unique(full.single())
            full.size > 1 -> AnkiMatch.Ambiguous(full)
            partial.isNotEmpty() -> AnkiMatch.OneSide(partial.toList())
            else -> AnkiMatch.NoMatch
        }
    }

    companion object {
        private val tags = Regex("<[^>]*>")
        private val numericEntity = Regex("&#(x?)([0-9a-fA-F]+);")
        private val namedEntities =
            mapOf("&nbsp;" to " ", "&lt;" to "<", "&gt;" to ">", "&quot;" to "\"", "&apos;" to "'", "&amp;" to "&")
        private val germanSeparators = Regex("[,;/]")
        private val germanArticle = Regex("^(der|die|das|ein|eine) ")

        /** The text of an Anki field without HTML markup and entities. */
        fun plainText(field: String): String {
            var text = tags.replace(field, " ")
            text =
                numericEntity.replace(text) { match ->
                    val radix = if (match.groupValues[1].isEmpty()) 10 else 16
                    // An invalid code point stays as typed instead of failing the whole takeover.
                    match.groupValues[2]
                        .toIntOrNull(radix)
                        ?.takeIf { Character.isValidCodePoint(it) }
                        ?.let { String(Character.toChars(it)) } ?: match.value
                }
            namedEntities.forEach { (entity, character) -> text = text.replace(entity, character) }
            return text.trim()
        }

        /** The German meanings of a field, each normalized for comparison. */
        fun germanMeanings(text: String): Set<String> =
            text
                .split(germanSeparators)
                .map(::germanKey)
                .filter { it.isNotEmpty() }
                .toSet()

        private fun germanKey(text: String): String = text.comparisonKey().replace(germanArticle, "")

        private val spanishCharacters = setOf('ñ', '¿', '¡', 'á', 'é', 'í', 'ó', 'ú')
        private val germanCharacters = setOf('ä', 'ö', 'ü', 'ß')

        /**
         * The field that probably holds the Spanish text, by typical characters (doc-3 E21); only
         * used to preset the sides in the review list, never to decide a match. Field 0 if undecided.
         */
        fun likelySpanishField(fields: List<String>): Int {
            fun score(field: String): Int {
                val text = field.lowercase()
                return text.count { it in spanishCharacters } - text.count { it in germanCharacters }
            }
            if (fields.size != 2) return 0
            return if (score(fields[1]) > score(fields[0])) 1 else 0
        }
    }
}
