package de.dtonal.sprachgarten.core.data.learner

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.HoldKind
import java.time.Instant
import javax.inject.Inject

/**
 * Paused and blocked entries (doc-4 R5.1), added in version 9 (SG-75). One row per entry id, no
 * lexicon content (doc-3 E7). An ended pause may stay as a row; it no longer counts.
 */
@Entity(tableName = "entry_hold")
internal data class EntryHoldEntity(
    @PrimaryKey @ColumnInfo(name = "entry_id") val entryId: String,
    @ColumnInfo(name = "kind") val kind: HoldKind,
    @ColumnInfo(name = "since") val since: Instant,
    @ColumnInfo(name = "until") val until: Instant?,
)

@Dao
internal interface EntryHoldDao {
    @Upsert
    suspend fun upsert(hold: EntryHoldEntity)

    @Query("SELECT * FROM entry_hold WHERE until IS NULL OR until > :now ORDER BY since, entry_id")
    suspend fun active(now: Instant): List<EntryHoldEntity>

    @Query("DELETE FROM entry_hold WHERE entry_id = :entryId")
    suspend fun delete(entryId: String)
}

internal class RoomEntryHoldRepository
    @Inject
    constructor(
        database: LearnerDatabase,
    ) : EntryHoldRepository {
        private val dao = database.entryHoldDao()

        override suspend fun hold(hold: EntryHold) =
            dao.upsert(EntryHoldEntity(hold.entryId, hold.kind, hold.since, hold.until))

        override suspend fun active(now: Instant): List<EntryHold> =
            dao.active(now).map { EntryHold(it.entryId, it.kind, it.since, it.until) }

        override suspend fun release(entryId: String) = dao.delete(entryId)
    }
