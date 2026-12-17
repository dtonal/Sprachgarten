package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.LearningStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionSummaryTest {
    private val casa = SummaryWord("es-1", "la casa", "Haus")
    private val perro = SummaryWord("es-2", "el perro", "Hund")
    private val hablar = SummaryWord("es-3", "hablar", "sprechen")

    private val collector = SessionSummaryCollector()

    private fun add(
        word: SummaryWord,
        result: AnswerResult,
        newWordContact: Int? = null,
        before: LearningStatus = LearningStatus.IN_TRAINING,
        after: LearningStatus = LearningStatus.IN_TRAINING,
    ) = collector.add(word, result, newWordContact, before, after)

    @Test
    fun `without answers the summary is empty`() {
        val summary = collector.summary()

        assertTrue(summary.isEmpty)
        assertEquals(SessionSummary.EMPTY, summary)
    }

    @Test
    fun `counts answers and different words`() {
        add(casa, AnswerResult.CORRECT)
        add(perro, AnswerResult.WRONG)
        add(perro, AnswerResult.CORRECT)

        val summary = collector.summary()

        assertEquals(3, summary.answers)
        assertEquals(2, summary.practisedWords)
    }

    @Test
    fun `a word is new from its first contact, once, in the order first answered`() {
        add(perro, AnswerResult.CORRECT, newWordContact = 1, before = LearningStatus.UNKNOWN)
        add(casa, AnswerResult.CORRECT)
        add(hablar, AnswerResult.CORRECT, newWordContact = 1, before = LearningStatus.UNKNOWN)
        add(perro, AnswerResult.CORRECT, newWordContact = 2)

        assertEquals(listOf(perro, hablar), collector.summary().newWords)
    }

    @Test
    fun `kenne ich schon is listed apart, not as new word`() {
        add(casa, AnswerResult.KNOWN_ALREADY, newWordContact = 1, before = LearningStatus.UNKNOWN)

        val summary = collector.summary()

        assertEquals(emptyList<SummaryWord>(), summary.newWords)
        assertEquals(listOf(casa), summary.knownAlready)
        assertEquals(1, summary.practisedWords)
    }

    @Test
    fun `a word answered wrong once needs practice, even if right afterwards`() {
        add(casa, AnswerResult.NEAR_MISS)
        add(perro, AnswerResult.WRONG)
        add(hablar, AnswerResult.OTHER_MATCHING_WORD)
        add(perro, AnswerResult.CORRECT)

        assertEquals(listOf(perro), collector.summary().needPractice)
    }

    @Test
    fun `a new word answered wrong is new and needs practice`() {
        add(casa, AnswerResult.WRONG, newWordContact = 1, before = LearningStatus.UNKNOWN)

        val summary = collector.summary()

        assertEquals(listOf(casa), summary.newWords)
        assertEquals(listOf(casa), summary.needPractice)
    }

    @Test
    fun `now mastered compares the status before the first and after the last answer`() {
        // Reaches "sitzt" in this session.
        add(casa, AnswerResult.CORRECT, after = LearningStatus.MASTERED)
        // Sat already before and still sits.
        add(perro, AnswerResult.CORRECT, before = LearningStatus.MASTERED, after = LearningStatus.MASTERED)
        // Sits for a moment, then drops back.
        add(hablar, AnswerResult.CORRECT, after = LearningStatus.MASTERED)
        add(hablar, AnswerResult.WRONG, before = LearningStatus.MASTERED, after = LearningStatus.IN_TRAINING)

        assertEquals(listOf(casa), collector.summary().nowMastered)
    }

    @Test
    fun `a word that sat before, dropped back and sits again is not listed`() {
        add(perro, AnswerResult.WRONG, before = LearningStatus.MASTERED, after = LearningStatus.IN_TRAINING)
        add(perro, AnswerResult.CORRECT, before = LearningStatus.IN_TRAINING, after = LearningStatus.MASTERED)

        assertEquals(emptyList<SummaryWord>(), collector.summary().nowMastered)
    }
}
