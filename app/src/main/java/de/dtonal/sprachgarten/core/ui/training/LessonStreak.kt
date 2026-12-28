package de.dtonal.sprachgarten.core.ui.training

import de.dtonal.sprachgarten.core.model.AnswerResult

/** One per run. Only graded attempts count, independently of any later reporting of AI content. */
internal class LessonStreak {
    private var correct = 0

    fun record(result: AnswerResult): Boolean {
        when (result) {
            AnswerResult.CORRECT -> correct++
            AnswerResult.WRONG, AnswerResult.NEAR_MISS -> correct = 0
            AnswerResult.OTHER_MATCHING_WORD, AnswerResult.KNOWN_ALREADY -> return false
        }
        return correct == 5
    }
}
