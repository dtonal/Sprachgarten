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
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton

/** Starts the takeover from AnkiDroid in the background (doc-3 E21). */
fun interface AnkiImportTrigger {
    fun onAppStart()
}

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
    ) : AnkiImportTrigger {
        private val learningState = AnkiLearningState(ladderRules, scheduler)
        private val spreader = AnkiDueSpreader(sessionRules, scheduler)
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private val running = Mutex()

        override fun onAppStart() {
            scope.launch {
                // One run at a time; a start while one runs adds nothing.
                if (!running.tryLock()) return@launch
                try {
                    run()
                } catch (e: RuntimeException) {
                    // A failure of the learner database (SQLiteException) or of a note must not take
                    // down the start of the app; the next start tries again, nothing is half written
                    // (one transaction per note).
                    Log.w(TAG, "Takeover from AnkiDroid failed", e)
                } finally {
                    running.unlock()
                }
            }
        }

        suspend fun run(): AnkiImportResult {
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
                val request =
                    when (val takeover = learningState.takeover(note.cards, match.candidate.spanishField, now)) {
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
