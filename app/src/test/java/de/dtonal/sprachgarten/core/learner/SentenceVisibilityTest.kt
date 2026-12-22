package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SentenceVisibilityTest {
    private fun unit(
        id: String,
        position: Int,
        core: Boolean = false,
    ) = GrammarUnit(id, "es", "Einheit $id", UnitType.FORM, UnitLadder.FORM, "A1", position, core = core)

    private val catalog =
        listOf(
            unit(BASE, 1),
            unit(SER, 3, core = true),
            unit(AR, 4, core = true),
            unit(NEG, 5),
            unit(INDEF, 6),
        )

    private fun visibility(vararg unlocked: String) = SentenceVisibility(catalog, unlocked.toSet())

    @Test
    fun `a sentence is visible only if all its units are unlocked`() {
        val visibility = visibility(BASE, AR)

        assertTrue(visibility.isVisible(setOf(BASE, AR)))
        assertTrue(visibility.isVisible(setOf(BASE)))
        assertFalse(visibility.isVisible(setOf(BASE, AR, NEG)))
    }

    @Test
    fun `nothing is visible while no unit is unlocked`() {
        // doc-11 G11.2, G16.2: right after the update no unit is unlocked.
        val visibility = visibility()

        assertFalse(visibility.isVisible(setOf(BASE)))
        assertFalse(visibility.isVisible(setOf(BASE, AR)))
    }

    @Test
    fun `a sentence with an unknown unit id is never visible`() {
        // A unit from a newer lexicon, or one whose card is not reviewed yet, is not in the catalog.
        val visibility = visibility(BASE, AR, "es.neu")

        assertFalse(visibility.isVisible(setOf(BASE, "es.neu")))
        assertFalse(visibility.isVisibleInUnit(setOf(BASE, "es.neu"), BASE, ownSentence = true, inCheck = true))
        // An unknown unit is not unlocked by a check of it either.
        assertFalse(visibility().isVisibleInUnit(setOf("es.neu"), "es.neu", ownSentence = true, inCheck = true))
    }

    @Test
    fun `a sentence without units is not visible in a language with a catalog`() {
        // doc-11 G11.1: an empty list is not allowed; the lexicon tool rejects it.
        assertFalse(visibility(BASE).isVisible(emptySet()))
    }

    @Test
    fun `a language without grammar units shows every sentence`() {
        val visibility = SentenceVisibility(emptyList(), emptySet())

        assertTrue(visibility.isVisible(emptySet()))
        assertTrue(visibility.isVisible(setOf("sv.satz.aussage")))
        assertTrue(SentenceVisibility.EVERYTHING.isVisible(setOf(BASE, NEG)))
    }

    @Test
    fun `core units count as unlocked only for the own sentences of the unit practised`() {
        // doc-11 G11.2: es.neg.no unlocked, ser and -ar are not yet.
        val visibility = visibility(BASE, NEG)
        val units = setOf(BASE, NEG, AR)

        assertTrue(visibility.isVisibleInUnit(units, NEG, ownSentence = true))
        assertFalse(visibility.isVisibleInUnit(units, NEG, ownSentence = false))
        assertFalse(visibility.isVisible(units))
        // The exception covers the core units only, not other locked units.
        assertFalse(visibility.isVisibleInUnit(units + INDEF, NEG, ownSentence = true))
    }

    @Test
    fun `in its check the unit checked counts as unlocked`() {
        val visibility = visibility(BASE)
        val units = setOf(BASE, NEG)

        assertTrue(visibility.isVisibleInUnit(units, NEG, ownSentence = false, inCheck = true))
        assertFalse(visibility.isVisibleInUnit(units, NEG, ownSentence = false, inCheck = false))
        assertFalse(visibility.isVisible(units))
        // With the core units for its own sentences, as in the exercises (G11.2).
        assertTrue(visibility.isVisibleInUnit(units + SER, NEG, ownSentence = true, inCheck = true))
        assertFalse(visibility.isVisibleInUnit(units + SER, NEG, ownSentence = false, inCheck = true))
    }

    @Test
    fun `the exceptions apply to the unit practised only`() {
        val visibility = visibility(BASE)

        assertFalse(visibility.isVisibleInUnit(setOf(BASE, INDEF), NEG, ownSentence = true, inCheck = true))
    }

    @Test
    fun `the units of a form are unlocked if all are, and a form without units needs none`() {
        val visibility = visibility(BASE, AR)

        assertTrue(visibility.areUnlocked(setOf(AR)))
        assertTrue(visibility.areUnlocked(emptySet()))
        assertFalse(visibility.areUnlocked(setOf(AR, INDEF)))
        assertFalse(visibility.areUnlocked(setOf("es.unbekannt")))
        assertTrue(SentenceVisibility.EVERYTHING.areUnlocked(setOf("es.unbekannt")))
    }

    private companion object {
        const val BASE = "es.satz.aussage"
        const val SER = "es.verb.ser"
        const val AR = "es.praes.ar"
        const val NEG = "es.neg.no"
        const val INDEF = "es.indef.ar"
    }
}
