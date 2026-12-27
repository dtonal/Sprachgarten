package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech

/** Status of an answer to a photo (doc-13 P2.2). */
enum class PhotoLessonStatus(
    val json: String,
) {
    OK("ok"),

    /** Nothing Spanish to read and nothing useful to name. */
    NOTHING_FOUND("nothing_found"),

    /** The photo shows mainly people, ID cards, screens or private documents (P9.4). */
    UNSUITABLE("unsuitable"),
}

/** Where the service found a photo word: as text on the photo or as a thing in the image (P2.2). */
enum class PhotoWordSource(
    val json: String,
) {
    TEXT("text"),
    IMAGE("image"),
}

/**
 * A photo word as the service delivered it (doc-13 P2.2), after the schema check (P3.1).
 *
 * @property form the form on the photo; null for a thing in the image
 * @property gender only for nouns, null if the service gave none
 * @property meaning German main meaning, for nouns with article
 * @property alternatives further correct Spanish spellings, normalized apart from the lemma
 */
data class PhotoWordDraft(
    val form: String?,
    val lemma: String,
    val partOfSpeech: PartOfSpeech,
    val gender: Gender?,
    val meaning: String,
    val alternatives: List<String>,
    val source: PhotoWordSource,
)

/** A Spanish text from the photo with its German translation; read, never graded (P6.2). */
data class PhotoText(
    val text: String,
    val translation: String,
)

/**
 * A gap sentence of a photo answer (doc-13 P2.2) after the schema check.
 *
 * @property target lemma of the photo word whose form is marked
 * @property fromPhoto the sentence is literally a text from the photo
 */
data class PhotoSentenceDraft(
    val target: String,
    val text: String,
    val translation: String,
    val otherForms: List<String>,
    val units: Set<String>,
    val names: List<String>,
    val fromPhoto: Boolean,
)

/** How the app matched a photo word with the lexicon and the own words (doc-13 P3.2). */
sealed interface PhotoWordMatch {
    /** An active entry of the lexicon or an own word (`personal:es:…`). */
    data class Found(
        val entryId: String,
    ) : PhotoWordMatch

    /** Several entries of the same part of speech fit and the meaning does not decide; the learner picks. */
    data class Ambiguous(
        val entryIds: List<String>,
    ) : PhotoWordMatch

    /** Neither in the lexicon nor among the own words. */
    data object NotFound : PhotoWordMatch
}

/**
 * A photo word that passed the checks, with its match.
 *
 * @property number position of the word in the `words` of the answer, counted from 0; stable as
 *   long as the stored answer is the same, so logs refer to it (P4.1, P10.4)
 */
data class PhotoLessonWord(
    val number: Int,
    val draft: PhotoWordDraft,
    val match: PhotoWordMatch,
) {
    /** The id of the found entry; null if the word is not found or ambiguous. */
    val entryId: String? get() = (match as? PhotoWordMatch.Found)?.entryId
}

/**
 * A gap sentence that passed the check of doc-13 P6.3.
 *
 * @property word [PhotoLessonWord.number] of the photo word of the gap
 * @property sentence the sentence as it is graded: marked form, further forms the check allowed and
 *   the units together with those of the cells recognized unambiguously
 * @property cell the cell of the marked form; null for a lemma or if several cells fit
 */
data class CheckedPhotoSentence(
    val word: Int,
    val sentence: ExampleSentence,
    val fromPhoto: Boolean,
    val cell: String?,
) {
    /** Answers that count as correct: the marked form and the further fitting forms (P7.1). */
    val acceptedForms: List<String> get() = listOf(sentence.form) + sentence.otherForms
}

/**
 * The checked content of a photo answer (doc-13 P3): words in the order of the answer, texts and at
 * most one sentence per word.
 *
 * @property scene short German description of the photo, the title of the lesson
 */
data class CheckedPhotoLesson(
    val scene: String,
    val words: List<PhotoLessonWord>,
    val texts: List<PhotoText>,
    val sentences: List<CheckedPhotoSentence>,
) {
    /** The word with [number]; null if it was rejected. */
    fun word(number: Int): PhotoLessonWord? = words.find { it.number == number }

    /** The sentence of the word with [number], if it has one. */
    fun sentenceOf(number: Int): CheckedPhotoSentence? = sentences.find { it.word == number }
}

/** The part of a photo answer a rejection belongs to (doc-13 P3.1). */
enum class PhotoPart {
    WORD,
    TEXT,
    SENTENCE,
}

/**
 * One word, text or sentence of a photo answer that the check dropped, without its text, for the
 * request log (doc-13 P10.3).
 *
 * @property number position in its list of the answer, counted from 0
 */
data class PhotoRejection(
    val part: PhotoPart,
    val number: Int,
    val reason: AiRejectReason,
)

/** What came of an answer to a photo as a whole (doc-13 P3.1, P8). */
enum class PhotoCheckOutcome {
    /** A lesson with at least one word. */
    ACCEPTED,

    /** The answer as a whole does not fit the schema (I7.1): discard it, retry automatically. */
    INVALID,

    /** The service found nothing to practise; no retry. */
    NOTHING_FOUND,

    /** The service does not evaluate the photo (P9.4); no retry. */
    UNSUITABLE,

    /** The answer fits, but every word failed the check; shown like [NOTHING_FOUND] (P8). */
    NO_WORDS,
}

/**
 * What an answer to a photo delivered before the check, for the request log (doc-13 P10.3). Words
 * count by the `source` they name and sentences by `fromPhoto`, also when they fail the check.
 */
data class PhotoAnswerCounts(
    val words: Int = 0,
    val wordsFromText: Int = 0,
    val wordsFromImage: Int = 0,
    val texts: Int = 0,
    val sentences: Int = 0,
    val sentencesFromPhoto: Int = 0,
)

/**
 * Result of checking an answer to a photo.
 *
 * @property lesson the lesson for [PhotoCheckOutcome.ACCEPTED], null otherwise
 * @property rejections the words, texts and sentences dropped one by one
 * @property status the status of the answer; null for [PhotoCheckOutcome.INVALID]
 * @property counts what the answer delivered; empty for [PhotoCheckOutcome.INVALID]
 */
data class PhotoLessonCheck(
    val outcome: PhotoCheckOutcome,
    val lesson: CheckedPhotoLesson? = null,
    val rejections: List<PhotoRejection> = emptyList(),
    val status: PhotoLessonStatus? = null,
    val counts: PhotoAnswerCounts = PhotoAnswerCounts(),
)
