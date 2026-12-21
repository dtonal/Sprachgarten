package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.SessionEndReason
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

internal class SessionRepositoryTest : LearnerDatabaseTest() {
    private lateinit var sessions: SessionRepository

    @Before
    fun createRepository() {
        sessions = RoomSessionRepository(database)
    }

    @Test
    fun `no session before the first start`() =
        runTest {
            assertNull(sessions.latest())
            assertNull(sessions.get(1))
        }

    @Test
    fun `start stores a running session and returns its id`() =
        runTest {
            val started = sessions.start(session())

            assertNotEquals(0L, started.id)
            assertEquals(started, sessions.get(started.id))
        }

    @Test
    fun `update records the end of a session`() =
        runTest {
            val started = sessions.start(session())
            val ended =
                started.copy(
                    endedAt = T0.plusSeconds(620),
                    activeMillis = 598_000,
                    newUnits = 1,
                    unitChecks = 3,
                    passedUnitChecks = 2,
                    endReason = SessionEndReason.BACKGROUND_TIMEOUT,
                )

            sessions.update(ended)

            assertEquals(ended, sessions.get(started.id))
        }

    @Test
    fun `latest is the most recently started session`() =
        runTest {
            sessions.start(session())
            val second = sessions.start(session(T0.plusSeconds(3_600)))

            assertEquals(second, sessions.latest())
        }

    @Test
    fun `unfinished lists the sessions without an end, oldest first`() =
        runTest {
            val first = sessions.start(session())
            val ended = sessions.start(session(T0.plusSeconds(3_600)))
            sessions.update(
                ended.copy(
                    endedAt = T0.plusSeconds(4_000),
                    activeMillis = 300_000,
                    endReason = SessionEndReason.COMPLETED,
                ),
            )
            val third = sessions.start(session(T0.plusSeconds(7_200)))

            assertEquals(listOf(first, third), sessions.unfinished())
        }

    @Test
    fun `starting a stored session or updating an unknown one fails`() =
        runTest {
            val started = sessions.start(session())

            assertTrue(runCatching { sessions.start(started) }.exceptionOrNull() is IllegalArgumentException)
            assertTrue(
                runCatching { sessions.update(started.copy(id = 99)) }.exceptionOrNull() is IllegalStateException,
            )
        }
}
