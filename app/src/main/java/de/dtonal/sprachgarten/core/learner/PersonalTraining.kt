package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PersonalWord

/** Only the marked lemma may come from personal data. Never use private forms as grammar evidence. */
internal fun PersonalWord.trainingEntry(
    id: String,
    index: FormIndex?,
    catalog: List<GrammarUnit>,
    known: Set<String>,
): LexiconEntry {
    val units = catalog.mapTo(mutableSetOf()) { it.id }
    val matcher = index?.let { FormMatcher(it, known, SentenceVisibility(catalog, units)) }
    val checked =
        examples.mapNotNull { sentence ->
            if (index == null || matcher == null ||
                index.normalize(sentence.form) != index.normalize(lemma)
            ) {
                return@mapNotNull null
            }
            val outside =
                matcher.match(sentence.text.substringBefore("[[")) + matcher.match(sentence.text.substringAfter("]]"))
            if (outside.any { it.status != WordStatus.KNOWN }) return@mapNotNull null
            val required = sentence.units + outside.flatMap { it.recognizedUnits }
            if (!units.containsAll(required) || (units.isNotEmpty() && required.isEmpty())) return@mapNotNull null
            sentence.copy(units = required, otherForms = emptyList())
        }
    return LexiconEntry(
        id = id,
        kind = if (partOfSpeech == null) EntryKind.PHRASE else EntryKind.WORD,
        lemma = lemma,
        partOfSpeech = partOfSpeech,
        rank = 0,
        genders = listOfNotNull(gender),
        articles = listOfNotNull(article),
        meanings = meanings,
        hint = hint,
        alternatives = alternatives,
        examples = checked,
    )
}
