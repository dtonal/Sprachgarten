package de.dtonal.sprachgarten.core.data.personal

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.learner.LexiconWish
import de.dtonal.sprachgarten.core.learner.LexiconWishExport
import de.dtonal.sprachgarten.core.learner.WishExample
import de.dtonal.sprachgarten.core.learner.WishFinding
import de.dtonal.sprachgarten.core.learner.WishKey
import de.dtonal.sprachgarten.core.learner.WishOrigin
import de.dtonal.sprachgarten.core.learner.key
import de.dtonal.sprachgarten.core.learner.settledBy
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import java.time.Clock
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import javax.inject.Inject

/**
 * One lexicon wish (doc-13 P5.1). [lemmaKey] is the normalized lemma ([WishKey]); together with
 * language and part of speech it is unique, so a further finding counts instead of copying.
 */
@Entity(
    tableName = "lexicon_wish",
    indices = [Index(value = ["language", "lemma_key", "pos"], unique = true)],
)
internal data class LexiconWishRow(
    @PrimaryKey val id: String,
    val language: String,
    val lemma: String,
    @ColumnInfo(name = "lemma_key") val lemmaKey: String,
    val pos: PartOfSpeech,
    val gender: Gender?,
    val meaning: String,
    @ColumnInfo(name = "example_text") val exampleText: String?,
    @ColumnInfo(name = "example_translation") val exampleTranslation: String?,
    val origin: String,
    @ColumnInfo(name = "first_seen") val firstSeen: Long,
    @ColumnInfo(name = "last_seen") val lastSeen: Long,
    val finds: Int,
    @ColumnInfo(name = "last_exported_at") val lastExportedAt: Long?,
    @ColumnInfo(name = "personal_word_id") val personalWordId: String?,
) {
    fun wish() =
        LexiconWish(
            id = id,
            language = language,
            lemma = lemma,
            partOfSpeech = pos,
            gender = gender,
            meaning = meaning,
            example =
                if (exampleText != null && exampleTranslation != null) {
                    WishExample(exampleText, exampleTranslation)
                } else {
                    null
                },
            origin = WishOrigin.entries.first { it.json == origin },
            firstSeen = Instant.ofEpochMilli(firstSeen),
            lastSeen = Instant.ofEpochMilli(lastSeen),
            finds = finds,
            lastExportedAt = lastExportedAt?.let(Instant::ofEpochMilli),
            personalWordId = personalWordId,
        )
}

internal fun LexiconWish.row() =
    LexiconWishRow(
        id = id,
        language = language,
        lemma = lemma,
        lemmaKey = key.lemma,
        pos = partOfSpeech,
        gender = gender,
        meaning = meaning,
        exampleText = example?.text,
        exampleTranslation = example?.translation,
        origin = origin.json,
        firstSeen = firstSeen.toEpochMilli(),
        lastSeen = lastSeen.toEpochMilli(),
        finds = finds,
        lastExportedAt = lastExportedAt?.toEpochMilli(),
        personalWordId = personalWordId,
    )

@Dao
internal interface LexiconWishDao {
    @Query("SELECT * FROM lexicon_wish WHERE language = :language ORDER BY last_seen DESC, lemma_key")
    suspend fun all(language: String): List<LexiconWishRow>

    @Query("SELECT * FROM lexicon_wish WHERE language = :language AND lemma_key = :lemmaKey AND pos = :pos")
    suspend fun find(
        language: String,
        lemmaKey: String,
        pos: PartOfSpeech,
    ): LexiconWishRow?

    @Insert
    suspend fun insert(row: LexiconWishRow)

    @Update
    suspend fun update(row: LexiconWishRow)

    @Query("DELETE FROM lexicon_wish WHERE id IN (:ids)")
    suspend fun delete(ids: List<String>)

    @Query("UPDATE lexicon_wish SET personal_word_id = :personalWordId WHERE id = :id")
    suspend fun link(
        id: String,
        personalWordId: String,
    )

    @Query("UPDATE lexicon_wish SET last_exported_at = :at WHERE id IN (:ids)")
    suspend fun markExported(
        ids: List<String>,
        at: Long,
    )
}

/** Version 2 of `personal.db` (SG-94, doc-13 P5.1): the lexicon wishes. Only adds a table. */
internal object PersonalMigration1To2 : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `lexicon_wish` (`id` TEXT NOT NULL, `language` TEXT NOT NULL, " +
                "`lemma` TEXT NOT NULL, `lemma_key` TEXT NOT NULL, `pos` TEXT NOT NULL, `gender` TEXT, " +
                "`meaning` TEXT NOT NULL, `example_text` TEXT, `example_translation` TEXT, `origin` TEXT NOT NULL, " +
                "`first_seen` INTEGER NOT NULL, `last_seen` INTEGER NOT NULL, `finds` INTEGER NOT NULL, " +
                "`last_exported_at` INTEGER, `personal_word_id` TEXT, PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_lexicon_wish_language_lemma_key_pos` " +
                "ON `lexicon_wish` (`language`, `lemma_key`, `pos`)",
        )
    }
}

/**
 * The lexicon wishes of Person A (doc-13 P5): words from photos the lexicon lacks, kept in
 * `personal.db` until the lexicon contains them or Person A deletes them. Nothing here is uploaded.
 */
internal class LexiconWishRepository
    @Inject
    constructor(
        private val personal: PersonalDatabase,
        private val lexicon: LexiconRepository,
        private val clock: Clock,
    ) {
        private val dao = personal.wishes()

        /** Adds one finding; a wish with the same lemma and part of speech only counts it (P5.1). */
        suspend fun add(finding: WishFinding): LexiconWish =
            personal.withTransaction {
                val key = finding.key
                val existing = dao.find(key.language, key.lemma, finding.partOfSpeech)?.wish()
                if (existing == null) {
                    LexiconWish.first(UUID.randomUUID().toString(), finding).also { dao.insert(it.row()) }
                } else {
                    existing.counted(finding).also { dao.update(it.row()) }
                }
            }

        /**
         * Takes one finding of the word [key] back, e.g. after the word was reported in a photo lesson
         * (doc-13 P7.4): a wish with only this finding is deleted, otherwise its count goes down.
         * Nothing happens without a wish of the word.
         */
        suspend fun withdraw(key: WishKey) =
            personal.withTransaction {
                val existing = dao.find(key.language, key.lemma, key.partOfSpeech ?: return@withTransaction)?.wish()
                when {
                    existing == null -> Unit
                    existing.finds <= 1 -> dao.delete(listOf(existing.id))
                    else -> dao.update(existing.copy(finds = existing.finds - 1).row())
                }
            }

        /**
         * The wishes of [language], last seen first. Wishes the lexicon now contains are deleted
         * first (P5.1).
         */
        suspend fun wishes(language: String = SPANISH): List<LexiconWish> {
            val all = dao.all(language).map { it.wish() }
            val settled = all.settledBy(activeKeys(language))
            if (settled.isNotEmpty()) dao.delete(settled.map { it.id })
            return all - settled.toSet()
        }

        suspend fun delete(id: String) = dao.delete(listOf(id))

        /** Records the own word taken over from wish [id] (doc-13 P4.3); the wish stays. */
        suspend fun link(
            id: String,
            personalWordId: String,
        ) = dao.link(id, personalWordId)

        /**
         * The export file of [language] (P5.3), or null when there is nothing to export. [write]
         * stores it; only afterwards the time of the last export is set. No wish is deleted.
         */
        suspend fun <T> export(
            language: String = SPANISH,
            write: suspend (String) -> T,
        ): T? {
            val wishes = wishes(language)
            if (wishes.isEmpty()) return null
            val now = clock.instant().truncatedTo(ChronoUnit.SECONDS)
            val result = write(LexiconWishExport.encode(language, now, wishes))
            dao.markExported(wishes.map { it.id }, now.toEpochMilli())
            return result
        }

        private suspend fun activeKeys(language: String): Set<WishKey> =
            lexicon.summaries(language).map { WishKey.of(language, it.lemma, it.partOfSpeech) }.toSet()

        companion object {
            const val SPANISH = "es"
        }
    }
