package de.dtonal.sprachgarten.core.data.personal

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import de.dtonal.sprachgarten.core.data.lexicon.SummaryRow
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import org.json.JSONArray
import org.json.JSONObject

/** Version 1 stores ordered lists as JSON. Changes to the encoding also require a Room migration. */
@Entity(tableName = "personal_word")
internal data class PersonalRow(
    @PrimaryKey val id: String,
    val lemma: String,
    val pos: PartOfSpeech?,
    val meanings: String,
    val gender: Gender?,
    val article: String?,
    val hint: String?,
    val alternatives: String,
    val forms: String,
    val examples: String,
    val germanArticleApplicable: Boolean,
) {
    fun word() =
        PersonalWord(
            lemma,
            pos,
            JSONArray(meanings).strings(),
            gender,
            article,
            hint,
            JSONArray(alternatives).strings(),
            JSONArray(forms).objects {
                FormCell(it.getString("cell"), it.getString("form"), it.getJSONArray("units").strings().toSet())
            },
            JSONArray(examples).objects {
                ExampleSentence(
                    it.getString("text"),
                    it.getString("translation"),
                    it.getJSONArray("otherForms").strings(),
                    it.getJSONArray("units").strings().toSet(),
                )
            },
            germanArticleApplicable,
        )
}

private fun JSONArray.strings() = List(length()) { getString(it) }

private fun <T> JSONArray.objects(read: (JSONObject) -> T) = List(length()) { read(getJSONObject(it)) }

internal fun PersonalWord.row(id: String) =
    PersonalRow(
        id,
        lemma,
        partOfSpeech,
        JSONArray(meanings).toString(),
        gender,
        article,
        hint,
        JSONArray(alternatives).toString(),
        JSONArray(
            forms.map {
                JSONObject().put("cell", it.cell).put("form", it.form).put("units", JSONArray(it.units))
            },
        ).toString(),
        JSONArray(
            examples.map {
                JSONObject()
                    .put("text", it.text)
                    .put("translation", it.translation)
                    .put("otherForms", JSONArray(it.otherForms))
                    .put("units", JSONArray(it.units))
            },
        ).toString(),
        germanArticleApplicable,
    )

@Dao
internal interface PersonalDao {
    @Query("SELECT * FROM personal_word")
    suspend fun all(): List<PersonalRow>

    @Query("SELECT * FROM personal_word WHERE id IN (:ids)")
    suspend fun find(ids: List<String>): List<PersonalRow>

    @Query("SELECT id, lemma, pos, meanings, hint FROM personal_word")
    suspend fun summaries(): List<SummaryRow>

    @Insert
    suspend fun insert(row: PersonalRow)

    @Update
    suspend fun update(row: PersonalRow)
}

/**
 * Own words (doc-3 E20) and lexicon wishes (doc-13 P5.1) of Person A. Like the learner database it
 * is only changed with real migrations, never destructively, and it is part of the backup (E9). To
 * change the schema, raise [VERSION], add a migration to [MIGRATIONS] and commit the exported schema
 * under `app/schemas/`; the migration test checks every exported version.
 */
@Database(
    entities = [PersonalRow::class, LexiconWishRow::class],
    version = PersonalDatabase.VERSION,
    exportSchema = true,
)
internal abstract class PersonalDatabase : RoomDatabase() {
    abstract fun words(): PersonalDao

    abstract fun wishes(): LexiconWishDao

    companion object {
        const val VERSION = 2

        const val FILE_NAME = "personal.db"

        /** All migrations, one from each older version to the next. Never remove one. */
        val MIGRATIONS: List<Migration> = listOf(PersonalMigration1To2)

        /** No destructive fallback (doc-3 E20). */
        fun open(context: Context): PersonalDatabase =
            Room
                .databaseBuilder(context, PersonalDatabase::class.java, FILE_NAME)
                .addMigrations(*MIGRATIONS.toTypedArray())
                .build()
    }
}
