package de.dtonal.sprachgarten.core.data.learner

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Learner database (doc-3 E7): learning progress, answer log and session data.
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
        EntryProgressEntity::class,
        SessionEntity::class,
        AnswerLogEntity::class,
        NewWordDosageEntity::class,
    ],
    version = LearnerDatabase.VERSION,
    exportSchema = true,
)
@TypeConverters(LearnerConverters::class)
internal abstract class LearnerDatabase : RoomDatabase() {
    abstract fun entryProgressDao(): EntryProgressDao

    abstract fun answerLogDao(): AnswerLogDao

    abstract fun sessionDao(): SessionDao

    abstract fun newWordDosageDao(): NewWordDosageDao

    companion object {
        const val VERSION = 2

        /** File name in the app's database folder; the backup rules refer to it. */
        const val FILE_NAME = "learner.db"

        /** All migrations, one from each older version to the next. Never remove one. */
        val MIGRATIONS: List<Migration> = listOf(Migration1To2)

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
