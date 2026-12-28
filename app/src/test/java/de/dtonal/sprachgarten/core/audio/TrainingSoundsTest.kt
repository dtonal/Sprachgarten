package de.dtonal.sprachgarten.core.audio

import de.dtonal.sprachgarten.core.model.AnswerResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrainingSoundsTest {
    @Test
    fun onlyCorrectAnswersCanBloom() {
        assertEquals(TrainingCue.SPROUT, TrainingCue.answer(AnswerResult.CORRECT, false))
        assertEquals(TrainingCue.BLOOM, TrainingCue.answer(AnswerResult.CORRECT, true))
        assertEquals(TrainingCue.GLOW, TrainingCue.answer(AnswerResult.NEAR_MISS, false))
        assertEquals(TrainingCue.SHAKE, TrainingCue.answer(AnswerResult.WRONG, false))
        assertNull(TrainingCue.answer(AnswerResult.OTHER_MATCHING_WORD, false))
        assertNull(TrainingCue.answer(AnswerResult.KNOWN_ALREADY, false))
    }

    @Test
    fun waitsForCurrentVoiceExactlyOnce() {
        val queue = CueQueue()
        queue.speechStarted("first")
        assertNull(queue.request(TrainingCue.SPROUT))
        queue.speechStarted("second")
        assertNull(queue.request(TrainingCue.BLOOM))
        assertNull(queue.speechEnded("first"))
        assertEquals(TrainingCue.BLOOM, queue.speechEnded("second"))
        assertNull(queue.speechEnded("second"))
    }

    @Test
    fun advancingDropsPendingSoundAndStoppingSpeechResetsQueue() {
        val queue = CueQueue()
        queue.speechStarted("word")
        assertNull(queue.request(TrainingCue.GLOW))
        queue.cancel()
        assertNull(queue.speechEnded("word"))
        queue.speechStarted("sentence")
        assertNull(queue.request(TrainingCue.SHAKE))
        queue.reset()
        assertNull(queue.speechEnded("sentence"))
        assertEquals(TrainingCue.FINISH, queue.request(TrainingCue.FINISH))
    }
}
