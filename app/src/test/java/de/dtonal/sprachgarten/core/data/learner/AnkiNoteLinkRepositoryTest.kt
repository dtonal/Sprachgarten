package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.AnkiLinkKind
import de.dtonal.sprachgarten.core.model.AnkiNoteLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Duration

/** Links of Anki notes with their takeover in one transaction (doc-3 E21, SG-81.2). */
internal class AnkiNoteLinkRepositoryTest : LearnerDatabaseTest() {
    private lateinit var links: AnkiNoteLinkRepository
    private lateinit var progress: LearningProgressRepository

    @Before
    fun createRepositories() {
        links = RoomAnkiNoteLinkRepository(database)
        progress = RoomLearningProgressRepository(database, Dispatchers.Unconfined)
    }

    private fun import(entryId: String) =
        AnkiLinkRequest.Import(progress(entryId, stage = 3), intervalDays = 30, lapses = 2)

    @Test
    fun `a takeover stores link and learning state together, only IDs and numbers`() =
        runTest {
            val link = links.link("guid-a", "es-000001", import("es-000001"), rulesVersion = 1, now = T0)

            val expected =
                AnkiNoteLink(
                    guid = "guid-a",
                    entryId = "es-000001",
                    kind = AnkiLinkKind.IMPORTED,
                    linkedAt = T0,
                    rulesVersion = 1,
                    stage = 3,
                    stability = 3.17,
                    difficulty = 5.28,
                    intervalDays = 30,
                    lapses = 2,
                    suspendConfirmed = false,
                )
            assertEquals(expected, link)
            assertEquals(listOf(expected), links.all())
            assertEquals(progress("es-000001", stage = 3), progress.progress("es-000001"))
        }

    @Test
    fun `an existing learning state wins and stays unchanged`() =
        runTest {
            val own = progress("es-000001", stage = 4)
            progress.recordAnswer(own, answer("es-000001"))

            val link = links.link("guid-a", "es-000001", import("es-000001"), rulesVersion = 1, now = T0)

            assertEquals(AnkiLinkKind.EXISTING, link?.kind)
            assertNull(link?.stage)
            assertEquals(own, progress.progress("es-000001"))
        }

    @Test
    fun `a second note for the same entry only gets the link`() =
        runTest {
            links.link("guid-a", "es-000001", import("es-000001"), rulesVersion = 1, now = T0)
            val second =
                AnkiLinkRequest.Import(progress("es-000001", stage = 2, due = T0.plusSeconds(99)), 1, 0)

            assertEquals(AnkiLinkKind.EXISTING, links.link("guid-b", "es-000001", second, 1, T0)?.kind)
            assertEquals(3, progress.progress("es-000001")?.stage)
        }

    @Test
    fun `a note without learned card reserves the entry at the end, an existing reservation stays`() =
        runTest {
            database.reservations().add(Reservation("es-000009"))

            assertEquals(AnkiLinkKind.RESERVED, links.link("guid-a", "es-000001", AnkiLinkRequest.Reserve, 1, T0)?.kind)
            assertEquals(AnkiLinkKind.EXISTING, links.link("guid-b", "es-000009", AnkiLinkRequest.Reserve, 1, T0)?.kind)
            assertEquals(listOf("es-000009", "es-000001"), database.reservations().ids())
            assertNull(progress.progress("es-000001"))
        }

    @Test
    fun `a linked note is never linked again`() =
        runTest {
            links.link("guid-a", "es-000001", AnkiLinkRequest.Reserve, 1, T0)

            assertNull(links.link("guid-a", "es-000002", import("es-000002"), 1, T0))
            assertNull(links.skip("guid-a", 1, T0))
            assertNull(progress.progress("es-000002"))
            assertEquals(1, links.all().size)
        }

    @Test
    fun `skipping links to no entry`() =
        runTest {
            val skipped = links.skip("guid-a", 1, T0)

            assertEquals(AnkiNoteLink("guid-a", null, AnkiLinkKind.SKIPPED, T0, 1), skipped)
            assertEquals(listOf(skipped), links.all())
        }

    @Test
    fun `a confirmed suspend is kept`() =
        runTest {
            links.link("guid-a", "es-000001", AnkiLinkRequest.Reserve, 1, T0)
            links.confirmSuspended("guid-a")

            assertTrue(links.all().single().suspendConfirmed)
        }

    @Test
    fun `postponing moves only the due time`() =
        runTest {
            links.link("guid-a", "es-000001", import("es-000001"), 1, T0)
            val later = T0.plus(Duration.ofDays(2))

            links.postpone(mapOf("es-000001" to later))

            val card = progress.progress("es-000001")!!.card
            assertEquals(later, card.due)
            assertEquals(progress("es-000001").card.copy(due = later), card)
        }
}
