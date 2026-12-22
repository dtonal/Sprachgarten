package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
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
    val check = index?.let { PersonalExampleCheck(it, catalog, known) }
    val checked = examples.mapNotNull { (check?.check(lemma, it) as? Checked)?.sentence }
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

/** Result of [PersonalExampleCheck.check]. */
internal sealed interface ExampleCheck

/** The sentence fits stage four, with the units it needs. */
internal data class Checked(
    val sentence: ExampleSentence,
) : ExampleCheck

internal data class Unusable(
    val reason: AiRejectReason,
) : ExampleCheck

/**
 * The check of an own example sentence after doc-4 R2: the marking holds the confirmed lemma, every
 * other word is in [index] in an entry of [known], and the units the sentence needs are all in the
 * catalog. Units come from the recognized forms; private forms never count as grammar evidence.
 */
internal class PersonalExampleCheck(
    private val index: FormIndex,
    catalog: List<GrammarUnit>,
    known: Set<String>,
) {
    private val units = catalog.mapTo(mutableSetOf()) { it.id }
    private val matcher = FormMatcher(index, known, SentenceVisibility(catalog, units))

    fun check(
        lemma: String,
        sentence: ExampleSentence,
    ): ExampleCheck {
        if (index.normalize(sentence.form) != index.normalize(lemma)) return Unusable(AiRejectReason.TARGET_FORM)
        val outside =
            matcher.match(sentence.text.substringBefore("[[")) + matcher.match(sentence.text.substringAfter("]]"))
        if (outside.any { it.status != WordStatus.KNOWN }) return Unusable(AiRejectReason.UNKNOWN_WORD)
        val required = sentence.units + outside.flatMap { it.recognizedUnits }
        if (!units.containsAll(required)) return Unusable(AiRejectReason.UNKNOWN_UNIT)
        if (units.isNotEmpty() && required.isEmpty()) return Unusable(AiRejectReason.UNKNOWN_UNIT)
        return Checked(sentence.copy(units = required, otherForms = emptyList()))
    }
}
