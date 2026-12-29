package de.dtonal.sprachgarten.core.data.personal

import androidx.room.withTransaction
import de.dtonal.sprachgarten.core.data.DataDispatcher
import de.dtonal.sprachgarten.core.data.learner.LearnerDatabase
import de.dtonal.sprachgarten.core.data.learner.Reservation
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.lexicon.WordSummary
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.WordKey
import de.dtonal.sprachgarten.core.model.comparisonKey
import kotlinx.coroutines.CoroutineDispatcher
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

private fun WordSummary.key() = WordKey(lemma.comparisonKey(), partOfSpeech, mainMeaning.comparisonKey())

/** Spanish vocabulary (E20). Only explicit lookups see private content. */
internal class VocabularyRepository
    @Inject
    constructor(
        private val personal: PersonalDatabase,
        learner: LearnerDatabase,
        private val lexicon: LexiconRepository,
        @param:DataDispatcher private val dispatcher: CoroutineDispatcher,
    ) : TrainingVocabulary {
        override suspend fun load() = TrainingWords(personalWords(), reservedIds())

        private val reservations = learner.reservations()

        suspend fun resolve(ids: Collection<String>): Vocabulary {
            val (privateIds, others) = ids.distinct().partition { it.startsWith("personal:") }
            val words = privateIds.chunked(500).flatMap { personal.words().find(it) }.associate { it.id to it.word() }
            val bundled = lexicon.entries(others.filter { it.startsWith("es-") })
            return Vocabulary(bundled, words, ids.toSet() - words.keys - bundled.keys)
        }

        suspend fun personalWords() =
            withContext(dispatcher) { personal.words().all().associate { it.id to it.word() } }

        suspend fun reservedIds() = reservations.ids()

        suspend fun reserve(id: String) {
            require(resolve(listOf(id)).missing.isEmpty())
            reservations.add(Reservation(id))
        }

        suspend fun cancel(id: String) = reservations.cancel(id)

        suspend fun create(
            word: PersonalWord,
            reserve: Boolean = true,
            requireNewLemma: Boolean = false,
        ): SaveResult {
            val result = save(word.validated(), null, requireNewLemma)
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
            requireNewLemma: Boolean = false,
        ): SaveResult =
            withContext(dispatcher) {
                val key = word.key()
                val bundledWords = lexicon.summaries("es")
                if (requireNewLemma) {
                    bundledWords.firstOrNull { it.lemma.comparisonKey() == key.lemma }?.let {
                        return@withContext SaveResult.Existing(it.id)
                    }
                }
                val matches = bundledWords.filter { it.mainMeaning.comparisonKey() == key.meaning }
                personal.withTransaction {
                    val existing = personal.words().summaries().map { it.summary() }
                    if (requireNewLemma) {
                        existing.firstOrNull { it.lemma.comparisonKey() == key.lemma }?.let {
                            return@withTransaction SaveResult.Existing(it.id)
                        }
                    }
                    if (id != null) require(existing.single { it.id == id }.key() == key)
                    val others = existing.filter { it.id != id && it.mainMeaning.comparisonKey() == key.meaning }
                    val duplicate = others.firstOrNull { it.key() == key }
                    if (duplicate != null) return@withTransaction SaveResult.Existing(duplicate.id)
                    // An asset update can introduce an overlap. Keep the original private identity.
                    if (id == null) {
                        val bundled = matches.firstOrNull { it.key() == key }
                        if (bundled != null) return@withTransaction SaveResult.Existing(bundled.id)
                    }
                    val hints = matches.filter { it.key() != key }.map { it.hint } + others.map { it.hint }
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
