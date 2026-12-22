package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.Marking

/** What a gap sentence practises: a lexicon entry or a grammar unit (doc-12 I2.1, I6 `target`). */
enum class AiTargetKind(
    val json: String,
) {
    ENTRY("entry"),
    UNIT("unit"),
}

/** Target of a gap sentence: entry id or unit id (doc-12 I6). */
data class AiTarget(
    val kind: AiTargetKind,
    val id: String,
)

/**
 * A gap sentence as the service delivered it (doc-12 I6), after the JSON was read. Also the form in
 * which a checked sentence is stored and checked again before it is shown (I7.6).
 *
 * @property text sentence with exactly one marking `[[…]]` (doc-7 F6)
 * @property otherForms further forms that fit the gap and count as correct
 * @property contrastForm contrast ladder only: the wrong counterpart of the marked form
 * @property units grammar units the sentence presupposes (doc-11 G11.1)
 * @property names proper names in the sentence; they are no words (I7.2)
 */
data class GapSentenceDraft(
    val target: AiTarget,
    val text: String,
    val translation: String,
    val otherForms: List<String> = emptyList(),
    val contrastForm: String? = null,
    val units: Set<String> = emptySet(),
    val names: List<String> = emptyList(),
)

/**
 * A gap sentence that passed the checks of doc-12 I7.1 to I7.4, ready to be stored.
 *
 * @property sentence the sentence with the fields the check changed: [GapSentenceDraft.otherForms]
 *   only with forms of the same entry, for a form or agreement unit only with cells of that unit
 *   (doc-12 I7.7), [GapSentenceDraft.contrastForm] only on the contrast ladder,
 *   [GapSentenceDraft.units] together with the units of the cells recognized unambiguously (I7.3
 *   point 5)
 * @property entryId the word of the marked form, for the hint; null if several words fit
 * @property cell the cell of the marked form; null for a lemma or if several cells fit
 */
data class CheckedGapSentence(
    val sentence: GapSentenceDraft,
    val entryId: String?,
    val cell: String?,
) {
    /** Answers that count as correct: the marked form and the further fitting forms (I2.2). */
    val acceptedForms: List<String>
        get() = listOf(requireNotNull(Marking.find(sentence.text)).form) + sentence.otherForms
}

/** One sentence of a story with its German translation (doc-12 I3.3). */
data class StorySentence(
    val text: String,
    val translation: String,
)

/** Explanation of a word of a story that is not known (doc-12 I3.3, I7.3). */
data class GlossaryEntry(
    val form: String,
    val lemma: String,
    val meaning: String,
)

/** Comprehension question in German with its options (doc-12 I3.4); [correct] indexes [options]. */
data class StoryQuestion(
    val question: String,
    val options: List<String>,
    val correct: Int,
)

/**
 * A mini story that passed the checks of doc-12 I7.
 *
 * @property units the units of the answer together with those of the cells recognized unambiguously
 * @property targetWordsUsed ids of the target words that occur in a known form (I7.5)
 */
data class CheckedStory(
    val title: String,
    val sentences: List<StorySentence>,
    val units: Set<String>,
    val names: List<String>,
    val glossary: List<GlossaryEntry>,
    val questions: List<StoryQuestion>,
    val targetWordsUsed: Set<String>,
)

/**
 * A rejected content with its reason (doc-12 I11.3).
 *
 * @property target the target of a gap sentence, if known
 * @property text the rejected sentence, if there is one
 */
data class AiRejection(
    val reason: AiRejectReason,
    val target: AiTarget? = null,
    val text: String? = null,
)

/**
 * Result of checking an answer with gap sentences: the sentences to store and one rejection per
 * rejected sentence, or a single rejection if the answer as a whole did not fit (I7.1).
 */
data class GapSentencesCheck(
    val accepted: List<CheckedGapSentence>,
    val rejections: List<AiRejection>,
)

/** Result of checking a story: the story or why it was rejected (doc-12 I7). */
data class StoryCheck(
    val story: CheckedStory?,
    val rejections: List<AiRejection>,
)

/** What to do with a stored gap sentence before showing it (doc-12 I7.6). */
enum class RecheckOutcome {
    /** Passed again; show [Recheck.sentence]. */
    SHOW,

    /** A word is not known any more or a word of the target dropped below its stage: keep, skip now. */
    SKIP,

    /** The lexicon changed: entry or unit missing, form or cell different. Delete it from the pool. */
    DELETE,
}

/**
 * Result of the check before showing a stored gap sentence (doc-12 I7.6).
 *
 * @property sentence the checked sentence for [RecheckOutcome.SHOW], with the forms the check allows
 *   now; null otherwise
 * @property reason why it is skipped or deleted
 */
data class Recheck(
    val outcome: RecheckOutcome,
    val sentence: CheckedGapSentence? = null,
    val reason: AiRejectReason? = null,
)
