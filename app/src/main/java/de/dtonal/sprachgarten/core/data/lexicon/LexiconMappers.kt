package de.dtonal.sprachgarten.core.data.lexicon

import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.LexiconSource
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import org.json.JSONArray
import java.util.Locale

// Maps rows of the lexicon database to the domain model. The columns hold exchange-format values
// (doc-7 F2), e.g. `phrase`, `adjective`, `neuter`; unknown values fail loudly, because they mean
// the file does not match the contract (doc-3 E8).

internal fun EntryWithExamples.toModel(): LexiconEntry =
    LexiconEntry(
        id = entry.id,
        kind = enumValue<EntryKind>(entry.kind),
        lemma = entry.lemma,
        partOfSpeech = entry.pos?.let { enumValue<PartOfSpeech>(it) },
        rank = entry.rank,
        genders = jsonList(entry.genders).map { enumValue<Gender>(it) },
        articles = jsonList(entry.articles),
        meanings = jsonList(entry.meanings),
        hint = entry.hint,
        alternatives = jsonList(entry.alternatives),
        synonyms = jsonList(entry.synonyms).toSet(),
        examples = examples.sortedBy { it.position }.map { it.toModel() },
        level = entry.level,
        tags = jsonList(entry.tags),
        usageNote = entry.usageNote,
    )

internal fun LexiconSourceEntity.toModel(): LexiconSource =
    LexiconSource(
        language = language,
        name = name,
        license = license,
        url = url,
        citation = citation,
    )

internal fun ExampleEntity.toModel(): ExampleSentence =
    ExampleSentence(
        text = text,
        translation = translation,
        otherForms = jsonList(otherForms),
    )

/** Reads a JSON array of strings. */
internal fun jsonList(json: String): List<String> {
    val array = JSONArray(json)
    return List(array.length()) { array.getString(it) }
}

/** Exchange-format value (`noun`) to enum constant (`NOUN`). */
private inline fun <reified T : Enum<T>> enumValue(value: String): T = enumValueOf(value.uppercase(Locale.ROOT))
