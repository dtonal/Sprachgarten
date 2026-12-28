package de.dtonal.sprachgarten.core.data.learner

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.withTransaction
import de.dtonal.sprachgarten.core.model.AnkiLinkKind
import de.dtonal.sprachgarten.core.model.AnkiNoteLink
import de.dtonal.sprachgarten.core.model.EntryProgress
import java.time.Instant
import javax.inject.Inject

/**
 * Links of Anki notes to entries (doc-3 E21), added in version 12 (SG-81.2). One row per note
 * guid, only IDs and numbers.
 */
@Entity(tableName = "anki_note_link")
internal data class AnkiNoteLinkEntity(
    @PrimaryKey @ColumnInfo(name = "guid") val guid: String,
    @ColumnInfo(name = "entry_id") val entryId: String?,
    @ColumnInfo(name = "kind") val kind: AnkiLinkKind,
    @ColumnInfo(name = "linked_at") val linkedAt: Instant,
    @ColumnInfo(name = "rules_version") val rulesVersion: Int,
    @ColumnInfo(name = "stage") val stage: Int?,
    @ColumnInfo(name = "stability") val stability: Double?,
    @ColumnInfo(name = "difficulty") val difficulty: Double?,
    @ColumnInfo(name = "interval_days") val intervalDays: Int?,
    @ColumnInfo(name = "lapses") val lapses: Int?,
    @ColumnInfo(name = "suspend_confirmed") val suspendConfirmed: Boolean,
)

@Dao
internal interface AnkiNoteLinkDao {
    /** A note is linked once; a second link for the same guid is ignored. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(link: AnkiNoteLinkEntity): Long

    @Query("SELECT * FROM anki_note_link ORDER BY linked_at, guid")
    suspend fun all(): List<AnkiNoteLinkEntity>

    @Query("UPDATE anki_note_link SET suspend_confirmed = 1 WHERE guid = :guid")
    suspend fun confirmSuspended(guid: String)

    @Query("UPDATE entry_progress SET due_at = :due WHERE entry_id = :entryId")
    suspend fun postpone(
        entryId: String,
        due: Instant,
    )
}

/** What [AnkiNoteLinkRepository.link] should do for the entry of a note. */
sealed interface AnkiLinkRequest {
    data class Import(
        val progress: EntryProgress,
        val intervalDays: Int,
        val lapses: Int,
    ) : AnkiLinkRequest

    data object Reserve : AnkiLinkRequest
}

/** The links of Anki notes and their takeover (doc-3 E21). */
interface AnkiNoteLinkRepository {
    suspend fun all(): List<AnkiNoteLink>

    /**
     * Links the note [guid] to [entryId] and stores its learning state or reservation in the same
     * transaction (doc-3 E21). An entry that already has a learning state or a reservation keeps
     * it; the link is then [AnkiLinkKind.EXISTING] (doc-4 R2.1). Returns the stored link, or null if
     * the note was linked already.
     */
    suspend fun link(
        guid: String,
        entryId: String,
        request: AnkiLinkRequest,
        rulesVersion: Int,
        now: Instant,
    ): AnkiNoteLink?

    /** Links the note [guid] to no entry; it is not looked at again and stays active in Anki. */
    suspend fun skip(
        guid: String,
        rulesVersion: Int,
        now: Instant,
    ): AnkiNoteLink?

    /** The cards of the note [guid] are suspended in Anki and checked; never tried again. */
    suspend fun confirmSuspended(guid: String)

    /** Moves only the due time of entries taken over (doc-8 S4.5); the rest of the FSRS state stays. */
    suspend fun postpone(dues: Map<String, Instant>)
}

internal class RoomAnkiNoteLinkRepository
    @Inject
    constructor(
        private val database: LearnerDatabase,
    ) : AnkiNoteLinkRepository {
        private val links = database.ankiNoteLinkDao()
        private val progress = database.entryProgressDao()
        private val reservations = database.reservations()

        override suspend fun all(): List<AnkiNoteLink> = links.all().map { it.toModel() }

        override suspend fun link(
            guid: String,
            entryId: String,
            request: AnkiLinkRequest,
            rulesVersion: Int,
            now: Instant,
        ): AnkiNoteLink? =
            database.withTransaction {
                val existing = progress.get(entryId) != null || reservations.contains(entryId)
                val link =
                    when {
                        existing -> {
                            AnkiNoteLink(guid, entryId, AnkiLinkKind.EXISTING, now, rulesVersion)
                        }

                        request is AnkiLinkRequest.Import -> {
                            AnkiNoteLink(
                                guid = guid,
                                entryId = entryId,
                                kind = AnkiLinkKind.IMPORTED,
                                linkedAt = now,
                                rulesVersion = rulesVersion,
                                stage = request.progress.stage,
                                stability = request.progress.card.stability,
                                difficulty = request.progress.card.difficulty,
                                intervalDays = request.intervalDays,
                                lapses = request.lapses,
                            )
                        }

                        else -> {
                            AnkiNoteLink(guid, entryId, AnkiLinkKind.RESERVED, now, rulesVersion)
                        }
                    }
                if (links.insert(link.toEntity()) == NOT_INSERTED) return@withTransaction null
                when (link.kind) {
                    AnkiLinkKind.IMPORTED -> progress.upsert((request as AnkiLinkRequest.Import).progress.toEntity())
                    AnkiLinkKind.RESERVED -> reservations.add(Reservation(entryId))
                    AnkiLinkKind.EXISTING, AnkiLinkKind.SKIPPED -> Unit
                }
                link
            }

        override suspend fun skip(
            guid: String,
            rulesVersion: Int,
            now: Instant,
        ): AnkiNoteLink? {
            val link = AnkiNoteLink(guid, null, AnkiLinkKind.SKIPPED, now, rulesVersion)
            return if (links.insert(link.toEntity()) == NOT_INSERTED) null else link
        }

        override suspend fun confirmSuspended(guid: String) = links.confirmSuspended(guid)

        override suspend fun postpone(dues: Map<String, Instant>) =
            database.withTransaction { dues.forEach { (entryId, due) -> links.postpone(entryId, due) } }

        private companion object {
            const val NOT_INSERTED = -1L
        }
    }

private fun AnkiNoteLinkEntity.toModel() =
    AnkiNoteLink(
        guid,
        entryId,
        kind,
        linkedAt,
        rulesVersion,
        stage,
        stability,
        difficulty,
        intervalDays,
        lapses,
        suspendConfirmed,
    )

private fun AnkiNoteLink.toEntity() =
    AnkiNoteLinkEntity(
        guid,
        entryId,
        kind,
        linkedAt,
        rulesVersion,
        stage,
        stability,
        difficulty,
        intervalDays,
        lapses,
        suspendConfirmed,
    )
