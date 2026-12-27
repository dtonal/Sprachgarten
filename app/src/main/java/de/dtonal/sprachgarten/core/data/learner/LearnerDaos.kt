package de.dtonal.sprachgarten.core.data.learner

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import de.dtonal.sprachgarten.core.model.LearningStatus
import java.time.Instant

@Dao
internal interface EntryProgressDao {
    @Upsert
    suspend fun upsert(progress: EntryProgressEntity)

    @Query("SELECT * FROM entry_progress WHERE entry_id = :entryId")
    suspend fun get(entryId: String): EntryProgressEntity?

    @Query("SELECT * FROM entry_progress WHERE entry_id IN (:entryIds)")
    suspend fun getAll(entryIds: List<String>): List<EntryProgressEntity>

    @Query("SELECT * FROM entry_progress")
    suspend fun getAll(): List<EntryProgressEntity>

    @Query("SELECT * FROM entry_progress WHERE status != :excluded AND due_at <= :now ORDER BY due_at")
    suspend fun due(
        now: Instant,
        excluded: LearningStatus = LearningStatus.IGNORED,
    ): List<EntryProgressEntity>

    @Query("SELECT status, COUNT(*) AS count FROM entry_progress GROUP BY status")
    suspend fun countByStatus(): List<StatusCount>
}

@Dao
internal interface UnitProgressDao {
    @Upsert
    suspend fun upsert(progress: UnitProgressEntity)

    @Query("SELECT * FROM unit_progress WHERE unit_id = :unitId")
    suspend fun get(unitId: String): UnitProgressEntity?

    @Query("SELECT * FROM unit_progress")
    suspend fun getAll(): List<UnitProgressEntity>

    @Query("SELECT * FROM unit_progress WHERE status != :excluded AND due_at <= :now ORDER BY due_at")
    suspend fun due(
        now: Instant,
        excluded: LearningStatus = LearningStatus.IGNORED,
    ): List<UnitProgressEntity>
}

internal data class StatusCount(
    val status: LearningStatus,
    val count: Int,
)

// Reports retract the rating, while the original row stays in the append-only log.
private const val ACTIVE_ANSWERS =
    "SELECT * FROM answer_log WHERE id NOT IN (SELECT answer_id FROM ai_report WHERE answer_id IS NOT NULL)"

internal data class HistoricalAnswer(
    @androidx.room.Embedded val answer: AnswerLogEntity,
    val retracted: Boolean,
)

@Dao
internal interface AnswerLogDao {
    @Query(
        "SELECT a.*, EXISTS(SELECT 1 FROM ai_report WHERE answer_id = a.id) AS retracted " +
            "FROM answer_log a WHERE entry_id = :entryId AND unit_id IS NULL",
    )
    suspend fun history(entryId: String): List<HistoricalAnswer>

    @Insert
    suspend fun insert(answer: AnswerLogEntity): Long

    @Query(
        ACTIVE_ANSWERS + " ORDER BY id DESC LIMIT :limit",
    )
    suspend fun latest(limit: Int): List<AnswerLogEntity>

    @Query(
        ACTIVE_ANSWERS + " AND answered_at >= :from ORDER BY id",
    )
    suspend fun since(from: Instant): List<AnswerLogEntity>

    @Query(
        ACTIVE_ANSWERS + " AND entry_id = :entryId AND unit_id IS NULL ORDER BY id",
    )
    suspend fun forEntry(entryId: String): List<AnswerLogEntity>

    @Query(
        ACTIVE_ANSWERS + " AND unit_id = :unitId ORDER BY id",
    )
    suspend fun forUnit(unitId: String): List<AnswerLogEntity>

    @Query(
        ACTIVE_ANSWERS + " AND session_id = :sessionId ORDER BY id",
    )
    suspend fun forSession(sessionId: Long): List<AnswerLogEntity>
}

@Dao
internal interface SessionDao {
    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Update
    suspend fun update(session: SessionEntity): Int

    @Query("SELECT * FROM session WHERE id = :id")
    suspend fun get(id: Long): SessionEntity?

    @Query("SELECT * FROM session ORDER BY id DESC LIMIT 1")
    suspend fun latest(): SessionEntity?

    @Query("SELECT * FROM session WHERE ended_at IS NULL ORDER BY id")
    suspend fun unfinished(): List<SessionEntity>
}

@Dao
internal interface NewWordDosageDao {
    @Upsert
    suspend fun upsert(dosage: NewWordDosageEntity)

    @Query("SELECT * FROM new_word_dosage WHERE id = ${NewWordDosageEntity.SINGLE_ROW_ID}")
    suspend fun get(): NewWordDosageEntity?
}
