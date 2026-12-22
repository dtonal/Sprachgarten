package de.dtonal.sprachgarten.core.data.content

import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.ai.AiResult
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.ai.GapTargetInput
import de.dtonal.sprachgarten.core.ai.NetworkStatus
import de.dtonal.sprachgarten.core.ai.StoryInput
import de.dtonal.sprachgarten.core.data.learner.AiRejectionRecord
import de.dtonal.sprachgarten.core.data.learner.AiReport
import de.dtonal.sprachgarten.core.data.learner.AiReportKind
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.data.learner.AiRequestLogRepository
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AiRequestOutcome
import de.dtonal.sprachgarten.core.data.learner.AiRequestRecord
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.ReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.learner.AiContentChecker
import de.dtonal.sprachgarten.core.learner.AiContentRules
import de.dtonal.sprachgarten.core.learner.AiLearnerState
import de.dtonal.sprachgarten.core.learner.AiRejectReason
import de.dtonal.sprachgarten.core.learner.FormIndex
import de.dtonal.sprachgarten.core.learner.StorySentenceWords
import de.dtonal.sprachgarten.core.learner.StoryWords
import de.dtonal.sprachgarten.core.learner.trainingEntry
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.session.AiGenerationRules
import de.dtonal.sprachgarten.core.session.GapSentenceCandidates
import de.dtonal.sprachgarten.core.session.ReadingUnlock
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.session.StoryRules
import de.dtonal.sprachgarten.core.session.StoryTargetWords
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.lang.api.LanguageModule
import de.dtonal.sprachgarten.lang.api.LanguageModules
import java.time.Clock
import javax.inject.Inject

/** Why "Neue Geschichte" is disabled (doc-12 I3.1, I9). */
enum class StoryBlock {
    NO_KEY,
    KEY_REJECTED,
    NO_NETWORK,
    DAILY_LIMIT,
}

/**
 * What "Lesen" shows before a story is opened (doc-12 I3.1, I3.6).
 *
 * @property missingUnitNames names of the units for simple sentences not unlocked yet
 * @property block why no new story can be requested now; null if it can
 * @property archive stories to read again, read last first (I3.5)
 */
data class ReadingOverview(
    val unlock: ReadingUnlock,
    val missingUnitNames: List<String>,
    val block: StoryBlock?,
    val archive: List<ArchivedStory>,
)

/** Result of asking for a new story (doc-12 I3.1, I9). */
sealed interface StoryResult {
    data class Ready(
        val story: ArchivedStory,
    ) : StoryResult

    /** No request could be sent: no key, rejected key or daily limit. */
    data class Blocked(
        val block: StoryBlock,
    ) : StoryResult

    /** Both attempts failed the checks or did not fit the schema: "Gerade keine passende Geschichte". */
    data object NoFittingStory : StoryResult

    /** The service did not answer: no network, time limit, rate limit or server error. */
    data class Failed(
        val noNetwork: Boolean,
    ) : StoryResult
}

/**
 * The mini stories of "Lesen" (doc-12 I3): whether stories are unlocked (I3.6), a new story on demand
 * with the data of I5, checked after I7 with one automatic retry (I3.1), the archive (I3.5) and
 * reports (I8.3). Every request is logged with its rejections (I11.3). Stories change no learning
 * progress. Own words in training or mastered count as known (SG-89): for the unlocking, in the
 * vocabulary of the request, in the checks and when tapped; they are never target words.
 */
class StoryService
    @Inject
    constructor(
        private val ai: AiService,
        private val network: NetworkStatus,
        private val prompts: AiPrompts,
        private val lexicon: LexiconRepository,
        private val vocabulary: TrainingVocabulary,
        private val entryProgress: LearningProgressRepository,
        private val unitProgress: UnitProgressRepository,
        private val archive: StoryArchiveRepository,
        private val requestLog: AiRequestLogRepository,
        private val readingLog: ReadingLogRepository,
        private val languages: LanguageModules,
        private val sessionRules: SessionRules,
        private val scheduler: FsrsScheduler,
        private val rules: StoryRules,
        private val clock: Clock,
    ) {
        private val contentRules = AiContentRules.DEFAULT
        private val generationRules = AiGenerationRules.DEFAULT

        /** The state of "Lesen" for the language with tag [languageTag]; stores the unlocking once (I3.6). */
        suspend fun overview(languageTag: String): ReadingOverview {
            val snapshot = snapshot(languageTag)
            val unlock = unlock(snapshot)
            val names = snapshot.catalog.associate { it.id to it.name }
            return ReadingOverview(
                unlock = unlock,
                missingUnitNames = unlock.missingUnits.map { names[it] ?: it },
                block = if (unlock.unlocked) block() else null,
                archive = archive.latest(snapshot.language),
            )
        }

        /** Asks for a new story, checks it and keeps it in the archive (I3.1). */
        suspend fun newStory(languageTag: String): StoryResult {
            block()?.let { return StoryResult.Blocked(it) }
            val snapshot = snapshot(languageTag)
            if (!unlock(snapshot).unlocked) return StoryResult.NoFittingStory
            // The latest stories by creation: reading an old one again does not make it recent (I3.2).
            val latest = archive.latest(snapshot.language).sortedByDescending { it.createdAt }
            val targets =
                StoryTargetWords(scheduler, rules).select(
                    snapshot.lexiconProgress,
                    latest.take(rules.storyRecentTargetStories).flatMapTo(mutableSetOf()) { it.targetWords },
                    clock.instant(),
                )
            val targetEntries = targets.mapNotNull { snapshot.byId[it] }
            // Own words have no frequency rank; they follow the ranked entries (I5).
            val knownByRank = (snapshot.entries + snapshot.personal).filter { it.id in snapshot.learner.knownEntries }
            val input =
                StoryInput(
                    languageTag = languageTag,
                    sentences = contentRules.storySentences(snapshot.learner.knownEntries.size),
                    questions = contentRules.storyMinQuestions..contentRules.storyMaxQuestions,
                    minTargetWords = minOf(contentRules.storyMinTargetWordsUsed, targetEntries.size),
                    maxUnknownWords = contentRules.storyMaxUnknownWords,
                    targetWords =
                        targetEntries.map {
                            GapTargetInput.Entry(
                                id = it.id,
                                lemma = it.lemma,
                                partOfSpeech = it.partOfSpeech?.name?.lowercase(),
                                genders = it.genders.map { gender -> gender.name.lowercase() },
                                meaning = it.mainMeaning,
                            )
                        },
                    knownWords =
                        GapSentenceCandidates.vocabulary(
                            targetEntries.map { it.lemma },
                            knownByRank.map { it.lemma },
                            generationRules,
                        ),
                    unlockedUnits = unlockedUnitInputs(snapshot.catalog, snapshot.learner, snapshot.module, lexicon),
                    recentTitles = latest.take(rules.storyRecentTitles).map { it.story.title },
                )
            val request = prompts.story(input)
            val checker = AiContentChecker(snapshot.index(lexicon), snapshot.catalog, snapshot.learner, contentRules)
            repeat(rules.storyAutoRetries + 1) { attempt ->
                val occasion = if (attempt == 0) AiRequestOccasion.ON_DEMAND else AiRequestOccasion.AUTO_RETRY
                val now = clock.instant()
                val record =
                    AiRequestRecord(
                        requestedAt = now,
                        kind = AiRequestKind.STORY,
                        occasion = occasion,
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
                    )
                when (val result = ai.send(request)) {
                    is AiResult.Failure -> {
                        val outcome = AiRequestOutcome.of(result.error)
                        if (outcome == null) return StoryResult.Blocked(block() ?: StoryBlock.NO_KEY)
                        requestLog.record(record.copy(outcome = outcome))
                        when (result.error) {
                            AiError.KEY_REJECTED -> return StoryResult.Blocked(StoryBlock.KEY_REJECTED)

                            // An answer without usable text counts like one that fails the checks (I9).
                            AiError.INVALID_RESPONSE -> Unit

                            else -> return StoryResult.Failed(noNetwork = result.error == AiError.NO_NETWORK)
                        }
                    }

                    is AiResult.Success -> {
                        val response = result.response
                        val check = checker.checkStory(response.text, targets.toSet())
                        val reasons = check.rejections.map { it.reason }
                        val invalid = check.story == null && reasons == listOf(AiRejectReason.SCHEMA)
                        val outcome = if (invalid) AiRequestOutcome.INVALID_FORMAT else AiRequestOutcome.SUCCESS
                        val logged =
                            requestLog.record(
                                record.copy(
                                    model = response.model,
                                    effort = response.effort,
                                    inputTokens = response.inputTokens,
                                    outputTokens = response.outputTokens,
                                    durationMillis = response.durationMillis,
                                    outcome = outcome,
                                    delivered = if (invalid) 0 else 1,
                                    accepted = if (check.story == null) 0 else 1,
                                    rejections = check.rejections.map { AiRejectionRecord(it.reason) },
                                ),
                            )
                        val story = check.story ?: return@repeat
                        return StoryResult.Ready(
                            archive.add(snapshot.language, story, targets.toSet(), logged.id, clock.instant()),
                        )
                    }
                }
            }
            return StoryResult.NoFittingStory
        }

        /** A story of the archive is opened again; it moves to the top (I3.5). */
        suspend fun reopen(id: String): ArchivedStory? {
            archive.markRead(id, clock.instant())
            return archive.story(id)
        }

        /**
         * The sentences of [story] split into tappable words, with the data of the current lexicon
         * (I3.3, I3.5).
         */
        suspend fun words(
            languageTag: String,
            story: ArchivedStory,
        ): List<StorySentenceWords> {
            val snapshot = snapshot(languageTag)
            val words =
                StoryWords(
                    snapshot.index(lexicon),
                    snapshot.catalog,
                    snapshot.learner,
                    snapshot.personal.mapTo(mutableSetOf()) { it.id },
                )
            return story.story.sentences.map {
                words.split(it.text, story.story.names, story.story.glossary, story.targetWords)
            }
        }

        /** Reports a story: logged with its full content, then gone from the archive (I8.3, I11.1). */
        suspend fun report(
            story: ArchivedStory,
            reason: AiReportReason?,
        ) {
            readingLog.report(
                AiReport(
                    reportedAt = clock.instant(),
                    kind = AiReportKind.STORY,
                    contentId = story.id,
                    requestId = story.requestId,
                    content = StoryJson.encode(story.story),
                    reason = reason,
                ),
            )
            archive.delete(story.id)
        }

        /** Why no request can be sent now (I9), or null. */
        private suspend fun block(): StoryBlock? {
            ai.refreshStatus()
            val status = ai.status.value
            return when {
                ai.keyState == ApiKeyState.MISSING -> StoryBlock.NO_KEY
                ai.keyState == ApiKeyState.REJECTED -> StoryBlock.KEY_REJECTED
                status?.limitReached == true -> StoryBlock.DAILY_LIMIT
                !network.isOnline() -> StoryBlock.NO_NETWORK
                else -> null
            }
        }

        private suspend fun unlock(snapshot: Snapshot): ReadingUnlock {
            val before = readingLog.unlockedAt(snapshot.language) != null
            val unlock =
                ReadingUnlock.of(
                    knownWords = snapshot.learner.knownEntries.size,
                    requiredUnits = snapshot.module.readingUnlockUnits,
                    catalogUnits = snapshot.catalog.map { it.id },
                    unlockedUnits = snapshot.learner.unlockedUnits,
                    unlockedBefore = before,
                    rules = rules,
                )
            if (unlock.unlocked && !before) readingLog.unlock(snapshot.language, clock.instant())
            return unlock
        }

        /**
         * Lexicon, known own words and learner state of one language, loaded once per call.
         *
         * @property entries the lexicon entries by rank
         * @property personal the own words in training or mastered, as entries without examples
         * @property personalForms the own forms of [personal]
         * @property lexiconProgress progress of the lexicon entries; only they can be target words
         */
        private class Snapshot(
            val language: String,
            val module: LanguageModule,
            val entries: List<LexiconEntry>,
            val byId: Map<String, LexiconEntry>,
            val personal: List<LexiconEntry>,
            val personalForms: Map<String, List<FormCell>>,
            val catalog: List<GrammarUnit>,
            val lexiconProgress: List<EntryProgress>,
            val learner: AiLearnerState,
        ) {
            suspend fun index(lexicon: LexiconRepository) =
                FormIndex(entries + personal, lexicon.formTables(byId.keys) + personalForms, module)
        }

        private suspend fun snapshot(languageTag: String): Snapshot {
            val language = languageTag.substringBefore('-')
            val entries = lexicon.entriesByRank(language)
            val byId = entries.associateBy { it.id }
            val catalog = lexicon.grammarUnits(language)
            val unitIds = catalog.mapTo(mutableSetOf()) { it.id }
            // Own words exist only for Spanish (doc-3 E20).
            val words = if (language == "es") vocabulary.load().personal else emptyMap()
            val progress = entryProgress.allProgress()
            val lexiconProgress = progress.filter { it.entryId in byId }
            val units = unitProgress.allProgress().filter { it.unitId in unitIds }
            val learner =
                AiLearnerState.of(
                    lexiconProgress + progress.filter { it.entryId in words },
                    units,
                    sessionRules.unitKnownWordMinStage,
                )
            val known = words.filterKeys { it in learner.knownEntries }
            // Stories use no examples of own words, so they need no check after doc-4 R2.
            val personal = known.map { (id, word) -> word.trainingEntry(id, null, catalog, learner.knownEntries) }
            return Snapshot(
                language = language,
                module = languages[languageTag],
                entries = entries,
                byId = byId,
                personal = personal,
                personalForms = known.mapValues { it.value.forms },
                catalog = catalog,
                lexiconProgress = lexiconProgress,
                learner = learner,
            )
        }
    }
