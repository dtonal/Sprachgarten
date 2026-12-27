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
import de.dtonal.sprachgarten.core.data.learner.AiRequestLogRepository
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AiRequestOutcome
import de.dtonal.sprachgarten.core.data.learner.AiRequestRecord
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.learner.AiContentRules
import de.dtonal.sprachgarten.core.learner.AiLearnerState
import de.dtonal.sprachgarten.core.learner.CheckedPhotoLesson
import de.dtonal.sprachgarten.core.learner.FormIndex
import de.dtonal.sprachgarten.core.learner.PhotoCheckOutcome
import de.dtonal.sprachgarten.core.learner.PhotoLessonCheck
import de.dtonal.sprachgarten.core.learner.PhotoLessonChecker
import de.dtonal.sprachgarten.core.learner.PhotoWordMatch
import de.dtonal.sprachgarten.core.learner.trainingEntry
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.session.AiGenerationRules
import de.dtonal.sprachgarten.core.session.GapSentenceCandidates
import de.dtonal.sprachgarten.core.session.PhotoLessonRules
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.lang.api.LanguageModule
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.time.Clock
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
 */
data class OpenedPhotoLesson(
    val archived: ArchivedPhotoLesson,
    val lesson: CheckedPhotoLesson,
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
         * (P3.2). Null if the lesson is gone or no longer passes the check.
         */
        suspend fun open(
            languageTag: String,
            id: String,
        ): OpenedPhotoLesson? {
            val archived = archive.lesson(id)?.takeIf { it.language == languageTag.language() } ?: return null
            val check = snapshot(languageTag).checker().check(archived.answer, archived.choices)
            val lesson = check.lesson ?: return null
            archive.markOpened(id, clock.instant())
            return OpenedPhotoLesson(archive.lesson(id) ?: return null, lesson)
        }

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
        ) {
            fun checker() = PhotoLessonChecker(index, catalog, learner, preferredOwnWords)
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
            )
        }

        private fun String.language() = substringBefore('-')

        private companion object {
            const val PERSONAL_PREFIX = "personal:"
        }
    }
