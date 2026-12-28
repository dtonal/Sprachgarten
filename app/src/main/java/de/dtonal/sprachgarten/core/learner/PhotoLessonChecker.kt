package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.comparisonKey

/**
 * The offline check of an answer to a photo (doc-13 P3.1), the match of its words with the lexicon
 * and the own words (P3.2) and the check of its sentences (P6.3). Build it for one lexicon state and
 * learner state, also when a stored lesson is opened again, so the words are matched with the
 * lexicon of then (P3.2).
 *
 * @param index lexicon and own words of the language, as for stories: the active entries, own words
 *   as entries with their `personal:es:…` id
 * @param preferredOwnWords ids of the own words in training or put aside; they go before a lexicon
 *   entry with the same lemma, part of speech and meaning (doc-3 E20)
 */
class PhotoLessonChecker(
    private val index: FormIndex,
    private val catalog: Collection<GrammarUnit>,
    private val learner: AiLearnerState,
    private val preferredOwnWords: Set<String> = emptySet(),
    private val rules: AiContentRules = AiContentRules.DEFAULT,
) {
    private val schema = AiContentSchema(rules)

    /**
     * Checks [json] in the format of P2.3.
     *
     * @param choices the entry the learner picked for an ambiguous word, by [PhotoLessonWord.number],
     *   or the own word taken over from a word not found (P4.3); a pick that no longer fits is ignored
     */
    fun check(
        json: String,
        choices: Map<Int, String> = emptyMap(),
    ): PhotoLessonCheck {
        val answer =
            schema.photoLesson(json, index.language.partsOfSpeech)
                ?: return PhotoLessonCheck(PhotoCheckOutcome.INVALID)
        when (answer.status) {
            PhotoLessonStatus.NOTHING_FOUND -> return PhotoLessonCheck(
                PhotoCheckOutcome.NOTHING_FOUND,
                status = answer.status,
            )

            PhotoLessonStatus.UNSUITABLE -> return PhotoLessonCheck(
                PhotoCheckOutcome.UNSUITABLE,
                status = answer.status,
            )

            PhotoLessonStatus.OK -> Unit
        }
        val rejections = mutableListOf<PhotoRejection>()
        val words = words(answer.words, choices, rejections)
        if (words.isEmpty()) {
            return PhotoLessonCheck(PhotoCheckOutcome.NO_WORDS, null, rejections, answer.status, answer.counts)
        }
        val texts =
            answer.texts.mapIndexedNotNull { number, text ->
                if (text.value == null) rejections += PhotoRejection(PhotoPart.TEXT, number, text.reason!!)
                text.value
            }
        val sentences = sentences(answer.sentences, words, rejections)
        val lesson = CheckedPhotoLesson(answer.scene, words, texts, sentences)
        return PhotoLessonCheck(PhotoCheckOutcome.ACCEPTED, lesson, rejections, answer.status, answer.counts)
    }

    /** P3.1 for words, without duplicates after normalization (doc-4 R6.1), then the match of P3.2. */
    private fun words(
        parsed: List<AiContentSchema.Parsed<PhotoWordDraft>>,
        choices: Map<Int, String>,
        rejections: MutableList<PhotoRejection>,
    ): List<PhotoLessonWord> {
        val seen = mutableSetOf<String>()
        return parsed.mapIndexedNotNull { number, word ->
            val draft = word.value
            when {
                draft == null -> {
                    rejections += PhotoRejection(PhotoPart.WORD, number, word.reason!!)
                    null
                }

                !seen.add(index.normalize(draft.lemma)) -> {
                    rejections += PhotoRejection(PhotoPart.WORD, number, AiRejectReason.DUPLICATE)
                    null
                }

                else -> {
                    val cleaned = draft.copy(alternatives = alternatives(draft))
                    PhotoLessonWord(number, cleaned, match(cleaned, choices[number]))
                }
            }
        }
    }

    /** Alternatives without empty ones, the lemma and duplicates. */
    private fun alternatives(draft: PhotoWordDraft): List<String> {
        val keys = mutableSetOf(index.normalize(draft.lemma))
        return draft.alternatives.filter { index.normalize(it).let { key -> key.isNotEmpty() && keys.add(key) } }
    }

    /**
     * P3.2: the readings of the form on the photo, else the lemma among lemmas and alternatives,
     * each only of the part of speech the service named. Own words in training or put aside go
     * before the same lexicon word, then the German meaning decides.
     */
    private fun match(
        word: PhotoWordDraft,
        choice: String?,
    ): PhotoWordMatch {
        val byForm = word.form?.let { entriesFor(it, word.partOfSpeech, lemmaOnly = false) }.orEmpty()
        val candidates = withoutShadowed(byForm.ifEmpty { entriesFor(word.lemma, word.partOfSpeech, lemmaOnly = true) })
        if (candidates.isEmpty()) return ownWordChoice(word, choice) ?: PhotoWordMatch.NotFound
        if (candidates.size == 1) return PhotoWordMatch.Found(candidates.single().id)
        if (choice != null && candidates.any { it.id == choice }) return PhotoWordMatch.Found(choice)
        val meaning = meaningKeys(word.meaning)
        val fitting = candidates.filter { entry -> entry.meanings.any { meaningKeys(it).any(meaning::contains) } }
        return when (fitting.size) {
            1 -> PhotoWordMatch.Found(fitting.single().id)
            0 -> PhotoWordMatch.Ambiguous(candidates.map { it.id })
            else -> PhotoWordMatch.Ambiguous(fitting.map { it.id })
        }
    }

    /**
     * The own word Person A took over from this word (P4.3), also if its lemma was changed in the
     * form, as long as it exists with the part of speech of the service.
     */
    private fun ownWordChoice(
        word: PhotoWordDraft,
        choice: String?,
    ): PhotoWordMatch? {
        if (choice == null || !choice.startsWith(PERSONAL_PREFIX)) return null
        val entry = index.entries[choice] ?: return null
        return if (entry.kind == EntryKind.WORD &&
            entry.partOfSpeech == word.partOfSpeech
        ) {
            PhotoWordMatch.Found(choice)
        } else {
            null
        }
    }

    /** Words of [text] as one form: active entries of [pos], by frequency. */
    private fun entriesFor(
        text: String,
        pos: PartOfSpeech,
        lemmaOnly: Boolean,
    ): List<LexiconEntry> =
        index
            .readingsFor(index.words(text))
            .filter { !lemmaOnly || it.cell == null }
            .mapNotNull { index.entries[it.entryId] }
            .filter { it.kind == EntryKind.WORD && it.partOfSpeech == pos }
            .distinctBy { it.id }
            .sortedWith(compareBy({ it.rank }, { it.id }))

    /** doc-3 E20: an own word in training or put aside hides the same word of the lexicon. */
    private fun withoutShadowed(candidates: List<LexiconEntry>): List<LexiconEntry> {
        val preferred = candidates.filter { it.id in preferredOwnWords }
        return candidates.filter { candidate ->
            candidate in preferred || preferred.none { sameWord(it, candidate) }
        }
    }

    private fun sameWord(
        own: LexiconEntry,
        other: LexiconEntry,
    ): Boolean {
        val meaning = meaningKeys(own.mainMeaning)
        return index.normalize(own.lemma) == index.normalize(other.lemma) &&
            own.partOfSpeech == other.partOfSpeech &&
            other.meanings.any { meaningKeys(it).any(meaning::contains) }
    }

    /** Sentences after P6.3: at most one per word, no duplicates, each checked on its own. */
    private fun sentences(
        parsed: List<AiContentSchema.Parsed<PhotoSentenceDraft>>,
        words: List<PhotoLessonWord>,
        rejections: MutableList<PhotoRejection>,
    ): List<CheckedPhotoSentence> {
        val byLemma = words.associateBy { index.normalize(it.draft.lemma) }
        val missing = words.filter { it.match == PhotoWordMatch.NotFound }.map { it.aiEntry() }
        val lessonIndex = index.plus(missing)
        // P6.3: the words of the lesson count as known, they are practised before the sentence.
        val lessonIds = words.flatMap(::targetIds)
        val known = learner.copy(knownEntries = learner.knownEntries + lessonIds)
        val checker = AiContentChecker(lessonIndex, catalog, known, rules)
        val accepted = mutableListOf<CheckedPhotoSentence>()
        val seen = mutableSetOf<String>()
        parsed.forEachIndexed { number, sentence ->
            val draft = sentence.value
            val word = draft?.let { byLemma[index.normalize(it.target)] }
            val reason =
                when {
                    draft == null -> sentence.reason!!
                    word == null -> AiRejectReason.UNKNOWN_TARGET
                    accepted.any { it.word == word.number } -> AiRejectReason.NO_ROOM
                    else -> null
                }
            if (reason != null) {
                rejections += PhotoRejection(PhotoPart.SENTENCE, number, reason)
                return@forEachIndexed
            }
            val result = check(checker, draft!!, word!!)
            when {
                result.outcome != RecheckOutcome.SHOW -> {
                    rejections += PhotoRejection(PhotoPart.SENTENCE, number, result.reason!!)
                }

                !seen.add(sentenceKey(draft.text)) -> {
                    rejections += PhotoRejection(PhotoPart.SENTENCE, number, AiRejectReason.DUPLICATE)
                }

                else -> {
                    val checked = result.sentence!!.sentence
                    accepted +=
                        CheckedPhotoSentence(
                            word = word.number,
                            sentence =
                                ExampleSentence(
                                    checked.text,
                                    checked.translation,
                                    checked.otherForms,
                                    checked.units,
                                ),
                            fromPhoto = draft.fromPhoto,
                            cell = result.sentence.cell,
                        )
                }
            }
        }
        return accepted
    }

    /**
     * doc-12 I7.3 and I7.4 with the target of the word: for a found word its entry, for an
     * ambiguous one the first entry it fits, for a missing word the entry from the service with only
     * lemma and alternatives (P6.3).
     */
    private fun check(
        checker: AiContentChecker,
        draft: PhotoSentenceDraft,
        word: PhotoLessonWord,
    ): Recheck {
        val results =
            targetIds(word).asSequence().map { id ->
                checker.recheck(
                    GapSentenceDraft(
                        target = AiTarget(AiTargetKind.ENTRY, id),
                        text = draft.text,
                        translation = draft.translation,
                        otherForms = draft.otherForms,
                        units = draft.units,
                        names = draft.names,
                    ),
                )
            }
        return results.firstOrNull { it.outcome == RecheckOutcome.SHOW } ?: results.first()
    }

    private fun targetIds(word: PhotoLessonWord): List<String> =
        when (val match = word.match) {
            is PhotoWordMatch.Found -> listOf(match.entryId)
            is PhotoWordMatch.Ambiguous -> match.entryIds
            PhotoWordMatch.NotFound -> listOf(photoEntryId(word.number))
        }

    private fun sentenceKey(text: String): String =
        TextNormalizer.basic(text.replace("[[", "").replace("]]", ""), index.language)

    private companion object {
        const val PERSONAL_PREFIX = "personal:"
        val GERMAN_ARTICLE = Regex("""^(der|die|das) """)

        /** A German meaning and its parts split at commas, lowercase and without a leading article. */
        fun meaningKeys(meaning: String): Set<String> =
            (listOf(meaning) + meaning.split(','))
                .map { it.comparisonKey().replace(GERMAN_ARTICLE, "") }
                .filter { it.isNotEmpty() }
                .toSet()
    }
}

/** Id of a photo word the lexicon lacks, only inside its lesson (doc-13 P4.1); never stored. */
internal fun photoEntryId(number: Int): String = "photo:$number"

/**
 * The word as the service describes it, as an entry: for a word that is not found, or ambiguous
 * without a pick. Accepted answers are lemma and alternatives (doc-13 P4.1, P7.1).
 */
internal fun PhotoLessonWord.aiEntry(): LexiconEntry =
    LexiconEntry(
        id = photoEntryId(number),
        kind = EntryKind.WORD,
        lemma = draft.lemma,
        partOfSpeech = draft.partOfSpeech,
        rank = 0,
        genders = listOfNotNull(draft.gender),
        meanings = listOf(draft.meaning),
        alternatives = draft.alternatives,
    )
