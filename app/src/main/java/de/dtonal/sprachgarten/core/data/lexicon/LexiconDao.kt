package de.dtonal.sprachgarten.core.data.lexicon

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction

/**
 * Read access to the lexicon database. The app never writes to it (doc-3 E7): only SELECT queries
 * belong here, which a test checks.
 */
@Dao
internal interface LexiconDao {
    @Query("SELECT version FROM lexicon_info WHERE id = ${LexiconInfoEntity.SINGLE_ROW_ID}")
    suspend fun version(): Int?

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
}
