package de.dtonal.sprachgarten.core.data.content

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import org.json.JSONArray

/**
 * A gap sentence in the sentence pool (doc-12 I2.4), checked when it was stored. It refers to
 * lexicon and learner database only through stable ids (doc-12 I12) and holds no lexicon content
 * except the generated text itself. Lists are stored as JSON.
 *
 * @property requestId id of the request in the request log of the learner database (I11.3)
 */
@Entity(tableName = "gap_sentence", indices = [Index("language", "target_kind", "target_id")])
internal data class GapSentenceRow(
    @PrimaryKey val id: String,
    val language: String,
    @ColumnInfo(name = "target_kind") val targetKind: String,
    @ColumnInfo(name = "target_id") val targetId: String,
    val text: String,
    val translation: String,
    @ColumnInfo(name = "other_forms") val otherForms: String,
    @ColumnInfo(name = "contrast_form") val contrastForm: String?,
    val units: String,
    val names: String,
    @ColumnInfo(name = "entry_id") val entryId: String?,
    val cell: String?,
    @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

/** Number of sentences of one target. */
internal data class TargetCountRow(
    @ColumnInfo(name = "target_kind") val targetKind: String,
    @ColumnInfo(name = "target_id") val targetId: String,
    val count: Int,
)

@Dao
internal interface GapSentenceDao {
    @Insert
    suspend fun insert(rows: List<GapSentenceRow>)

    @Query(
        "SELECT target_kind, target_id, COUNT(*) AS count FROM gap_sentence WHERE language = :language " +
            "GROUP BY target_kind, target_id",
    )
    suspend fun counts(language: String): List<TargetCountRow>

    @Query("SELECT * FROM gap_sentence WHERE target_id IN (:ids) ORDER BY created_at, rowid")
    suspend fun forTargetIds(ids: List<String>): List<GapSentenceRow>

    @Query("DELETE FROM gap_sentence WHERE id = :id")
    suspend fun delete(id: String)
}

/**
 * A story in the archive of "Lesen" (doc-12 I3.5). The checked story is stored as JSON in the format
 * of doc-12 I6 with the units the check added.
 *
 * @property targetWords ids of the target words the request asked for, as JSON; the next stories pick
 *   others (I3.2)
 * @property requestId id of the request in the request log of the learner database (I11.3)
 * @property readAt when the story was shown last; the archive keeps the latest `storyArchiveSize`
 */
@Entity(tableName = "story", indices = [Index("language", "read_at")])
internal data class StoryRow(
    @PrimaryKey val id: String,
    val language: String,
    val title: String,
    val content: String,
    @ColumnInfo(name = "target_words") val targetWords: String,
    @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "read_at") val readAt: Long,
)

@Dao
internal interface StoryDao {
    @Insert
    suspend fun insert(row: StoryRow)

    @Query("SELECT * FROM story WHERE language = :language ORDER BY read_at DESC, rowid DESC")
    suspend fun latest(language: String): List<StoryRow>

    @Query("SELECT * FROM story WHERE id = :id")
    suspend fun byId(id: String): StoryRow?

    @Query("UPDATE story SET read_at = :readAt WHERE id = :id")
    suspend fun markRead(
        id: String,
        readAt: Long,
    )

    @Query("DELETE FROM story WHERE id = :id")
    suspend fun delete(id: String)

    /** Deletes all but the [keep] stories of [language] read last. */
    @Query(
        "DELETE FROM story WHERE language = :language AND id NOT IN " +
            "(SELECT id FROM story WHERE language = :language ORDER BY read_at DESC, rowid DESC LIMIT :keep)",
    )
    suspend fun trim(
        language: String,
        keep: Int,
    )
}

/**
 * Content database (doc-12 I12): the sentence pool, the archive of stories (SG-80), of photo
 * lessons (doc-13 P11, SG-95.2) and of reading texts (doc-15 T8, SG-114). A
 * cache, unlike lexicon, learner and personal database: not backed up (doc-3 E9) and rebuilt empty
 * when its schema changes, so it needs no migrations. Its content is generated again (doc-12 I4.3).
 * Raise the version with every schema change.
 */
@Database(
    entities = [GapSentenceRow::class, StoryRow::class, PhotoLessonRow::class, ReadingTextRow::class],
    version = ContentDatabase.VERSION,
    exportSchema = false,
)
internal abstract class ContentDatabase : RoomDatabase() {
    abstract fun gapSentences(): GapSentenceDao

    abstract fun stories(): StoryDao

    abstract fun photoLessons(): PhotoLessonDao

    abstract fun readingTexts(): ReadingTextDao

    companion object {
        /**
         * 2 (SG-80): archive of stories. 3 (SG-95.2): archive of photo lessons. 4 (SG-95.4): own
         * words taken over from a photo lesson. 5 (SG-95.5): reservations and reports of a photo lesson.
         * 6 (SG-114): archive of reading texts.
         */
        const val VERSION = 6

        /** File name in the app's database folder; the backup rules leave it out. */
        const val FILE_NAME = "content.db"

        /** Opens the content database; any version change drops and recreates it. */
        fun open(context: Context): ContentDatabase =
            Room
                .databaseBuilder(context, ContentDatabase::class.java, FILE_NAME)
                // Covers upgrades and downgrades. Adding fallbackToDestructiveMigrationOnDowngrade would
                // require migrations for upgrades again (SG-80).
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()

        /** Opens a throwaway database in memory, for tests. */
        fun inMemory(context: Context): ContentDatabase =
            Room.inMemoryDatabaseBuilder(context, ContentDatabase::class.java).build()
    }
}

internal fun List<String>.toJson(): String = JSONArray(this).toString()

internal fun String.jsonStrings(): List<String> =
    JSONArray(this).let { array ->
        List(array.length()) {
            array.getString(it)
        }
    }
