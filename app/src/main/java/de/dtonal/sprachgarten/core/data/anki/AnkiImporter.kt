package de.dtonal.sprachgarten.core.data.anki

import android.util.Log
import de.dtonal.sprachgarten.core.data.learner.AnkiLinkRequest
import de.dtonal.sprachgarten.core.data.learner.AnkiNoteLinkRepository
import de.dtonal.sprachgarten.core.data.personal.VocabularyIndex
import de.dtonal.sprachgarten.core.learner.AnkiLearningState
import de.dtonal.sprachgarten.core.learner.AnkiMatch
import de.dtonal.sprachgarten.core.learner.AnkiNoteMatcher
import de.dtonal.sprachgarten.core.learner.AnkiTakeover
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.model.AnkiLinkKind
import de.dtonal.sprachgarten.core.model.AnkiNote
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.SearchWord
import de.dtonal.sprachgarten.core.session.AnkiDueSpreader
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/** Starts the takeover from AnkiDroid in the background (doc-3 E21). */
interface AnkiImportTrigger {
    /** Notes waiting for the review list (SG-81.3), as of the last takeover or review. */
    val pending: StateFlow<Int>

    val status: StateFlow<AnkiImportStatus>

    fun start()
}

/** The review list of notes the takeover could not link on its own (doc-3 E21, SG-81.3). */
interface AnkiReview {
    suspend fun pendingNotes(): AnkiResult<List<AnkiPendingNote>>

    suspend fun assign(
        pendingNote: AnkiPendingNote,
        entryId: String,
        spanishField: Int,
    ): Boolean

    suspend fun skip(pendingNote: AnkiPendingNote): Boolean
}

/** Why a note waits for the review list (doc-3 E21, SG-81.3). */
enum class AnkiPendingReason {
    /** Several entries fit both sides. */
    AMBIGUOUS,

    /** Only one side fits an entry. */
    ONE_SIDE,

    /** No entry fits. */
    NO_MATCH,

    /** Not a note with exactly two fields; it can only be skipped. */
    UNSUPPORTED,
}

/**
 * An entry a waiting note may be, with the Spanish text in field [spanishField].
 *
 * @property meaning all German meanings and the hint of the entry, so entries with the same lemma
 *   can be told apart
 */
data class AnkiPendingCandidate(
    val entryId: String,
    val spanishField: Int,
    val lemma: String,
    val meaning: String,
)

/**
 * A note of the review list (SG-81.3). Read live from AnkiDroid and only kept in memory: the app
 * stores no text of Anki notes (doc-3 E21).
 *
 * @property fields the fields as plain text, without HTML
 * @property spanishField the side preset as Spanish: the side of the candidates, else by the typical
 *   characters (doc-3 E21)
 */
data class AnkiPendingNote(
    val note: AnkiNote,
    val fields: List<String>,
    val reason: AnkiPendingReason,
    val spanishField: Int,
    val candidates: List<AnkiPendingCandidate>,
)

/** What one takeover did; failures of AnkiDroid are reported, not thrown. */
sealed interface AnkiImportResult {
    /** Switched off, no deck chosen or AnkiDroid not ready: nothing was read. */
    data object NotRun : AnkiImportResult

    data class Failed(
        val reason: AnkiFailure,
    ) : AnkiImportResult

    /**
     * @property imported notes taken over with their learning state
     * @property reserved notes without a learned card, now reserved
     * @property existing notes whose entry already had a learning state or reservation
     * @property pending notes for the review list (SG-81.3)
     * @property postponed entries whose due time was moved (doc-8 S4.5)
     * @property suspendFailed notes whose suspend is tried again at the next start
     */
    data class Done(
        val imported: Int = 0,
        val reserved: Int = 0,
        val existing: Int = 0,
        val pending: Int = 0,
        val postponed: Int = 0,
        val suspendFailed: Int = 0,
    ) : AnkiImportResult
}

/** The vocabulary a note is matched against: lexicon entries and own words (doc-3 E20). */
internal fun interface AnkiVocabulary {
    suspend fun words(): List<SearchWord>
}

internal class IndexAnkiVocabulary
    @Inject
    constructor(
        private val index: VocabularyIndex,
    ) : AnkiVocabulary {
        override suspend fun words(): List<SearchWord> = index.bundled() + index.personal()
    }

/**
 * Takes over new notes of the chosen decks at each app start (doc-3 E21, SG-81.2): suspends again
 * what was not confirmed, matches notes that have no link yet and whose cards were not suspended
 * before, takes over unique ones with their learning state (doc-4 R2.1) or reserves them
 * (doc-8 S4.5), spreads what became due at once and suspends their cards in AnkiDroid. Everything
 * else waits for the review list (SG-81.3) and stays active in Anki.
 */
@Singleton
class AnkiImporter
    @Inject
    internal constructor(
        private val anki: AnkiDroid,
        private val settings: AnkiSettingsRepository,
        private val links: AnkiNoteLinkRepository,
        private val vocabulary: AnkiVocabulary,
        private val ladderRules: LadderRules,
        sessionRules: SessionRules,
        scheduler: FsrsScheduler,
        private val clock: Clock,
        private val history: AnkiImportHistory,
    ) : AnkiImportTrigger,
        AnkiReview {
        private val learningState = AnkiLearningState(ladderRules, scheduler)
        private val spreader = AnkiDueSpreader(sessionRules, scheduler)
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private val mutableStatus = MutableStateFlow(AnkiImportStatus())
        override val status = mutableStatus.asStateFlow()
        private val mutablePending = MutableStateFlow(0)
        override val pending: StateFlow<Int> = mutablePending.asStateFlow()

        override fun start() {
            val previous = mutableStatus.value
            val active = previous.copy(running = true, failure = null)
            if (previous.running || !mutableStatus.compareAndSet(previous, active)) return
            scope.launch {
                // Restore before the first run so a late read cannot overwrite its result.
                var restored = previous
                mutableStatus.value =
                    try {
                        if (previous.last == null) {
                            restored = previous.copy(last = history.load())
                            mutableStatus.value = active.copy(last = restored.last)
                        }
                        when (val result = run()) {
                            is AnkiImportResult.Done -> {
                                val summary = AnkiImportSummary(clock.instant(), result)
                                history.save(summary)
                                AnkiImportStatus(last = summary)
                            }

                            is AnkiImportResult.Failed -> {
                                restored.copy(failure = result.reason)
                            }

                            AnkiImportResult.NotRun -> {
                                restored.copy(failure = null)
                            }
                        }
                    } catch (_: RuntimeException) {
                        Log.w(TAG, "Takeover from AnkiDroid failed")
                        restored.copy(failure = AnkiFailure.FAILED)
                    }
            }
        }

        suspend fun run(): AnkiImportResult =
            takeOverNew().also { result ->
                mutablePending.value = (result as? AnkiImportResult.Done)?.pending ?: 0
            }

        private suspend fun takeOverNew(): AnkiImportResult {
            val chosen = settings.settings.value
            if (!chosen.enabled || chosen.deckIds.isEmpty()) return AnkiImportResult.NotRun
            if (anki.availability() != AnkiAvailability.READY) return AnkiImportResult.NotRun
            val notes =
                when (val read = anki.notes(chosen.deckIds)) {
                    is AnkiResult.Success -> read.value
                    is AnkiResult.Failure -> return AnkiImportResult.Failed(read.reason)
                }
            val linked = links.all().associateBy { it.guid }
            var suspendFailed = 0
            notes
                .filter { note ->
                    linked[note.guid]?.let { !it.suspendConfirmed && it.kind != AnkiLinkKind.SKIPPED } ==
                        true
                }.forEach { if (!suspend(it)) suspendFailed++ }

            val open = notes.filter { note -> note.guid !in linked && note.cards.none { it.suspended } }
            if (open.isEmpty()) return AnkiImportResult.Done(suspendFailed = suspendFailed)
            val matcher = AnkiNoteMatcher(vocabulary.words())
            val now = clock.instant()
            val taken = mutableMapOf<String, FsrsCard>()
            var result = AnkiImportResult.Done()
            // Note IDs are their creation time, so reservations follow the order in Anki (doc-8 S4.5).
            for (note in open.sortedBy { it.id }) {
                val match = matcher.match(note.fields)
                if (match !is AnkiMatch.Unique) {
                    result = result.copy(pending = result.pending + 1)
                    continue
                }
                val entryId = match.candidate.entryId
                val request = request(note, entryId, match.candidate.spanishField, now)
                val link = links.link(note.guid, entryId, request, ladderRules.ankiImportRulesVersion, now) ?: continue
                result =
                    when (link.kind) {
                        AnkiLinkKind.IMPORTED -> {
                            taken[entryId] = (request as AnkiLinkRequest.Import).progress.card
                            result.copy(imported = result.imported + 1)
                        }

                        AnkiLinkKind.RESERVED -> {
                            result.copy(reserved = result.reserved + 1)
                        }

                        AnkiLinkKind.EXISTING, AnkiLinkKind.SKIPPED -> {
                            result.copy(existing = result.existing + 1)
                        }
                    }
                if (!suspend(note)) suspendFailed++
            }
            val postponed = spreader.spread(taken, now, clock.zone)
            if (postponed.isNotEmpty()) links.postpone(postponed)
            return result.copy(postponed = postponed.size, suspendFailed = suspendFailed)
        }

        /**
         * The notes of the review list, read live from AnkiDroid (SG-81.3): no link yet, no card
         * suspended before, not unique. Sorted as in Anki.
         */
        override suspend fun pendingNotes(): AnkiResult<List<AnkiPendingNote>> {
            val chosen = settings.settings.value
            if (!chosen.enabled || chosen.deckIds.isEmpty()) return AnkiResult.Success(emptyList())
            val notes =
                when (val read = anki.notes(chosen.deckIds)) {
                    is AnkiResult.Success -> read.value
                    is AnkiResult.Failure -> return read
                }
            val linked = links.all().mapTo(mutableSetOf()) { it.guid }
            val open = notes.filter { note -> note.guid !in linked && note.cards.none { it.suspended } }
            if (open.isEmpty()) {
                return AnkiResult
                    .Success(
                        emptyList<AnkiPendingNote>(),
                    ).also { mutablePending.value = 0 }
            }
            val words = vocabulary.words()
            val byId = words.associateBy { it.id }
            val matcher = AnkiNoteMatcher(words)
            val pendingNotes =
                open.sortedBy { it.id }.mapNotNull { note ->
                    val (reason, candidates) =
                        when (val match = matcher.match(note.fields)) {
                            is AnkiMatch.Unique -> return@mapNotNull null
                            is AnkiMatch.Ambiguous -> AnkiPendingReason.AMBIGUOUS to match.candidates
                            is AnkiMatch.OneSide -> AnkiPendingReason.ONE_SIDE to match.candidates
                            AnkiMatch.NoMatch -> AnkiPendingReason.NO_MATCH to emptyList()
                            AnkiMatch.Unsupported -> AnkiPendingReason.UNSUPPORTED to emptyList()
                        }
                    val fields = note.fields.map { AnkiNoteMatcher.plainText(it) }
                    val sides = candidates.map { it.spanishField }.distinct()
                    AnkiPendingNote(
                        note = note,
                        fields = fields,
                        reason = reason,
                        spanishField = sides.singleOrNull() ?: AnkiNoteMatcher.likelySpanishField(fields),
                        candidates =
                            candidates.mapNotNull { candidate ->
                                byId[candidate.entryId]?.let {
                                    AnkiPendingCandidate(it.id, candidate.spanishField, it.lemma, it.describe())
                                }
                            },
                    )
                }
            mutablePending.value = pendingNotes.size
            return AnkiResult.Success(pendingNotes)
        }

        /**
         * Links a note of the review list to [entryId], read with Spanish in [spanishField]: takes
         * it over like a unique note (doc-4 R2.1) and suspends its cards. Returns false if the note
         * was linked meanwhile.
         */
        override suspend fun assign(
            pendingNote: AnkiPendingNote,
            entryId: String,
            spanishField: Int,
        ): Boolean {
            val note = pendingNote.note
            val now = clock.instant()
            val request = request(note, entryId, spanishField, now)
            val link = links.link(note.guid, entryId, request, ladderRules.ankiImportRulesVersion, now)
            reviewed(link != null)
            if (link != null) suspend(note)
            return link != null
        }

        /** Skips a note of the review list: linked to no entry, never shown again, active in Anki. */
        override suspend fun skip(pendingNote: AnkiPendingNote): Boolean {
            val link = links.skip(pendingNote.note.guid, ladderRules.ankiImportRulesVersion, clock.instant())
            reviewed(link != null)
            return link != null
        }

        private fun reviewed(linked: Boolean) {
            if (linked) mutablePending.update { (it - 1).coerceAtLeast(0) }
        }

        private fun request(
            note: AnkiNote,
            entryId: String,
            spanishField: Int,
            now: Instant,
        ): AnkiLinkRequest =
            when (val takeover = learningState.takeover(note.cards, spanishField, now)) {
                AnkiTakeover.Reserve -> {
                    AnkiLinkRequest.Reserve
                }

                is AnkiTakeover.Progress -> {
                    AnkiLinkRequest.Import(
                        EntryProgress(entryId, takeover.stage, LearningStatus.IN_TRAINING, takeover.card),
                        intervalDays = takeover.source.intervalDays,
                        lapses = takeover.source.lapses,
                    )
                }
            }

        /** Suspends the cards of [note]; only a confirmed suspend is stored. */
        private suspend fun suspend(note: AnkiNote): Boolean {
            val suspended = anki.suspendNote(note.id) is AnkiResult.Success
            if (suspended) links.confirmSuspended(note.guid)
            return suspended
        }

        private companion object {
            const val TAG = "AnkiImporter"
        }
    }

private fun SearchWord.describe(): String = meanings.joinToString(", ") + hint?.let { " ($it)" }.orEmpty()
