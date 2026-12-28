package de.dtonal.sprachgarten.core.ui.anki

import de.dtonal.sprachgarten.core.data.anki.AnkiFailure
import de.dtonal.sprachgarten.core.data.anki.AnkiPendingCandidate
import de.dtonal.sprachgarten.core.data.anki.AnkiPendingNote
import de.dtonal.sprachgarten.core.data.anki.AnkiPendingReason
import de.dtonal.sprachgarten.core.data.anki.AnkiResult
import de.dtonal.sprachgarten.core.data.anki.AnkiReview
import de.dtonal.sprachgarten.core.model.AnkiNote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** The review list „Aus Anki: bitte prüfen“ with made-up notes (SG-81.3). */
@OptIn(ExperimentalCoroutinesApi::class)
internal class AnkiReviewViewModelTest {
    private val banco =
        AnkiPendingNote(
            note = AnkiNote(1, "guid-1", 1, listOf("banco", "Bank"), emptyList()),
            fields = listOf("banco", "Bank"),
            reason = AnkiPendingReason.AMBIGUOUS,
            spanishField = 0,
            candidates =
                listOf(
                    AnkiPendingCandidate("es-4", 0, "banco", "die Bank"),
                    AnkiPendingCandidate("es-9", 1, "Bank", "?"),
                ),
        )
    private val odd =
        AnkiPendingNote(
            AnkiNote(2, "guid-2", 2, listOf("a", "b", "c"), emptyList()),
            listOf("a", "b", "c"),
            AnkiPendingReason.UNSUPPORTED,
            0,
            emptyList(),
        )

    private val review =
        object : AnkiReview {
            var notes: AnkiResult<List<AnkiPendingNote>> = AnkiResult.Success(listOf(banco, odd))
            val assigned = mutableListOf<Triple<String, String, Int>>()
            val skipped = mutableListOf<String>()

            override suspend fun pendingNotes() = notes

            override suspend fun assign(
                pendingNote: AnkiPendingNote,
                entryId: String,
                spanishField: Int,
            ): Boolean {
                assigned += Triple(pendingNote.note.guid, entryId, spanishField)
                return true
            }

            override suspend fun skip(pendingNote: AnkiPendingNote): Boolean {
                skipped += pendingNote.note.guid
                return true
            }
        }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun loaded() = AnkiReviewViewModel(review).also { it.refresh() }

    @Test
    fun `shows both sides with the preset side and the candidates of that side`() {
        val item =
            loaded()
                .state.value.notes!!
                .first()

        assertEquals("banco", item.spanish)
        assertEquals("Bank", item.german)
        assertEquals(listOf("es-4"), item.candidates.map { it.entryId })
    }

    @Test
    fun `swapping the sides changes text and candidates and survives a refresh`() {
        val viewModel = loaded()

        viewModel.swap("guid-1")
        viewModel.refresh()

        val item =
            viewModel.state.value.notes!!
                .first()
        assertEquals("Bank", item.spanish)
        assertEquals(listOf("es-9"), item.candidates.map { it.entryId })
    }

    @Test
    fun `an unsupported note keeps its sides`() {
        val viewModel = loaded()

        viewModel.swap("guid-2")

        assertEquals(0, viewModel.item("guid-2")!!.spanishField)
    }

    @Test
    fun `choosing assigns with the side shown and removes the note`() {
        val viewModel = loaded()
        viewModel.swap("guid-1")

        viewModel.choose("guid-1", "es-9")

        assertEquals(listOf(Triple("guid-1", "es-9", 1)), review.assigned)
        assertNull(viewModel.item("guid-1"))
    }

    @Test
    fun `skipping removes the note`() {
        val viewModel = loaded()

        viewModel.skip("guid-2")

        assertEquals(listOf("guid-2"), review.skipped)
        assertEquals(
            listOf("guid-1"),
            viewModel.state.value.notes!!
                .map { it.guid },
        )
    }

    @Test
    fun `a saved own word is assigned to its note`() =
        runTest {
            val viewModel = loaded()

            viewModel.ownWordSaved("guid-1", "personal:es:1")

            assertEquals(listOf(Triple("guid-1", "personal:es:1", 0)), review.assigned)
            assertNull(viewModel.item("guid-1"))
        }

    @Test
    fun `a failure reading AnkiDroid is shown`() {
        review.notes = AnkiResult.Failure(AnkiFailure.NO_PERMISSION)

        val state = loaded().state.value

        assertEquals(AnkiFailure.NO_PERMISSION, state.failure)
        assertEquals(emptyList<AnkiReviewItem>(), state.notes)
    }
}
