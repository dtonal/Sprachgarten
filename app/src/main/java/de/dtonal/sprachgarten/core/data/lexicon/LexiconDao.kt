package de.dtonal.sprachgarten.core.data.lexicon

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction

internal data class SearchRow(
    val id: String,
    val lemma: String,
    val pos: String?,
    val meanings: String,
    val hint: String?,
    val articles: String,
    val genders: String,
    val alternatives: String,
)

/**
 * Read access to the lexicon database. The app never writes to it (doc-3 E7): only SELECT queries
 * belong here, which a test checks.
 */
@Dao
internal interface LexiconDao {
    @Query("SELECT version FROM lexicon_info WHERE id = ${LexiconInfoEntity.SINGLE_ROW_ID}")
    suspend fun version(): Int?

    @Query("SELECT id, lemma, pos, meanings, hint FROM entry WHERE language = :language")
    suspend fun summaries(language: String): List<SummaryRow>

    @Query(
        "SELECT id, lemma, pos, meanings, hint, articles, genders, alternatives " +
            "FROM entry WHERE language = 'es' ORDER BY rank, id",
    )
    suspend fun spanishWords(): List<SearchRow>

    /** Entries of [language] by frequency rank, equal ranks by id so the order is stable. */
    @Transaction
    @Query("SELECT * FROM entry WHERE language = :language ORDER BY rank, id LIMIT :limit OFFSET :offset")
    suspend fun byRank(
        language: String,
        limit: Int,
        offset: Int,
    ): List<EntryWithExamples>

    @Transaction
    @Query("SELECT * FROM entry WHERE id = :id")
    suspend fun get(id: String): EntryWithExamples?

    @Transaction
    @Query("SELECT * FROM entry WHERE id IN (:ids)")
    suspend fun getAll(ids: List<String>): List<EntryWithExamples>

    @Query("SELECT * FROM deprecated_entry WHERE id IN (:ids)")
    suspend fun deprecated(ids: List<String>): List<DeprecatedEntryEntity>

    @Query("SELECT * FROM lexicon_source ORDER BY language, position")
    suspend fun sources(): List<LexiconSourceEntity>

    /** Grammar units of [language] in the order of the progression (doc-11 G4). */
    @Query("SELECT * FROM grammar_unit WHERE language = :language ORDER BY position")
    suspend fun units(language: String): List<GrammarUnitEntity>

    @Query("SELECT id FROM deprecated_unit WHERE id IN (:ids)")
    suspend fun deprecatedUnits(ids: List<String>): List<String>

    @Transaction
    @Query("SELECT * FROM unit_card WHERE unit_id = :unitId")
    suspend fun card(unitId: String): UnitCardWithExamples?

    @Query("SELECT * FROM unit_sentence WHERE unit_id = :unitId ORDER BY position")
    suspend fun unitSentences(unitId: String): List<UnitSentenceEntity>

    @Query("SELECT * FROM form_cell WHERE entry_id IN (:entryIds) ORDER BY entry_id, cell")
    suspend fun formCells(entryIds: List<String>): List<FormCellEntity>
}
