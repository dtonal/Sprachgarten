package de.dtonal.sprachgarten.core.data.app

import org.junit.Assert.assertEquals
import org.junit.Test

internal class AppReleaseTest {
    @Test
    fun mapsByBuildAndNameAndIgnoresUnreleasedSections() {
        val history =
            parseReleases(
                sequenceOf(
                    "## Noch nicht ausgeliefert",
                    "- Pending (SG-52.1).",
                    "## 1.9 (Build 10) – 01.01.2026",
                    "- Earlier (SG-1).",
                    "## 1.10 (Build 11) – 01.01.2026",
                    "- New (SG-1, SG-52.1).",
                    "- More (details, SG-2).",
                    "- Plain.",
                    "## Draft",
                    "- Hidden.",
                ),
            )
        assertEquals(listOf(AppVersion("1.10", 11), AppVersion("1.9", 10)), history.map { it.version })
        assertEquals("01.01.2026", history.first().date)
        assertEquals(listOf("New.", "More (details).", "Plain."), history.first().changes)
        assertEquals(listOf("Earlier."), history.last().changes)
    }
}
