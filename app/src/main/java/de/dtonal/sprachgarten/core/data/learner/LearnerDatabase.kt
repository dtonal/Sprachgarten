package de.dtonal.sprachgarten.core.data.learner

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Learner database (doc-3 E7): learning progress, answer log, session data, the request log of the
 * AI functions (doc-12 I11.3), reading data and reports of AI content (I11.1, I11.2), when
 * "Lesen" was unlocked (I3.6), paused or blocked entries (doc-4 R5.1) and the log of photo lessons
 * (doc-13 P10.4), the reading data of reading texts (doc-15 T9) and the links of Anki notes
 * (doc-3 E21). Version 13 notes "Erst hören" in the reading data (SG-127).
 *
 * It is only ever changed with real migrations, never destructively: losing it would lose all
 * learning progress. To change the schema, raise [VERSION], add a migration from the previous
 * version to [MIGRATIONS] and commit the newly exported schema under `app/schemas/`. The migration
 * test checks that every exported version reaches the current one.
 *
 * The file is included in Android Auto Backup (doc-3 E9, `res/xml/data_extraction_rules.xml`).
 */
@Database(
    entities = [
        Reservation::class,
        EntryProgressEntity::class,
        UnitProgressEntity::class,
        SessionEntity::class,
        AnswerLogEntity::class,
        NewWordDosageEntity::class,
        AiRequestEntity::class,
        AiRejectionEntity::class,
        ReadingUnlockEntity::class,
        StoryReadingEntity::class,
        StoryWordTapEntity::class,
        StoryAnswerEntity::class,
        AiReportEntity::class,
        EntryHoldEntity::class,
        AiPhotoRequestEntity::class,
        AiPhotoRejectionEntity::class,
        PhotoLessonTakeEntity::class,
        PhotoLessonWordEntity::class,
        PhotoLessonAnswerEntity::class,
        AiReadingRequestEntity::class,
        AiReadingRejectionEntity::class,
        TextReadingEntity::class,
        TextReadingTapEntity::class,
        TextReadingActionEntity::class,
        AnkiNoteLinkEntity::class,
    ],
    version = LearnerDatabase.VERSION,
    exportSchema = true,
)
@TypeConverters(LearnerConverters::class)
internal abstract class LearnerDatabase : RoomDatabase() {
    abstract fun reservations(): ReservationDao

    abstract fun entryProgressDao(): EntryProgressDao

    abstract fun unitProgressDao(): UnitProgressDao

    abstract fun answerLogDao(): AnswerLogDao

    abstract fun sessionDao(): SessionDao

    abstract fun newWordDosageDao(): NewWordDosageDao

    abstract fun aiRequestLogDao(): AiRequestLogDao

    abstract fun readingLogDao(): ReadingLogDao

    abstract fun entryHoldDao(): EntryHoldDao

    abstract fun photoLessonLogDao(): PhotoLessonLogDao

    abstract fun textReadingLogDao(): TextReadingLogDao

    abstract fun ankiNoteLinkDao(): AnkiNoteLinkDao

    companion object {
        const val VERSION = 13

        /** File name in the app's database folder; the backup rules refer to it. */
        const val FILE_NAME = "learner.db"

        /** All migrations, one from each older version to the next. Never remove one. */
        val MIGRATIONS: List<Migration> =
            listOf(
                Migration1To2,
                Migration2To3,
                Migration3To4,
                Migration4To5,
                Migration5To6,
                Migration6To7,
                Migration7To8,
                Migration8To9,
                Migration9To10,
                Migration10To11,
                Migration11To12,
                Migration12To13,
            )

        /** Opens the learner database file. No destructive fallback (doc-3 E7). */
        fun open(context: Context): LearnerDatabase =
            builder(Room.databaseBuilder(context, LearnerDatabase::class.java, FILE_NAME))

        /** Opens a throwaway database in memory, for tests. */
        fun inMemory(context: Context): LearnerDatabase =
            builder(Room.inMemoryDatabaseBuilder(context, LearnerDatabase::class.java))

        private fun builder(builder: Builder<LearnerDatabase>): LearnerDatabase =
            builder
                .addMigrations(*MIGRATIONS.toTypedArray())
                .build()
    }
}

/** Version 2 (SG-51): the answer log records how a stage-2 exercise was presented. */
internal object Migration1To2 : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE answer_log ADD COLUMN listening_mode TEXT")
    }
}

/**
 * Version 3 (SG-61, doc-11 G16.2): learning progress per grammar unit and the new answer log columns
 * (doc-11 G14.5). Only adds to the schema; existing rows stay as they are, new columns are null.
 */
internal object Migration2To3 : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `unit_progress` (`unit_id` TEXT NOT NULL, `stage` INTEGER NOT NULL, " +
                "`status` TEXT NOT NULL, `fsrs_state` TEXT NOT NULL, `fsrs_step` INTEGER, `stability` REAL, " +
                "`difficulty` REAL, `due_at` INTEGER NOT NULL, `last_review_at` INTEGER, " +
                "`unlocked_at` INTEGER NOT NULL, `settled_at` INTEGER, PRIMARY KEY(`unit_id`))",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_unit_progress_due_at` ON `unit_progress` (`due_at`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_unit_progress_status` ON `unit_progress` (`status`)")
        listOf("unit_id", "exercise_kind", "sentence_source", "expected_cell", "given_cell").forEach {
            db.execSQL("ALTER TABLE answer_log ADD COLUMN `$it` TEXT")
        }
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_answer_log_unit_id` ON `answer_log` (`unit_id`)")
    }
}

internal object Migration3To4 : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        listOf("new_units", "unit_checks", "passed_unit_checks").forEach {
            db.execSQL("ALTER TABLE session ADD COLUMN `$it` INTEGER NOT NULL DEFAULT 0")
        }
    }
}

internal object Migration4To5 : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE reservation (entryId TEXT NOT NULL, position INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL)",
        )
        db.execSQL("CREATE UNIQUE INDEX index_reservation_entryId ON reservation (entryId)")
    }
}

/** Version 6 (SG-78, doc-12 I11.3): request log of the AI functions with the rejected content. */
internal object Migration5To6 : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `ai_request` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`requested_at` INTEGER NOT NULL, `kind` TEXT NOT NULL, `occasion` TEXT NOT NULL, " +
                "`language` TEXT NOT NULL, `model` TEXT, `effort` TEXT, `prompt_version` INTEGER NOT NULL, " +
                "`format_version` INTEGER NOT NULL, `input_tokens` INTEGER, `output_tokens` INTEGER, " +
                "`duration_millis` INTEGER, `outcome` TEXT NOT NULL, `delivered` INTEGER NOT NULL, " +
                "`accepted` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_request_requested_at` ON `ai_request` (`requested_at`)")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `ai_rejection` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`request_id` INTEGER NOT NULL, `reason` TEXT NOT NULL, `target_kind` TEXT, `target_id` TEXT, " +
                "`text` TEXT, FOREIGN KEY(`request_id`) REFERENCES `ai_request`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_rejection_request_id` ON `ai_rejection` (`request_id`)")
    }
}

/**
 * Version 7 (SG-80, doc-12 I3.6, I11.1, I11.2): when "Lesen" was unlocked, reading data of stories
 * and reports of AI content. Only adds tables.
 */
internal object Migration6To7 : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        MIGRATION_6_TO_7_SQL.forEach(db::execSQL)
    }
}

private val MIGRATION_6_TO_7_SQL =
    listOf(
        "CREATE TABLE IF NOT EXISTS `reading_unlock` (`language` TEXT NOT NULL, `unlocked_at` INTEGER NOT NULL, " +
            "PRIMARY KEY(`language`))",
        "CREATE TABLE IF NOT EXISTS `story_reading` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`story_id` TEXT NOT NULL, `request_id` INTEGER NOT NULL, `opened_at` INTEGER NOT NULL, " +
            "`active_millis` INTEGER NOT NULL, `scrolled_to_end` INTEGER NOT NULL, " +
            "`translations_shown` INTEGER NOT NULL, `read_alouds` INTEGER NOT NULL)",
        "CREATE INDEX IF NOT EXISTS `index_story_reading_story_id` ON `story_reading` (`story_id`)",
        "CREATE TABLE IF NOT EXISTS `story_word_tap` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`reading_id` INTEGER NOT NULL, `tapped_at` INTEGER NOT NULL, `form` TEXT NOT NULL, `entry_id` TEXT, " +
            "`target_word` INTEGER NOT NULL, `glossary_word` INTEGER NOT NULL, FOREIGN KEY(`reading_id`) " +
            "REFERENCES `story_reading`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_story_word_tap_reading_id` ON `story_word_tap` (`reading_id`)",
        "CREATE TABLE IF NOT EXISTS `story_answer` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`reading_id` INTEGER NOT NULL, `answered_at` INTEGER NOT NULL, `question_index` INTEGER NOT NULL, " +
            "`chosen_option` INTEGER NOT NULL, `correct` INTEGER NOT NULL, `response_millis` INTEGER NOT NULL, " +
            "FOREIGN KEY(`reading_id`) REFERENCES `story_reading`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_story_answer_reading_id` ON `story_answer` (`reading_id`)",
        "CREATE TABLE IF NOT EXISTS `ai_report` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`reported_at` INTEGER NOT NULL, `kind` TEXT NOT NULL, `content_id` TEXT NOT NULL, " +
            "`request_id` INTEGER NOT NULL, `content` TEXT NOT NULL, `target_kind` TEXT, `target_id` TEXT, " +
            "`reason` TEXT, `answer_id` INTEGER)",
        "CREATE INDEX IF NOT EXISTS `index_ai_report_reported_at` ON `ai_report` (`reported_at`)",
    )

internal object Migration7To8 : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE answer_log ADD COLUMN ai_content_id TEXT")
        db.execSQL("ALTER TABLE answer_log ADD COLUMN ai_request_id INTEGER")
    }
}

/** Version 9 (SG-75, doc-4 R5.1): paused and blocked entries. Only adds a table. */
internal object Migration8To9 : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `entry_hold` (`entry_id` TEXT NOT NULL, `kind` TEXT NOT NULL, " +
                "`since` INTEGER NOT NULL, `until` INTEGER, PRIMARY KEY(`entry_id`))",
        )
    }
}

/**
 * Version 10 (SG-95.1, doc-13 P10.3, P10.4): details of photo requests and the log of photo
 * lessons. Only adds tables.
 */
internal object Migration9To10 : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        MIGRATION_9_TO_10_SQL.forEach(db::execSQL)
    }
}

private val MIGRATION_9_TO_10_SQL =
    listOf(
        "CREATE TABLE IF NOT EXISTS `ai_photo_request` (`request_id` INTEGER NOT NULL, `status` TEXT, " +
            "`words_from_text` INTEGER NOT NULL, `words_from_image` INTEGER NOT NULL, `texts` INTEGER NOT NULL, " +
            "`sentences` INTEGER NOT NULL, `sentences_from_photo` INTEGER NOT NULL, " +
            "`found_in_lexicon` INTEGER NOT NULL, `found_own_words` INTEGER NOT NULL, " +
            "`ambiguous` INTEGER NOT NULL, `not_found` INTEGER NOT NULL, `accepted_sentences` INTEGER NOT NULL, " +
            "PRIMARY KEY(`request_id`), FOREIGN KEY(`request_id`) REFERENCES `ai_request`(`id`) " +
            "ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE TABLE IF NOT EXISTS `ai_photo_rejection` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`request_id` INTEGER NOT NULL, `part` TEXT NOT NULL, `number` INTEGER NOT NULL, " +
            "`reason` TEXT NOT NULL, FOREIGN KEY(`request_id`) REFERENCES `ai_request`(`id`) " +
            "ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_ai_photo_rejection_request_id` ON `ai_photo_rejection` (`request_id`)",
        "CREATE TABLE IF NOT EXISTS `photo_lesson_take` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`lesson_id` TEXT NOT NULL, `request_id` INTEGER NOT NULL, `taken_at` INTEGER NOT NULL, " +
            "FOREIGN KEY(`request_id`) REFERENCES `ai_request`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_photo_lesson_take_lesson_id` ON `photo_lesson_take` (`lesson_id`)",
        "CREATE INDEX IF NOT EXISTS `index_photo_lesson_take_request_id` ON `photo_lesson_take` (`request_id`)",
        "CREATE TABLE IF NOT EXISTS `photo_lesson_word` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`take_id` INTEGER NOT NULL, `word_number` INTEGER NOT NULL, `entry_id` TEXT, " +
            "`practised` INTEGER NOT NULL, `reserved` INTEGER NOT NULL, `known` INTEGER NOT NULL, " +
            "`collected` INTEGER NOT NULL, `own_word` INTEGER NOT NULL, " +
            "FOREIGN KEY(`take_id`) REFERENCES `photo_lesson_take`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_photo_lesson_word_take_id` ON `photo_lesson_word` (`take_id`)",
        "CREATE INDEX IF NOT EXISTS `index_photo_lesson_word_entry_id` ON `photo_lesson_word` (`entry_id`)",
        "CREATE TABLE IF NOT EXISTS `photo_lesson_answer` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`lesson_id` TEXT NOT NULL, `word_number` INTEGER NOT NULL, `entry_id` TEXT, " +
            "`exercise_kind` TEXT NOT NULL, `result` TEXT NOT NULL, `response_millis` INTEGER NOT NULL, " +
            "`answered_at` INTEGER NOT NULL)",
        "CREATE INDEX IF NOT EXISTS `index_photo_lesson_answer_lesson_id` ON `photo_lesson_answer` (`lesson_id`)",
        "CREATE INDEX IF NOT EXISTS `index_photo_lesson_answer_entry_id` ON `photo_lesson_answer` (`entry_id`)",
    )

/**
 * Version 11 (SG-113, doc-15 T9.1, T9.2): details of requests for reading texts and the reading
 * data of reading texts. Only adds tables; the new report kinds need no change (stored by name).
 */
internal object Migration10To11 : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        MIGRATION_10_TO_11_SQL.forEach(db::execSQL)
    }
}

private val MIGRATION_10_TO_11_SQL =
    listOf(
        "CREATE TABLE IF NOT EXISTS `ai_reading_request` (`request_id` INTEGER NOT NULL, `source` TEXT NOT NULL, " +
            "`status` TEXT, `truncated` INTEGER NOT NULL, `sentences` INTEGER NOT NULL, `notes` INTEGER NOT NULL, " +
            "`glossary_words` INTEGER NOT NULL, `accepted_sentences` INTEGER NOT NULL, " +
            "`accepted_notes` INTEGER NOT NULL, `accepted_glossary_words` INTEGER NOT NULL, " +
            "`placeholders` INTEGER NOT NULL, `pasted_chars` INTEGER, `pasted_replacements` INTEGER, " +
            "PRIMARY KEY(`request_id`), FOREIGN KEY(`request_id`) REFERENCES `ai_request`(`id`) " +
            "ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE TABLE IF NOT EXISTS `ai_reading_rejection` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`request_id` INTEGER NOT NULL, `part` TEXT NOT NULL, `number` INTEGER NOT NULL, `sentence` INTEGER, " +
            "`reason` TEXT NOT NULL, FOREIGN KEY(`request_id`) REFERENCES `ai_request`(`id`) " +
            "ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_ai_reading_rejection_request_id` ON `ai_reading_rejection` (`request_id`)",
        "CREATE TABLE IF NOT EXISTS `text_reading` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`reading_text_id` TEXT NOT NULL, `request_id` INTEGER NOT NULL, `opened_at` INTEGER NOT NULL, " +
            "`active_millis` INTEGER NOT NULL, `scrolled_to_end` INTEGER NOT NULL, " +
            "`translations_shown` INTEGER NOT NULL, `all_translations_shown` INTEGER NOT NULL, " +
            "`read_alouds` INTEGER NOT NULL)",
        "CREATE INDEX IF NOT EXISTS `index_text_reading_reading_text_id` ON `text_reading` (`reading_text_id`)",
        "CREATE TABLE IF NOT EXISTS `text_reading_tap` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`reading_id` INTEGER NOT NULL, `tapped_at` INTEGER NOT NULL, `entry_id` TEXT, " +
            "`glossary_number` INTEGER, FOREIGN KEY(`reading_id`) REFERENCES `text_reading`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_text_reading_tap_reading_id` ON `text_reading_tap` (`reading_id`)",
        "CREATE INDEX IF NOT EXISTS `index_text_reading_tap_entry_id` ON `text_reading_tap` (`entry_id`)",
        "CREATE TABLE IF NOT EXISTS `text_reading_action` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`reading_text_id` TEXT NOT NULL, `acted_at` INTEGER NOT NULL, `entry_id` TEXT, " +
            "`glossary_number` INTEGER, `action` TEXT NOT NULL, `from_suggestions` INTEGER NOT NULL)",
        "CREATE INDEX IF NOT EXISTS `index_text_reading_action_reading_text_id` ON `text_reading_action` " +
            "(`reading_text_id`)",
        "CREATE INDEX IF NOT EXISTS `index_text_reading_action_entry_id` ON `text_reading_action` (`entry_id`)",
    )

/** Version 12 (SG-81.2, doc-3 E21): links of Anki notes to entries. Only adds a table. */
internal object Migration11To12 : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `anki_note_link` (`guid` TEXT NOT NULL, `entry_id` TEXT, " +
                "`kind` TEXT NOT NULL, `linked_at` INTEGER NOT NULL, `rules_version` INTEGER NOT NULL, " +
                "`stage` INTEGER, `stability` REAL, `difficulty` REAL, `interval_days` INTEGER, " +
                "`lapses` INTEGER, `suspend_confirmed` INTEGER NOT NULL, PRIMARY KEY(`guid`))",
        )
    }
}

/**
 * Version 13 (SG-127, doc-12 I3.8, I11.2, doc-15 T4.4, T9.2): whether a story or a reading text was
 * heard with "Erst hören" first and after how many sentences it was revealed. Only adds columns;
 * earlier openings were read, not heard first.
 */
internal object Migration12To13 : Migration(12, 13) {
    override fun migrate(db: SupportSQLiteDatabase) {
        listOf("story_reading", "text_reading").forEach { table ->
            db.execSQL("ALTER TABLE `$table` ADD COLUMN `listened_first` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `$table` ADD COLUMN `revealed_after_sentences` INTEGER")
        }
    }
}
