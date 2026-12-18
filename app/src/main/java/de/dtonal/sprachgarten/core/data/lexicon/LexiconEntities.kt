package de.dtonal.sprachgarten.core.data.lexicon

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

// Tables of the lexicon database. The lexicon tool (SG-10.5) writes them from the exchange format
// (doc-7), so the exported schema under app/schemas/ is the contract between app and tool
// (doc-3 E8). Columns hold plain values only: enum-like fields use the exchange-format values
// (`word`, `noun`, `masculine`), lists are JSON arrays of strings (`[]` when empty).

/**
 * One active entry (doc-7 F2, status `enriched`). Raw entries are not in the app file (doc-7 F3),
 * deprecated ones are in [DeprecatedEntryEntity].
 */
@Entity(
    tableName = "entry",
    indices = [Index("language", "rank")],
)
internal data class EntryEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    /** Language code of the exchange-format file, `es` or `sv`. */
    @ColumnInfo(name = "language") val language: String,
    @ColumnInfo(name = "kind") val kind: String,
    @ColumnInfo(name = "lemma") val lemma: String,
    @ColumnInfo(name = "pos") val pos: String?,
    @ColumnInfo(name = "rank") val rank: Int,
    @ColumnInfo(name = "genders") val genders: String,
    @ColumnInfo(name = "articles") val articles: String,
    @ColumnInfo(name = "meanings") val meanings: String,
    @ColumnInfo(name = "hint") val hint: String?,
    @ColumnInfo(name = "alternatives") val alternatives: String,
    @ColumnInfo(name = "synonyms") val synonyms: String,
    @ColumnInfo(name = "level") val level: String?,
    @ColumnInfo(name = "tags") val tags: String,
    @ColumnInfo(name = "usage_note") val usageNote: String?,
)

/** Example sentence of an entry (doc-7 F6), [position] keeps the order of the exchange format from 0. */
@Entity(
    tableName = "example",
    primaryKeys = ["entry_id", "position"],
)
internal data class ExampleEntity(
    @ColumnInfo(name = "entry_id") val entryId: String,
    @ColumnInfo(name = "position") val position: Int,
    /** Sentence with exactly one marked target `[[…]]`. */
    @ColumnInfo(name = "text") val text: String,
    @ColumnInfo(name = "translation") val translation: String,
    @ColumnInfo(name = "other_forms") val otherForms: String,
    /** Grammar units the sentence presupposes (doc-11 G11.1), `[]` for languages without a catalog. */
    @ColumnInfo(name = "units") val units: String,
)

/** Id of a deprecated entry (doc-7 F4). Kept so the app can tell deprecated ids from missing ones. */
@Entity(tableName = "deprecated_entry")
internal data class DeprecatedEntryEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "language") val language: String,
    @ColumnInfo(name = "replaced_by") val replacedBy: String?,
)

/**
 * Source of the lexicon data of one language with its license (doc-7 F1 `sources`, doc-6). The
 * licenses require attribution, which the app shows from these rows (SG-32). [position] keeps the
 * order of the exchange format from 0.
 */
@Entity(
    tableName = "lexicon_source",
    primaryKeys = ["language", "position"],
)
internal data class LexiconSourceEntity(
    @ColumnInfo(name = "language") val language: String,
    @ColumnInfo(name = "position") val position: Int,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "license") val license: String,
    @ColumnInfo(name = "url") val url: String?,
    @ColumnInfo(name = "citation") val citation: String?,
)

/** Metadata of the lexicon file, exactly one row with [id] = [SINGLE_ROW_ID]. */
@Entity(tableName = "lexicon_info")
internal data class LexiconInfoEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Int,
    /** Lexicon version (doc-3 E7), set when the tool builds the file (doc-7 F7). */
    @ColumnInfo(name = "version") val version: Int,
) {
    companion object {
        const val SINGLE_ROW_ID = 1
    }
}

/**
 * Grammar unit of the catalog (doc-11 G1, doc-7 F10). Only active units with a reviewed intro card
 * are in the file (P15); `type` and `ladder` hold the catalog values (`form`, `contrast`, …),
 * `prerequisites` is a JSON array of unit ids. `core` is true for the core units of the catalog
 * (field `coreUnits`, doc-11 G10.3), which count as unlocked for a unit's own sentences (G11.2).
 */
@Entity(
    tableName = "grammar_unit",
    indices = [Index("language", "position")],
)
internal data class GrammarUnitEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "language") val language: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "ladder") val ladder: String,
    @ColumnInfo(name = "level") val level: String,
    @ColumnInfo(name = "position") val position: Int,
    @ColumnInfo(name = "prerequisites") val prerequisites: String,
    @ColumnInfo(name = "core") val core: Boolean,
)

/** Id of a deprecated grammar unit, so the app can tell deprecated unit ids from unknown ones. */
@Entity(tableName = "deprecated_unit")
internal data class DeprecatedUnitEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "language") val language: String,
)

/**
 * Intro card of a grammar unit (doc-11 G10.1), one per row of [GrammarUnitEntity]. `table_header`
 * is a JSON array of texts, `table_rows` a JSON array of rows, each a JSON array of texts; both `[]`
 * when the card has no table.
 */
@Entity(tableName = "unit_card")
internal data class UnitCardEntity(
    @PrimaryKey @ColumnInfo(name = "unit_id") val unitId: String,
    @ColumnInfo(name = "rule") val rule: String,
    @ColumnInfo(name = "table_header") val tableHeader: String,
    @ColumnInfo(name = "table_rows") val tableRows: String,
)

/** Example sentence of an intro card, [position] keeps the order of the grammar file from 0. */
@Entity(
    tableName = "unit_card_example",
    primaryKeys = ["unit_id", "position"],
)
internal data class UnitCardExampleEntity(
    @ColumnInfo(name = "unit_id") val unitId: String,
    @ColumnInfo(name = "position") val position: Int,
    /** Sentence with at most one marked place `[[…]]`. */
    @ColumnInfo(name = "text") val text: String,
    @ColumnInfo(name = "translation") val translation: String,
    @ColumnInfo(name = "units") val units: String,
)

/**
 * Sentence written for the exercises of a grammar unit (doc-11 G10.3), [position] keeps the order of
 * the grammar file from 0. Lists are JSON arrays; `contrast_form` is only set on the contrast ladder.
 */
@Entity(
    tableName = "unit_sentence",
    primaryKeys = ["unit_id", "position"],
)
internal data class UnitSentenceEntity(
    @ColumnInfo(name = "unit_id") val unitId: String,
    @ColumnInfo(name = "position") val position: Int,
    /** Sentence with at most one marked place `[[…]]`; syntax sentences may have none. */
    @ColumnInfo(name = "text") val text: String,
    @ColumnInfo(name = "translation") val translation: String,
    @ColumnInfo(name = "units") val units: String,
    @ColumnInfo(name = "other_forms") val otherForms: String,
    @ColumnInfo(name = "contrast_form") val contrastForm: String?,
    @ColumnInfo(name = "wrong_variants") val wrongVariants: String,
    @ColumnInfo(name = "alt_orders") val altOrders: String,
)

/** One cell of the form table of an entry (doc-11 G15.1), `units` is a JSON array of unit ids. */
@Entity(
    tableName = "form_cell",
    primaryKeys = ["entry_id", "cell"],
)
internal data class FormCellEntity(
    @ColumnInfo(name = "entry_id") val entryId: String,
    @ColumnInfo(name = "cell") val cell: String,
    @ColumnInfo(name = "form") val form: String,
    @ColumnInfo(name = "units") val units: String,
)

/** An intro card with its examples, read in one transaction. */
internal data class UnitCardWithExamples(
    @Embedded val card: UnitCardEntity,
    @Relation(parentColumn = "unit_id", entityColumn = "unit_id")
    val examples: List<UnitCardExampleEntity>,
)

/** An entry with its example sentences, read in one transaction. */
internal data class EntryWithExamples(
    @Embedded val entry: EntryEntity,
    @Relation(parentColumn = "id", entityColumn = "entry_id")
    val examples: List<ExampleEntity>,
)
