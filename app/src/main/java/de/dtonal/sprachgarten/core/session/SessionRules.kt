package de.dtonal.sprachgarten.core.session

/**
 * All thresholds of the session rules in one place (doc-8 S9), separate from the ladder rules in
 * `core.learner` (doc-4 R11). The logic in this package reads only these names, so the rules can be
 * tuned without changing code. Raise [sessionRulesVersion] with every change; it is stored with
 * every session (doc-8 S8).
 */
data class SessionRules(
    val sessionRulesVersion: Int = 5,
    val maxUnitChecksPerSession: Int = 3,
    val unitMinKnownWords: Int = 3,
    val unitKnownWordMinStage: Int = 2,
    val unitMinSentences: Int = 5,
    val unitSettledMinLearningDays: Int = 1,
    val maxNewUnitsPerDay: Int = 1,
    val unitRampUpCount: Int = 10,
    val maxNewUnitsPerSessionRampUp: Int = 2,
    val maxNewUnitsPerDayRampUp: Int = 4,
    val unitIntroAfterExercises: Int = 3,
    val maxContactsNewUnit: Int = 3,
    val estimatedSecondsIntroCard: Int = 60,
    val estimatedSecondsPuzzle: Int = 20,
    // S1: budget and length
    val sessionBudgetsMinutes: List<Int> = listOf(5, 10, 20, 30),
    val estimatedSecondsChoice: Int = 8,
    val estimatedSecondsTyping: Int = 15,
    val plannedReserveShare: Double = 0.15,
    // Learning day, S4.3, S7
    val dayStartHour: Int = 4,
    // S2.2: mixing
    val newWordsSpreadShare: Double = 0.67,
    // S3: overload
    val newWordsBlockedDueShare: Double = 0.8,
    // S4.5: words taken over from AnkiDroid that become due per learning day
    val ankiImportDuePerDay: Int = 20,
    // S4.1: accuracy
    val accuracyWindowAnswers: Int = 100,
    val accuracyMinAnswers: Int = 20,
    val minAnswersBetweenAdjustments: Int = 20,
    val nearMissCountsAsHit: Boolean = true,
    // S4.2: controller
    val accuracyRaiseThreshold: Double = 0.90,
    val accuracyLowerThreshold: Double = 0.80,
    val newWordsPer10MinStart: Int = 5,
    val newWordsPer10MinMin: Int = 0,
    val newWordsPer10MinMax: Int = 10,
    val newWordsAdjustStep: Int = 1,
    // S4.3, S4.4
    val maxNewWordsPerDay: Int = 20,
    val maxKnownAlreadyPerSession: Int = 15,
    // S5: repetitions in the same session
    val relearnGapMin: Int = 3,
    val relearnGapMax: Int = 5,
    val maxRepeatsAfterWrong: Int = 2,
    val maxContactsNewWord: Int = 3,
    val maxRepeatsAfterSynonym: Int = 1,
    // S6
    val backgroundTimeoutMinutes: Int = 10,
    // S2.3: pausing words
    val pauseDurationsDays: List<Int> = listOf(7, 30, 90),
) {
    init {
        require(sessionBudgetsMinutes.isNotEmpty() && sessionBudgetsMinutes.all { it > 0 }) {
            "sessionBudgetsMinutes must contain positive values."
        }
        require(plannedReserveShare in 0.0..<1.0) { "plannedReserveShare must be in [0, 1)." }
        require(dayStartHour in 0..23) { "dayStartHour must be an hour of the day." }
        require(newWordsSpreadShare in 0.0..1.0) { "newWordsSpreadShare must be in [0, 1]." }
        require(accuracyLowerThreshold <= accuracyRaiseThreshold) {
            "accuracyLowerThreshold must not exceed accuracyRaiseThreshold."
        }
        require(newWordsPer10MinStart in newWordsPer10MinMin..newWordsPer10MinMax) {
            "newWordsPer10MinStart must lie between its bounds."
        }
        require(relearnGapMin in 0..relearnGapMax) { "relearnGapMin must be between 0 and relearnGapMax." }
        require(maxContactsNewUnit > 0 && unitIntroAfterExercises >= 0 && unitMinSentences > 0)
        require(maxContactsNewWord >= 1) { "A new word needs at least one contact." }
        require(pauseDurationsDays.isNotEmpty() && pauseDurationsDays.all { it > 0 }) {
            "pauseDurationsDays must contain positive values."
        }
    }

    /** Estimated seconds for one exercise on [stage], feedback included (S1). */
    fun estimatedSeconds(stage: Int): Int =
        if (stage <= LAST_CHOICE_STAGE) estimatedSecondsChoice else estimatedSecondsTyping

    /** Estimated seconds for a new word: all its contacts in the first session, from stage 1 up (S4.3). */
    val estimatedSecondsNewWord: Int
        get() = (1..maxContactsNewWord).sumOf { estimatedSeconds(it) }

    companion object {
        /** Start values from doc-8 S9. */
        val DEFAULT = SessionRules()

        /** Stages 1 and 2 are answered by choosing an option, stages 3 and 4 by typing (doc-4 R2). */
        private const val LAST_CHOICE_STAGE = 2
    }
}
