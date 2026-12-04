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

/** An entry with its example sentences, read in one transaction. */
internal data class EntryWithExamples(
    @Embedded val entry: EntryEntity,
    @Relation(parentColumn = "id", entityColumn = "entry_id")
    val examples: List<ExampleEntity>,
)
