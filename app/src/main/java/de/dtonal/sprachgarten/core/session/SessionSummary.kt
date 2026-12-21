package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.LearningStatus

/** A word as the summary shows it: the form shown in the exercises and its German main meaning. */
data class SummaryWord(
    val entryId: String,
    val word: String,
    val meaning: String,
)

/**
 * What happened in one session, shown at its end (doc-8 S6, SG-49). Only facts about this session,
 * nothing to collect or compare: no points, no streaks (doc-2, non-goals).
 *
 * Each list keeps the order in which its words were first answered. A word can be in more than one
 * list, e.g. a new word that was also answered wrong.
 *
 * @property answers answers given, "Kenne ich schon" included
 * @property practisedWords different words answered
 * @property newWords words seen for the first time, without those marked "Kenne ich schon"
 * @property knownAlready words marked "Kenne ich schon" (doc-4 R4)
 * @property nowMastered words that did not sit before the session and sit after it (doc-4 R5)
 * @property needPractice words answered wrong at least once in the session
 */
data class SessionSummary(
    val answers: Int,
    val practisedWords: Int,
    val newWords: List<SummaryWord>,
    val knownAlready: List<SummaryWord>,
    val nowMastered: List<SummaryWord>,
    val needPractice: List<SummaryWord>,
    val newUnits: List<String> = emptyList(),
    val knownUnits: List<String> = emptyList(),
    val unitsNeedingPractice: List<String> = emptyList(),
) {
    val isEmpty: Boolean get() = answers == 0 && newUnits.isEmpty()

    companion object {
        val EMPTY = SessionSummary(0, 0, emptyList(), emptyList(), emptyList(), emptyList())
    }
}

/** Collects the answers of one session for its [SessionSummary]. Not thread-safe. */
class SessionSummaryCollector {
    private val words = LinkedHashMap<String, WordInSession>()
    private var answers = 0
    private val introduced = linkedSetOf<String>()
    private val passed = linkedSetOf<String>()
    private val practice = linkedSetOf<String>()

    internal fun introduce(
        name: String,
        checkPassed: Boolean,
    ) {
        if (checkPassed) passed += name else introduced += name
    }

    internal fun unitAnswer(
        name: String,
        result: AnswerResult,
    ) {
        answers++
        if (result == AnswerResult.WRONG) practice += name
    }

    private class WordInSession(
        val word: SummaryWord,
        val statusBefore: LearningStatus,
    ) {
        var statusAfter: LearningStatus = statusBefore
        var isNew = false
        var knownAlready = false
        var wrong = false
    }

    /**
     * Adds one stored answer.
     *
     * @param newWordContact the contact of a new word (doc-8 S5.2), null for other occasions
     * @param statusBefore the status of the entry before this answer
     * @param statusAfter the status of the entry after this answer
     */
    fun add(
        word: SummaryWord,
        result: AnswerResult,
        newWordContact: Int?,
        statusBefore: LearningStatus,
        statusAfter: LearningStatus,
    ) {
        answers++
        val inSession = words.getOrPut(word.entryId) { WordInSession(word, statusBefore) }
        inSession.statusAfter = statusAfter
        when {
            result == AnswerResult.KNOWN_ALREADY -> inSession.knownAlready = true
            newWordContact == 1 -> inSession.isNew = true
        }
        if (result == AnswerResult.WRONG) inSession.wrong = true
    }

    fun summary(): SessionSummary {
        val all = words.values
        return SessionSummary(
            answers = answers,
            newUnits = introduced.toList(),
            knownUnits = passed.toList(),
            unitsNeedingPractice = practice.toList(),
            practisedWords = all.size,
            newWords = all.filter { it.isNew }.map { it.word },
            knownAlready = all.filter { it.knownAlready }.map { it.word },
            nowMastered =
                all
                    .filter { it.statusBefore != LearningStatus.MASTERED && it.statusAfter == LearningStatus.MASTERED }
                    .map { it.word },
            needPractice = all.filter { it.wrong }.map { it.word },
        )
    }
}
