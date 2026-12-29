package de.dtonal.sprachgarten.core.data.lexicon

import de.dtonal.sprachgarten.core.data.DataDispatcher
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.LexiconSource
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.UnitCard
import de.dtonal.sprachgarten.core.model.UnitSentence
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class WordSummary(
    val id: String,
    val lemma: String,
    val partOfSpeech: PartOfSpeech?,
    val mainMeaning: String,
    val hint: String?,
)

internal data class SummaryRow(
    val id: String,
    val lemma: String,
    val pos: String?,
    val meanings: String,
    val hint: String?,
) {
    fun summary() =
        WordSummary(
            id,
            lemma,
            pos?.let {
                PartOfSpeech.valueOf(it.uppercase())
            },
            jsonList(meanings).first(),
            hint,
        )
}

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

    /** Only the fields used for duplicate and ambiguity checks. */
    suspend fun summaries(language: String): List<WordSummary> =
        entriesByRank(language).map { WordSummary(it.id, it.lemma, it.partOfSpeech, it.mainMeaning, it.hint) }

    /** The active entry [id], or null if it is deprecated or missing. */
    suspend fun entry(id: String): LexiconEntry?

    /** Active entries among [ids], keyed by id; deprecated and missing ids are left out. */
    suspend fun entries(ids: Collection<String>): Map<String, LexiconEntry>

    /**
     * Deprecated entries among [ids] (doc-7 F4), each with the id of the entry that replaces it,
     * or null if there is none. Missing ids are left out, so they can be told apart.
     */
    suspend fun deprecated(ids: Collection<String>): Map<String, String?>

    /**
     * Sources of the lexicon data with their licenses (doc-7 F1), by language and in the order of
     * the exchange format. Empty if the file names none, like the test lexicon for Swedish.
     */
    suspend fun sources(): List<LexiconSource>

    /**
     * Grammar units of [language] in the order of the progression (doc-11 G4). Only units with a
     * reviewed intro card are in the lexicon (doc-7 F10, P15); empty for languages without units.
     */
    suspend fun grammarUnits(language: String): List<GrammarUnit>

    /** Deprecated grammar units among [ids]; unknown ids are left out, so they can be told apart. */
    suspend fun deprecatedUnits(ids: Collection<String>): Set<String>

    /** Intro card of unit [unitId] (doc-11 G10.1), or null if the unit is not in the lexicon. */
    suspend fun unitCard(unitId: String): UnitCard?

    /** Sentences written for unit [unitId] (doc-11 G10.3) in the order of the grammar file. */
    suspend fun unitSentences(unitId: String): List<UnitSentence>

    /**
     * Form tables (doc-11 G15.1) of the entries among [entryIds], keyed by entry id, cells ordered by
     * name. Entries without a form table are left out.
     */
    suspend fun formTables(entryIds: Collection<String>): Map<String, List<FormCell>>
}

/**
 * Queries run on Room's executor; rows are turned into models on [dispatcher], never in the caller's
 * context, which is the main thread for view models (SG-154).
 */
internal class RoomLexiconRepository
    @Inject
    constructor(
        database: LexiconDatabase,
        @param:DataDispatcher private val dispatcher: CoroutineDispatcher,
    ) : LexiconRepository {
        private val dao = database.lexiconDao()

        override suspend fun version(): Int = checkNotNull(dao.version()) { "Lexicon file has no version." }

        override suspend fun entriesByRank(
            language: String,
            limit: Int,
            offset: Int,
        ): List<LexiconEntry> {
            require(limit >= 0 && offset >= 0) { "limit and offset must not be negative." }
            return mapped { dao.byRank(language, limit, offset).map { it.toModel() } }
        }

        override suspend fun summaries(language: String) = mapped { dao.summaries(language).map { it.summary() } }

        override suspend fun entry(id: String): LexiconEntry? = mapped { dao.get(id)?.toModel() }

        override suspend fun entries(ids: Collection<String>): Map<String, LexiconEntry> =
            mapped { chunked(ids) { dao.getAll(it) }.associate { it.entry.id to it.toModel() } }

        override suspend fun deprecated(ids: Collection<String>): Map<String, String?> =
            mapped { chunked(ids) { dao.deprecated(it) }.associate { it.id to it.replacedBy } }

        override suspend fun sources(): List<LexiconSource> = mapped { dao.sources().map { it.toModel() } }

        override suspend fun grammarUnits(language: String): List<GrammarUnit> =
            mapped { dao.units(language).map { it.toModel() } }

        override suspend fun deprecatedUnits(ids: Collection<String>): Set<String> =
            mapped { chunked(ids) { dao.deprecatedUnits(it) }.toSet() }

        override suspend fun unitCard(unitId: String): UnitCard? = mapped { dao.card(unitId)?.toModel() }

        override suspend fun unitSentences(unitId: String): List<UnitSentence> =
            mapped { dao.unitSentences(unitId).map { it.toModel() } }

        override suspend fun formTables(entryIds: Collection<String>): Map<String, List<FormCell>> =
            mapped {
                chunked(entryIds) { dao.formCells(it) }
                    .groupBy({ it.entryId }, { it.toModel() })
                    .mapValues { (_, cells) -> cells.sortedBy { it.cell } }
            }

        private suspend fun <T> mapped(block: suspend () -> T): T = withContext(dispatcher) { block() }

        // SQLite allows a limited number of bound parameters per statement.
        private suspend fun <T> chunked(
            ids: Collection<String>,
            query: suspend (List<String>) -> List<T>,
        ): List<T> = ids.distinct().chunked(MAX_IDS_PER_QUERY).flatMap { query(it) }

        private companion object {
            const val MAX_IDS_PER_QUERY = 500
        }
    }
