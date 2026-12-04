package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.core.srs.FsrsState
import de.dtonal.sprachgarten.core.srs.Rating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration

class LadderPolicyTest {
    private val scheduler = FsrsScheduler(random = { 0.5 })
    private val policy = LadderPolicy(LadderRules.DEFAULT, scheduler)

    private fun progress(
        stage: Int,
        stability: Double = 5.0,
        status: LearningStatus = LearningStatus.IN_TRAINING,
    ) = EntryProgress(
        entryId = ID,
        stage = stage,
        status = status,
        card =
            FsrsCard(
                state = FsrsState.REVIEW,
                step = null,
                stability = stability,
                difficulty = 5.0,
                due = NOW,
                lastReview = NOW - Duration.ofDays(stability.toLong()),
            ),
    )

    private fun apply(
        before: EntryProgress?,
        result: AnswerResult,
        finalStage: Int = 4,
        rules: LadderRules = LadderRules.DEFAULT,
    ) = LadderPolicy(rules, scheduler).apply(ID, before, result, finalStage, NOW)

    @Test
    fun `first contact correct goes to stage 2 with Good`() {
        val update = apply(null, AnswerResult.CORRECT)

        assertEquals(2, update.progress.stage)
        assertEquals(Rating.GOOD, update.rating)
        assertEquals(LearningStatus.IN_TRAINING, update.progress.status)
        assertEquals(scheduler.review(FsrsCard.new(NOW), Rating.GOOD, NOW), update.progress.card)
    }

    @Test
    fun `wrong on stage 1 stays on stage 1 with Again`() {
        val first = apply(null, AnswerResult.WRONG)
        val again = apply(progress(stage = 1), AnswerResult.WRONG)

        assertEquals(1, first.progress.stage)
        assertEquals(Rating.AGAIN, first.rating)
        assertEquals(1, again.progress.stage)
        assertEquals(LearningStatus.IN_TRAINING, first.progress.status)
    }

    @Test
    fun `correct and near miss go one stage up, wrong one stage down`() {
        assertEquals(3, apply(progress(stage = 2), AnswerResult.CORRECT).progress.stage)
        val nearMiss = apply(progress(stage = 3), AnswerResult.NEAR_MISS)
        assertEquals(4, nearMiss.progress.stage)
        assertEquals(Rating.HARD, nearMiss.rating)
        assertEquals(2, apply(progress(stage = 3), AnswerResult.WRONG).progress.stage)
    }

    @Test
    fun `correct on stage 4 stays on stage 4`() {
        val update = apply(progress(stage = 4), AnswerResult.CORRECT)

        assertEquals(4, update.progress.stage)
        assertEquals(Rating.GOOD, update.rating)
    }

    @Test
    fun `final stage 3 caps the ladder for entries without a usable sentence`() {
        assertEquals(3, apply(progress(stage = 3), AnswerResult.CORRECT, finalStage = 3).progress.stage)
        // Lexicon update removed the last usable sentence: the entry continues from stage 3.
        assertEquals(2, apply(progress(stage = 4), AnswerResult.WRONG, finalStage = 3).progress.stage)
    }

    @Test
    fun `known already goes to stage 3 with Easy`() {
        val update = apply(null, AnswerResult.KNOWN_ALREADY)

        assertEquals(3, update.progress.stage)
        assertEquals(Rating.EASY, update.rating)
        assertEquals(LearningStatus.IN_TRAINING, update.progress.status)
        assertEquals(scheduler.review(FsrsCard.new(NOW), Rating.EASY, NOW), update.progress.card)
    }

    @Test
    fun `known already is only possible on first contact`() {
        assertThrows(IllegalArgumentException::class.java) { apply(progress(stage = 1), AnswerResult.KNOWN_ALREADY) }
    }

    @Test
    fun `another matching word changes neither stage nor FSRS state`() {
        val before = progress(stage = 3)

        val update = apply(before, AnswerResult.OTHER_MATCHING_WORD)

        assertNull(update.rating)
        assertEquals(before, update.progress)
    }

    @Test
    fun `entry is mastered on the final stage with enough stability`() {
        val update = apply(progress(stage = 4, stability = 30.0), AnswerResult.CORRECT)

        assertTrue(update.progress.card.stability!! >= 21.0)
        assertEquals(LearningStatus.MASTERED, update.progress.status)
    }

    @Test
    fun `stable entry below the final stage is not mastered`() {
        val update = apply(progress(stage = 2, stability = 30.0), AnswerResult.CORRECT)

        assertEquals(3, update.progress.stage)
        assertEquals(LearningStatus.IN_TRAINING, update.progress.status)
    }

    @Test
    fun `mastered entry is back in training after a wrong answer`() {
        val update = apply(progress(stage = 4, stability = 40.0, status = LearningStatus.MASTERED), AnswerResult.WRONG)

        assertEquals(3, update.progress.stage)
        assertEquals(LearningStatus.IN_TRAINING, update.progress.status)
    }

    @Test
    fun `ignored entry stays ignored`() {
        val update = apply(progress(stage = 2, status = LearningStatus.IGNORED), AnswerResult.CORRECT)

        assertEquals(LearningStatus.IGNORED, update.progress.status)
    }

    @Test
    fun `thresholds come from the configuration`() {
        val rules =
            LadderRules(stepsUpOnCorrect = 2, stepsDownOnWrong = 2, knownAlreadyStage = 4, ratingNearMiss = Rating.GOOD)

        assertEquals(3, apply(progress(stage = 1), AnswerResult.CORRECT, rules = rules).progress.stage)
        assertEquals(1, apply(progress(stage = 3), AnswerResult.WRONG, rules = rules).progress.stage)
        assertEquals(4, apply(null, AnswerResult.KNOWN_ALREADY, rules = rules).progress.stage)
        assertEquals(Rating.GOOD, apply(progress(stage = 2), AnswerResult.NEAR_MISS, rules = rules).rating)
    }

    @Test
    fun `progress of another entry is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            policy.apply("es-000999", progress(stage = 1), AnswerResult.CORRECT, 4, NOW)
        }
    }

    private companion object {
        const val ID = "es-000001"
    }
}
