package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.AiEs.ADJ
import de.dtonal.sprachgarten.core.learner.AiEs.AR
import de.dtonal.sprachgarten.core.learner.AiEs.BASE
import de.dtonal.sprachgarten.core.learner.AiEs.CONTRAST
import de.dtonal.sprachgarten.core.learner.AiEs.ESTAR
import de.dtonal.sprachgarten.core.learner.AiEs.INDEF
import de.dtonal.sprachgarten.core.learner.AiEs.NEG
import de.dtonal.sprachgarten.core.learner.AiEs.PERF
import de.dtonal.sprachgarten.core.learner.AiEs.PLURAL
import de.dtonal.sprachgarten.core.learner.AiEs.SER
import de.dtonal.sprachgarten.core.learner.AiEs.SER_ESTAR
import de.dtonal.sprachgarten.core.learner.AiEs.entryTarget
import de.dtonal.sprachgarten.core.learner.AiEs.unitTarget
import de.dtonal.sprachgarten.core.learner.AiRejectReason.CONTRAST_FORM
import de.dtonal.sprachgarten.core.learner.AiRejectReason.DUPLICATE
import de.dtonal.sprachgarten.core.learner.AiRejectReason.LOCKED_UNIT
import de.dtonal.sprachgarten.core.learner.AiRejectReason.SCHEMA
import de.dtonal.sprachgarten.core.learner.AiRejectReason.TARGET_FORM
import de.dtonal.sprachgarten.core.learner.AiRejectReason.UNKNOWN_TARGET
import de.dtonal.sprachgarten.core.learner.AiRejectReason.UNKNOWN_UNIT
import de.dtonal.sprachgarten.core.learner.AiRejectReason.UNKNOWN_WORD
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Checks of gap sentences, doc-12 I7.1 to I7.4. */
class AiGapSentenceCheckTest {
    private val casa = entryTarget(AiEs.casa.id)

    private fun check(
        target: AiTarget,
        vararg sentences: JsonObject,
        checker: AiContentChecker = AiEs.checker(),
        existing: Map<AiTarget, List<String>> = emptyMap(),
    ) = checker.checkGapSentences(gapAnswer(gapItem(target, *sentences)), setOf(target), existing)

    /** The single sentence is accepted; returns it. */
    private fun accepted(
        target: AiTarget,
        sentence: JsonObject,
        checker: AiContentChecker = AiEs.checker(),
    ): CheckedGapSentence {
        val result = check(target, sentence, checker = checker)
        assertEquals(emptyList<AiRejection>(), result.rejections)
        return result.accepted.single()
    }

    /** The single sentence is rejected; returns the reason. */
    private fun rejected(
        target: AiTarget,
        sentence: JsonObject,
        checker: AiContentChecker = AiEs.checker(),
    ): AiRejectReason {
        val result = check(target, sentence, checker = checker)
        assertEquals(emptyList<CheckedGapSentence>(), result.accepted)
        return result.rejections.single().reason
    }

    private fun learner(
        unlocked: Set<String> = AiEs.unlocked,
        known: Set<String> = AiEs.known,
        unitWords: Set<String> = AiEs.unitWords,
    ) = AiEs.checker(AiLearnerState(known, unitWords, unlocked))

    // I7.1: schema

    @Test
    fun `an answer that does not fit as a whole is rejected completely`() {
        val checker = AiEs.checker()
        val valid = gapItem(casa, gapSentence("Mi [[casa]] es pequeña."))
        val answers =
            listOf(
                "no json",
                "[]",
                gapAnswer(valid, formatVersion = 2),
                """{"formatVersion": "1", "items": []}""",
                """{"formatVersion": 1}""",
                """{"formatVersion": 1, "items": []}""",
            )

        answers.forEach { json ->
            val result = checker.checkGapSentences(json, setOf(casa))
            assertEquals(json, GapSentencesCheck(emptyList(), listOf(AiRejection(SCHEMA))), result)
        }
    }

    @Test
    fun `a sentence that does not fit the schema is rejected alone`() {
        val result =
            check(
                casa,
                gapSentence("Mi casa es pequeña."),
                gapSentence("Mi [[casa]] es [[pequeña]]."),
                gapSentence("Mi [[casa es pequeña."),
                gapSentence("[[Mi casa]]."),
                gapSentence("Mi [[ ]] es pequeña."),
                gapSentence("Mi [[casa]] es pequeña.", translation = " "),
                gapSentence("Mi [[casa]] es roja."),
            )

        assertEquals(listOf("Mi [[casa]] es roja."), result.accepted.map { it.sentence.text })
        assertEquals(List(6) { SCHEMA }, result.rejections.map { it.reason })
    }

    @Test
    fun `an item with an invalid target rejects its sentences`() {
        val json =
            """{"formatVersion": 1, "items": [{"target": {"kind": "word", "id": "es-110"},
               "sentences": [{"text": "Mi [[casa]] es roja.", "translation": "x", "units": ["$BASE"]}]}]}"""

        val result = AiEs.checker().checkGapSentences(json, setOf(casa))

        assertEquals(listOf(AiRejection(SCHEMA, null, null)), result.rejections)
    }

    @Test
    fun `the target must be requested and in the lexicon`() {
        val checker = AiEs.checker()
        val answer = gapAnswer(gapItem(casa, gapSentence("Mi [[casa]] es roja.")))
        assertEquals(
            UNKNOWN_TARGET,
            checker
                .checkGapSentences(answer, emptySet())
                .rejections
                .single()
                .reason,
        )

        val missing = entryTarget("es-999")
        assertEquals(UNKNOWN_TARGET, rejected(missing, gapSentence("Mi [[casa]] es roja.")))
        assertEquals(UNKNOWN_TARGET, rejected(unitTarget("es.unbekannt"), gapSentence("Mi [[casa]] es roja.")))
    }

    // I7.3: words and units

    @Test
    fun `a sentence with known words is accepted with the units of the recognized cells`() {
        val checked = accepted(casa, gapSentence("Mi [[casa]] es pequeña."))

        assertEquals(setOf(BASE, SER, ADJ), checked.sentence.units)
        assertEquals(AiEs.casa.id, checked.entryId)
        assertNull(checked.cell)
        assertEquals(listOf("casa"), checked.acceptedForms)
    }

    @Test
    fun `every word outside the marking must be known`() {
        assertEquals(UNKNOWN_WORD, rejected(casa, gapSentence("Mi [[casa]] es un café.")))
        assertEquals(UNKNOWN_WORD, rejected(casa, gapSentence("Mi [[casa]] es un perro.")))
        assertEquals(LOCKED_UNIT, rejected(casa, gapSentence("He hablado con mi [[casa]].")))
    }

    @Test
    fun `proper names from names are no words`() {
        val target = unitTarget(AR)
        assertEquals(UNKNOWN_WORD, rejected(target, gapSentence("Hoy Ana [[habla]] con el sol.")))

        accepted(target, gapSentence("Hoy Ana [[habla]] con el sol.", names = listOf("Ana")))
    }

    @Test
    fun `the unit list must not be empty and only hold unlocked units of the lexicon`() {
        assertEquals(SCHEMA, rejected(casa, gapSentence("Mi [[casa]] es roja.", units = emptyList())))
        assertEquals(UNKNOWN_UNIT, rejected(casa, gapSentence("Mi [[casa]] es roja.", units = listOf("es.unbekannt"))))
        assertEquals(LOCKED_UNIT, rejected(casa, gapSentence("Mi [[casa]] es roja.", units = listOf(BASE, PERF))))
    }

    // I7.4: target form, word ladder

    @Test
    fun `the marked form is lemma, alternative or an unlocked cell of the target`() {
        assertEquals("pl", accepted(casa, gapSentence("Hoy hablo con [[casas]] rojas.")).cell)
        accepted(entryTarget(AiEs.video.id), gapSentence("Mi [[video]] es rojo."))

        assertEquals(TARGET_FORM, rejected(casa, gapSentence("Mi [[sol]] es rojo.")))
        assertEquals(TARGET_FORM, rejected(casa, gapSentence("Mi [[casas]] es roja."), learner(AiEs.unlocked - PLURAL)))
    }

    @Test
    fun `a verb on the word ladder needs the infinitive`() {
        val hablar = entryTarget(AiEs.hablar.id)

        accepted(hablar, gapSentence("Hoy tengo ganas de [[hablar]]."))
        assertEquals(TARGET_FORM, rejected(hablar, gapSentence("Hoy [[hablo]] con el sol.")))
    }

    @Test
    fun `a phrase takes its lemma or the form of its example sentences`() {
        val phrase = entryTarget(AiEs.tenerGanas.id)

        accepted(phrase, gapSentence("Hoy [[tengo ganas de]] hablar."))
        assertEquals(TARGET_FORM, rejected(phrase, gapSentence("Hoy [[tienes ganas de]] hablar.")))
    }

    // I7.4: target form, units

    @Test
    fun `the marked form is a cell of the unit of a word from stage 2 on`() {
        val checked = accepted(unitTarget(INDEF), gapSentence("Ayer [[hablé]] con mi casa."))
        assertEquals(AiEs.hablar.id, checked.entryId)
        assertEquals("indef.1sg", checked.cell)
        assertEquals(setOf(BASE, INDEF), checked.sentence.units)

        // hablamos is also Indefinido, but only its Präsens cell belongs to the unit.
        assertEquals("pres.1pl", accepted(unitTarget(AR), gapSentence("Hoy [[hablamos]] con el sol.")).cell)
    }

    @Test
    fun `a unit form needs a word from stage 2 on, unlocked other units and a form ladder`() {
        assertEquals(TARGET_FORM, rejected(unitTarget(SER), gapSentence("Mi casa [[es]] pequeña.")))
        assertEquals(TARGET_FORM, rejected(unitTarget(INDEF), gapSentence("Ayer [[hablo]] con mi casa.")))
        assertEquals(
            TARGET_FORM,
            rejected(
                unitTarget(ADJ),
                gapSentence("Mi casa es [[rojas]].", units = listOf(BASE, ADJ)),
                learner(AiEs.unlocked - PLURAL),
            ),
        )
        assertEquals(TARGET_FORM, rejected(unitTarget(NEG), gapSentence("Hoy [[no]] hablo.")))
    }

    @Test
    fun `further fitting forms are kept only if they are forms of the same entry`() {
        val checked =
            accepted(
                entryTarget(AiEs.rojo.id),
                gapSentence("Mi casa es [[roja]].", otherForms = listOf("rojo", "pequeña", "roja", "Rojo", "rosa")),
            )

        assertEquals(listOf("rojo"), checked.sentence.otherForms)
        assertEquals(listOf("roja", "rojo"), checked.acceptedForms)
    }

    @Test
    fun `for a unit only cells of that unit count as further fitting forms`() {
        // decision of the developer, doc-12 I7.7: hablé (Indefinido) is no correct answer for the Präsens
        val checked =
            accepted(
                unitTarget(AR),
                gapSentence(
                    "Hoy [[hablo]] con el sol.",
                    otherForms = listOf("hablé", "habla", "hablar", "rojo", "Habla"),
                ),
            )

        assertEquals(listOf("habla"), checked.sentence.otherForms)
    }

    @Test
    fun `a contrast form is another unlocked cell of the same word`() {
        val target = unitTarget(CONTRAST)
        val sentence = "Ayer [[desayuné]] en casa."
        val withPerfect = learner(AiEs.unlocked + PERF)

        val checked = accepted(target, gapSentence(sentence, contrastForm = "he desayunado"), withPerfect)
        assertEquals("he desayunado", checked.sentence.contrastForm)
        assertEquals(setOf(BASE, INDEF, CONTRAST), checked.sentence.units)

        assertEquals(CONTRAST_FORM, rejected(target, gapSentence(sentence, contrastForm = "he desayunado")))
        assertEquals(CONTRAST_FORM, rejected(target, gapSentence(sentence), withPerfect))
        assertEquals(CONTRAST_FORM, rejected(target, gapSentence(sentence, contrastForm = "Desayuné"), withPerfect))
        assertEquals(CONTRAST_FORM, rejected(target, gapSentence(sentence, contrastForm = "hablé"), withPerfect))
    }

    @Test
    fun `a contrast form may be the same cell of another known word of the contrast`() {
        val target = unitTarget(SER_ESTAR)
        val sentence = "La casa [[es]] pequeña."
        val unlocked = AiEs.unlocked + ESTAR + SER_ESTAR
        val words = AiEs.unitWords + AiEs.ser.id + AiEs.estar.id
        val bothWords = AiEs.checker(AiLearnerState(AiEs.known, words, unlocked))

        val checked = accepted(target, gapSentence(sentence, contrastForm = "está"), bothWords)
        assertEquals("está", checked.sentence.contrastForm)
        assertEquals(AiEs.ser.id, checked.entryId)
        assertEquals(setOf(BASE, SER, ADJ, SER_ESTAR), checked.sentence.units)

        // another cell of the other word, the other word below stage 2, its unit locked
        assertEquals(CONTRAST_FORM, rejected(target, gapSentence(sentence, contrastForm = "estoy"), bothWords))
        val estarNew = AiEs.checker(AiLearnerState(AiEs.known, words - AiEs.estar.id, unlocked))
        assertEquals(CONTRAST_FORM, rejected(target, gapSentence(sentence, contrastForm = "está"), estarNew))
        val estarLocked = AiEs.checker(AiLearnerState(AiEs.known, words, unlocked - ESTAR))
        assertEquals(CONTRAST_FORM, rejected(target, gapSentence(sentence, contrastForm = "está"), estarLocked))
    }

    @Test
    fun `another word of the same prerequisite is no contrast form`() {
        // hablé and desayuné are the same cell of two known words, both of the tense the contrast needs
        val sentence = gapSentence("Ayer [[desayuné]] en casa.", contrastForm = "hablé")

        assertEquals(CONTRAST_FORM, rejected(unitTarget(CONTRAST), sentence, learner(AiEs.unlocked + PERF)))
    }

    @Test
    fun `the contrast form never counts as a further fitting form`() {
        val sentence =
            gapSentence(
                "Ayer [[desayuné]] en casa.",
                contrastForm = "he desayunado",
                otherForms = listOf("He desayunado", "desayuno"),
            )

        val checked = accepted(unitTarget(CONTRAST), sentence, learner(AiEs.unlocked + PERF))

        assertEquals(listOf("desayuné", "desayuno"), checked.acceptedForms)
    }

    @Test
    fun `a contrast form outside the contrast ladder is dropped`() {
        val checked = accepted(unitTarget(INDEF), gapSentence("Ayer [[hablé]] con mi casa.", contrastForm = "hablo"))

        assertNull(checked.sentence.contrastForm)
    }

    @Test
    fun `a sentence must differ from the other sentences of its target`() {
        val existing = mapOf(casa to listOf("Mi casa es pequeña."))
        val result =
            check(
                casa,
                gapSentence("Mi [[casa]] es pequeña."),
                gapSentence("Mi [[casa]] es roja."),
                gapSentence("mi [[casa]] es  roja"),
                existing = existing,
            )
        assertEquals(listOf("Mi [[casa]] es roja."), result.accepted.map { it.sentence.text })
        assertEquals(listOf(DUPLICATE, DUPLICATE), result.rejections.map { it.reason })

        // The same sentence for another target is no duplicate.
        val other = unitTarget(SER)
        val checker = AiEs.checker(AiEs.learner.copy(unitWords = AiEs.unitWords + AiEs.ser.id))
        val both =
            checker.checkGapSentences(
                gapAnswer(
                    gapItem(casa, gapSentence("Mi [[casa]] es roja.")),
                    gapItem(other, gapSentence("Mi casa [[es]] roja.")),
                ),
                setOf(casa, other),
            )
        assertEquals(2, both.accepted.size)
    }
}
