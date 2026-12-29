package de.dtonal.sprachgarten.core.data.personal

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.data.learner.LearnerDatabase
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.session.FakeLexicon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
internal class VocabularyRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private var db = PersonalDatabase.open(context)
    private var learner = LearnerDatabase.open(context)
    private val word =
        PersonalWord(
            "casa",
            PartOfSpeech.NOUN,
            listOf("das Haus", "das Zuhause"),
            Gender.FEMININE,
            "la",
            forms = listOf(FormCell("pl", "casas", setOf("plural"))),
            examples = listOf(ExampleSentence("Dos [[casas]].", "Zwei Häuser.", units = setOf("plural"))),
        )
    private val entry =
        LexiconEntry(
            "es-000001",
            EntryKind.WORD,
            "casa",
            PartOfSpeech.NOUN,
            1,
            meanings = listOf("das Haus"),
        )

    @Test
    fun quickModeRejectsOtherSensesAndKeepsTheOriginalReservation() =
        runBlocking {
            val repo = VocabularyRepository(db, learner, FakeLexicon(listOf(entry)), Dispatchers.Unconfined)
            val other = word.copy(lemma = " CASA ", meanings = listOf("die Wohnung"))
            assertEquals(SaveResult.Existing(entry.id), repo.create(other, requireNewLemma = true))
            val id = (repo.create(other) as SaveResult.Saved).id
            val privateOnly = VocabularyRepository(db, learner, FakeLexicon(emptyList()), Dispatchers.Unconfined)
            assertEquals(SaveResult.Existing(id), privateOnly.create(word, requireNewLemma = true))
            assertEquals(listOf(id), repo.reservedIds())
            assertEquals(mapOf(id to other.validated()), repo.personalWords())
        }

    @After
    fun close() {
        db.close()
        learner.close()
    }

    @Test
    fun restoreAndAssetReplacementKeepBothIdentities() =
        runBlocking {
            val empty = FakeLexicon(emptyList())
            val original = VocabularyRepository(db, learner, empty, Dispatchers.Unconfined)
            val id = (original.create(word) as SaveResult.Saved).id
            assertTrue(id.startsWith("personal:es:"))
            assertEquals(4, UUID.fromString(id.removePrefix("personal:es:")).version())
            db.close()
            learner.close()
            learner = LearnerDatabase.open(context)
            val asset = FakeLexicon(listOf(entry))
            val missingDb = Room.inMemoryDatabaseBuilder(context, PersonalDatabase::class.java).build()
            try {
                val partial = VocabularyRepository(missingDb, learner, asset, Dispatchers.Unconfined)
                assertEquals(setOf(id), partial.resolve(partial.reservedIds()).missing)
                partial.reserve(entry.id)
            } finally {
                missingDb.close()
            }
            db = PersonalDatabase.open(context)
            val restored = VocabularyRepository(db, learner, asset, Dispatchers.Unconfined)
            restored.reserve(id)
            assertEquals(listOf(id, entry.id), restored.reservedIds())
            val result = restored.resolve(restored.reservedIds())
            assertEquals(mapOf(id to word), result.personal)
            assertEquals(mapOf(entry.id to entry), result.bundled)
            assertTrue(result.missing.isEmpty())
            val different = word.copy(meanings = listOf("die Wohnung"))
            assertTrue(runCatching { restored.correct(id, different) }.exceptionOrNull() is IllegalArgumentException)
            val corrected = word.copy(hint = "Gebäude")
            assertEquals(SaveResult.Saved(id), restored.correct(id, corrected))
            restored.cancel(id)
            val replaced = VocabularyRepository(db, learner, empty, Dispatchers.Unconfined)
            assertEquals(setOf(entry.id), replaced.resolve(replaced.reservedIds()).missing)
            assertEquals(mapOf(id to corrected), replaced.personalWords())
            assertEquals(listOf(entry.id), restored.reservedIds())
        }

    @Test
    fun duplicatesAndAmbiguityAcrossSources() =
        runBlocking {
            val repo = VocabularyRepository(db, learner, FakeLexicon(listOf(entry)), Dispatchers.Unconfined)
            assertEquals(SaveResult.Existing(entry.id), repo.create(word.copy(lemma = " CASA ")))
            val other = word.copy(lemma = "vivienda")
            assertEquals(SaveResult.NeedsHint, repo.create(other))
            val draft = other.copy(hint = "Bauwerk")
            val first = async { repo.create(draft, false) }
            val second = async { repo.create(draft, false) }
            val results = listOf(first.await(), second.await())
            val id = results.filterIsInstance<SaveResult.Saved>().single().id
            assertTrue(SaveResult.Existing(id) in results)
            assertTrue(repo.reservedIds().isEmpty())
            assertEquals(SaveResult.NeedsHint, repo.create(draft.copy(lemma = "morada")))
            assertEquals(mapOf(id to draft), repo.personalWords())
        }

    @Test
    fun sameGermanPromptCannotTransferIdentity() =
        runBlocking {
            val repo = VocabularyRepository(db, learner, FakeLexicon(emptyList()), Dispatchers.Unconfined)
            val castle = PersonalWord("castillo", PartOfSpeech.NOUN, listOf("das Schloss"), Gender.MASCULINE, "el")
            val id = (repo.create(castle) as SaveResult.Saved).id
            val lock = castle.copy(lemma = "cerradura", gender = Gender.FEMININE, article = "la", hint = "Tür")
            assertTrue(runCatching { repo.correct(id, lock) }.exceptionOrNull() is IllegalArgumentException)
            val newId = (repo.create(lock) as SaveResult.Saved).id
            assertEquals(mapOf(id to castle, newId to lock), repo.personalWords())
            assertEquals(listOf(id, newId), repo.reservedIds())
        }

    @Test
    fun privateSchemaIsVersioned() {
        val version = PersonalDatabase.VERSION
        assertTrue(File("schemas/${PersonalDatabase::class.java.name}/$version.json").isFile)
        assertEquals(version, db.openHelper.writableDatabase.version)
    }
}
