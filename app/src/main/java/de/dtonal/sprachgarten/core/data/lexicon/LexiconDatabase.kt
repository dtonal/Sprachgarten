package de.dtonal.sprachgarten.core.data.lexicon

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.io.InputStream
import java.util.concurrent.Callable

/**
 * Lexicon database (doc-3 E7, E8): entries of both languages and the grammar units with intro
 * cards, sentences per unit and form tables (doc-11 G15), read-only for the app.
 *
 * The lexicon tool (SG-10.5) builds the file from the exchange format (doc-7) and the app ships it
 * as asset [ASSET_PATH]. Room copies it on first open; [LexiconInstaller] deletes the copy after
 * every app update, so a new lexicon version always replaces the old one completely. There are no
 * migrations: the file holds no user data, and the asset of an app version always has the schema
 * of that version.
 *
 * Contract for the tool: the tables of the schema exported to `app/schemas/` for [VERSION],
 * `PRAGMA user_version` = [VERSION], and the column values described in `LexiconEntities.kt`.
 *
 * The file is excluded from Android Auto Backup (doc-3 E9, `res/xml/data_extraction_rules.xml`).
 */
@Database(
    entities = [
        EntryEntity::class,
        ExampleEntity::class,
        DeprecatedEntryEntity::class,
        LexiconSourceEntity::class,
        LexiconInfoEntity::class,
        GrammarUnitEntity::class,
        DeprecatedUnitEntity::class,
        UnitCardEntity::class,
        UnitCardExampleEntity::class,
        UnitSentenceEntity::class,
        FormCellEntity::class,
    ],
    version = LexiconDatabase.VERSION,
    exportSchema = true,
)
internal abstract class LexiconDatabase : RoomDatabase() {
    abstract fun lexiconDao(): LexiconDao

    companion object {
        /** Schema version. Raise it with every schema change; the tool must build the new schema. */
        const val VERSION = 3

        /** File name in the app's database folder; the backup rules leave it out. */
        const val FILE_NAME = "lexicon.db"

        /** Path of the prepackaged lexicon in the app assets. */
        const val ASSET_PATH = "lexicon/lexicon.db"

        /** Opens the lexicon shipped with the installed app. */
        fun open(context: Context): LexiconDatabase =
            open(
                context = context,
                fileName = FILE_NAME,
                installation = LexiconInstaller.currentInstallation(context),
                source = { context.assets.open(ASSET_PATH) },
            )

        /**
         * Opens database [fileName], first replacing it with a copy of [source] if it was copied for
         * another [installation].
         */
        fun open(
            context: Context,
            fileName: String,
            installation: String,
            source: Callable<InputStream>,
        ): LexiconDatabase {
            LexiconInstaller(context.getDatabasePath(fileName)).prepare(installation)
            return Room
                .databaseBuilder(context, LexiconDatabase::class.java, fileName)
                .createFromInputStream(source)
                .build()
        }
    }
}
