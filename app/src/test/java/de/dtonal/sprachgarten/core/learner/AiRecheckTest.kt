package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.AiEs.AR
import de.dtonal.sprachgarten.core.learner.AiEs.BASE
import de.dtonal.sprachgarten.core.learner.AiEs.INDEF
import de.dtonal.sprachgarten.core.learner.AiEs.NEG
import de.dtonal.sprachgarten.core.learner.AiEs.entryTarget
import de.dtonal.sprachgarten.core.learner.AiEs.unitTarget
import de.dtonal.sprachgarten.core.learner.AiRejectReason.DUPLICATE
import de.dtonal.sprachgarten.core.learner.AiRejectReason.LOCKED_UNIT
import de.dtonal.sprachgarten.core.learner.AiRejectReason.TARGET_FORM
import de.dtonal.sprachgarten.core.learner.AiRejectReason.UNKNOWN_TARGET
import de.dtonal.sprachgarten.core.learner.AiRejectReason.UNKNOWN_UNIT
import de.dtonal.sprachgarten.core.learner.AiRejectReason.UNKNOWN_WORD
import de.dtonal.sprachgarten.core.learner.RecheckOutcome.DELETE
import de.dtonal.sprachgarten.core.learner.RecheckOutcome.SHOW
import de.dtonal.sprachgarten.core.learner.RecheckOutcome.SKIP
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Test

/** The check before showing a stored gap sentence, doc-12 I7.6. */
class AiRecheckTest {
    /** As stored after the first check: units with the recognized cells. */
    private val stored =
        GapSentenceDraft(
            target = unitTarget(INDEF),
            text = "Ayer [[hablé]] con el sol.",
            translation = "Gestern habe ich mit der Sonne gesprochen.",
            otherForms = listOf("hablamos"),
            units = setOf(BASE, INDEF),
        )

    private fun index(
        without: String? = null,
        tables: Map<String, List<FormCell>> = AiEs.tables,
    ) = FormIndex(AiEs.entries.filterNot { it.id == without }, tables, SpanishLanguageModule)

    private fun recheck(
        sentence: GapSentenceDraft = stored,
        checker: AiContentChecker = AiEs.checker(),
        existing: List<String> = emptyList(),
    ) = checker.recheck(sentence, existing).let { it.outcome to it.reason }

    @Test
    fun `a sentence that passes again is shown with the forms allowed now`() {
        val result = AiEs.checker().recheck(stored)

        assertEquals(SHOW, result.outcome)
        assertEquals(listOf("hablé", "hablamos"), result.sentence?.acceptedForms)
        assertEquals("indef.1sg", result.sentence?.cell)

        // A form the lexicon no longer has for the word is dropped, the sentence stays.
        val tables =
            AiEs.tables + (AiEs.hablar.id to AiEs.tables.getValue(AiEs.hablar.id).filterNot { it.form == "hablamos" })
        val fewer = AiEs.checker(index = index(tables = tables)).recheck(stored)
        assertEquals(SHOW, fewer.outcome)
        assertEquals(emptyList<String>(), fewer.sentence?.sentence?.otherForms)
    }

    @Test
    fun `a word that is not known any more only skips the sentence`() {
        val checker = AiEs.checker(AiEs.learner.copy(knownEntries = AiEs.known - AiEs.sol.id))

        assertEquals(SKIP to UNKNOWN_WORD, recheck(checker = checker))
    }

    @Test
    fun `a word of the target below stage 2 only skips the sentence`() {
        val checker = AiEs.checker(AiEs.learner.copy(unitWords = AiEs.unitWords - AiEs.hablar.id))

        assertEquals(SKIP to TARGET_FORM, recheck(checker = checker))
    }

    @Test
    fun `a missing target, word or unit deletes the sentence`() {
        val word = stored.copy(target = entryTarget(AiEs.sol.id), text = "Ayer hablé con el [[sol]].")
        assertEquals(SHOW to null, recheck(word))
        assertEquals(DELETE to UNKNOWN_TARGET, recheck(word, AiEs.checker(index = index(AiEs.sol.id))))
        assertEquals(DELETE to UNKNOWN_WORD, recheck(checker = AiEs.checker(index = index(AiEs.sol.id))))

        val withNeg = stored.copy(units = stored.units + NEG)
        val catalog = AiEs.catalog.filterNot { it.id == NEG }
        val checker = AiContentChecker(AiEs.index, catalog, AiEs.learner)
        assertEquals(DELETE to UNKNOWN_UNIT, recheck(withNeg, checker))
    }

    @Test
    fun `a changed form or cell deletes the sentence`() {
        // hablé is no form of hablar any more
        val noIndefinido =
            AiEs.tables + (AiEs.hablar.id to AiEs.tables.getValue(AiEs.hablar.id).filterNot { it.form == "hablé" })
        assertEquals(DELETE to TARGET_FORM, recheck(checker = AiEs.checker(index = index(tables = noIndefinido))))

        // A word outside the marking now needs a unit the learner has not unlocked: its cell changed.
        val sentence =
            stored.copy(
                target = unitTarget(AR),
                text = "Ayer hablé con el sol y [[hablo]].",
                otherForms = emptyList(),
            )
        assertEquals(SHOW to null, recheck(sentence))
        val changedCell =
            AiEs.tables + (
                AiEs.hablar.id to
                    AiEs.tables.getValue(AiEs.hablar.id).map {
                        if (it.form ==
                            "hablé"
                        ) {
                            it.copy(units = setOf(AiEs.PERF))
                        } else {
                            it
                        }
                    }
            )
        assertEquals(DELETE to LOCKED_UNIT, recheck(sentence, AiEs.checker(index = index(tables = changedCell))))
    }

    @Test
    fun `a unit of the list that is not unlocked skips the sentence`() {
        val checker = AiEs.checker(AiEs.learner.copy(unlockedUnits = AiEs.unlocked - BASE))

        assertEquals(SKIP to LOCKED_UNIT, recheck(checker = checker))
    }

    @Test
    fun `a sentence the lexicon has now for the same target is deleted`() {
        assertEquals(DELETE to DUPLICATE, recheck(existing = listOf("Ayer [[hablé]] con el sol.")))
        assertEquals(SHOW to null, recheck(existing = listOf("Ayer hablé con mi casa.")))
    }
}
