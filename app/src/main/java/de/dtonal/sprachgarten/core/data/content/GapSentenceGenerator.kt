package de.dtonal.sprachgarten.core.data.content

import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.ai.AiResult
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.ai.GapSentenceInput
import de.dtonal.sprachgarten.core.ai.GapTargetInput
import de.dtonal.sprachgarten.core.ai.UnlockedUnitInput
import de.dtonal.sprachgarten.core.ai.WordForms
import de.dtonal.sprachgarten.core.data.learner.AiRejectionRecord
import de.dtonal.sprachgarten.core.data.learner.AiRequestLogRepository
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AiRequestOutcome
import de.dtonal.sprachgarten.core.data.learner.AiRequestRecord
import de.dtonal.sprachgarten.core.data.learner.EntryHoldRepository
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.learner.AiContentChecker
import de.dtonal.sprachgarten.core.learner.AiContentRules
import de.dtonal.sprachgarten.core.learner.AiLearnerState
import de.dtonal.sprachgarten.core.learner.AiRejectReason
import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import de.dtonal.sprachgarten.core.learner.CheckedGapSentence
import de.dtonal.sprachgarten.core.learner.ExerciseRules
import de.dtonal.sprachgarten.core.learner.FormIndex
import de.dtonal.sprachgarten.core.learner.GapSentencesCheck
import de.dtonal.sprachgarten.core.learner.SentenceVisibility
import de.dtonal.sprachgarten.core.learner.trainingEntry
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.core.session.AiGenerationRules
import de.dtonal.sprachgarten.core.session.EntryCandidate
import de.dtonal.sprachgarten.core.session.GapCandidate
import de.dtonal.sprachgarten.core.session.GapSentenceCandidates
import de.dtonal.sprachgarten.core.session.LearningDay
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.session.UnitCandidate
import de.dtonal.sprachgarten.lang.api.LanguageModule
import de.dtonal.sprachgarten.lang.api.LanguageModules
import java.time.Clock
import javax.inject.Inject

/** What one run of the background generation did (doc-12 I4.1, I9); nothing of it reaches the training. */
enum class GapGenerationResult {
    /** No key or a rejected key: nothing sent, the pool is used as it is. */
    NO_KEY,

    /** `aiMaxBackgroundRequestsPerDay` requests were sent on this learning day. */
    BACKGROUND_LIMIT_REACHED,

    /** App start, and a request of this learning day succeeded already. */
    ALREADY_DONE_TODAY,

    /** No target needs sentences now. */
    NOTHING_TO_DO,

    /** The service was not asked: daily limit of doc-3 E16 reached or the key went missing. */
    NOT_SENT,

    /** The request failed; the next occasion tries again (I9). */
    FAILED,

    /** The answer came and was checked; the accepted sentences are in the pool. */
    DONE,
}

/**
 * Generates AI gap sentences in the background (doc-12 I4.1): picks the targets (I4.2), sends one
 * request with the data of I5, checks the answer (I7), stores accepted sentences in the sentence pool
 * of the content database (I12) and logs the request with its rejections in the learner database
 * (I11.3). Never throws for errors of the service and never shows anything: the training does not
 * notice whether it ran (I9).
 */
class GapSentenceGenerator
    @Inject
    constructor(
        private val ai: AiService,
        private val prompts: AiPrompts,
        private val lexicon: LexiconRepository,
        private val vocabulary: TrainingVocabulary,
        private val entryProgress: LearningProgressRepository,
        private val unitProgress: UnitProgressRepository,
        private val pool: SentencePoolRepository,
        private val requestLog: AiRequestLogRepository,
        private val exerciseRules: ExerciseRules,
        private val languages: LanguageModules,
        private val sessionRules: SessionRules,
        private val clock: Clock,
        private val holds: EntryHoldRepository = EntryHoldRepository.NONE,
    ) {
        private val rules = AiGenerationRules.DEFAULT
        private val contentRules = AiContentRules.DEFAULT

        /** One run for the language with tag [languageTag], e.g. `es-ES`, on [occasion]. */
        suspend fun generate(
            languageTag: String,
            occasion: AiRequestOccasion,
        ): GapGenerationResult {
            if (ai.keyState != ApiKeyState.SET) return GapGenerationResult.NO_KEY
            val now = clock.instant()
            val dayStart = LearningDay.start(now, clock.zone, sessionRules.dayStartHour)
            val today =
                requestLog.since(dayStart).filter {
                    it.kind == AiRequestKind.GAP_SENTENCES && it.occasion in BACKGROUND
                }
            if (today.size >= rules.aiMaxBackgroundRequestsPerDay) return GapGenerationResult.BACKGROUND_LIMIT_REACHED
            if (occasion == AiRequestOccasion.APP_START && today.any { it.outcome == AiRequestOutcome.SUCCESS }) {
                return GapGenerationResult.ALREADY_DONE_TODAY
            }

            val module = languages[languageTag]
            val plan = plan(module, languageTag) ?: return GapGenerationResult.NOTHING_TO_DO
            val request = prompts.gapSentences(plan.input)
            val language = plan.language
            val record =
                AiRequestRecord(
                    requestedAt = now,
                    kind = AiRequestKind.GAP_SENTENCES,
                    occasion = occasion,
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
                )
            return when (val result = ai.send(request)) {
                is AiResult.Failure -> {
                    val outcome = AiRequestOutcome.of(result.error) ?: return GapGenerationResult.NOT_SENT
                    requestLog.record(record.copy(outcome = outcome))
                    GapGenerationResult.FAILED
                }

                is AiResult.Success -> {
                    val response = result.response
                    val check = plan.checker.checkGapSentences(response.text, plan.targets.keys, plan.existing)
                    val (accepted, noRoom) = withinRoom(check.accepted, plan.targets)
                    val rejections =
                        check.rejections.map { AiRejectionRecord(it.reason, it.target, it.text) } +
                            noRoom.map {
                                AiRejectionRecord(
                                    AiRejectReason.NO_ROOM,
                                    it.sentence.target,
                                    it.sentence.text,
                                )
                            }
                    val invalid = isInvalid(check)
                    val answered =
                        record.copy(
                            model = response.model,
                            effort = response.effort,
                            inputTokens = response.inputTokens,
                            outputTokens = response.outputTokens,
                            durationMillis = response.durationMillis,
                            outcome = if (invalid) AiRequestOutcome.INVALID_FORMAT else AiRequestOutcome.SUCCESS,
                            delivered = if (invalid) 0 else accepted.size + rejections.size,
                            accepted = accepted.size,
                            rejections = rejections,
                        )
                    val logged = requestLog.record(answered)
                    pool.add(language, accepted, logged.id, now)
                    if (answered.outcome ==
                        AiRequestOutcome.SUCCESS
                    ) {
                        GapGenerationResult.DONE
                    } else {
                        GapGenerationResult.FAILED
                    }
                }
            }
        }

        /** The answer as a whole did not fit the schema (I7.1): one rejection without target or text. */
        private fun isInvalid(check: GapSentencesCheck): Boolean =
            check.accepted.isEmpty() &&
                check.rejections.singleOrNull()?.let { it.reason == AiRejectReason.SCHEMA && it.target == null } == true

        /**
         * Per target at most the sentences asked for (`aiSentencesPerItemPerRequest`) and the room
         * left in the pool (`aiSentencesMaxPerItem`); returns the kept and the dropped sentences.
         */
        private fun withinRoom(
            accepted: List<CheckedGapSentence>,
            targets: Map<AiTarget, GapCandidate>,
        ): Pair<List<CheckedGapSentence>, List<CheckedGapSentence>> {
            val kept = mutableListOf<CheckedGapSentence>()
            val dropped = mutableListOf<CheckedGapSentence>()
            accepted.groupBy { it.sentence.target }.forEach { (target, sentences) ->
                val pooled = targets[target]?.poolSentences ?: rules.aiSentencesMaxPerItem
                val room =
                    minOf(
                        rules.aiSentencesMaxPerItem - pooled,
                        rules.aiSentencesPerItemPerRequest,
                    ).coerceAtLeast(0)
                kept += sentences.take(room)
                dropped += sentences.drop(room)
            }
            return kept to dropped
        }

        /** Everything a request needs, or null if no target needs sentences. */
        private class Plan(
            val language: String,
            val input: GapSentenceInput,
            val targets: Map<AiTarget, GapCandidate>,
            val existing: Map<AiTarget, List<String>>,
            val checker: AiContentChecker,
        )

        private suspend fun plan(
            module: LanguageModule,
            languageTag: String,
        ): Plan? {
            val language = languageTag.substringBefore('-')
            val bundled = lexicon.entriesByRank(language)
            val bundledIds = bundled.mapTo(mutableSetOf()) { it.id }
            val personal = if (language == "es") vocabulary.load().personal else emptyMap()
            val catalog = lexicon.grammarUnits(language)
            val units = catalog.associateBy { it.id }
            val progress = entryProgress.allProgress().filter { it.entryId in bundledIds || it.entryId in personal }
            val unitStates = unitProgress.allProgress().filter { it.unitId in units }
            val learner = AiLearnerState.of(progress, unitStates, sessionRules.unitKnownWordMinStage)
            val visibility = SentenceVisibility(catalog, learner.unlockedUnits)
            val knownPersonal = personal.filterKeys { it in learner.knownEntries }
            // Only bundled forms may qualify a personal example for stage four (doc-4 R2).
            val bundledForms =
                if (knownPersonal.values.any { it.examples.isNotEmpty() }) {
                    lexicon.formTables(bundledIds)
                } else {
                    null
                }
            val exampleIndex = bundledForms?.let { FormIndex(bundled, it, module) }
            val entries =
                bundled +
                    knownPersonal.map { (id, word) ->
                        word.trainingEntry(id, exampleIndex, catalog, learner.knownEntries)
                    }
            val byId = entries.associateBy { it.id }
            val poolCounts = pool.counts(language)
            val unitSentences = mutableMapOf<String, List<UnitSentence>>()
            for (state in unitStates) unitSentences[state.unitId] = lexicon.unitSentences(state.unitId)

            fun lexiconSentences(target: AiTarget): List<String> =
                when (target.kind) {
                    AiTargetKind.ENTRY -> {
                        val entry = byId[target.id] ?: return emptyList()
                        exerciseRules.visibleGapSentences(entry, module, visibility).map { entry.examples[it].text }
                    }

                    AiTargetKind.UNIT -> {
                        unitSentences[target.id]
                            .orEmpty()
                            .filter {
                                it.form != null &&
                                    visibility.isVisibleInUnit(it.units, target.id, ownSentence = true)
                            }.map { it.text }
                    }
                }

            // Paused and blocked words get no new sentences: the training does not show them (doc-4 R5.1).
            val held = holds.heldIds(clock.instant())
            val candidates =
                GapSentenceCandidates(rules, dayStartHour = sessionRules.dayStartHour).select(
                    entries =
                        progress.filter { it.entryId in byId && it.entryId !in held }.map {
                            EntryCandidate(
                                it,
                                exerciseRules.finalStage(byId.getValue(it.entryId), module),
                            )
                        },
                    units = unitStates.map { UnitCandidate(it, units.getValue(it.unitId).ladder) },
                    visibleLexiconSentences = { lexiconSentences(it).size },
                    poolSentences = { poolCounts[it] ?: 0 },
                    now = clock.instant(),
                    zone = clock.zone,
                )
            if (candidates.isEmpty()) return null

            val targets = candidates.associateBy { it.target }
            val pooled = pool.sentences(targets.keys)
            val existing =
                targets.keys.associateWith { target ->
                    lexiconSentences(target) + pooled[target].orEmpty().map { it.sentence.text }
                }
            val formTables =
                (bundledForms ?: lexicon.formTables(bundledIds)) + knownPersonal.mapValues { it.value.forms }
            val index = FormIndex(entries, formTables, module)
            val knownByRank = entries.filter { it.id in learner.knownEntries }
            val inputs =
                candidates.mapNotNull { candidate ->
                    val target = candidate.target
                    val sentences = existing[target].orEmpty()
                    when (target.kind) {
                        AiTargetKind.ENTRY -> {
                            byId[target.id]?.let { entryInput(it, sentences) }
                        }

                        AiTargetKind.UNIT -> {
                            units[target.id]?.let {
                                unitInput(it, units, sentences, knownByRank, formTables, learner, visibility)
                            }
                        }
                    }
                }
            val targetLemmas = inputs.filterIsInstance<GapTargetInput.Entry>().map { it.lemma }
            val input =
                GapSentenceInput(
                    languageTag = languageTag,
                    sentencesPerTarget = rules.aiSentencesPerItemPerRequest,
                    targets = inputs,
                    knownWords = GapSentenceCandidates.vocabulary(targetLemmas, knownByRank.map { it.lemma }, rules),
                    unlockedUnits = unlockedUnitInputs(catalog, learner, module, lexicon),
                )
            return Plan(language, input, targets, existing, AiContentChecker(index, catalog, learner, contentRules))
        }

        private fun entryInput(
            entry: LexiconEntry,
            sentences: List<String>,
        ) = GapTargetInput.Entry(
            id = entry.id,
            lemma = entry.lemma,
            partOfSpeech = entry.partOfSpeech?.name?.lowercase(),
            genders = entry.genders.map { it.name.lowercase() },
            meaning = entry.mainMeaning,
            existingSentences = sentences,
        )

        /**
         * A unit with the forms of known words from stage `unitKnownWordMinStage` on (I5): the cells of
         * the unit whose other units are unlocked; for a contrast unit the unlocked cells that need
         * one of its prerequisites or theirs, e.g. the forms of *ser* and *estar*.
         */
        private suspend fun unitInput(
            unit: GrammarUnit,
            catalog: Map<String, GrammarUnit>,
            sentences: List<String>,
            knownByRank: List<LexiconEntry>,
            formTables: Map<String, List<FormCell>>,
            learner: AiLearnerState,
            visibility: SentenceVisibility,
        ): GapTargetInput.Unit {
            val contrast = unit.ladder == UnitLadder.CONTRAST
            val contrasted =
                unit.prerequisites.toSet() +
                    unit.prerequisites.flatMap { catalog[it]?.prerequisites.orEmpty() }
            val forms =
                knownByRank
                    .asSequence()
                    .filter { it.id in learner.unitWords }
                    .mapNotNull { entry ->
                        val cells =
                            formTables[entry.id].orEmpty().filter { cell ->
                                if (contrast) {
                                    cell.units.any { it in contrasted } && visibility.areUnlocked(cell.units)
                                } else {
                                    unit.id in cell.units && visibility.areUnlocked(cell.units - unit.id)
                                }
                            }
                        cells.takeIf { it.isNotEmpty() }?.let {
                            WordForms(
                                entry.lemma,
                                it.map(FormCell::form).distinct(),
                            )
                        }
                    }.take(MAX_WORDS_PER_UNIT)
                    .toList()
            return GapTargetInput.Unit(
                id = unit.id,
                name = unit.name,
                rule = lexicon.unitCard(unit.id)?.rule,
                contrast = contrast,
                forms = forms,
                existingSentences = sentences,
            )
        }

        private companion object {
            val BACKGROUND = setOf(AiRequestOccasion.SESSION_END, AiRequestOccasion.APP_START)

            /** Enough words to choose from, few enough to keep the request small. */
            const val MAX_WORDS_PER_UNIT = 12
        }
    }

/**
 * The unlocked units for a request (doc-12 I5): id and name, for units of the class "Hinweis" also
 * the short rule of their card (doc-11 G12.2). Contrast units always count as "Hinweis".
 */
internal suspend fun unlockedUnitInputs(
    catalog: List<GrammarUnit>,
    learner: AiLearnerState,
    module: LanguageModule,
    lexicon: LexiconRepository,
): List<UnlockedUnitInput> =
    catalog.filter { it.id in learner.unlockedUnits }.map { unit ->
        val hint = unit.ladder == UnitLadder.CONTRAST || !module.isStrictUnit(unit.id)
        UnlockedUnitInput(unit.id, unit.name, if (hint) lexicon.unitCard(unit.id)?.rule else null)
    }
