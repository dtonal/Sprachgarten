package de.dtonal.sprachgarten.core.data.learner

import androidx.room.withTransaction
import de.dtonal.sprachgarten.core.data.content.PooledGapSentence
import de.dtonal.sprachgarten.core.data.content.SentencePoolRepository
import de.dtonal.sprachgarten.core.learner.AiContentChecker
import de.dtonal.sprachgarten.core.learner.AiLearnerState
import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.FormIndex
import de.dtonal.sprachgarten.core.learner.RecheckOutcome
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.session.SessionRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.json.JSONObject
import java.time.Clock
import javax.inject.Inject

/** Recheck against current progress even when the session's form index is cached. */
class TrainingSentences
    @Inject
    internal constructor(
        private val pool: SentencePoolRepository,
        private val database: LearnerDatabase,
        private val log: ReadingLogRepository,
        private val progress: LearningProgressRepository,
        private val units: UnitProgressRepository,
        private val rules: SessionRules,
        private val clock: Clock,
    ) {
        suspend fun visible(
            target: AiTarget,
            existing: List<String>,
            catalog: List<GrammarUnit>,
            index: suspend () -> FormIndex,
        ): List<PooledGapSentence> =
            withContext(Dispatchers.Default) {
                val candidates = pool.sentences(listOf(target))[target].orEmpty()
                if (candidates.isEmpty()) return@withContext emptyList()
                val entries = progress.allProgress()
                val learner = AiLearnerState.of(entries, units.allProgress(), rules.unitKnownWordMinStage)
                val checker = AiContentChecker(index(), catalog, learner)
                // A later request can generate the same text under a new ID.
                val seen = existing.toMutableList()
                database.readingLogDao().reportedSentences(target.kind.json, target.id).forEach {
                    seen += JSONObject(it).getString("text")
                }
                candidates.mapNotNull { item ->
                    val result = checker.recheck(item.sentence, seen)
                    if (result.outcome == RecheckOutcome.DELETE) pool.delete(item.id)
                    val checked = result.sentence ?: return@mapNotNull null
                    if (item.cell != checked.cell || item.entryId != checked.entryId) {
                        pool.delete(item.id)
                        return@mapNotNull null
                    }
                    seen += checked.sentence.text
                    item.copy(sentence = checked.sentence, entryId = checked.entryId, cell = checked.cell)
                }
            }

        suspend fun report(
            item: PooledGapSentence,
            answerId: Long,
            reason: AiReportReason?,
            entry: EntryProgress?,
            unit: UnitProgress?,
        ) {
            val draft = item.sentence
            require((entry == null) != (unit == null))
            require((entry?.entryId ?: unit?.unitId) == draft.target.id)
            val content =
                buildJsonObject {
                    put(
                        "target",
                        buildJsonObject {
                            put("kind", draft.target.kind.json)
                            put("id", draft.target.id)
                        },
                    )
                    put("text", draft.text)
                    put("translation", draft.translation)
                    put("otherForms", JsonArray(draft.otherForms.map(::JsonPrimitive)))
                    put("contrastForm", draft.contrastForm)
                    put("units", JsonArray(draft.units.map(::JsonPrimitive)))
                    put("names", JsonArray(draft.names.map(::JsonPrimitive)))
                }
            // Remove from the disposable cache first. A failed learner transaction must never
            // leave a successfully reported sentence available to a later session.
            pool.delete(item.id)
            database.withTransaction {
                entry?.let { database.entryProgressDao().upsert(it.toEntity()) }
                unit?.let { database.unitProgressDao().upsert(it.toEntity()) }
                log.report(
                    AiReport(
                        reportedAt = clock.instant(),
                        kind = AiReportKind.GAP_SENTENCE,
                        contentId = item.id,
                        requestId = item.requestId,
                        content = content.toString(),
                        targetKind = draft.target.kind.json,
                        targetId = draft.target.id,
                        reason = reason,
                        answerId = answerId,
                    ),
                )
            }
        }
    }
