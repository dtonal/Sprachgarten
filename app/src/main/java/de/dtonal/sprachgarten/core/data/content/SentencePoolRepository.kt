package de.dtonal.sprachgarten.core.data.content

import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import de.dtonal.sprachgarten.core.learner.CheckedGapSentence
import de.dtonal.sprachgarten.core.learner.GapSentenceDraft
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/**
 * A gap sentence of the sentence pool (doc-12 I2.4) as stored. Before it is shown, it is checked
 * again against the lexicon and learner state of then (I7.6, SG-79).
 *
 * @property id stable id of the content, logged with answers and reports (I11.1)
 * @property requestId the request it comes from (I11.3)
 */
data class PooledGapSentence(
    val id: String,
    val sentence: GapSentenceDraft,
    val entryId: String?,
    val cell: String?,
    val requestId: Long,
    val createdAt: Instant,
)

/** The sentence pool in the content database (doc-12 I12). */
interface SentencePoolRepository {
    /** Number of pooled sentences per target of a language (`es`). */
    suspend fun counts(language: String): Map<AiTarget, Int>

    /** Pooled sentences of the targets, oldest first. */
    suspend fun sentences(targets: Collection<AiTarget>): Map<AiTarget, List<PooledGapSentence>>

    /** Stores checked sentences of one request; returns them with their new ids. */
    suspend fun add(
        language: String,
        sentences: List<CheckedGapSentence>,
        requestId: Long,
        createdAt: Instant,
    ): List<PooledGapSentence>

    /** Removes a sentence, e.g. after the lexicon changed (I7.6). */
    suspend fun delete(id: String)
}

internal class RoomSentencePoolRepository
    @Inject
    constructor(
        database: ContentDatabase,
    ) : SentencePoolRepository {
        private val dao = database.gapSentences()

        override suspend fun counts(language: String): Map<AiTarget, Int> =
            dao
                .counts(language)
                .mapNotNull { row ->
                    target(row.targetKind, row.targetId)?.let { it to row.count }
                }.toMap()

        override suspend fun sentences(targets: Collection<AiTarget>): Map<AiTarget, List<PooledGapSentence>> {
            if (targets.isEmpty()) return emptyMap()
            val wanted = targets.toSet()
            return targets
                .map { it.id }
                .distinct()
                .chunked(MAX_IDS_PER_QUERY)
                .flatMap { dao.forTargetIds(it) }
                .mapNotNull { it.toModel() }
                .filter { it.sentence.target in wanted }
                .groupBy { it.sentence.target }
        }

        override suspend fun add(
            language: String,
            sentences: List<CheckedGapSentence>,
            requestId: Long,
            createdAt: Instant,
        ): List<PooledGapSentence> {
            val pooled =
                sentences.map {
                    PooledGapSentence(
                        UUID.randomUUID().toString(),
                        it.sentence,
                        it.entryId,
                        it.cell,
                        requestId,
                        createdAt,
                    )
                }
            if (pooled.isNotEmpty()) dao.insert(pooled.map { it.toRow(language) })
            return pooled
        }

        override suspend fun delete(id: String) = dao.delete(id)

        private fun PooledGapSentence.toRow(language: String) =
            GapSentenceRow(
                id = id,
                language = language,
                targetKind = sentence.target.kind.json,
                targetId = sentence.target.id,
                text = sentence.text,
                translation = sentence.translation,
                otherForms = sentence.otherForms.toJson(),
                contrastForm = sentence.contrastForm,
                units = sentence.units.sorted().toJson(),
                names = sentence.names.toJson(),
                entryId = entryId,
                cell = cell,
                requestId = requestId,
                createdAt = createdAt.toEpochMilli(),
            )

        /** Null for a row of a target kind this version does not know. */
        private fun GapSentenceRow.toModel(): PooledGapSentence? {
            val target = target(targetKind, targetId) ?: return null
            return PooledGapSentence(
                id = id,
                sentence =
                    GapSentenceDraft(
                        target = target,
                        text = text,
                        translation = translation,
                        otherForms = otherForms.jsonStrings(),
                        contrastForm = contrastForm,
                        units = units.jsonStrings().toSet(),
                        names = names.jsonStrings(),
                    ),
                entryId = entryId,
                cell = cell,
                requestId = requestId,
                createdAt = Instant.ofEpochMilli(createdAt),
            )
        }

        private fun target(
            kind: String,
            id: String,
        ): AiTarget? = AiTargetKind.entries.find { it.json == kind }?.let { AiTarget(it, id) }

        private companion object {
            /** Below SQLite's limit of bound parameters. */
            const val MAX_IDS_PER_QUERY = 500
        }
    }
