package de.dtonal.sprachgarten.core.data.learner

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExerciseKind
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.core.model.SentenceSource
import de.dtonal.sprachgarten.core.model.SessionEndReason
import de.dtonal.sprachgarten.core.srs.FsrsState
import de.dtonal.sprachgarten.core.srs.Rating
import java.time.Instant

// Tables of the learner database. They hold lexicon entry and grammar unit ids only, never lexicon
// content (doc-3 E7). Column names are part of the schema: changing them needs a migration.

/** Learning progress per entry (doc-3 E11): FSRS state, ladder stage and status. */
@Entity(
    tableName = "entry_progress",
    indices = [Index("due_at"), Index("status")],
)
internal data class EntryProgressEntity(
    @PrimaryKey @ColumnInfo(name = "entry_id") val entryId: String,
    @ColumnInfo(name = "stage") val stage: Int,
    @ColumnInfo(name = "status") val status: LearningStatus,
    @ColumnInfo(name = "fsrs_state") val fsrsState: FsrsState,
    @ColumnInfo(name = "fsrs_step") val fsrsStep: Int?,
    @ColumnInfo(name = "stability") val stability: Double?,
    @ColumnInfo(name = "difficulty") val difficulty: Double?,
    @ColumnInfo(name = "due_at") val dueAt: Instant,
    @ColumnInfo(name = "last_review_at") val lastReviewAt: Instant?,
)

/**
 * Learning progress per grammar unit (doc-11 G8), added in version 3 (SG-61). Same FSRS columns
 * as [EntryProgressEntity].
 */
@Entity(
    tableName = "unit_progress",
    indices = [Index("due_at"), Index("status")],
)
internal data class UnitProgressEntity(
    @PrimaryKey @ColumnInfo(name = "unit_id") val unitId: String,
    @ColumnInfo(name = "stage") val stage: Int,
    @ColumnInfo(name = "status") val status: LearningStatus,
    @ColumnInfo(name = "fsrs_state") val fsrsState: FsrsState,
    @ColumnInfo(name = "fsrs_step") val fsrsStep: Int?,
    @ColumnInfo(name = "stability") val stability: Double?,
    @ColumnInfo(name = "difficulty") val difficulty: Double?,
    @ColumnInfo(name = "due_at") val dueAt: Instant,
    @ColumnInfo(name = "last_review_at") val lastReviewAt: Instant?,
    @ColumnInfo(name = "unlocked_at") val unlockedAt: Instant,
    @ColumnInfo(name = "settled_at") val settledAt: Instant?,
)

/** One session (doc-8 S8). */
@Entity(tableName = "session")
internal data class SessionEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "started_at") val startedAt: Instant,
    @ColumnInfo(name = "ended_at") val endedAt: Instant?,
    @ColumnInfo(name = "budget_minutes") val budgetMinutes: Int,
    @ColumnInfo(name = "active_millis") val activeMillis: Long?,
    @ColumnInfo(name = "end_reason") val endReason: SessionEndReason?,
    @ColumnInfo(name = "planned_due_count") val plannedDueCount: Int,
    @ColumnInfo(name = "unplanned_due_count") val unplannedDueCount: Int,
    @ColumnInfo(name = "planned_new_words") val plannedNewWords: Int,
    @ColumnInfo(name = "new_words_per_10_min_before") val newWordsPer10MinBefore: Int,
    @ColumnInfo(name = "new_words_per_10_min_after") val newWordsPer10MinAfter: Int,
    @ColumnInfo(name = "session_rules_version") val sessionRulesVersion: Int,
    @ColumnInfo(name = "new_units", defaultValue = "0") val newUnits: Int,
    @ColumnInfo(name = "unit_checks", defaultValue = "0") val unitChecks: Int,
    @ColumnInfo(name = "passed_unit_checks", defaultValue = "0") val passedUnitChecks: Int,
)

/** Append-only answer log (doc-4 R12, doc-8 S8). */
@Entity(
    tableName = "answer_log",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("entry_id"), Index("session_id"), Index("answered_at"), Index("unit_id")],
)
internal data class AnswerLogEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    // Empty for answers to a unit without a word (doc-11 G14.5): the column stays NOT NULL so that
    // version 3 only adds to the schema. The mappers translate it to null.
    @ColumnInfo(name = "entry_id") val entryId: String,
    @ColumnInfo(name = "session_id") val sessionId: Long?,
    @ColumnInfo(name = "answered_at") val answeredAt: Instant,
    @ColumnInfo(name = "exercise_stage") val exerciseStage: Int,
    @ColumnInfo(name = "sentence_index") val sentenceIndex: Int?,
    @ColumnInfo(name = "input") val input: String,
    @ColumnInfo(name = "result") val result: AnswerResult,
    @ColumnInfo(name = "near_miss_categories") val categories: Set<AnswerCategory>,
    @ColumnInfo(name = "response_time_millis") val responseTimeMillis: Long,
    @ColumnInfo(name = "rating") val rating: Rating?,
    @ColumnInfo(name = "stage_before") val stageBefore: Int?,
    @ColumnInfo(name = "stage_after") val stageAfter: Int,
    @ColumnInfo(name = "stability_after") val stabilityAfter: Double?,
    @ColumnInfo(name = "rules_version") val rulesVersion: Int,
    @ColumnInfo(name = "occasion") val occasion: ExerciseOccasion,
    // Contact number of a new word, from version 3 also of a new unit.
    @ColumnInfo(name = "new_word_contact") val contact: Int?,
    // Added in version 2 (SG-51); null for answers logged before.
    @ColumnInfo(name = "listening_mode") val listeningMode: ListeningMode?,
    // Added in version 3 (SG-61, doc-11 G14.5); null for answers logged before.
    @ColumnInfo(name = "unit_id") val unitId: String?,
    @ColumnInfo(name = "exercise_kind") val exerciseKind: ExerciseKind?,
    @ColumnInfo(name = "ai_content_id") val aiContentId: String? = null,
    @ColumnInfo(name = "ai_request_id") val aiRequestId: Long? = null,
    @ColumnInfo(name = "sentence_source") val sentenceSource: SentenceSource?,
    @ColumnInfo(name = "expected_cell") val expectedCell: String?,
    @ColumnInfo(name = "given_cell") val givenCell: String?,
)

/** Single row with the stored new-word controller (doc-8 S4.2). */
@Entity(tableName = "new_word_dosage")
internal data class NewWordDosageEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Int = SINGLE_ROW_ID,
    @ColumnInfo(name = "new_words_per_10_min") val newWordsPer10Min: Int,
    @ColumnInfo(name = "last_adjusted_at") val lastAdjustedAt: Instant?,
    @ColumnInfo(name = "last_adjustment_answer_id") val lastAdjustmentAnswerId: Long?,
) {
    companion object {
        const val SINGLE_ROW_ID = 1
    }
}
