package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.ReadingWordAction.COLLECT
import de.dtonal.sprachgarten.core.learner.ReadingWordAction.RESERVE
import de.dtonal.sprachgarten.core.learner.ReadingWordAction.TAKE_OVER_AS_OWN
import de.dtonal.sprachgarten.core.learner.ReadingWordAction.WITHDRAW_FINDING
import de.dtonal.sprachgarten.core.learner.ReadingWordAction.WITHDRAW_RESERVATION
import de.dtonal.sprachgarten.core.model.LearningStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** State and actions per word of a reading text, doc-15 T5.2, and withdrawing, T5.4. */
class ReadingTakeoversTest {
    private val sol = ReadingWordTarget.Entry("es-112")
    private val cachelos = ReadingWordTarget.Glossary(0)
    private val none = ReadingWordTarget.None
    private val empty = ReadingTakeovers()

    private fun state(
        status: LearningStatus = LearningStatus.UNKNOWN,
        mark: PhotoWordMark? = null,
        reserved: Boolean = false,
    ) = ReadingEntryState(status, mark, reserved)

    @Test
    fun `a found word without progress can be reserved, then withdrawn`() {
        val card = empty.card(sol, state())
        assertEquals(ReadingWordCard(ReadingWordState.NEW, listOf(RESERVE), LearningStatus.UNKNOWN), card)

        val reserved = empty.apply(RESERVE, sol, state())!!
        assertEquals(setOf(sol.entryId), reserved.reserved)
        assertEquals(
            ReadingWordCard(ReadingWordState.RESERVED_HERE, listOf(WITHDRAW_RESERVATION), LearningStatus.UNKNOWN),
            reserved.card(sol, state(reserved = true)),
        )

        val withdrawn = reserved.apply(WITHDRAW_RESERVATION, sol, state(reserved = true))!!
        assertEquals(empty, withdrawn)
    }

    @Test
    fun `a reservation from before keeps its place and cannot be withdrawn here`() {
        val card = empty.card(sol, state(reserved = true))

        assertEquals(ReadingWordState.RESERVED_BEFORE, card.state)
        assertEquals(emptyList<ReadingWordAction>(), card.actions)
        assertNull(empty.apply(WITHDRAW_RESERVATION, sol, state(reserved = true)))
        assertNull(empty.apply(RESERVE, sol, state(reserved = true)))
    }

    @Test
    fun `a reservation of this text is not withdrawn once the word has progress`() {
        val takeovers = ReadingTakeovers(reserved = setOf(sol.entryId))
        val training = state(LearningStatus.IN_TRAINING, reserved = true)

        assertEquals(ReadingWordState.KNOWN, takeovers.card(sol, training).state)
        assertNull(takeovers.apply(WITHDRAW_RESERVATION, sol, training))
        assertNull(takeovers.apply(WITHDRAW_RESERVATION, sol, state(LearningStatus.IN_TRAINING)))
    }

    @Test
    fun `a reservation of this text that is gone from the waiting list offers reserving again`() {
        val takeovers = ReadingTakeovers(reserved = setOf(sol.entryId))

        assertEquals(ReadingWordState.NEW, takeovers.card(sol, state()).state)
        assertNull(takeovers.apply(WITHDRAW_RESERVATION, sol, state()))
    }

    @Test
    fun `known words show their status and offer nothing`() {
        listOf(LearningStatus.IN_TRAINING, LearningStatus.MASTERED).forEach { status ->
            assertEquals(ReadingWordCard(ReadingWordState.KNOWN, emptyList(), status), empty.card(sol, state(status)))
            assertNull(empty.apply(RESERVE, sol, state(status)))
        }
    }

    @Test
    fun `paused, blocked and ignored words show their mark and offer nothing`() {
        listOf(PhotoWordMark.PAUSED, PhotoWordMark.BLOCKED).forEach { mark ->
            val card = empty.card(sol, state(LearningStatus.IN_TRAINING, mark))
            assertEquals(ReadingWordCard(ReadingWordState.MARKED, emptyList(), LearningStatus.IN_TRAINING, mark), card)
        }
        val ignored = empty.card(sol, state(LearningStatus.IGNORED))
        assertEquals(
            ReadingWordCard(ReadingWordState.MARKED, emptyList(), LearningStatus.IGNORED, PhotoWordMark.IGNORED),
            ignored,
        )
        assertNull(empty.apply(RESERVE, sol, state(LearningStatus.IGNORED)))
    }

    @Test
    fun `a glossary word can be collected, then withdrawn, and taken over as an own word`() {
        assertEquals(
            ReadingWordCard(ReadingWordState.COLLECTABLE, listOf(COLLECT, TAKE_OVER_AS_OWN)),
            empty.card(cachelos),
        )

        val collected = empty.apply(COLLECT, cachelos)!!
        assertEquals(setOf(0), collected.collected)
        assertEquals(
            ReadingWordCard(ReadingWordState.COLLECTED_HERE, listOf(WITHDRAW_FINDING, TAKE_OVER_AS_OWN)),
            collected.card(cachelos),
        )
        assertNull("Collected once per text", collected.apply(COLLECT, cachelos))
        assertEquals(empty, collected.apply(WITHDRAW_FINDING, cachelos))
        assertEquals(collected, collected.apply(TAKE_OVER_AS_OWN, cachelos))
    }

    @Test
    fun `a finding this text did not make cannot be withdrawn`() {
        val other = ReadingTakeovers(collected = setOf(1))

        assertNull(other.apply(WITHDRAW_FINDING, cachelos))
        assertNull(empty.apply(WITHDRAW_FINDING, ReadingWordTarget.Glossary(1)))
    }

    @Test
    fun `a word without data can only be taken over as an own word`() {
        assertEquals(ReadingWordCard(ReadingWordState.NO_INFO, listOf(TAKE_OVER_AS_OWN)), empty.card(none))
        assertNull(empty.apply(COLLECT, none))
        assertNull(empty.apply(RESERVE, none))
        assertEquals(empty, empty.apply(TAKE_OVER_AS_OWN, none))
    }

    @Test
    fun `actions for entries do not apply to glossary words and the other way round`() {
        assertNull(empty.apply(RESERVE, cachelos))
        assertNull(empty.apply(COLLECT, sol, state()))
    }
}
