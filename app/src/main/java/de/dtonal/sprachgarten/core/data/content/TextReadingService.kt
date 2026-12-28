package de.dtonal.sprachgarten.core.data.content

import android.net.Uri
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.ai.AiResult
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.ai.NetworkStatus
import de.dtonal.sprachgarten.core.ai.TextReadingContent
import de.dtonal.sprachgarten.core.ai.TextReadingInput
import de.dtonal.sprachgarten.core.data.learner.AiReadingRequestDetails
import de.dtonal.sprachgarten.core.data.learner.AiRequestLogRepository
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AiRequestOutcome
import de.dtonal.sprachgarten.core.data.learner.AiRequestRecord
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.photo.CameraTarget
import de.dtonal.sprachgarten.core.data.photo.PendingPhoto
import de.dtonal.sprachgarten.core.data.photo.PhotoStore
import de.dtonal.sprachgarten.core.learner.AiContentRules
import de.dtonal.sprachgarten.core.learner.AiLearnerState
import de.dtonal.sprachgarten.core.learner.CheckedReadingText
import de.dtonal.sprachgarten.core.learner.PastedTextScrubber
import de.dtonal.sprachgarten.core.learner.ReadingAnswerCounts
import de.dtonal.sprachgarten.core.learner.ReadingCheckOutcome
import de.dtonal.sprachgarten.core.learner.ReadingPlaceholders
import de.dtonal.sprachgarten.core.learner.ReadingRules
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingTextCheck
import de.dtonal.sprachgarten.core.learner.ReadingTextChecker
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.time.Clock
import javax.inject.Inject

/** Why "Foto aufnehmen", "Aus der Galerie" and "Text einfügen" are disabled (doc-15 T7). */
enum class TextReadingBlock {
    NO_KEY,
    KEY_REJECTED,
    NO_NETWORK,
    DAILY_LIMIT,
}

/** Result of sending an image or a text to read (doc-15 T7). */
sealed interface TextReadingResult {
    /**
     * Whether "Nochmal versuchen" is offered with the same image or text (T7): after an error of the
     * service or the network and after answers that did not fit even on the automatic retry.
     */
    val retry: Boolean get() = false

    /**
     * Whether the image or text stays on the device: for [retry] and while sending is blocked, so the
     * preview stays (T7). Every other result is final, and the image is deleted (T6.3).
     */
    val keepsInput: Boolean get() = retry

    /** The text passed the checks and is in the archive, not opened yet; open it with [TextReadingService.open]. */
    data class Ready(
        val text: ArchivedReadingText,
    ) : TextReadingResult

    /** No request could be sent: no key, rejected key, no network or daily limit. */
    data class Blocked(
        val block: TextReadingBlock,
    ) : TextReadingResult {
        override val keepsInput: Boolean get() = true
    }

    /** The pasted text is longer than `readingMaxPastedChars`; nothing was sent, the field stays (T1 step 4). */
    data class TooLong(
        val chars: Int,
        val maxChars: Int,
    ) : TextReadingResult {
        override val keepsInput: Boolean get() = true
    }

    /** `nothing_found`: no Spanish text to read; no retry. */
    data object NothingFound : TextReadingResult

    /** `unsuitable`: the service does not evaluate the input (T6.1); no retry. */
    data object Unsuitable : TextReadingResult

    /** Every sentence failed the check; shown like [NothingFound] (T3). */
    data object NoSentences : TextReadingResult

    /** Every attempt was no valid JSON, cut off or did not fit the schema; "Nochmal versuchen". */
    data object InvalidAnswer : TextReadingResult {
        override val retry: Boolean get() = true
    }

    /**
     * The service did not answer: [AiError.NO_NETWORK], [AiError.TIMEOUT], [AiError.RATE_LIMITED]
     * or [AiError.SERVICE_ERROR]; "Nochmal versuchen" with the same image or text.
     */
    data class Failed(
        val error: AiError,
    ) : TextReadingResult {
        override val retry: Boolean get() = true
    }
}

/**
 * A reading text of the archive as it is shown now (doc-15 T4.3).
 *
 * @property text the checked content, without reported explanations (T9.3)
 */
data class OpenedReadingText(
    val archived: ArchivedReadingText,
    val text: CheckedReadingText,
)

/**
 * The way from an image or a pasted text to a stored reading text, without UI (doc-15 T1 steps 3 to
 * 5, T2, T3, T7, T8). The request goes through [AiService], so key, daily limit and the time limit of
 * a reading text apply (doc-3 E16, T2.3). It carries the image or the text, the limits of the answer
 * and the unlocked units, never the known words or anything else about Person A (T2.1). The answer is
 * checked offline (T3); a text that passes lands in the archive as text, never with the image (T6.3).
 * Every request is logged with the counts of T9.1, without text. Reading texts change no learning
 * progress (T5.1).
 *
 * The image lives only as long as T6.3 allows: [prepareImage] scales it to `readingMaxImageEdgePx`
 * and deletes the picture of the camera, [sendImage] deletes the copy after a final result, and
 * [discardImage] deletes it when the screen is left or another photo is chosen.
 */
class TextReadingService
    @Inject
    constructor(
        private val ai: AiService,
        private val network: NetworkStatus,
        private val prompts: AiPrompts,
        private val lexicon: LexiconRepository,
        private val entryProgress: LearningProgressRepository,
        private val unitProgress: UnitProgressRepository,
        private val archive: ReadingTextArchiveRepository,
        private val requestLog: AiRequestLogRepository,
        private val photos: PhotoStore,
        private val languages: LanguageModules,
        private val sessionRules: SessionRules,
        private val rules: ReadingRules,
        private val clock: Clock,
    ) {
        private val contentRules = AiContentRules.DEFAULT

        /** Why nothing can be sent now (T7), or null; asks the system for the network each time. */
        suspend fun block(): TextReadingBlock? {
            ai.refreshStatus()
            return when {
                ai.keyState == ApiKeyState.MISSING -> TextReadingBlock.NO_KEY
                ai.keyState == ApiKeyState.REJECTED -> TextReadingBlock.KEY_REJECTED
                ai.status.value?.limitReached == true -> TextReadingBlock.DAILY_LIMIT
                !network.isOnline() -> TextReadingBlock.NO_NETWORK
                else -> null
            }
        }

        /** The texts of the language with tag [languageTag], opened last first (T8). */
        suspend fun texts(languageTag: String): List<ArchivedReadingText> = archive.latest(languageTag.language())

        /**
         * Prepares the photo or screenshot at [source] for a reading text (T2.1): turned, scaled to
         * `readingMaxImageEdgePx` at the long side and encoded again without metadata. A photo from
         * the camera, [target], is deleted right after; null if the image cannot be read.
         */
        suspend fun prepareImage(
            source: Uri,
            target: CameraTarget?,
        ): PendingPhoto? = photos.prepare(source, target, rules.readingMaxImageEdgePx)

        /** Deletes a prepared image that is not sent (again), e.g. on "Anderes Foto" or leaving (T6.3). */
        suspend fun discardImage(photo: PendingPhoto) = photos.delete(photo)

        /**
         * Sends the prepared [photo], checks the answer and stores a text that passes. The copy of the
         * photo is deleted afterwards, unless the result keeps it for "Nochmal versuchen" or the
         * preview ([TextReadingResult.keepsInput]); then [discardImage] deletes it when it is not sent
         * again.
         *
         * Runs to the end even if the caller stops waiting (T1 step 5): the request is paid for and
         * logged, and a text that passes lands in the archive unopened.
         */
        suspend fun sendImage(
            languageTag: String,
            photo: PendingPhoto,
        ): TextReadingResult =
            withContext(NonCancellable) {
                var result: TextReadingResult? = null
                try {
                    sendToEnd(languageTag, TextReadingContent.Image(photo.image), pasted = null).also { result = it }
                } finally {
                    if (result?.keepsInput != true) photos.delete(photo)
                }
            }

        /**
         * Sends pasted or shared [text] after the replacement of T6.2, checks the answer and stores a
         * text that passes. Nothing is sent for a text longer than `readingMaxPastedChars` after the
         * replacement. The raw text is never stored (T6.3).
         *
         * Runs to the end even if the caller stops waiting, like [sendImage].
         */
        suspend fun sendText(
            languageTag: String,
            text: String,
        ): TextReadingResult =
            withContext(NonCancellable) {
                // The field already shows the replacement (T6.2); doing it again changes nothing there,
                // but keeps the rule if a caller passes the raw text.
                val scrubbed = PastedTextScrubber.scrub(text.trim())
                require(scrubbed.text.isNotBlank()) { "A text to read must not be blank." }
                val chars = scrubbed.text.length
                if (chars > rules.readingMaxPastedChars) {
                    TextReadingResult.TooLong(chars, rules.readingMaxPastedChars)
                } else {
                    val pasted =
                        Pasted(
                            chars = chars,
                            // What the field replaced before, plus what was replaced now (T9.1).
                            replacements = PASTED_PLACEHOLDERS.findAll(scrubbed.text).count(),
                        )
                    sendToEnd(languageTag, TextReadingContent.Text(scrubbed.text), pasted)
                }
            }

        /**
         * Opens a text of the archive, also without network: it moves to the top (T8) and its answer
         * is checked again, without the reported explanations (T9.3). Null if the text is gone. A
         * text that no longer passes the check is removed from the archive, so the list does not offer
         * it again. Matching the words is up to [de.dtonal.sprachgarten.core.learner.ReadingWords]
         * with the current lexicon and own words (T4.3).
         */
        suspend fun open(
            languageTag: String,
            id: String,
        ): OpenedReadingText? {
            val archived = archive.text(id) ?: return null
            val checked = checker(languageTag).check(archived.answer).text
            if (checked == null) {
                archive.delete(id)
                return null
            }
            val now = clock.instant()
            archive.markOpened(id, now)
            val text =
                checked.copy(
                    paragraphs =
                        checked.paragraphs.map { paragraph ->
                            paragraph.copy(
                                sentences =
                                    paragraph.sentences.map { sentence ->
                                        sentence.copy(
                                            notes =
                                                sentence.notes.filterIndexed { note, _ ->
                                                    ReadingNoteRef(sentence.number, note) !in archived.reportedNotes
                                                },
                                        )
                                    },
                            )
                        },
                )
            return OpenedReadingText(archived.copy(openedAt = now), text)
        }

        /** "Löschen": removes the text at once, without effect on reservations, wishes and own words (T8). */
        suspend fun delete(id: String) = archive.delete(id)

        /** Length and replacements of a pasted text, for the request log (T9.1). */
        private class Pasted(
            val chars: Int,
            val replacements: Int,
        )

        private suspend fun sendToEnd(
            languageTag: String,
            content: TextReadingContent,
            pasted: Pasted?,
        ): TextReadingResult {
            block()?.let { return TextReadingResult.Blocked(it) }
            val language = languageTag.language()
            val request = prompts.textReading(input(languageTag), content)
            val checker = checker(languageTag)
            val source = if (pasted == null) ReadingSource.IMAGE else ReadingSource.TEXT
            repeat(rules.readingAutoRetries + 1) { attempt ->
                val record =
                    AiRequestRecord(
                        requestedAt = clock.instant(),
                        kind = AiRequestKind.TEXT_READING,
                        occasion = if (attempt == 0) AiRequestOccasion.ON_DEMAND else AiRequestOccasion.AUTO_RETRY,
                        language = language,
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
                        reading = details(source, pasted, check = null),
                    )
                when (val result = ai.send(request)) {
                    is AiResult.Failure -> {
                        // No key or the daily limit: nothing was sent, so nothing is logged.
                        val outcome =
                            AiRequestOutcome.of(result.error)
                                ?: return TextReadingResult.Blocked(block() ?: TextReadingBlock.NO_KEY)
                        requestLog.record(record.copy(outcome = outcome))
                        when (result.error) {
                            AiError.KEY_REJECTED -> return TextReadingResult.Blocked(TextReadingBlock.KEY_REJECTED)

                            // A cut off answer or one without usable text counts like one that does not fit (T7).
                            AiError.INVALID_RESPONSE -> Unit

                            else -> return TextReadingResult.Failed(result.error)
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
                                        if (check.outcome == ReadingCheckOutcome.INVALID) {
                                            AiRequestOutcome.INVALID_FORMAT
                                        } else {
                                            AiRequestOutcome.SUCCESS
                                        },
                                    delivered = check.counts.sentences,
                                    accepted = check.text?.sentences?.size ?: 0,
                                    reading = details(source, pasted, check),
                                ),
                            )
                        when (check.outcome) {
                            ReadingCheckOutcome.INVALID -> {
                                Unit
                            }

                            ReadingCheckOutcome.NOTHING_FOUND -> {
                                return TextReadingResult.NothingFound
                            }

                            ReadingCheckOutcome.UNSUITABLE -> {
                                return TextReadingResult.Unsuitable
                            }

                            ReadingCheckOutcome.NO_SENTENCES -> {
                                return TextReadingResult.NoSentences
                            }

                            ReadingCheckOutcome.ACCEPTED -> {
                                val text = check.text!!
                                return TextReadingResult.Ready(
                                    archive.add(
                                        language,
                                        text.title,
                                        source,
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
            return TextReadingResult.InvalidAnswer
        }

        /** The limits of T2.3 and the unlocked units (T2.1); nothing else about Person A. */
        private suspend fun input(languageTag: String): TextReadingInput {
            val language = languageTag.language()
            val catalog = lexicon.grammarUnits(language)
            val unitIds = catalog.mapTo(mutableSetOf()) { it.id }
            val learner =
                AiLearnerState.of(
                    entryProgress.allProgress(),
                    unitProgress.allProgress().filter { it.unitId in unitIds },
                    sessionRules.unitKnownWordMinStage,
                )
            return TextReadingInput(
                languageTag = languageTag,
                maxSentences = rules.readingMaxSentences,
                maxNotesPerSentence = rules.readingMaxNotesPerSentence,
                maxNoteChars = rules.readingMaxNoteChars,
                maxGlossaryWords = rules.readingMaxGlossaryWords,
                maxOutputTokens = rules.readingMaxOutputTokens,
                unlockedUnits = unlockedUnitInputs(catalog, learner, languages[languageTag], lexicon),
            )
        }

        private fun checker(languageTag: String) = ReadingTextChecker(languages[languageTag], rules, contentRules)

        /** Counts, flags and reasons of T9.1, without text; [check] null without a readable answer. */
        private fun details(
            source: ReadingSource,
            pasted: Pasted?,
            check: ReadingTextCheck?,
        ): AiReadingRequestDetails {
            val text = check?.text
            return AiReadingRequestDetails(
                source = source,
                status = check?.status,
                truncated = text?.truncated ?: false,
                delivered = check?.counts ?: ReadingAnswerCounts(),
                acceptedSentences = text?.sentences?.size ?: 0,
                acceptedNotes = text?.sentences?.sumOf { it.notes.size } ?: 0,
                acceptedGlossaryWords = text?.glossary?.size ?: 0,
                placeholders = text?.placeholders ?: 0,
                pastedChars = pasted?.chars,
                pastedReplacements = pasted?.replacements,
                rejections = check?.rejections.orEmpty(),
            )
        }

        private fun String.language() = substringBefore('-')

        private companion object {
            /** The placeholders the app puts into pasted text before sending (T6.2). */
            val PASTED_PLACEHOLDERS =
                Regex(
                    listOf(ReadingPlaceholders.EMAIL, ReadingPlaceholders.PHONE).joinToString("|") { Regex.escape(it) },
                )
        }
    }
