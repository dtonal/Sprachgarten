package de.dtonal.sprachgarten.core.model

internal data class SearchWord(
    val id: String,
    val lemma: String,
    val pos: PartOfSpeech?,
    val meanings: List<String>,
    val hint: String? = null,
    val articles: List<String> = emptyList(),
    val alternatives: List<String> = emptyList(),
    val forms: List<String> = emptyList(),
) {
    val key = WordKey(lemma.comparisonKey(), pos, meanings.first().comparisonKey())
    val personal = id.startsWith("personal:")
    private val terms =
        (
            (listOf(lemma) + articles.map { "$it $lemma" } + alternatives + forms).map { SearchTerm(it) } +
                meanings.map { SearchTerm(it, german = true) }
        ).distinctBy { it.text }

    fun match(query: SearchTerm): SearchHit? {
        var best: SearchHit? = null
        for (term in terms) {
            val rank = term.rank(query) ?: continue
            if (best == null || rank < best.rank) best = SearchHit(this, term.text, rank)
            if (rank == 0) break
        }
        return best
    }
}

/**
 * One searchable text. A German meaning is also found without its leading article (SG-122): nouns
 * are stored as "das Haus", but learners search for "Haus".
 */
internal class SearchTerm(
    val text: String,
    german: Boolean = false,
) {
    val key = text.comparisonKey()
    val folded = key.folded()
    private val variants =
        listOf(key, if (german) key.replace(GERMAN_ARTICLE, "") else key).distinct().map { it to it.folded() }

    /** 0 whole match, 1 whole match without accents, 2 prefix, 3 prefix without accents; null if none. */
    fun rank(query: SearchTerm): Int? =
        variants
            .minOfOrNull { (key, folded) ->
                when {
                    key == query.key -> 0
                    folded == query.folded -> 1
                    key.startsWith(query.key) -> 2
                    folded.startsWith(query.folded) -> 3
                    else -> Int.MAX_VALUE
                }
            }?.takeIf { it != Int.MAX_VALUE }

    private companion object {
        val GERMAN_ARTICLE = Regex("^(der|die|das) (?=\\S)")

        fun String.folded() =
            replace('á', 'a')
                .replace('é', 'e')
                .replace('í', 'i')
                .replace('ó', 'o')
                .replace('ú', 'u')
    }
}

internal data class SearchHit(
    val word: SearchWord,
    val matched: String,
    val rank: Int,
)

internal fun List<SearchWord>.search(query: String): List<SearchHit> {
    val term = SearchTerm(query)
    if (term.key.isEmpty()) return emptyList()
    return mapNotNull { it.match(term) }.sortedBy { it.rank }
}
