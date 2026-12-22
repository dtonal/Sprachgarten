package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.GrammarUnit

/**
 * The visibility rule for sentences (doc-11 G11.2): a sentence is shown only if every unit it
 * presupposes (its `units`, G11.1) is unlocked. The one place that decides it, for the gap sentence
 * of the word ladder as for the exercises and the check of a unit.
 *
 * A unit id the lexicon does not know (e.g. from a newer lexicon, or a deprecated unit) is never
 * unlocked, so such a sentence is never shown. A language without grammar units (no catalog in the
 * lexicon, like Swedish for now) shows every sentence: there is nothing to unlock.
 *
 * @param units the grammar units of the language in the lexicon, with their core flag (doc-11 G10.3)
 * @param unlocked ids of the units the learner has unlocked, those with learning progress (G8)
 */
class SentenceVisibility(
    units: Collection<GrammarUnit>,
    unlocked: Set<String>,
) {
    private val hasCatalog = units.isNotEmpty()
    private val known = units.mapTo(mutableSetOf()) { it.id }
    private val unlocked = unlocked intersect known
    private val core = units.filter { it.core }.mapTo(mutableSetOf()) { it.id }

    /**
     * Whether a sentence presupposing [sentenceUnits] may be shown outside the exercises of a unit,
     * e.g. as gap sentence of the word ladder. An empty list is not allowed in a language with a
     * catalog (G11.1) and counts as not visible there.
     */
    fun isVisible(sentenceUnits: Set<String>): Boolean = isVisible(sentenceUnits, unlocked)

    /**
     * Whether a sentence presupposing [sentenceUnits] may be shown in the exercises or the check of
     * unit [unitId] (G11.2). The unit itself counts as unlocked: in its exercises it is, in its check
     * ([inCheck]) the rule says so. For the unit's own sentences ([ownSentence], those written for
     * it, G10.3) the core units count as unlocked too; for other sentences, e.g. example sentences
     * of the lexicon in the same exercises, they do not.
     */
    fun isVisibleInUnit(
        sentenceUnits: Set<String>,
        unitId: String,
        ownSentence: Boolean,
        inCheck: Boolean = false,
    ): Boolean {
        var allowed = unlocked
        if (inCheck && unitId in known) allowed = allowed + unitId
        if (ownSentence) allowed = allowed + core
        return isVisible(sentenceUnits, allowed)
    }

    /**
     * Whether every unit in [units] is unlocked, e.g. the units of a form table cell (doc-11 G9.3,
     * doc-12 I7.3). Unlike [isVisible] an empty set is allowed: a form without units needs none.
     */
    fun areUnlocked(units: Set<String>): Boolean = !hasCatalog || unlocked.containsAll(units)

    private fun isVisible(
        sentenceUnits: Set<String>,
        allowed: Set<String>,
    ): Boolean {
        if (!hasCatalog) return true
        return sentenceUnits.isNotEmpty() && allowed.containsAll(sentenceUnits)
    }

    companion object {
        /** Every sentence is visible, as in a language without grammar units; for the debug mode. */
        val EVERYTHING = SentenceVisibility(emptyList(), emptySet())
    }
}
