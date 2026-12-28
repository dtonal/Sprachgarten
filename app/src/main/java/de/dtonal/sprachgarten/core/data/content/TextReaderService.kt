package de.dtonal.sprachgarten.core.data.content

import de.dtonal.sprachgarten.core.data.learner.AiReport
import de.dtonal.sprachgarten.core.data.learner.AiReportKind
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.data.learner.EntryHoldRepository
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.ReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.TextReadingAction
import de.dtonal.sprachgarten.core.data.learner.TextReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.learner.AiContentRules
import de.dtonal.sprachgarten.core.learner.AiLearnerState
import de.dtonal.sprachgarten.core.learner.FormIndex
import de.dtonal.sprachgarten.core.learner.PhotoLessonReview
import de.dtonal.sprachgarten.core.learner.ReadingDisplay
import de.dtonal.sprachgarten.core.learner.ReadingEntryState
import de.dtonal.sprachgarten.core.learner.ReadingGlossaryWord
import de.dtonal.sprachgarten.core.learner.ReadingRules
import de.dtonal.sprachgarten.core.learner.ReadingSentence
import de.dtonal.sprachgarten.core.learner.ReadingSuggestions
import de.dtonal.sprachgarten.core.learner.ReadingTextChecker
import de.dtonal.sprachgarten.core.learner.ReadingTextWords
import de.dtonal.sprachgarten.core.learner.ReadingWordAction
import de.dtonal.sprachgarten.core.learner.ReadingWordCard
import de.dtonal.sprachgarten.core.learner.ReadingWordTarget
import de.dtonal.sprachgarten.core.learner.ReadingWords
import de.dtonal.sprachgarten.core.learner.WishExample
import de.dtonal.sprachgarten.core.learner.WishFinding
import de.dtonal.sprachgarten.core.learner.WishOrigin
import de.dtonal.sprachgarten.core.learner.trainingEntry
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Clock
import javax.inject.Inject

/**
 * A reading text as the reading view shows it (doc-15 T4, T5): the text of the archive, its words
 * matched with the lexicon and the own words of now, the suggestions of the opening and the state
 * of every entry the text has.
 *
 * @property states the learner's state of each entry of [words]
 */
data class ReadingTextPage(
    val opened: OpenedReadingText,
    val words: ReadingTextWords,
    val suggestions: ReadingSuggestions,
    val states: Map<String, ReadingEntryState>,
) {
    val archived: ArchivedReadingText get() = opened.archived

    /** The card of a word with [target] after T5.2, with what this text reserved and collected. */
    fun card(target: ReadingWordTarget): ReadingWordCard =
        archived.takeovers.card(target, (target as? ReadingWordTarget.Entry)?.let { states[it.entryId] } ?: NO_STATE)

    /** The glossary word with [number], null if it was rejected. */
    fun glossaryWord(number: Int): ReadingGlossaryWord? = opened.text.glossaryWord(number)

    /** Sentence number and word index of the first word in the text with [target], null if none. */
    fun firstWord(target: ReadingWordTarget): Pair<Int, Int>? {
        words.sentences.forEach { sentence ->
            val index = sentence.words.indexOfFirst { it.target == target }
            if (index >= 0) return sentence.sentence to index
        }
        return null
    }

    private companion object {
        val NO_STATE = ReadingEntryState()
    }
}

/**
 * What the form for own words is filled with for a word of a reading text (doc-15 T5.3), without a
 * further request.
 *
 * @property form the normalized form in the text, by which the text refers to the own word
 * @property glossaryNumber the glossary word it comes from, null without data
 * @property partOfSpeech null without a glossary word
 * @property example the sentence with the marked word and its translation; null if the sentence
 *   contains a placeholder
 */
data class ReadingOwnWord(
    val textId: String,
    val form: String,
    val glossaryNumber: Int?,
    val lemma: String,
    val partOfSpeech: PartOfSpeech?,
    val gender: Gender?,
    val meaning: String,
    val example: WishExample?,
)

/**
 * The result of an action of T5.2 or T5.4.
 *
 * @property waiting the length of the waiting list afterwards, shown after "Vormerken" (T5.2)
 */
data class ReadingActionResult(
    val page: ReadingTextPage,
    val waiting: Int,
)

/**
 * The reading view of "Text lesen" without UI (doc-15 T4, T5, T9.2, T9.3): opening a text of the
 * archive with its words matched anew (T4.3), the actions on words with their reservations and
 * findings (T5), the own word taken over (T5.3) and reports (T9.3). Everything runs offline;
 * nothing here changes learning progress (T5.1).
 */
class TextReaderService
    @Inject
    constructor(
        private val texts: TextReadingService,
        private val lexicon: LexiconRepository,
        private val vocabulary: TrainingVocabulary,
        private val entryProgress: LearningProgressRepository,
        private val unitProgress: UnitProgressRepository,
        private val holds: EntryHoldRepository,
        private val wordLists: PhotoWordLists,
        private val archive: ReadingTextArchiveRepository,
        private val textLog: TextReadingLogRepository,
        private val reports: ReadingLogRepository,
        private val languages: LanguageModules,
        private val sessionRules: SessionRules,
        private val rules: ReadingRules,
        private val clock: Clock,
    ) {
        /** Opens text [id] of the archive (T4.3, T8); null if it is gone or no longer passes the check. */
        suspend fun open(
            languageTag: String,
            id: String,
        ): ReadingTextPage? {
            val opened = texts.open(languageTag, id) ?: return null
            return page(languageTag, opened)
        }

        /**
         * The page of [opened] with the words matched again, e.g. after an own word was saved; the
         * archive entry is read again, the opening is not counted again.
         */
        suspend fun reload(
            languageTag: String,
            opened: OpenedReadingText,
        ): ReadingTextPage {
            val archived = archive.text(opened.archived.id) ?: opened.archived
            return page(languageTag, opened.copy(archived = archived))
        }

        /**
         * Action [action] on the word with [target] (T5.2, T5.4); null if the card does not offer it
         * now. Reserves at the end of the waiting list, collects the glossary word with its sentence
         * as example and origin `text`, takes back only what this text did, and logs the action
         * (T9.2). "Als eigenes Wort übernehmen" goes through the form and [ownWordSaved].
         */
        suspend fun act(
            page: ReadingTextPage,
            action: ReadingWordAction,
            target: ReadingWordTarget,
            fromSuggestions: Boolean,
        ): ReadingActionResult? =
            withContext(NonCancellable) {
                if (action == ReadingWordAction.TAKE_OVER_AS_OWN) return@withContext null
                val current = archive.text(page.archived.id) ?: return@withContext null
                val entryId = (target as? ReadingWordTarget.Entry)?.entryId
                val states = page.states + states(listOfNotNull(entryId))
                val state = entryId?.let { states[it] } ?: ReadingEntryState()
                val takeovers = current.takeovers.apply(action, target, state) ?: return@withContext null
                val language = current.language
                when (action) {
                    ReadingWordAction.RESERVE -> {
                        wordLists.reserve(entryId!!)
                    }

                    ReadingWordAction.WITHDRAW_RESERVATION -> {
                        wordLists.cancelReservation(entryId!!)
                    }

                    ReadingWordAction.COLLECT -> {
                        val word = page.glossaryWord((target as ReadingWordTarget.Glossary).number)
                        if (word != null) {
                            wordLists.collect(
                                WishFinding(
                                    language = language,
                                    lemma = word.lemma,
                                    partOfSpeech = word.partOfSpeech,
                                    gender = word.gender,
                                    meaning = word.meaning,
                                    example = page.sentenceOf(target)?.let { WishExample(it.text, it.translation) },
                                    at = clock.instant(),
                                    origin = WishOrigin.TEXT,
                                ),
                            )
                        }
                    }

                    ReadingWordAction.WITHDRAW_FINDING -> {
                        page.glossaryWord((target as ReadingWordTarget.Glossary).number)?.let {
                            wordLists.withdraw(language, it.lemma, it.partOfSpeech)
                        }
                    }

                    ReadingWordAction.TAKE_OVER_AS_OWN -> {
                        Unit
                    }
                }
                archive.updateTakeovers(current.id, takeovers)
                textLog.recordAction(TextReadingAction(current.id, clock.instant(), target, action, fromSuggestions))
                val updated = current.copy(reserved = takeovers.reserved, collected = takeovers.collected)
                val newStates = page.states + states(listOfNotNull(entryId))
                ReadingActionResult(
                    page.copy(opened = page.opened.copy(archived = updated), states = newStates),
                    wordLists.reserved().size,
                )
            }

        /**
         * What the form for own words is filled with for word [word] of sentence [sentence] (T5.3):
         * from the glossary if the word is in it, else only the form.
         */
        fun ownWord(
            page: ReadingTextPage,
            sentence: Int,
            word: Int,
        ): ReadingOwnWord? {
            val words = page.words.sentences.find { it.sentence == sentence } ?: return null
            val tapped = words.words.getOrNull(word) ?: return null
            val glossary =
                (tapped.target as? ReadingWordTarget.Glossary)?.let { page.glossaryWord(it.number) }
            val text = page.opened.text.sentence(sentence)
            val marked = ReadingDisplay.markedExample(words.tokens, word)
            return ReadingOwnWord(
                textId = page.archived.id,
                form = tapped.form,
                glossaryNumber = glossary?.number,
                lemma = glossary?.lemma ?: tapped.form,
                partOfSpeech = glossary?.partOfSpeech,
                gender = glossary?.gender,
                meaning = glossary?.meaning.orEmpty(),
                example = if (marked != null && text != null) WishExample(marked, text.translation) else null,
            )
        }

        /** [ownWord] for glossary word [number] of the suggestions (T5.5), at its first place in the text. */
        fun ownWord(
            page: ReadingTextPage,
            number: Int,
        ): ReadingOwnWord? {
            val glossary = page.glossaryWord(number) ?: return null
            page.firstWord(ReadingWordTarget.Glossary(number))?.let { (sentence, word) ->
                return ownWord(page, sentence, word)
            }
            return ReadingOwnWord(
                textId = page.archived.id,
                form = glossary.form.trim().lowercase(),
                glossaryNumber = number,
                lemma = glossary.lemma,
                partOfSpeech = glossary.partOfSpeech,
                gender = glossary.gender,
                meaning = glossary.meaning,
                example = null,
            )
        }

        /**
         * The own word [personalId] was saved from [word] (T5.3): the text refers to it, a wish of
         * the same word points to it, and the action is logged (T9.2).
         */
        suspend fun ownWordSaved(
            word: ReadingOwnWord,
            personalId: String,
            fromSuggestions: Boolean,
        ) = withContext(NonCancellable) {
            val current = archive.text(word.textId) ?: return@withContext
            archive.markOwnWord(current.id, word.form, personalId)
            // A wish of the same word, from this text or another, points to it (doc-13 P5.5).
            if (word.partOfSpeech != null) {
                wordLists.linkOwnWord(current.language, word.lemma, word.partOfSpeech, personalId)
            }
            textLog.recordAction(
                TextReadingAction(
                    readingTextId = current.id,
                    actedAt = clock.instant(),
                    target = ReadingWordTarget.Entry(personalId),
                    action = ReadingWordAction.TAKE_OVER_AS_OWN,
                    fromSuggestions = fromSuggestions,
                ),
            )
        }

        /**
         * "Melden" on sentence [number] (T9.3): the report holds the sentence with translation and
         * explanations, never the image. The sentence stays with the mark "Gemeldet"; for
         * [AiReportReason.NOTE_WRONG] its explanations go.
         */
        suspend fun reportSentence(
            languageTag: String,
            textId: String,
            number: Int,
            reason: AiReportReason?,
        ) = withContext(NonCancellable) {
            val current = archive.text(textId) ?: return@withContext
            val checked =
                ReadingTextChecker(languages[languageTag], rules, AiContentRules.DEFAULT).check(current.answer).text
            val sentence = checked?.sentence(number) ?: return@withContext
            archive.markSentenceReported(textId, number)
            if (reason == AiReportReason.NOTE_WRONG) {
                sentence.notes.indices
                    .map { ReadingNoteRef(number, it) }
                    .filterNot { it in current.reportedNotes }
                    .forEach { archive.markNoteReported(textId, it) }
            }
            reports.report(
                AiReport(
                    reportedAt = clock.instant(),
                    kind = AiReportKind.READING_SENTENCE,
                    contentId = textId,
                    requestId = current.requestId,
                    content = sentence.json(),
                    targetKind = SENTENCE_TARGET,
                    targetId = number.toString(),
                    reason = reason,
                ),
            )
        }

        /** "Melden" on the text as a whole (T9.3): the report holds the checked answer; the text stays. */
        suspend fun reportText(
            textId: String,
            reason: AiReportReason?,
        ) = withContext(NonCancellable) {
            val current = archive.text(textId) ?: return@withContext
            reports.report(
                AiReport(
                    reportedAt = clock.instant(),
                    kind = AiReportKind.READING_TEXT,
                    contentId = textId,
                    requestId = current.requestId,
                    content = current.answer,
                    reason = reason,
                ),
            )
        }

        /** "Löschen" in the reading view: removes the text at once (T8). */
        suspend fun delete(id: String) = texts.delete(id)

        private suspend fun page(
            languageTag: String,
            opened: OpenedReadingText,
        ): ReadingTextPage {
            val readingWords = readingWords(languageTag)
            val words = readingWords.assign(opened.text)
            val ids = words.words.mapNotNull { (it.target as? ReadingWordTarget.Entry)?.entryId }.distinct()
            val states = states(ids)
            return ReadingTextPage(opened, words, readingWords.suggestions(opened.text, words, states), states)
        }

        /** Lexicon and all own words of the language, matched like stories (T4.2). */
        private suspend fun readingWords(languageTag: String): ReadingWords {
            val language = languageTag.substringBefore('-')
            val module = languages[languageTag]
            val entries = lexicon.entriesByRank(language)
            val ids = entries.mapTo(mutableSetOf()) { it.id }
            val catalog = lexicon.grammarUnits(language)
            val unitIds = catalog.mapTo(mutableSetOf()) { it.id }
            // Own words exist only for Spanish (doc-3 E20).
            val personal = if (language == "es") vocabulary.load().personal else emptyMap()
            val progress = entryProgress.allProgress().filter { it.entryId in ids || it.entryId in personal }
            val learner =
                AiLearnerState.of(
                    progress,
                    unitProgress.allProgress().filter { it.unitId in unitIds },
                    sessionRules.unitKnownWordMinStage,
                )
            // Every own word can be found, known or not; its examples are not needed for the match.
            val own = personal.map { (id, word) -> word.trainingEntry(id, null, catalog, learner.knownEntries) }
            val index =
                FormIndex(entries + own, lexicon.formTables(ids) + personal.mapValues { it.value.forms }, module)
            return ReadingWords(index, catalog, learner, personal.keys, rules)
        }

        /** Status, hold and reservation of [ids] now (T5.2). */
        private suspend fun states(ids: Collection<String>): Map<String, ReadingEntryState> {
            if (ids.isEmpty()) return emptyMap()
            val progress = entryProgress.allProgress().associate { it.entryId to it.status }
            val held = holds.active(clock.instant()).associate { it.entryId to it.kind }
            val reserved = wordLists.reserved().toSet()
            return ids.associateWith { id ->
                val status = progress[id] ?: LearningStatus.UNKNOWN
                ReadingEntryState(status, PhotoLessonReview.mark(status, held[id]), id in reserved)
            }
        }

        /** The sentence a word with [target] stands in first, null if none. */
        private fun ReadingTextPage.sentenceOf(target: ReadingWordTarget): ReadingSentence? =
            firstWord(target)?.let { (sentence, _) -> opened.text.sentence(sentence) }

        private fun ReadingSentence.json(): String =
            buildJsonObject {
                put("number", number)
                put("text", text)
                put("translation", translation)
                put(
                    "notes",
                    buildJsonArray {
                        notes.forEach { note ->
                            add(
                                buildJsonObject {
                                    put("phrase", note.phrase)
                                    put("explanation", note.explanation)
                                },
                            )
                        }
                    },
                )
            }.toString()

        private companion object {
            /** [AiReport.targetKind] of a report on a sentence of a reading text; the target id is its number. */
            const val SENTENCE_TARGET = "reading_sentence"
        }
    }
