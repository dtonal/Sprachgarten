package de.dtonal.sprachgarten.core.data.app

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdateNoticeTest {
    private val current = AppRelease(AppVersion("1.3", 4), "22.12.2026", listOf("A"))
    private val next = AppRelease(AppVersion("1.4", 5), "24.12.2026", listOf("B"))
    private var handled: Long? = null

    private suspend fun start(
        version: AppVersion = current.version,
        updated: Long = 2,
        releases: List<AppRelease> = listOf(next, current),
    ) = pendingRelease(version, handled, 1, updated, { handled = it.code }) { releases }

    @Test
    fun freshInstallAndSameBuildReinstallStaySilent() =
        runTest {
            assertNull(start(updated = 1))
            assertNull(start())
            assertEquals(next, start(next.version))
        }

    @Test
    fun legacyUpgradeStaysPendingUntilConfirmedAndNextUpgradeShowsNewChanges() =
        runTest {
            assertEquals(current, start())
            assertEquals(current, start())
            handled = current.version.code
            assertNull(start())
            assertEquals(next, start(next.version))
        }

    @Test
    fun missingEmptyOrMismatchedNotesStaySilent() =
        runTest {
            assertNull(start(releases = emptyList()))
            assertNull(start(releases = listOf(current.copy(changes = emptyList()))))
            assertNull(start(current.version.copy(name = "1.2")))
            assertNull(start(current.version.copy(code = 3)))
        }
}
