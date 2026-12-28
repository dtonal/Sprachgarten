package de.dtonal.sprachgarten.core.data.content

import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiImage
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.ai.AiResult
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.ai.NetworkStatus
import de.dtonal.sprachgarten.core.ai.PhotoLessonInput
import de.dtonal.sprachgarten.core.data.learner.AiPhotoRequestDetails
import de.dtonal.sprachgarten.core.data.learner.AiReport
import de.dtonal.sprachgarten.core.data.learner.AiReportKind
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.data.learner.AiRequestLogRepository
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AiRequestOutcome
import de.dtonal.sprachgarten.core.data.learner.AiRequestRecord
import de.dtonal.sprachgarten.core.data.learner.EntryHoldRepository
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.PhotoLessonAnswer
import de.dtonal.sprachgarten.core.data.learner.PhotoLessonLogRepository
import de.dtonal.sprachgarten.core.data.learner.PhotoLessonTake
import de.dtonal.sprachgarten.core.data.learner.PhotoWordDecision
import de.dtonal.sprachgarten.core.data.learner.ReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.learner.AiContentRules
import de.dtonal.sprachgarten.core.learner.AiLearnerState
import de.dtonal.sprachgarten.core.learner.CheckedPhotoLesson
import de.dtonal.sprachgarten.core.learner.FormIndex
import de.dtonal.sprachgarten.core.learner.GlossaryEntry
import de.dtonal.sprachgarten.core.learner.PhotoCheckOutcome
import de.dtonal.sprachgarten.core.learner.PhotoEntryInfo
import de.dtonal.sprachgarten.core.learner.PhotoLessonCheck
import de.dtonal.sprachgarten.core.learner.PhotoLessonChecker
import de.dtonal.sprachgarten.core.learner.PhotoLessonPractice
import de.dtonal.sprachgarten.core.learner.PhotoLessonReview
import de.dtonal.sprachgarten.core.learner.PhotoLessonWord
import de.dtonal.sprachgarten.core.learner.PhotoPreviousTake
import de.dtonal.sprachgarten.core.learner.PhotoSelection
import de.dtonal.sprachgarten.core.learner.PhotoWordGroup
import de.dtonal.sprachgarten.core.learner.PhotoWordMatch
import de.dtonal.sprachgarten.core.learner.StorySentenceWords
import de.dtonal.sprachgarten.core.learner.StoryWords
import de.dtonal.sprachgarten.core.learner.WishExample
import de.dtonal.sprachgarten.core.learner.WishFinding
import de.dtonal.sprachgarten.core.learner.trainingEntry
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.session.AiGenerationRules
import de.dtonal.sprachgarten.core.session.GapSentenceCandidates
import de.dtonal.sprachgarten.core.session.PhotoExerciseKind
import de.dtonal.sprachgarten.core.session.PhotoLessonRules
import de.dtonal.sprachgarten.core.session.PhotoLessonSession
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.lang.api.LanguageModule
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Clock
import java.time.Instant
import javax.inject.Inject

/** Why "Foto aufnehmen" and "Aus der Galerie" are disabled (doc-13 P8). */
enum class PhotoLessonBlock {
    NO_KEY,
    KEY_REJECTED,
    NO_NETWORK,
    DAILY_LIMIT,
}

/** Result of sending a photo (doc-13 P8). */
sealed interface PhotoLessonResult {
    /** The lesson passed the checks and is in the archive, not opened yet; open it with [PhotoLessonService.open]. */
    data class Ready(
        val lesson: ArchivedPhotoLesson,
    ) : PhotoLessonResult

    /** No request could be sent: no key, rejected key or daily limit. */
    data class Blocked(
        val block: PhotoLessonBlock,
    ) : PhotoLessonResult

    /** `nothing_found`: nothing to practise on the photo; no retry. */
    data object NothingFound : PhotoLessonResult

    /** `unsuitable`: the service does not evaluate the photo (P9.4); no retry. */
    data object Unsuitable : PhotoLessonResult

    /** Every word failed the check; shown like [NothingFound]. */
    data object NoWords : PhotoLessonResult

    /** Every attempt was no valid JSON or did not fit the schema; "Nochmal versuchen". */
    data object InvalidAnswer : PhotoLessonResult

    /**
     * The service did not answer: [AiError.NO_NETWORK], [AiError.TIMEOUT], [AiError.RATE_LIMITED]
     * or [AiError.SERVICE_ERROR]; "Nochmal versuchen" with the same photo.
     */
    data class Failed(
        val error: AiError,
    ) : PhotoLessonResult
}

/**
 * A lesson of the archive as it is shown now: matched with the current lexicon and own words.
 *
 * @property lesson the checked content; words in the order of the answer
 * @property review the result to check before practising (P1 step 6), with the current learning
 *   state of the entries and the latest taking over
 * @property texts the texts of the photo split into words to tap (P6.2), in the order of [lesson]
 */
data class OpenedPhotoLesson(
    val archived: ArchivedPhotoLesson,
    val lesson: CheckedPhotoLesson,
    val review: PhotoLessonReview = PhotoLessonReview(lesson, emptyMap(), null),
    val texts: List<StorySentenceWords> = emptyList(),
) {
    /** The ticks shown when the result opens: from the archive and the latest taking over. */
    fun initialSelection(): PhotoSelection = review.initialSelection(archived.excluded, archived.choices)
}

/**
 * A practice of a photo lesson (doc-13 P7), started from "Übungen starten".
 *
 * @property session the exercises of the words practised, without deselected and reported ones
 */
class PhotoPractice(
    val archived: ArchivedPhotoLesson,
    val session: PhotoLessonSession,
)

/** The line at the end of a practice (doc-13 P1 step 8), without points. */
data class PhotoPracticeSummary(
    val practised: Int,
    val reserved: Int,
    val collected: Int,
)

/**
 * The way from a prepared photo to a stored photo lesson, without UI (doc-13 P1 steps 4 and 5, P2,
 * P3, P8, P11). The photo goes with the known lemmas and unlocked units through [AiService], so key,
 * daily limit and the time limit of the request apply (doc-3 E16). The answer is checked and matched
 * offline (P3.1, P3.2); a lesson that passes lands in the archive as text, never with the photo
 * (P9.2). Every request is logged with the counts and reasons of P10.3, without text from the photo.
 * Lessons change no learning progress (P3.3).
 */
class PhotoLessonService
    @Inject
    constructor(
        private val ai: AiService,
        private val network: NetworkStatus,
        private val prompts: AiPrompts,
        private val lexicon: LexiconRepository,
        private val vocabulary: TrainingVocabulary,
        private val entryProgress: LearningProgressRepository,
        private val unitProgress: UnitProgressRepository,
        private val archive: PhotoLessonArchiveRepository,
        private val requestLog: AiRequestLogRepository,
        private val lessonLog: PhotoLessonLogRepository,
        private val holds: EntryHoldRepository,
        private val wordLists: PhotoWordLists,
        private val reports: ReadingLogRepository,
        private val languages: LanguageModules,
        private val sessionRules: SessionRules,
        private val rules: PhotoLessonRules,
        private val clock: Clock,
    ) {
        private val contentRules = AiContentRules.DEFAULT
        private val generationRules = AiGenerationRules.DEFAULT

        /** Why no photo can be sent now (P8), or null; asks the system for the network each time. */
        suspend fun block(): PhotoLessonBlock? {
            ai.refreshStatus()
            return when {
                ai.keyState == ApiKeyState.MISSING -> PhotoLessonBlock.NO_KEY
                ai.keyState == ApiKeyState.REJECTED -> PhotoLessonBlock.KEY_REJECTED
                ai.status.value?.limitReached == true -> PhotoLessonBlock.DAILY_LIMIT
                !network.isOnline() -> PhotoLessonBlock.NO_NETWORK
                else -> null
            }
        }

        /** The lessons of the language with tag [languageTag], opened last first (P11). */
        suspend fun lessons(languageTag: String): List<ArchivedPhotoLesson> = archive.latest(languageTag.language())

        /**
         * Sends [image], prepared after P9.1, checks the answer and stores a lesson that passes. One
         * automatic retry after an answer that is no valid JSON or does not fit the schema
         * (`photoAutoRetries`); each request sent counts against the daily limit.
         *
         * Runs to the end even if the caller stops waiting (P1 step 5): the request is paid for and
         * logged, and a lesson that passes lands in the archive unopened.
         */
        suspend fun send(
            languageTag: String,
            image: AiImage,
        ): PhotoLessonResult = withContext(NonCancellable) { sendToEnd(languageTag, image) }

        private suspend fun sendToEnd(
            languageTag: String,
            image: AiImage,
        ): PhotoLessonResult {
            block()?.let { return PhotoLessonResult.Blocked(it) }
            val snapshot = snapshot(languageTag)
            val input =
                PhotoLessonInput(
                    languageTag = languageTag,
                    maxWords = contentRules.photoMaxWords,
                    maxTexts = contentRules.photoMaxTexts,
                    maxSentences = contentRules.photoMaxSentences,
                    knownWords = GapSentenceCandidates.vocabulary(emptyList(), snapshot.knownLemmas, generationRules),
                    unlockedUnits = unlockedUnitInputs(snapshot.catalog, snapshot.learner, snapshot.module, lexicon),
                )
            val request = prompts.photoLesson(input, image)
            val checker = snapshot.checker()
            repeat(rules.photoAutoRetries + 1) { attempt ->
                val record =
                    AiRequestRecord(
                        requestedAt = clock.instant(),
                        kind = AiRequestKind.PHOTO_LESSON,
                        occasion = if (attempt == 0) AiRequestOccasion.ON_DEMAND else AiRequestOccasion.AUTO_RETRY,
                        language = snapshot.language,
                        model = null,
                        effort = null,
                        promptVersion = AiPrompts.PROMPT_VERSION,
                        formatVersion = contentRules.aiFormatVersion,
                        inputTokens = null,
                        outputTokens = null,
                        durationMillis = null,
                        outcome = AiRequestOutcome.SUCCESS,
                        delivered = 0,
                        accepted = 0,
                        photo = AiPhotoRequestDetails(status = null),
                    )
                when (val result = ai.send(request)) {
                    is AiResult.Failure -> {
                        // No key or the daily limit: nothing was sent, so nothing is logged.
                        val outcome =
                            AiRequestOutcome.of(result.error)
                                ?: return PhotoLessonResult.Blocked(block() ?: PhotoLessonBlock.NO_KEY)
                        requestLog.record(record.copy(outcome = outcome))
                        when (result.error) {
                            AiError.KEY_REJECTED -> return PhotoLessonResult.Blocked(PhotoLessonBlock.KEY_REJECTED)

                            // An answer without usable text counts like one that does not fit the schema (P8).
                            AiError.INVALID_RESPONSE -> Unit

                            else -> return PhotoLessonResult.Failed(result.error)
                        }
                    }

                    is AiResult.Success -> {
                        val response = result.response
                        val check = checker.check(response.text)
                        val logged =
                            requestLog.record(
                                record.copy(
                                    model = response.model,
                                    effort = response.effort,
                                    inputTokens = response.inputTokens,
                                    outputTokens = response.outputTokens,
                                    durationMillis = response.durationMillis,
                                    outcome =
                                        if (check.outcome == PhotoCheckOutcome.INVALID) {
                                            AiRequestOutcome.INVALID_FORMAT
                                        } else {
                                            AiRequestOutcome.SUCCESS
                                        },
                                    delivered = check.counts.words,
                                    accepted = check.lesson?.words?.size ?: 0,
                                    photo = details(check),
                                ),
                            )
                        when (check.outcome) {
                            PhotoCheckOutcome.INVALID -> {
                                Unit
                            }

                            PhotoCheckOutcome.NOTHING_FOUND -> {
                                return PhotoLessonResult.NothingFound
                            }

                            PhotoCheckOutcome.UNSUITABLE -> {
                                return PhotoLessonResult.Unsuitable
                            }

                            PhotoCheckOutcome.NO_WORDS -> {
                                return PhotoLessonResult.NoWords
                            }

                            PhotoCheckOutcome.ACCEPTED -> {
                                val lesson = check.lesson!!
                                return PhotoLessonResult.Ready(
                                    archive.add(
                                        snapshot.language,
                                        lesson.scene,
                                        response.text,
                                        logged.id,
                                        clock.instant(),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
            return PhotoLessonResult.InvalidAnswer
        }

        /**
         * Opens a lesson of the archive, also without network: it moves to the top (P11) and its words
         * are matched with the current lexicon and own words, so an entry added meanwhile is found
         * (P3.2). Null if the lesson is gone. A lesson that no longer passes the check is removed
         * from the archive, so the list does not offer it again.
         */
        suspend fun open(
            languageTag: String,
            id: String,
        ): OpenedPhotoLesson? {
            val archived = archive.lesson(id)?.takeIf { it.language == languageTag.language() } ?: return null
            val snapshot = snapshot(languageTag)
            val lesson = snapshot.lesson(archived)
            if (lesson == null) {
                archive.delete(id)
                return null
            }
            archive.markOpened(id, clock.instant())
            val opened = archive.lesson(id) ?: return null
            return OpenedPhotoLesson(
                archived = opened,
                lesson = lesson,
                review =
                    PhotoLessonReview(
                        lesson = lesson,
                        entries = snapshot.entryInfos(lesson, holds.active(clock.instant())),
                        previous = lessonLog.latestTake(id)?.previous(),
                        ownWords = opened.ownWords,
                    ),
                texts = snapshot.texts(lesson),
            )
        }

        /**
         * Takes over the result with [selection] ("Übungen starten", "Später üben" or catching up in
         * the list, P1 step 6, P7.3): stores the ticks with the lesson, reserves the ticked words in
         * the order of the lesson behind the reservations there are (P3.3), collects the ticked words
         * not in the lexicon with the sentence of the lesson as example (P4.2) and logs the decisions
         * (P10.4). Changes no learning progress. Runs to the end even if the caller stops waiting.
         */
        suspend fun take(
            opened: OpenedPhotoLesson,
            selection: PhotoSelection,
        ) = withContext(NonCancellable) {
            val review = opened.review
            val lesson = opened.lesson
            val excluded =
                lesson.words
                    .map { it.number }
                    .filterNot { it in selection.practised }
                    .toSet()
            // Read again: an own word saved while the result was open must keep its id (P4.3).
            val current = archive.lesson(opened.archived.id) ?: opened.archived
            val ownWords = current.ownWords
            val choices = selection.choices + current.choices.filterKeys { it in ownWords }
            archive.updateSelection(opened.archived.id, choices, excluded)
            val reserved = review.toReserve(selection)
            reserved.forEach { wordLists.reserve(it) }
            // Only what this lesson reserved is taken back after a report (P7.4).
            val reservedNumbers = mutableSetOf<Int>()
            lesson.words.forEach { word ->
                val entryId = review.entryOf(word, selection)?.entryId
                if (entryId in reserved) reservedNumbers += word.number
            }
            if (reservedNumbers.isNotEmpty()) archive.markReserved(opened.archived.id, reservedNumbers)
            val collected = review.toCollect(selection)
            val now = clock.instant()
            collected.forEach { word ->
                wordLists.collect(word.finding(opened.archived.language, lesson, now))
                // Taken over as an own word before it was collected: the new wish points to it (P4.2).
                val ownId = choices[word.number]?.takeIf { word.number in ownWords }
                if (ownId != null) {
                    wordLists.linkOwnWord(opened.archived.language, word.draft.lemma, word.draft.partOfSpeech, ownId)
                }
            }
            val collectedNumbers = collected.mapTo(mutableSetOf()) { it.number }
            lessonLog.recordTake(
                PhotoLessonTake(
                    lessonId = opened.archived.id,
                    requestId = opened.archived.requestId,
                    takenAt = now,
                    words =
                        lesson.words.map { word ->
                            val entry = review.entryOf(word, selection)
                            PhotoWordDecision(
                                number = word.number,
                                entryId = entry?.entryId,
                                practised = word.number in selection.practised,
                                reserved = entry != null && (entry.reserved || entry.entryId in reserved),
                                known = review.group(word, selection) == PhotoWordGroup.KNOWN,
                                collected = word.number in collectedNumbers || review.alreadyCollected(word.number),
                                ownWord = word.number in ownWords,
                            )
                        },
                ),
            )
        }

        /**
         * Word [number] of lesson [lessonId] was saved as the own word [personalId] (P4.3): the
         * lesson refers to it from now on, and a wish of the same word points to it (P4.2).
         */
        suspend fun linkOwnWord(
            languageTag: String,
            lessonId: String,
            number: Int,
            personalId: String,
        ) = withContext(NonCancellable) {
            val archived = archive.lesson(lessonId) ?: return@withContext
            archive.markOwnWord(lessonId, number, personalId)
            val draft =
                snapshot(
                    languageTag,
                ).checker().check(archived.answer, archived.choices).lesson?.word(number)?.draft
            if (draft != null) wordLists.linkOwnWord(archived.language, draft.lemma, draft.partOfSpeech, personalId)
        }

        /**
         * The practice of lesson [id] (P7): its words matched again, without deselected and reported
         * ones, offline from the archive (P7.3, P8). Null if the lesson is gone; a lesson that no
         * longer passes the check is removed like in [open].
         */
        suspend fun practice(
            languageTag: String,
            id: String,
        ): PhotoPractice? {
            val archived = archive.lesson(id)?.takeIf { it.language == languageTag.language() } ?: return null
            val snapshot = snapshot(languageTag)
            val lesson = snapshot.lesson(archived)
            if (lesson == null) {
                archive.delete(id)
                return null
            }
            val words = lesson.words.map { it.number }.filterNot { it in archived.excluded }
            val practice = PhotoLessonPractice(lesson, snapshot.index)
            return PhotoPractice(archived, PhotoLessonSession(practice, snapshot.module, words, rules))
        }

        /**
         * Logs one answer of a practice apart from the training (P10.4): no learning progress, no
         * entry in the answer log of the training, no change to the planning of sessions.
         */
        suspend fun recordAnswer(
            practice: PhotoPractice,
            number: Int,
            kind: PhotoExerciseKind,
            result: AnswerResult,
            responseMillis: Long,
        ) = withContext(NonCancellable) {
            val practising = practice.session.practice
            lessonLog.recordAnswer(
                PhotoLessonAnswer(
                    lessonId = practice.archived.id,
                    number = number,
                    entryId = practising.entry(number).id.takeUnless { practising.isExplainedByAi(number) },
                    kind = kind,
                    result = result,
                    responseMillis = responseMillis.coerceAtLeast(0),
                    answeredAt = clock.instant(),
                ),
            )
        }

        /**
         * The line at the end (P1 step 8): words practised, and of the words still in the lesson
         * those on the waiting list and on the collection list after the latest taking over.
         */
        suspend fun summary(
            lessonId: String,
            practised: Int,
        ): PhotoPracticeSummary {
            // A lesson removed after its last word was reported took everything back.
            val reported = archive.lesson(lessonId)?.reportedWords ?: return PhotoPracticeSummary(practised, 0, 0)
            val words =
                lessonLog
                    .latestTake(lessonId)
                    ?.words
                    .orEmpty()
                    .filter { it.number !in reported }
            return PhotoPracticeSummary(practised, words.count { it.reserved }, words.count { it.collected })
        }

        /**
         * "Melden" on word [number] (P7.4): the word goes with its sentence from the lesson, its
         * finding leaves the collection list and a reservation of this lesson is taken back if the
         * word has no learning progress yet. The report is stored without photo. A lesson without
         * words left is removed.
         */
        suspend fun reportWord(
            languageTag: String,
            lessonId: String,
            number: Int,
            reason: AiReportReason?,
        ) = withContext(NonCancellable) {
            val archived = archive.lesson(lessonId) ?: return@withContext
            val lesson = snapshot(languageTag).lesson(archived) ?: return@withContext
            val word = lesson.word(number) ?: return@withContext
            // Remove from the disposable cache first, so a failed report never leaves the word in.
            archive.markWordReported(lessonId, number)
            if (lesson.words.size == 1) archive.delete(lessonId)
            takeBack(archived, word)
            report(archived, AiReportKind.PHOTO_WORD, wordReport(lesson, word, withSentence = true), number, reason)
        }

        /** "Melden" on the sentence of word [number] (P7.4): the sentence alone goes from the lesson. */
        suspend fun reportSentence(
            languageTag: String,
            lessonId: String,
            number: Int,
            reason: AiReportReason?,
        ) = withContext(NonCancellable) {
            val archived = archive.lesson(lessonId) ?: return@withContext
            val lesson = snapshot(languageTag).lesson(archived) ?: return@withContext
            val word = lesson.word(number)?.takeIf { lesson.sentenceOf(number) != null } ?: return@withContext
            archive.markSentenceReported(lessonId, number)
            report(archived, AiReportKind.PHOTO_SENTENCE, wordReport(lesson, word, withSentence = true), number, reason)
        }

        /**
         * "Lektion melden" in the list (P7.4): the lesson is deleted, with the same consequences for
         * its words as a report of each; one report holds the whole answer, without photo.
         */
        suspend fun reportLesson(
            languageTag: String,
            lessonId: String,
            reason: AiReportReason?,
        ) = withContext(NonCancellable) {
            val archived = archive.lesson(lessonId) ?: return@withContext
            val lesson = snapshot(languageTag).lesson(archived)
            archive.delete(lessonId)
            lesson?.words?.forEach { takeBack(archived, it) }
            report(archived, AiReportKind.PHOTO_LESSON, archived.answer, null, reason)
        }

        /** Takes back what the lesson did with [word]: its finding and its reservation (P7.4). */
        private suspend fun takeBack(
            archived: ArchivedPhotoLesson,
            word: PhotoLessonWord,
        ) {
            val decision = lessonLog.latestTake(archived.id)?.words?.find { it.number == word.number }
            if (decision?.collected == true) {
                wordLists.withdraw(archived.language, word.draft.lemma, word.draft.partOfSpeech)
            }
            val entryId = word.entryId ?: return
            if (word.number in archived.reserved && entryProgress.progress(entryId) == null) {
                wordLists.cancelReservation(entryId)
            }
        }

        private suspend fun report(
            archived: ArchivedPhotoLesson,
            kind: AiReportKind,
            content: String,
            number: Int?,
            reason: AiReportReason?,
        ) {
            reports.report(
                AiReport(
                    reportedAt = clock.instant(),
                    kind = kind,
                    contentId = archived.id,
                    requestId = archived.requestId,
                    content = content,
                    targetKind = number?.let { PHOTO_WORD_TARGET },
                    targetId = number?.toString(),
                    reason = reason,
                ),
            )
        }

        /** Word [word] of [lesson] as JSON for a report, with its sentence if [withSentence]; no photo. */
        private fun wordReport(
            lesson: CheckedPhotoLesson,
            word: PhotoLessonWord,
            withSentence: Boolean,
        ): String {
            val draft = word.draft
            val sentence = lesson.sentenceOf(word.number)?.sentence?.takeIf { withSentence }
            return buildJsonObject {
                put("scene", lesson.scene)
                put(
                    "word",
                    buildJsonObject {
                        put("number", word.number)
                        put("form", draft.form?.let(::JsonPrimitive) ?: JsonNull)
                        put("lemma", draft.lemma)
                        put("partOfSpeech", draft.partOfSpeech.name.lowercase())
                        put(
                            "gender",
                            draft.gender
                                ?.name
                                ?.lowercase()
                                ?.let(::JsonPrimitive) ?: JsonNull,
                        )
                        put("meaning", draft.meaning)
                        put("alternatives", JsonArray(draft.alternatives.map(::JsonPrimitive)))
                        put("source", draft.source.json)
                        put("entryId", word.entryId?.let(::JsonPrimitive) ?: JsonNull)
                    },
                )
                put(
                    "sentence",
                    sentence?.let {
                        buildJsonObject {
                            put("text", it.text)
                            put("translation", it.translation)
                        }
                    } ?: JsonNull,
                )
            }.toString()
        }

        private fun PhotoLessonTake.previous() =
            PhotoPreviousTake(
                practised = words.filter { it.practised }.mapTo(mutableSetOf()) { it.number },
                reserved = words.filter { it.reserved }.mapTo(mutableSetOf()) { it.number },
                collected = words.filter { it.collected }.mapTo(mutableSetOf()) { it.number },
            )

        /** A word not in the lexicon as a finding for the collection list, with the sentence of the lesson (P4.2). */
        private fun PhotoLessonWord.finding(
            language: String,
            lesson: CheckedPhotoLesson,
            at: Instant,
        ) = WishFinding(
            language = language,
            lemma = draft.lemma,
            partOfSpeech = draft.partOfSpeech,
            gender = draft.gender,
            meaning = draft.meaning,
            example = lesson.sentenceOf(number)?.sentence?.let { WishExample(it.text, it.translation) },
            at = at,
        )

        /** Counts and reasons of P10.3 for the request log, without text from the photo. */
        private fun details(check: PhotoLessonCheck): AiPhotoRequestDetails {
            val words = check.lesson?.words.orEmpty()
            val found = words.mapNotNull { (it.match as? PhotoWordMatch.Found)?.entryId }
            return AiPhotoRequestDetails(
                status = check.status,
                wordsFromText = check.counts.wordsFromText,
                wordsFromImage = check.counts.wordsFromImage,
                texts = check.counts.texts,
                sentences = check.counts.sentences,
                sentencesFromPhoto = check.counts.sentencesFromPhoto,
                foundInLexicon = found.count { !it.startsWith(PERSONAL_PREFIX) },
                foundOwnWords = found.count { it.startsWith(PERSONAL_PREFIX) },
                ambiguous = words.count { it.match is PhotoWordMatch.Ambiguous },
                notFound = words.count { it.match == PhotoWordMatch.NotFound },
                acceptedSentences = check.lesson?.sentences?.size ?: 0,
                rejections = check.rejections,
            )
        }

        /**
         * Lexicon, own words and learner state of one language, loaded once per call.
         *
         * @property knownLemmas lemmas of the known lexicon entries by rank, then of the known own words
         * @property preferredOwnWords own words learned or put aside; they go before the same lexicon word
         */
        private class Snapshot(
            val language: String,
            val module: LanguageModule,
            val index: FormIndex,
            val catalog: List<GrammarUnit>,
            val learner: AiLearnerState,
            val knownLemmas: List<String>,
            val preferredOwnWords: Set<String>,
            val statuses: Map<String, LearningStatus>,
            val personalIds: Set<String>,
            val reserved: Set<String>,
        ) {
            fun checker() = PhotoLessonChecker(index, catalog, learner, preferredOwnWords)

            /**
             * The lesson of [archived] matched now, without its reported words and sentences (P7.4);
             * null if it no longer passes the check or no word is left.
             */
            fun lesson(archived: ArchivedPhotoLesson): CheckedPhotoLesson? {
                val checked = checker().check(archived.answer, archived.choices).lesson ?: return null
                val words = checked.words.filterNot { it.number in archived.reportedWords }
                if (words.isEmpty()) return null
                val kept = words.mapTo(mutableSetOf()) { it.number }
                return checked.copy(
                    words = words,
                    sentences = checked.sentences.filter { it.word in kept && it.word !in archived.reportedSentences },
                )
            }

            /** What the result shows of every entry a word is matched to or can be picked as (P1 step 6). */
            fun entryInfos(
                lesson: CheckedPhotoLesson,
                holds: List<EntryHold>,
            ): Map<String, PhotoEntryInfo> {
                val held: Map<String, HoldKind> = holds.associate { it.entryId to it.kind }
                val ids =
                    lesson.words.flatMap {
                        when (val match = it.match) {
                            is PhotoWordMatch.Found -> listOf(match.entryId)
                            is PhotoWordMatch.Ambiguous -> match.entryIds
                            PhotoWordMatch.NotFound -> emptyList()
                        }
                    }
                return ids.distinct().mapNotNull { id -> index.entries[id] }.associate { entry ->
                    val status = statuses[entry.id] ?: LearningStatus.UNKNOWN
                    entry.id to
                        PhotoEntryInfo(
                            entryId = entry.id,
                            baseForm =
                                module.displayForm(
                                    entry.lemma,
                                    entry.partOfSpeech,
                                    entry.genders,
                                    entry.articles,
                                ),
                            meaning = entry.mainMeaning,
                            status = status,
                            mark = PhotoLessonReview.mark(status, held[entry.id]),
                            reserved = entry.id in reserved,
                        )
                }
            }

            /**
             * The texts of the photo as words to tap (P6.2): data from the lexicon and own words, for
             * a word not found from the lesson ("Erklärung von der KI").
             */
            fun texts(lesson: CheckedPhotoLesson): List<StorySentenceWords> {
                val words = StoryWords(index, catalog, learner, personalIds)
                val glossary =
                    lesson.words
                        .filter { it.match == PhotoWordMatch.NotFound }
                        .flatMap { word ->
                            listOfNotNull(word.draft.form, word.draft.lemma)
                                .distinct()
                                .map { GlossaryEntry(it, word.draft.lemma, word.draft.meaning) }
                        }
                return lesson.texts.map { words.split(it.text, emptyList(), glossary, emptySet()) }
            }
        }

        private suspend fun snapshot(languageTag: String): Snapshot {
            val language = languageTag.language()
            val module = languages[languageTag]
            val entries = lexicon.entriesByRank(language)
            val ids = entries.mapTo(mutableSetOf()) { it.id }
            val catalog = lexicon.grammarUnits(language)
            val unitIds = catalog.mapTo(mutableSetOf()) { it.id }
            // Own words exist only for Spanish (doc-3 E20).
            val words = if (language == "es") vocabulary.load() else null
            val personal = words?.personal.orEmpty()
            val progress = entryProgress.allProgress().filter { it.entryId in ids || it.entryId in personal }
            val learner =
                AiLearnerState.of(
                    progress,
                    unitProgress.allProgress().filter { it.unitId in unitIds },
                    sessionRules.unitKnownWordMinStage,
                )
            // Every own word can be found, known or not; its examples are not needed for the match.
            val own = personal.map { (id, word) -> word.trainingEntry(id, null, catalog, learner.knownEntries) }
            val learned = progress.mapTo(mutableSetOf()) { it.entryId }
            val reserved = words?.reserved.orEmpty().toSet()
            return Snapshot(
                language = language,
                module = module,
                index =
                    FormIndex(
                        entries + own,
                        lexicon.formTables(ids) + personal.mapValues { it.value.forms },
                        module,
                    ),
                catalog = catalog,
                learner = learner,
                knownLemmas =
                    (entries.filter { it.id in learner.knownEntries } + own.filter { it.id in learner.knownEntries })
                        .map { it.lemma },
                preferredOwnWords = personal.keys.filterTo(mutableSetOf()) { it in learned || it in reserved },
                statuses = progress.associate { it.entryId to it.status },
                personalIds = personal.keys,
                reserved = reserved,
            )
        }

        private fun String.language() = substringBefore('-')

        private companion object {
            const val PERSONAL_PREFIX = "personal:"

            /** [AiReport.targetKind] of a report on a word of a photo lesson; the target id is its number. */
            const val PHOTO_WORD_TARGET = "photo_word"
        }
    }
