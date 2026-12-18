package de.dtonal.sprachgarten.core.data.lexicon

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.util.concurrent.Callable

/**
 * Builds lexicon files as the lexicon tool would (SG-10.5), to stand in for the app asset. The
 * schema comes from Room itself, rows are written with plain SQL like the tool does.
 */
internal class LexiconFile(
    private val context: Context,
) {
    /** Builds file [name] with lexicon [version] and the given rows and returns it as asset source. */
    fun build(
        name: String,
        version: Int,
        entries: List<EntryEntity>,
        examples: List<ExampleEntity> = emptyList(),
        deprecated: List<DeprecatedEntryEntity> = emptyList(),
        sources: List<LexiconSourceEntity> = emptyList(),
        grammar: GrammarRows = GrammarRows(),
    ): Callable<InputStream> {
        context.deleteDatabase(name)
        val database =
            Room
                .databaseBuilder(context, LexiconDatabase::class.java, name)
                // A single file without -wal, like the asset the tool produces.
                .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
                .build()
        val db = database.openHelper.writableDatabase
        db.insert("lexicon_info", SQLiteDatabase.CONFLICT_ABORT, values("id" to 1, "version" to version))
        entries.forEach { db.insert("entry", SQLiteDatabase.CONFLICT_ABORT, it.toValues()) }
        examples.forEach { db.insert("example", SQLiteDatabase.CONFLICT_ABORT, it.toValues()) }
        deprecated.forEach { db.insert("deprecated_entry", SQLiteDatabase.CONFLICT_ABORT, it.toValues()) }
        sources.forEach { db.insert("lexicon_source", SQLiteDatabase.CONFLICT_ABORT, it.toValues()) }
        grammar.units.forEach { db.insert("grammar_unit", SQLiteDatabase.CONFLICT_ABORT, it.toValues()) }
        grammar.deprecated.forEach {
            db.insert(
                "deprecated_unit",
                SQLiteDatabase.CONFLICT_ABORT,
                values("id" to it.id, "language" to it.language),
            )
        }
        grammar.cards.forEach { db.insert("unit_card", SQLiteDatabase.CONFLICT_ABORT, it.toValues()) }
        grammar.cardExamples.forEach { db.insert("unit_card_example", SQLiteDatabase.CONFLICT_ABORT, it.toValues()) }
        grammar.sentences.forEach { db.insert("unit_sentence", SQLiteDatabase.CONFLICT_ABORT, it.toValues()) }
        grammar.formCells.forEach { db.insert("form_cell", SQLiteDatabase.CONFLICT_ABORT, it.toValues()) }
        database.close()
        val file: File = context.getDatabasePath(name)
        return Callable { FileInputStream(file) }
    }

    private fun EntryEntity.toValues() =
        values(
            "id" to id,
            "language" to language,
            "kind" to kind,
            "lemma" to lemma,
            "pos" to pos,
            "rank" to rank,
            "genders" to genders,
            "articles" to articles,
            "meanings" to meanings,
            "hint" to hint,
            "alternatives" to alternatives,
            "synonyms" to synonyms,
            "level" to level,
            "tags" to tags,
            "usage_note" to usageNote,
        )

    private fun ExampleEntity.toValues() =
        values(
            "entry_id" to entryId,
            "position" to position,
            "text" to text,
            "translation" to translation,
            "other_forms" to otherForms,
            "units" to units,
        )

    private fun DeprecatedEntryEntity.toValues() =
        values(
            "id" to id,
            "language" to language,
            "replaced_by" to replacedBy,
        )

    private fun LexiconSourceEntity.toValues() =
        values(
            "language" to language,
            "position" to position,
            "name" to name,
            "license" to license,
            "url" to url,
            "citation" to citation,
        )

    private fun GrammarUnitEntity.toValues() =
        values(
            "id" to id,
            "language" to language,
            "name" to name,
            "type" to type,
            "ladder" to ladder,
            "level" to level,
            "position" to position,
            "prerequisites" to prerequisites,
            "core" to if (core) 1 else 0,
        )

    private fun UnitCardEntity.toValues() =
        values("unit_id" to unitId, "rule" to rule, "table_header" to tableHeader, "table_rows" to tableRows)

    private fun UnitCardExampleEntity.toValues() =
        values(
            "unit_id" to unitId,
            "position" to position,
            "text" to text,
            "translation" to translation,
            "units" to units,
        )

    private fun UnitSentenceEntity.toValues() =
        values(
            "unit_id" to unitId,
            "position" to position,
            "text" to text,
            "translation" to translation,
            "units" to units,
            "other_forms" to otherForms,
            "contrast_form" to contrastForm,
            "wrong_variants" to wrongVariants,
            "alt_orders" to altOrders,
        )

    private fun FormCellEntity.toValues() =
        values("entry_id" to entryId, "cell" to cell, "form" to form, "units" to units)

    private fun values(vararg pairs: Pair<String, Any?>) =
        ContentValues().apply {
            pairs.forEach { (key, value) ->
                when (value) {
                    null -> putNull(key)
                    is Int -> put(key, value)
                    is String -> put(key, value)
                    else -> error("Unsupported value $value")
                }
            }
        }
}

/** An entry row with exchange-format values; defaults describe a Spanish noun. */
internal fun entryRow(
    id: String,
    lemma: String,
    rank: Int,
    language: String = id.substringBefore('-'),
    kind: String = "word",
    pos: String? = "noun",
    genders: String = """["masculine"]""",
    articles: String = "[]",
    meanings: String = """["Bedeutung von $lemma"]""",
    hint: String? = null,
    alternatives: String = "[]",
    synonyms: String = "[]",
    level: String? = null,
    tags: String = "[]",
    usageNote: String? = null,
) = EntryEntity(
    id = id,
    language = language,
    kind = kind,
    lemma = lemma,
    pos = pos,
    rank = rank,
    genders = genders,
    articles = articles,
    meanings = meanings,
    hint = hint,
    alternatives = alternatives,
    synonyms = synonyms,
    level = level,
    tags = tags,
    usageNote = usageNote,
)

internal fun exampleRow(
    entryId: String,
    position: Int,
    text: String,
    translation: String = "Übersetzung",
    otherForms: String = "[]",
    units: String = "[]",
) = ExampleEntity(entryId, position, text, translation, otherForms, units)

/** Rows of the grammar tables (doc-11 G15.1) for [LexiconFile.build]. */
internal data class GrammarRows(
    val units: List<GrammarUnitEntity> = emptyList(),
    val deprecated: List<DeprecatedUnitEntity> = emptyList(),
    val cards: List<UnitCardEntity> = emptyList(),
    val cardExamples: List<UnitCardExampleEntity> = emptyList(),
    val sentences: List<UnitSentenceEntity> = emptyList(),
    val formCells: List<FormCellEntity> = emptyList(),
)

/** A grammar unit row with catalog values; defaults describe a Spanish form unit. */
internal fun unitRow(
    id: String,
    position: Int,
    type: String = "form",
    ladder: String = type,
    prerequisites: String = "[]",
    language: String = id.substringBefore('.'),
    core: Boolean = false,
) = GrammarUnitEntity(id, language, "Einheit $id", type, ladder, "A1", position, prerequisites, core)
