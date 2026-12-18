package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.core.srs.FsrsState
import de.dtonal.sprachgarten.core.srs.Rating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.Duration
import java.time.Instant

class UnitLadderPolicyTest {
    private val scheduler = FsrsScheduler(random = { 0.5 })
    private val policy = UnitLadderPolicy(LadderRules.DEFAULT, scheduler)
    private val later = NOW + Duration.ofDays(1)

    private fun progress(
        stage: Int,
        stability: Double = 5.0,
        status: LearningStatus = LearningStatus.IN_TRAINING,
        settledAt: Instant? = null,
    ) = UnitProgress(
        unitId = UNIT,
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
        unlockedAt = NOW - Duration.ofDays(2),
        settledAt = settledAt,
    )

    private fun apply(
        before: UnitProgress,
        result: AnswerResult,
        ladder: UnitLadder = UnitLadder.FORM,
        laterDay: Boolean = false,
    ) = policy.apply(before, ladder, result, NOW, laterDay)

    @Test
    fun `final stage is 3 and 2 for contrast`() {
        assertEquals(3, policy.finalStage(UnitLadder.FORM))
        assertEquals(3, policy.finalStage(UnitLadder.SYNTAX))
        assertEquals(3, policy.finalStage(UnitLadder.AGREEMENT))
        assertEquals(2, policy.finalStage(UnitLadder.CONTRAST))
        assertEquals(3 to 2, policy.checkLength(UnitLadder.FORM) to policy.checkLength(UnitLadder.CONTRAST))
    }

    @Test
    fun `the intro card unlocks on stage 1 without a rating`() {
        val unlocked = policy.unlock(UNIT, NOW)

        assertEquals(1, unlocked.stage)
        assertEquals(LearningStatus.IN_TRAINING, unlocked.status)
        assertEquals(FsrsCard.new(NOW), unlocked.card)
        assertEquals(NOW, unlocked.unlockedAt)
        assertNull(unlocked.settledAt)
    }

    @Test
    fun `correct and near miss go up, wrong goes down, like the word ladder`() {
        assertEquals(2 to Rating.GOOD, apply(progress(1), AnswerResult.CORRECT).let { it.progress.stage to it.rating })
        assertEquals(
            3 to Rating.HARD,
            apply(progress(2), AnswerResult.NEAR_MISS).let { it.progress.stage to it.rating },
        )
        assertEquals(1 to Rating.AGAIN, apply(progress(2), AnswerResult.WRONG).let { it.progress.stage to it.rating })
        assertEquals(1, apply(progress(1), AnswerResult.WRONG).progress.stage)
    }

    @Test
    fun `the stage never goes above the final stage of the ladder`() {
        assertEquals(3, apply(progress(3), AnswerResult.CORRECT).progress.stage)
        assertEquals(2, apply(progress(2), AnswerResult.CORRECT, UnitLadder.CONTRAST).progress.stage)
        // A stored stage above the final stage counts as the final stage (doc-11 G16.3).
        assertEquals(1, apply(progress(3), AnswerResult.WRONG, UnitLadder.CONTRAST).progress.stage)
    }

    @Test
    fun `the first answer after the intro card rates the new card`() {
        val update = policy.apply(policy.unlock(UNIT, NOW), UnitLadder.FORM, AnswerResult.CORRECT, NOW, false)

        assertEquals(2, update.progress.stage)
        assertEquals(Rating.GOOD, update.rating)
        assertEquals(NOW, update.progress.card.lastReview)
    }

    @Test
    fun `a unit arrives with a correct answer on the final stage on a later learning day`() {
        assertEquals(NOW, apply(progress(2), AnswerResult.CORRECT, laterDay = true).progress.settledAt)
        assertEquals(NOW, apply(progress(3), AnswerResult.CORRECT, laterDay = true).progress.settledAt)
    }

    @Test
    fun `a unit does not arrive on the day of its unlock, below the final stage or without a correct answer`() {
        assertNull(apply(progress(3), AnswerResult.CORRECT, laterDay = false).progress.settledAt)
        assertNull(apply(progress(1), AnswerResult.CORRECT, laterDay = true).progress.settledAt)
        assertNull(apply(progress(3), AnswerResult.NEAR_MISS, laterDay = true).progress.settledAt)
        assertNull(apply(progress(3), AnswerResult.WRONG, laterDay = true).progress.settledAt)
    }

    @Test
    fun `an arrived unit stays arrived when it drops back`() {
        val arrived = later - Duration.ofDays(5)

        val update = apply(progress(3, settledAt = arrived), AnswerResult.WRONG, laterDay = true)

        assertEquals(2, update.progress.stage)
        assertEquals(arrived, update.progress.settledAt)
    }

    @Test
    fun `mastered needs the final stage and enough stability`() {
        assertEquals(
            LearningStatus.MASTERED,
            apply(progress(3, stability = 30.0), AnswerResult.CORRECT).progress.status,
        )
        assertEquals(
            LearningStatus.IN_TRAINING,
            apply(progress(1, stability = 30.0), AnswerResult.CORRECT).progress.status,
        )
        assertEquals(
            LearningStatus.IN_TRAINING,
            apply(progress(3, stability = 2.0), AnswerResult.CORRECT).progress.status,
        )
        assertEquals(
            LearningStatus.IGNORED,
            apply(progress(3, status = LearningStatus.IGNORED), AnswerResult.CORRECT).progress.status,
        )
    }

    @Test
    fun `results of the word ladder do not occur in a unit`() {
        assertThrows(IllegalArgumentException::class.java) { apply(progress(1), AnswerResult.KNOWN_ALREADY) }
        assertThrows(IllegalArgumentException::class.java) { apply(progress(1), AnswerResult.OTHER_MATCHING_WORD) }
    }

    @Test
    fun `a passed check puts the unit on the final stage with Easy and lets it arrive`() {
        val update = policy.applyCheck(UNIT, UnitLadder.FORM, passed = true, answeredAt = NOW)

        assertEquals(3, update.progress.stage)
        assertEquals(Rating.EASY, update.rating)
        assertEquals(LearningStatus.IN_TRAINING, update.progress.status)
        assertEquals(NOW, update.progress.unlockedAt)
        assertEquals(NOW, update.progress.settledAt)
        assertEquals(2, policy.applyCheck(UNIT, UnitLadder.CONTRAST, passed = true, answeredAt = NOW).progress.stage)
    }

    @Test
    fun `a failed check starts the unit on stage 1 with Again`() {
        val update = policy.applyCheck(UNIT, UnitLadder.SYNTAX, passed = false, answeredAt = NOW)

        assertEquals(1, update.progress.stage)
        assertEquals(Rating.AGAIN, update.rating)
        assertEquals(LearningStatus.IN_TRAINING, update.progress.status)
        assertNull(update.progress.settledAt)
    }

    @Test
    fun `check ratings come from the configuration`() {
        val rules = LadderRules(unitRatingKnownAlready = Rating.GOOD, unitRatingCheckFailed = Rating.HARD)
        val configured = UnitLadderPolicy(rules, scheduler)

        assertEquals(Rating.GOOD, configured.applyCheck(UNIT, UnitLadder.FORM, true, NOW).rating)
        assertEquals(Rating.HARD, configured.applyCheck(UNIT, UnitLadder.FORM, false, NOW).rating)
    }

    private companion object {
        const val UNIT = "es.neg.no"
    }
}
