package de.dtonal.sprachgarten.core.ui.training

import de.dtonal.sprachgarten.core.model.AnswerResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonStreakTest {
    @Test
    fun bloomsOnlyOnTheFifthCorrectAnswerOfEachStreak() {
        val streak = LessonStreak()
        for (miss in listOf(AnswerResult.WRONG, AnswerResult.NEAR_MISS)) {
            repeat(4) { assertFalse(streak.record(AnswerResult.CORRECT)) }
            assertFalse(streak.record(AnswerResult.OTHER_MATCHING_WORD))
            assertTrue(streak.record(AnswerResult.CORRECT))
            assertFalse(streak.record(AnswerResult.CORRECT))
            assertFalse(streak.record(miss))
        }
    }

    @Test
    fun newLessonStartsAtZero() {
        val first = LessonStreak()
        repeat(4) { first.record(AnswerResult.CORRECT) }
        assertFalse(LessonStreak().record(AnswerResult.CORRECT))
    }
}
