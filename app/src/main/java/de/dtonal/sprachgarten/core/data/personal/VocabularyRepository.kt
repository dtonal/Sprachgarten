package de.dtonal.sprachgarten.core.data.personal

import androidx.room.withTransaction
import de.dtonal.sprachgarten.core.data.learner.LearnerDatabase
import de.dtonal.sprachgarten.core.data.learner.Reservation
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.WordKey
import de.dtonal.sprachgarten.core.model.comparisonKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

internal data class Vocabulary(
    val bundled: Map<String, LexiconEntry>,
    val personal: Map<String, PersonalWord>,
    val missing: Set<String>,
)

internal sealed interface SaveResult {
    data class Saved(
        val id: String,
    ) : SaveResult

    data class Existing(
        val id: String,
    ) : SaveResult

    data object NeedsHint : SaveResult
}

private fun LexiconEntry.key() = WordKey(lemma.comparisonKey(), partOfSpeech, mainMeaning.comparisonKey())

/** Spanish vocabulary (E20). Only explicit lookups see private content. */
internal class VocabularyRepository
    @Inject
    constructor(
        private val personal: PersonalDatabase,
        learner: LearnerDatabase,
        private val lexicon: LexiconRepository,
    ) {
        private val reservations = learner.reservations()

        suspend fun resolve(ids: Collection<String>): Vocabulary {
            val (privateIds, others) = ids.distinct().partition { it.startsWith("personal:") }
            val words = privateIds.chunked(500).flatMap { personal.words().find(it) }.associate { it.id to it.word() }
            val bundled = lexicon.entries(others.filter { it.startsWith("es-") })
            return Vocabulary(bundled, words, ids.toSet() - words.keys - bundled.keys)
        }

        suspend fun personalWords() = personal.words().all().associate { it.id to it.word() }

        suspend fun reservedIds() = reservations.ids()

        suspend fun reserve(id: String) {
            require(resolve(listOf(id)).missing.isEmpty())
            reservations.add(Reservation(id))
        }

        suspend fun cancel(id: String) = reservations.cancel(id)

        suspend fun create(
            word: PersonalWord,
            reserve: Boolean = true,
        ): SaveResult {
            val result = save(word.validated(), null)
            // Commit content first. An interrupted reservation never hides a saved word.
            if (reserve && result is SaveResult.Saved) reservations.add(Reservation(result.id))
            return result
        }

        /** Corrections only. A different sense must go through create, even for the same lemma. */
        suspend fun correct(
            id: String,
            word: PersonalWord,
        ): SaveResult = save(word.validated(), id)

        private suspend fun save(
            word: PersonalWord,
            id: String?,
        ): SaveResult =
            withContext(Dispatchers.Default) {
                val key = word.key()
                val matches = mutableListOf<LexiconEntry>()
                var offset = 0
                do {
                    val page = lexicon.entriesByRank("es", limit = 500, offset = offset)
                    matches.addAll(page.filter { it.mainMeaning.comparisonKey() == key.meaning })
                    offset += page.size
                } while (page.size == 500)
                personal.withTransaction {
                    val existing = personalWords()
                    val old = id?.let { existing.getValue(it) }
                    require(old == null || old.key().meaning == key.meaning)
                    val others = existing.filterKeys { it != id }
                    others.entries.firstOrNull { it.value.key() == key }?.let {
                        return@withTransaction SaveResult.Existing(it.key)
                    }
                    // An asset update can introduce an overlap. Keep the original private identity.
                    if (old?.key() != key) {
                        val duplicate = matches.firstOrNull { it.key() == key }
                        if (duplicate != null) return@withTransaction SaveResult.Existing(duplicate.id)
                    }
                    val hints =
                        matches.filter { it.key() != key }.map { it.hint } +
                            others.values.filter { it.key().meaning == key.meaning }.map { it.hint }
                    val hint = word.hint?.comparisonKey()
                    if (hints.isNotEmpty() && (hint == null || hints.any { it?.comparisonKey() == hint })) {
                        return@withTransaction SaveResult.NeedsHint
                    }
                    if (id == null) {
                        val newId = "personal:es:" + UUID.randomUUID()
                        personal.words().insert(word.row(newId))
                        SaveResult.Saved(newId)
                    } else {
                        personal.words().update(word.row(id))
                        SaveResult.Saved(id)
                    }
                }
            }
    }
