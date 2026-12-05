package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.NewWordDosage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NewWordDosageControllerTest {
    private val rules = SessionRules.DEFAULT
    private val controller = NewWordDosageController(rules)

    private fun dosage(
        value: Int,
        lastId: Long? = null,
    ) = NewWordDosage(value, lastAdjustedAt = if (lastId == null) null else NOW.minusSeconds(86_400), lastId)

    @Test
    fun `first session starts with the start value`() {
        val adjusted = controller.adjust(null, emptyList(), NOW)

        assertEquals(NewWordDosage(5, null, null), adjusted)
    }

    @Test
    fun `strong accuracy raises the value by one`() {
        val adjusted = controller.adjust(dosage(5), evaluableAnswers(hits = 27, misses = 3), NOW)

        assertEquals(6, adjusted.newWordsPer10Min)
        assertEquals(NOW, adjusted.lastAdjustedAt)
        assertEquals(30L, adjusted.lastAdjustmentAnswerId)
    }

    @Test
    fun `weak accuracy lowers the value by one`() {
        val adjusted = controller.adjust(dosage(5), evaluableAnswers(hits = 23, misses = 7), NOW)

        assertEquals(4, adjusted.newWordsPer10Min)
    }

    @Test
    fun `accuracy in the target band keeps the value but counts as adjustment`() {
        val adjusted = controller.adjust(dosage(5), evaluableAnswers(hits = 26, misses = 4), NOW)

        assertEquals(5, adjusted.newWordsPer10Min)
        assertEquals(30L, adjusted.lastAdjustmentAnswerId)
    }

    @Test
    fun `exactly 90 percent raises and exactly 80 percent keeps`() {
        assertEquals(6, controller.adjust(dosage(5), evaluableAnswers(hits = 18, misses = 2), NOW).newWordsPer10Min)
        assertEquals(5, controller.adjust(dosage(5), evaluableAnswers(hits = 16, misses = 4), NOW).newWordsPer10Min)
    }

    @Test
    fun `fewer than 20 evaluable answers leave the value unchanged`() {
        val current = dosage(5)

        assertEquals(current, controller.adjust(current, evaluableAnswers(hits = 19, misses = 0), NOW))
    }

    @Test
    fun `fewer than 20 new answers since the last adjustment leave the value unchanged`() {
        val current = dosage(5, lastId = 15)

        val adjusted = controller.adjust(current, evaluableAnswers(hits = 34, misses = 0), NOW)

        assertEquals(current, adjusted)
        assertEquals(
            6,
            controller.adjust(dosage(5, lastId = 14), evaluableAnswers(hits = 34, misses = 0), NOW).newWordsPer10Min,
        )
    }

    @Test
    fun `value stays within its bounds`() {
        assertEquals(10, controller.adjust(dosage(10), evaluableAnswers(hits = 30, misses = 0), NOW).newWordsPer10Min)
        assertEquals(0, controller.adjust(dosage(0), evaluableAnswers(hits = 0, misses = 30), NOW).newWordsPer10Min)
    }

    @Test
    fun `window takes only the newest 100 evaluable answers`() {
        // 100 newest answers all correct, older ones all wrong.
        val answers = evaluableAnswers(hits = 0, misses = 50) + evaluableAnswers(hits = 100, misses = 0, firstId = 51)

        val window = controller.window(answers.sortedByDescending { it.id })

        assertEquals(100, window.size)
        assertEquals(1.0, controller.accuracy(answers.sortedByDescending { it.id })!!, 0.0)
    }

    @Test
    fun `first contacts, known already and other matching word are not evaluable`() {
        assertFalse(controller.isEvaluable(answer(1, AnswerResult.CORRECT, stageBefore = null)))
        assertFalse(controller.isEvaluable(answer(2, AnswerResult.KNOWN_ALREADY, stageBefore = null)))
        assertFalse(controller.isEvaluable(answer(3, AnswerResult.OTHER_MATCHING_WORD, stageBefore = 3)))
        assertTrue(controller.isEvaluable(answer(4, AnswerResult.WRONG, stageBefore = 1)))
        assertTrue(controller.isEvaluable(answer(5, AnswerResult.NEAR_MISS, stageBefore = 3)))
    }

    @Test
    fun `near miss counts as a hit unless configured otherwise`() {
        val nearMisses = List(20) { answer(it + 1L, AnswerResult.NEAR_MISS) }

        assertEquals(1.0, controller.accuracy(nearMisses)!!, 0.0)
        assertEquals(
            0.0,
            NewWordDosageController(rules.copy(nearMissCountsAsHit = false)).accuracy(nearMisses)!!,
            0.0,
        )
        assertNull(controller.accuracy(emptyList()))
    }
}
