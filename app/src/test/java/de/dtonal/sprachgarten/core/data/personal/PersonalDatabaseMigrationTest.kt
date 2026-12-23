package de.dtonal.sprachgarten.core.data.personal

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Guards `personal.db` against losing own words (doc-3 E20): every exported schema version must
 * reach the current one through real migrations. Old databases are built from the schemas exported
 * to `app/schemas/`, like in the migration test of the learner database.
 */
@RunWith(RobolectricTestRunner::class)
internal class PersonalDatabaseMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private val schemaDir = File("schemas/${PersonalDatabase::class.java.name}")

    private val exportedVersions: List<Int> =
        schemaDir
            .listFiles { file -> file.extension == "json" }
            .orEmpty()
            .map { it.nameWithoutExtension.toInt() }
            .sorted()

    @Test
    fun `a schema is exported for every version up to the current one`() {
        assertEquals((1..PersonalDatabase.VERSION).toList(), exportedVersions)
    }

    @Test
    fun `there is exactly one migration for each step to the current version`() {
        val steps = PersonalDatabase.MIGRATIONS.map { it.startVersion to it.endVersion }
        assertEquals((1 until PersonalDatabase.VERSION).map { it to it + 1 }, steps)
    }

    @Test
    fun `every exported version opens as the current schema and keeps its own words`() {
        exportedVersions.forEach { version ->
            val name = "personal-v$version.db"
            createFromSchema(name, version)
            val path = context.getDatabasePath(name).path
            SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READWRITE).use {
                it.execSQL(
                    "INSERT INTO personal_word (id, lemma, pos, meanings, gender, article, hint, alternatives, " +
                        "forms, examples, germanArticleApplicable) VALUES ('$MARKER', 'mesa', 'NOUN', " +
                        "'[\"der Tisch\"]', 'FEMININE', 'la', NULL, '[]', '[]', '[]', 1)",
                )
            }

            val database =
                Room
                    .databaseBuilder(context, PersonalDatabase::class.java, name)
                    .addMigrations(*PersonalDatabase.MIGRATIONS.toTypedArray())
                    .build()
            val words = runBlocking { database.words().find(listOf(MARKER)) }
            val wishes = runBlocking { database.wishes().all("es") }
            database.close()

            assertEquals("Own words from schema version $version are lost", "mesa", words.single().lemma)
            assertTrue(wishes.isEmpty())
        }
    }

    /** Creates database [name] exactly as Room would at [version], from the exported schema. */
    private fun createFromSchema(
        name: String,
        version: Int,
    ) {
        val schema = JSONObject(File(schemaDir, "$version.json").readText()).getJSONObject("database")
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        file.delete()
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            val entities = schema.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                val table = entity.getString("tableName")
                db.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
                val indices = entity.optJSONArray("indices") ?: continue
                for (j in 0 until indices.length()) {
                    db.execSQL(indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table))
                }
            }
            val setupQueries = schema.getJSONArray("setupQueries")
            for (i in 0 until setupQueries.length()) {
                db.execSQL(setupQueries.getString(i))
            }
            db.version = version
        }
    }

    private companion object {
        const val MARKER = "personal:es:00000000-0000-4000-8000-000000000000"
    }
}
