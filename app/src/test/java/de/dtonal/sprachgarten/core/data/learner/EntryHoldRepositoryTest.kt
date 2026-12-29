package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.HoldKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Duration

internal class EntryHoldRepositoryTest : LearnerDatabaseTest() {
    private lateinit var holds: EntryHoldRepository

    @Before
    fun createRepository() {
        holds = RoomEntryHoldRepository(database)
    }

    private val pause = EntryHold("es-000001", HoldKind.PAUSED, T0, T0.plus(Duration.ofDays(7)))
    private val block = EntryHold("es-000002", HoldKind.BLOCKED, T0.plusSeconds(1), null)

    @Test
    fun `nothing is held at first`() =
        runTest {
            assertEquals(emptyList<EntryHold>(), holds.active(T0))
        }

    @Test
    fun `stored holds are read back oldest first, with millisecond precision`() =
        runTest {
            holds.hold(block)
            holds.hold(pause)

            assertEquals(listOf(pause, block), holds.active(T0.plusSeconds(2)))
            assertEquals(setOf(pause.entryId, block.entryId), holds.heldIds(T0.plusSeconds(2)))
        }

    @Test
    fun `an ended pause no longer counts, a block never ends`() =
        runTest {
            holds.hold(pause)
            holds.hold(block)

            assertEquals(listOf(block), holds.active(checkNotNull(pause.until)))
        }

    @Test
    fun `holding an entry again replaces its hold`() =
        runTest {
            holds.hold(pause)
            val blocked = EntryHold(pause.entryId, HoldKind.BLOCKED, T0.plusSeconds(5), null)

            holds.hold(blocked)

            assertEquals(listOf(blocked), holds.active(T0.plusSeconds(10)))
        }

    @Test
    fun `releasing removes only that entry and leaves the learning progress alone`() =
        runTest {
            val learning = RoomLearningProgressRepository(database, Dispatchers.Unconfined)
            database.entryProgressDao().upsert(progress("es-000001").toEntity())
            holds.hold(pause)
            holds.hold(block)

            holds.release(pause.entryId)
            holds.release("es-999999")

            assertEquals(listOf(block), holds.active(T0.plusSeconds(2)))
            assertEquals(progress("es-000001"), learning.progress("es-000001"))
        }
}
