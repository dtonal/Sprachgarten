package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.lang.api.LanguageModule

/**
 * The offline check of an answer to a reading text (doc-15 T3), before anything is shown or stored.
 * There is no check of grammar or of known words: a reading text is never graded (T3, doc-13 P6.2).
 * Matching the words with the lexicon is up to [ReadingWords], each time the text is opened (T4.3).
 */
class ReadingTextChecker(
    private val language: LanguageModule,
    private val reading: ReadingRules = ReadingRules.DEFAULT,
    rules: AiContentRules = AiContentRules.DEFAULT,
) {
    private val schema = AiContentSchema(rules)

    /** Checks [json] in the format of T2.3. */
    fun check(json: String): ReadingTextCheck {
        val answer =
            schema.readingText(json, reading, language.partsOfSpeech)
                ?: return ReadingTextCheck(ReadingCheckOutcome.INVALID)
        when (answer.status) {
            ReadingStatus.NOTHING_FOUND -> return ReadingTextCheck(
                ReadingCheckOutcome.NOTHING_FOUND,
                status = answer.status,
            )

            ReadingStatus.UNSUITABLE -> return ReadingTextCheck(ReadingCheckOutcome.UNSUITABLE, status = answer.status)

            ReadingStatus.OK -> Unit
        }
        val rejections = mutableListOf<ReadingRejection>()
        val paragraphs = paragraphs(answer.paragraphs, rejections)
        if (paragraphs.isEmpty()) {
            return ReadingTextCheck(ReadingCheckOutcome.NO_SENTENCES, null, rejections, answer.status, answer.counts)
        }
        val glossary = glossary(answer.glossary, paragraphs.flatMap { it.sentences }, rejections)
        val text = CheckedReadingText(answer.title, answer.truncated, paragraphs, glossary)
        return ReadingTextCheck(ReadingCheckOutcome.ACCEPTED, text, rejections, answer.status, answer.counts)
    }

    /** Sentences one by one, numbered across paragraphs; a paragraph without sentences is dropped. */
    private fun paragraphs(
        parsed: List<List<AiContentSchema.Parsed<AiContentSchema.ReadingSentenceDraft>>>,
        rejections: MutableList<ReadingRejection>,
    ): List<ReadingParagraph> {
        var number = 0
        return parsed.mapNotNull { paragraph ->
            val sentences =
                paragraph.mapNotNull { sentence ->
                    val current = number++
                    val draft = sentence.value
                    if (draft == null) {
                        rejections += ReadingRejection(ReadingPart.SENTENCE, current, sentence.reason!!)
                        null
                    } else {
                        ReadingSentence(current, draft.text, draft.translation, notes(current, draft, rejections))
                    }
                }
            sentences.takeIf { it.isNotEmpty() }?.let(::ReadingParagraph)
        }
    }

    /** Explanations one by one: their phrase must occur in the sentence. */
    private fun notes(
        sentence: Int,
        draft: AiContentSchema.ReadingSentenceDraft,
        rejections: MutableList<ReadingRejection>,
    ): List<ReadingNote> =
        draft.notes.mapIndexedNotNull { number, note ->
            val reason =
                when {
                    note.value == null -> note.reason!!
                    !occursIn(note.value.phrase, draft.text) -> AiRejectReason.NOT_IN_TEXT
                    else -> null
                }
            if (reason != null) rejections += ReadingRejection(ReadingPart.NOTE, number, reason, sentence)
            note.value.takeIf { reason == null }
        }

    /**
     * Glossary words one by one, as doc-13 P3.1: no duplicate lemma after normalization, and the form
     * must occur in one of the sentences that passed.
     */
    private fun glossary(
        parsed: List<AiContentSchema.Parsed<ReadingGlossaryWord>>,
        sentences: List<ReadingSentence>,
        rejections: MutableList<ReadingRejection>,
    ): List<ReadingGlossaryWord> {
        val seen = mutableSetOf<String>()
        return parsed.mapIndexedNotNull { number, word ->
            val value = word.value
            val reason =
                when {
                    value == null -> word.reason!!
                    sentences.none { occursIn(value.form, it.text) } -> AiRejectReason.NOT_IN_TEXT
                    !seen.add(TextNormalizer.normalize(value.lemma, language, null)) -> AiRejectReason.DUPLICATE
                    else -> null
                }
            if (reason != null) {
                rejections += ReadingRejection(ReadingPart.GLOSSARY_WORD, number, reason)
                null
            } else {
                value!!.copy(number = number, alternatives = alternatives(value))
            }
        }
    }

    /** Alternatives without empty ones, the lemma and duplicates. */
    private fun alternatives(word: ReadingGlossaryWord): List<String> {
        val keys = mutableSetOf(TextNormalizer.normalize(word.lemma, language, null))
        return word.alternatives.filter {
            TextNormalizer.normalize(it, language, null).let { key -> key.isNotEmpty() && keys.add(key) }
        }
    }

    /** [part] occurs in [text] as whole words after doc-4 R6.1 steps 1 to 3. */
    private fun occursIn(
        part: String,
        text: String,
    ): Boolean {
        val key = TextNormalizer.basic(part, language)
        return key.isNotEmpty() && " ${TextNormalizer.basic(text, language)} ".contains(" $key ")
    }
}
