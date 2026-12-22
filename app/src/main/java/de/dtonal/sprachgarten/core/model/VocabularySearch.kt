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
        (listOf(lemma) + articles.map { "$it $lemma" } + alternatives + forms + meanings)
            .distinct()
            .map { SearchTerm(it) }

    fun match(query: SearchTerm): SearchHit? {
        var best: SearchHit? = null
        for (term in terms) {
            val rank =
                when {
                    term.key == query.key -> 0
                    term.folded == query.folded -> 1
                    term.key.startsWith(query.key) -> 2
                    term.folded.startsWith(query.folded) -> 3
                    else -> continue
                }
            if (best == null || rank < best.rank) best = SearchHit(this, term.text, rank)
            if (rank == 0) break
        }
        return best
    }
}

internal class SearchTerm(
    val text: String,
) {
    val key = text.comparisonKey()
    val folded =
        key
            .replace('á', 'a')
            .replace('é', 'e')
            .replace('í', 'i')
            .replace('ó', 'o')
            .replace('ú', 'u')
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
