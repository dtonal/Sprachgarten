package de.dtonal.sprachgarten.core.data.lexicon

import de.dtonal.sprachgarten.core.model.LexiconEntry
import javax.inject.Inject

/**
 * Read access to the lexicon (doc-3 E7). It returns active entries only; deprecated and missing ids
 * are left out, so learning progress that refers to them is skipped, never deleted.
 *
 * Languages are given as the language code of the exchange format (doc-7 F1), `es` or `sv`.
 */
interface LexiconRepository {
    /** Version of the installed lexicon (doc-3 E7). */
    suspend fun version(): Int

    /**
     * Active entries of [language] by frequency rank, most frequent first; equal ranks are ordered
     * by id. [limit] and [offset] page through the list.
     */
    suspend fun entriesByRank(
        language: String,
        limit: Int = Int.MAX_VALUE,
        offset: Int = 0,
    ): List<LexiconEntry>

    /** The active entry [id], or null if it is deprecated or missing. */
    suspend fun entry(id: String): LexiconEntry?

    /** Active entries among [ids], keyed by id; deprecated and missing ids are left out. */
    suspend fun entries(ids: Collection<String>): Map<String, LexiconEntry>

    /**
     * Deprecated entries among [ids] (doc-7 F4), each with the id of the entry that replaces it,
     * or null if there is none. Missing ids are left out, so they can be told apart.
     */
    suspend fun deprecated(ids: Collection<String>): Map<String, String?>
}

internal class RoomLexiconRepository
    @Inject
    constructor(
        database: LexiconDatabase,
    ) : LexiconRepository {
        private val dao = database.lexiconDao()

        override suspend fun version(): Int = checkNotNull(dao.version()) { "Lexicon file has no version." }

        override suspend fun entriesByRank(
            language: String,
            limit: Int,
            offset: Int,
        ): List<LexiconEntry> {
            require(limit >= 0 && offset >= 0) { "limit and offset must not be negative." }
            return dao.byRank(language, limit, offset).map { it.toModel() }
        }

        override suspend fun entry(id: String): LexiconEntry? = dao.get(id)?.toModel()

        override suspend fun entries(ids: Collection<String>): Map<String, LexiconEntry> =
            chunked(ids) { dao.getAll(it) }.associate { it.entry.id to it.toModel() }

        override suspend fun deprecated(ids: Collection<String>): Map<String, String?> =
            chunked(ids) { dao.deprecated(it) }.associate { it.id to it.replacedBy }

        // SQLite allows a limited number of bound parameters per statement.
        private suspend fun <T> chunked(
            ids: Collection<String>,
            query: suspend (List<String>) -> List<T>,
        ): List<T> = ids.distinct().chunked(MAX_IDS_PER_QUERY).flatMap { query(it) }

        private companion object {
            const val MAX_IDS_PER_QUERY = 500
        }
    }
