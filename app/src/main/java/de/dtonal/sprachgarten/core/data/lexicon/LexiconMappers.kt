package de.dtonal.sprachgarten.core.data.lexicon

import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.LexiconSource
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.UnitCard
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.core.model.UnitType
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
        units = jsonList(units).toSet(),
    )

internal fun GrammarUnitEntity.toModel(): GrammarUnit =
    GrammarUnit(
        id = id,
        language = language,
        name = name,
        type = enumValue<UnitType>(type),
        ladder = enumValue<UnitLadder>(ladder),
        level = level,
        position = position,
        prerequisites = jsonList(prerequisites),
        core = core,
    )

internal fun UnitCardWithExamples.toModel(): UnitCard =
    UnitCard(
        unitId = card.unitId,
        rule = card.rule,
        tableHeader = jsonList(card.tableHeader),
        tableRows = JSONArray(card.tableRows).let { rows -> List(rows.length()) { jsonList(rows.getJSONArray(it)) } },
        examples =
            examples.sortedBy { it.position }.map {
                UnitSentence(text = it.text, translation = it.translation, units = jsonList(it.units).toSet())
            },
    )

internal fun UnitSentenceEntity.toModel(): UnitSentence =
    UnitSentence(
        text = text,
        translation = translation,
        units = jsonList(units).toSet(),
        otherForms = jsonList(otherForms),
        contrastForm = contrastForm,
        wrongVariants = jsonList(wrongVariants),
        alternativeOrders = jsonList(altOrders),
    )

internal fun FormCellEntity.toModel(): FormCell = FormCell(cell = cell, form = form, units = jsonList(units).toSet())

/** Reads a JSON array of strings. */
internal fun jsonList(json: String): List<String> = jsonList(JSONArray(json))

private fun jsonList(array: JSONArray): List<String> = List(array.length()) { array.getString(it) }

/** Exchange-format value (`noun`) to enum constant (`NOUN`). */
private inline fun <reified T : Enum<T>> enumValue(value: String): T = enumValueOf(value.uppercase(Locale.ROOT))
