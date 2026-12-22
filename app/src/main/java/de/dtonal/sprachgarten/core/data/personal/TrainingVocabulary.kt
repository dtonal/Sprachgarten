package de.dtonal.sprachgarten.core.data.personal

import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.WordKey
import de.dtonal.sprachgarten.core.model.comparisonKey

fun interface TrainingVocabulary {
    suspend fun load(): TrainingWords
}

data class TrainingWords(
    val personal: Map<String, PersonalWord> = emptyMap(),
    val reserved: List<String> = emptyList(),
) {
    /** S4.3: keep the complete order for replacements after "already known". */
    fun candidates(
        entries: List<LexiconEntry>,
        progress: Set<String>,
    ): List<String> {
        val queued = reserved.toSet()
        val preferred =
            personal
                .filterKeys { it in queued || it in progress }
                .values
                .map { it.key() }
                .toSet()
        val bundled =
            entries
                .filter {
                    it.id !in progress &&
                        WordKey(it.lemma.comparisonKey(), it.partOfSpeech, it.mainMeaning.comparisonKey()) !in preferred
                }.mapTo(linkedSetOf()) { it.id }
        return (reserved.filter { it !in progress && (it in personal || it in bundled) } + bundled).distinct()
    }
}
