package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.core.model.UnitType
import de.dtonal.sprachgarten.core.srs.FsrsCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitPlanningTest {
    private val rules = SessionRules.DEFAULT
    private val first =
        GrammarUnit("es.satz.aussage", "es", "Aussage", UnitType.SYNTAX, UnitLadder.SYNTAX, "A1", 1)
    private val core =
        first.copy(id = "es.verb.ser", name = "Ser", position = 3, core = true)
    private val second = first.copy(id = "two", name = "Zwei", position = 2)
    private val state = UnitProgress(first.id, 3, LearningStatus.IN_TRAINING, FsrsCard.new(NOW), NOW)

    private fun grammar(
        units: List<GrammarUnit> = listOf(first, core),
        states: List<UnitProgress> = emptyList(),
        today: Int = 0,
        accuracy: Double? = null,
        known: Set<String> = emptySet(),
        forms: Map<String, List<FormCell>> = emptyMap(),
        count: Int = 5,
    ) = UnitPlanning(
        units,
        states,
        known,
        emptyList(),
        forms,
        units.associate { unit ->
            val tags = setOf(unit.id, core.id)
            unit.id to
                List(count) {
                    UnitSentence("[[Soy]] $it", "Ich", tags, wrongVariants = listOf("x", "y"))
                }
        },
        today,
        accuracy,
        finalStage = { 3 },
    )

    private fun plan(
        grammar: UnitPlanning? = null,
        due: List<PlanningEntry> = emptyList(),
        later: List<PlanningEntry> = emptyList(),
        words: List<String> = emptyList(),
    ) = SessionPlanner(rules).plan(PlanningInput(5, due, later, words, 10, 0, grammar))

    @Test
    fun `own core sentences unlock the first unit without prior progress`() {
        val g = grammar(listOf(core, first))
        assertEquals(first, g.candidates(rules).first())
        assertTrue(grammar(listOf(first)).candidates(rules).none())
        assertTrue(grammar(count = 4).candidates(rules).none())
        assertEquals(108, rules.introductionSeconds(first))
        assertEquals(98, rules.introductionSeconds(first.copy(ladder = UnitLadder.FORM)))
    }

    @Test
    fun `skip insufficient forms and require all words of small units`() {
        val form = first.copy(type = UnitType.FORM, ladder = UnitLadder.FORM)
        val others = List(3) { FormCell("$it", "other$it", emptySet()) }
        val forms = listOf("a", "b").associateWith { others + FormCell("x", "Soy", setOf(first.id)) }
        val units = listOf(core, form, second)
        val locked = forms + ("b" to (others + FormCell("x", "Soy", setOf(first.id, core.id))))
        val blocked = grammar(units, known = forms.keys, forms = locked)
        assertEquals(second, blocked.candidates(rules).first())
        assertEquals(form, blocked.candidates(rules, setOf(core.id)).first())
        assertEquals(second, grammar(units, known = setOf("a"), forms = forms).candidates(rules).first())
        assertEquals(form, grammar(units, known = forms.keys, forms = forms).candidates(rules).first())
    }

    @Test
    fun `ordinary unlock before a passed check makes cells visible but does not settle prerequisites`() {
        val dependent = second.copy(id = "dependent", position = 3, prerequisites = listOf(first.id))
        val form = core.copy(position = 4, type = UnitType.FORM, ladder = UnitLadder.FORM)
        val cells =
            List(3) { FormCell("$it", "other$it", emptySet()) } +
                FormCell("x", "Soy", setOf(form.id, first.id))
        val g =
            grammar(
                listOf(first, second, dependent, form),
                known = setOf("word"),
                forms = mapOf("word" to cells),
            )
        val session = TrainingSession(1, 5, plan(g), rules)
        assertEquals(first, session.next(0)?.unit)
        session.onIntroduction()
        assertEquals(second, session.next(0)?.unit)
        session.onIntroduction(List(3) { AnswerResult.CORRECT })
        assertEquals(form, session.next(0)?.unit)
    }

    @Test
    fun `ramp relaxes latest stage but never prerequisites or accuracy`() {
        val dependent = second.copy(prerequisites = listOf(first.id))
        val g = grammar(listOf(first, dependent, core), listOf(state), 3, 0.8)
        assertEquals(1, g.slots(rules))
        assertEquals(core, g.candidates(rules).first())
        assertEquals(0, grammar(states = listOf(state.copy(stage = 2))).slots(rules))
        assertEquals(0, grammar(accuracy = 0.799).slots(rules))
        assertEquals(0, grammar(today = 4).slots(rules))
        val normal = rules.copy(unitRampUpCount = 1)
        assertEquals(0, g.slots(normal))
        val arrived = state.copy(settledAt = NOW, stage = 1)
        assertEquals(1, grammar(states = listOf(arrived)).slots(normal))
        assertEquals(0, grammar(states = listOf(arrived), today = 1).slots(normal))
    }

    @Test
    fun `reserve introductions before words and respect budget and position`() {
        val words = List(10) { "w$it" }
        val p = plan(grammar(), words = words)
        assertEquals(1, p.plannedNewWords)
        assertEquals(2, p.exercises.count { it.isIntro })
        val due = List(10) { PlanningEntry("d$it", 1, 0.5) }
        val longer = plan(grammar(), due, words = words)
        assertEquals(3, longer.exercises.indexOfFirst { it.isIntro })
        assertEquals(1, longer.exercises.count { it.isIntro })
        assertFalse(plan(grammar(), due + due).exercises.any { it.isIntro })
        assertEquals(0, plan(grammar(), due + due + due, words = words).plannedNewWords)
    }

    @Test
    fun `passed checks refill with newly eligible dependencies until check limit`() {
        val chain =
            (1..4).map {
                first.copy(id = "$it", position = it, prerequisites = if (it == 1) emptyList() else listOf("${it - 1}"))
            }
        val g = grammar(chain + core.copy(position = 5, prerequisites = listOf("4")))
        val session = TrainingSession(1, 5, plan(g), rules)
        repeat(3) {
            assertEquals("${it + 1}", session.next(0)?.unit?.id)
            assertTrue(session.canCheck)
            session.onIntroduction(List(3) { AnswerResult.CORRECT })
        }
        assertEquals("4", session.next(0)?.unit?.id)
        assertFalse(session.canCheck)
        session.onIntroduction()
        assertEquals(1, session.newUnits)
        assertEquals(3, session.passedUnitChecks)
        repeat(3) {
            assertEquals(it + 1, session.next(0)?.unitContact)
            session.onAnswer(AnswerResult.WRONG)
        }
        assertTrue(session.next(0) == null)
        assertEquals(listOf(first.name), session.summary.summary().unitsNeedingPractice)
    }

    @Test
    fun `reviews share risk order and retry limit while pulled units keep their target`() {
        val unit = PlanningEntry(first.id, 2, 0.1, first)
        val word = PlanningEntry(first.id, 2, 0.4)
        val p = plan(due = listOf(word, unit), later = listOf(PlanningEntry(core.id, 1, 0.8, core)))
        assertEquals(20, unit.seconds(rules))
        assertEquals(first, p.exercises.first().unit)
        val session = TrainingSession(1, 5, p, rules)
        val shown =
            generateSequence {
                session.next(0)?.also {
                    val result = if (it.unit == first) AnswerResult.WRONG else AnswerResult.CORRECT
                    session.onAnswer(result)
                }
            }.toList()
        assertEquals(2, shown.count { it.unit == first && it.occasion == ExerciseOccasion.AFTER_WRONG })
        assertEquals(core, shown.last().unit)
        assertEquals(ExerciseOccasion.PULLED_FORWARD, shown.last().occasion)
    }
}
