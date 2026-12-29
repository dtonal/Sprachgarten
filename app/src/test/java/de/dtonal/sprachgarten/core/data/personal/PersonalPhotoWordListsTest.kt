package de.dtonal.sprachgarten.core.data.personal

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.data.learner.LearnerDatabase
import de.dtonal.sprachgarten.core.learner.WishExample
import de.dtonal.sprachgarten.core.learner.WishFinding
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.session.FakeLexicon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

/** Reservations and collection list for the result of a photo lesson (doc-13 P3.3, P4.2). */
@RunWith(RobolectricTestRunner::class)
internal class PersonalPhotoWordListsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val db = PersonalDatabase.open(context)
    private val learner = LearnerDatabase.open(context)
    private val now = Instant.parse("2026-12-28T12:00:00Z")
    private val lexicon =
        FakeLexicon(
            listOf(
                LexiconEntry("es-1", EntryKind.WORD, "libro", PartOfSpeech.NOUN, 1, meanings = listOf("das Buch")),
                LexiconEntry("es-2", EntryKind.WORD, "coche", PartOfSpeech.NOUN, 1, meanings = listOf("das Auto")),
            ),
        )
    private val vocabulary = VocabularyRepository(db, learner, lexicon, Dispatchers.Unconfined)
    private val wishes = LexiconWishRepository(db, lexicon, Clock.fixed(now, ZoneOffset.UTC))
    private val lists = PersonalPhotoWordLists(vocabulary, wishes)

    @After
    fun close() {
        db.close()
        learner.close()
    }

    @Test
    fun reservingKeepsThePlaceOfAnEntryReservedBefore() =
        runBlocking {
            lists.reserve("es-2")
            lists.reserve("es-1")
            lists.reserve("es-2")

            assertEquals(listOf("es-2", "es-1"), lists.reserved())
        }

    @Test
    fun aCollectedWordPointsToTheOwnWordTakenOverFromTheLesson() =
        runBlocking {
            val mesa =
                WishFinding(
                    "es",
                    "mesa",
                    PartOfSpeech.NOUN,
                    Gender.FEMININE,
                    "der Tisch",
                    WishExample("La [[mesa]] es roja.", "Der Tisch ist rot."),
                    now,
                )
            lists.collect(mesa)
            lists.collect(mesa.copy(lemma = "silla", meaning = "der Stuhl"))
            val saved =
                vocabulary.create(
                    PersonalWord("mesa", PartOfSpeech.NOUN, listOf("der Tisch"), Gender.FEMININE, "la"),
                )
            val own = (saved as SaveResult.Saved).id

            lists.linkOwnWord("es", "Mesa", PartOfSpeech.NOUN, own)
            lists.linkOwnWord("es", "silla", PartOfSpeech.VERB, own)

            val stored = wishes.wishes().associateBy { it.lemma }
            assertEquals(own, stored.getValue("mesa").personalWordId)
            assertEquals("La [[mesa]] es roja.", stored.getValue("mesa").example?.text)
            assertNull("Another part of speech is another word", stored.getValue("silla").personalWordId)
        }

    @Test
    fun aWithdrawnFindingCountsDownAndTheLastOneDeletesTheWish() =
        runBlocking {
            val mesa = WishFinding("es", "mesa", PartOfSpeech.NOUN, Gender.FEMININE, "der Tisch", null, now)
            lists.collect(mesa)
            lists.collect(mesa)
            lists.collect(mesa.copy(lemma = "silla", meaning = "der Stuhl"))

            lists.withdraw("es", "Mesa", PartOfSpeech.NOUN)
            assertEquals(1, wishes.wishes().single { it.lemma == "mesa" }.finds)
            lists.withdraw("es", "mesa", PartOfSpeech.NOUN)
            lists.withdraw("es", "silla", PartOfSpeech.VERB)
            lists.withdraw("es", "nada", PartOfSpeech.NOUN)

            assertEquals(listOf("silla"), wishes.wishes().map { it.lemma })
        }

    @Test
    fun aCancelledReservationLeavesTheOthersInTheirOrder() =
        runBlocking {
            lists.reserve("es-1")
            lists.reserve("es-2")

            lists.cancelReservation("es-1")

            assertEquals(listOf("es-2"), lists.reserved())
        }
}
