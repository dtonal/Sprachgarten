package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress

/**
 * What the checks of AI content need to know about the learner (doc-12 I7.3, I7.4).
 *
 * @property knownEntries ids of the known entries, status "im Training" or "sitzt" (doc-4 R5)
 * @property unitWords known entries whose forms may be asked in a unit (doc-11 G13.2, from stage
 *   `unitKnownWordMinStage` on)
 * @property unlockedUnits ids of the unlocked units, those with progress (doc-11 G8)
 */
data class AiLearnerState(
    val knownEntries: Set<String>,
    val unitWords: Set<String>,
    val unlockedUnits: Set<String>,
) {
    companion object {
        private val KNOWN = setOf(LearningStatus.IN_TRAINING, LearningStatus.MASTERED)

        /** The state from the progress of entries and units; [unitWordMinStage] from the session rules. */
        fun of(
            entries: Collection<EntryProgress>,
            units: Collection<UnitProgress>,
            unitWordMinStage: Int,
        ): AiLearnerState {
            val known = entries.filter { it.status in KNOWN }
            return AiLearnerState(
                knownEntries = known.mapTo(mutableSetOf()) { it.entryId },
                unitWords = known.filter { it.stage >= unitWordMinStage }.mapTo(mutableSetOf()) { it.entryId },
                unlockedUnits = units.mapTo(mutableSetOf()) { it.unitId },
            )
        }
    }
}

/**
 * The automatic checks of AI content (doc-12 I7): schema, form matching against the lexicon, the
 * thresholds, target form and accepted answers of gap sentences, target words of a story and the
 * check before showing a stored gap sentence. Build it for one lexicon state and learner state; it
 * holds no state of its own between checks.
 *
 * @param index lexicon of the language, built once per lexicon
 * @param catalog the grammar units of the language in the lexicon
 */
class AiContentChecker(
    private val index: FormIndex,
    catalog: Collection<GrammarUnit>,
    private val learner: AiLearnerState,
    private val rules: AiContentRules = AiContentRules.DEFAULT,
) {
    private val units = catalog.associateBy { it.id }
    private val visibility = SentenceVisibility(catalog, learner.unlockedUnits)
    private val matcher = FormMatcher(index, learner.knownEntries, visibility)
    private val schema = AiContentSchema(rules)

    /**
     * Checks an answer with gap sentences (I7.1 to I7.4). Every sentence is checked on its own; one
     * that fails is rejected alone.
     *
     * @param requested the targets of the request
     * @param existing sentences each target has already, from lexicon and sentence pool, with or
     *   without marking, to reject duplicates
     */
    fun checkGapSentences(
        json: String,
        requested: Set<AiTarget>,
        existing: Map<AiTarget, List<String>> = emptyMap(),
    ): GapSentencesCheck {
        val answer =
            schema.gapSentences(json)
                ?: return GapSentencesCheck(emptyList(), listOf(AiRejection(AiRejectReason.SCHEMA)))
        val accepted = mutableListOf<CheckedGapSentence>()
        val rejections = answer.rejections.toMutableList()
        val seen = existing.mapValuesTo(mutableMapOf()) { (_, texts) -> texts.mapTo(mutableSetOf(), ::sentenceKey) }
        answer.drafts.forEach { draft ->
            val result = if (draft.target in requested) evaluate(draft) else Failed(AiRejectReason.UNKNOWN_TARGET)
            val keys = seen.getOrPut(draft.target) { mutableSetOf() }
            when {
                result is Failed -> {
                    rejections += AiRejection(result.reason, draft.target, draft.text)
                }

                !keys.add(sentenceKey(draft.text)) -> {
                    rejections += AiRejection(AiRejectReason.DUPLICATE, draft.target, draft.text)
                }

                else -> {
                    accepted += (result as Ok).value
                }
            }
        }
        return GapSentencesCheck(accepted, rejections)
    }

    /**
     * Checks a stored gap sentence again before it is shown (I7.6), with the lexicon and learner
     * state of this checker.
     *
     * @param existing the other sentences of the target, without [sentence] itself
     */
    fun recheck(
        sentence: GapSentenceDraft,
        existing: List<String> = emptyList(),
    ): Recheck =
        when (val result = evaluate(sentence)) {
            is Failed -> {
                Recheck(if (result.lexiconChanged) RecheckOutcome.DELETE else RecheckOutcome.SKIP, null, result.reason)
            }

            is Ok -> {
                if (existing.any { sentenceKey(it) == sentenceKey(sentence.text) }) {
                    Recheck(RecheckOutcome.DELETE, null, AiRejectReason.DUPLICATE)
                } else {
                    Recheck(RecheckOutcome.SHOW, result.value)
                }
            }
        }

    /**
     * Checks a story (I7.1, I7.3, I7.5). A story is accepted or rejected as a whole, with every
     * reason that applies.
     *
     * @param targetWords ids of the target words of the request (I3.2)
     */
    fun checkStory(
        json: String,
        targetWords: Set<String>,
    ): StoryCheck {
        val draft =
            schema.story(json, learner.knownEntries.size)
                ?: return StoryCheck(null, listOf(AiRejection(AiRejectReason.SCHEMA)))
        val reasons = linkedSetOf<AiRejectReason>()
        checkUnits(draft.units)?.let { reasons += it.reason }
        val words = draft.sentences.flatMap { matcher.match(it.text, draft.names) }
        val notKnown = words.filter { it.status != WordStatus.KNOWN }
        if (notKnown.any { it.status == WordStatus.LOCKED }) reasons += AiRejectReason.LOCKED_UNIT
        val knownShare = if (words.isEmpty()) 0.0 else (words.size - notKnown.size).toDouble() / words.size
        val distinctNotKnown = notKnown.mapTo(mutableSetOf()) { it.form }
        if (knownShare < rules.storyMinKnownShare || distinctNotKnown.size > rules.storyMaxUnknownWords) {
            reasons += AiRejectReason.TOO_MANY_UNKNOWN_WORDS
        }
        val glossary = draft.glossary.mapTo(mutableSetOf()) { index.normalize(it.form) }
        if (notKnown.any { it.status == WordStatus.UNKNOWN && it.form !in glossary }) {
            reasons += AiRejectReason.GLOSSARY_MISSING
        }
        val used =
            targetWords.filterTo(mutableSetOf()) { id ->
                words.any { w ->
                    w.knownReadings.any { it.entryId == id }
                }
            }
        if (used.size < minOf(rules.storyMinTargetWordsUsed, targetWords.size)) {
            reasons += AiRejectReason.TARGET_WORDS_MISSING
        }
        if (reasons.isNotEmpty()) return StoryCheck(null, reasons.map { AiRejection(it) })
        val story =
            CheckedStory(
                title = draft.title,
                sentences = draft.sentences,
                units = draft.units + words.flatMap { it.recognizedUnits },
                names = draft.names,
                glossary = draft.glossary,
                questions = draft.questions,
                targetWordsUsed = used,
            )
        return StoryCheck(story, emptyList())
    }

    /** Result of one step of a check: a value or why it failed. */
    private sealed interface Check<out T>

    private data class Ok<T>(
        val value: T,
    ) : Check<T>

    /** [lexiconChanged]: the lexicon decides it, not the learner state (I7.6). */
    private data class Failed(
        val reason: AiRejectReason,
        val lexiconChanged: Boolean = true,
    ) : Check<Nothing>

    /** I7.3 and I7.4 for one gap sentence, without duplicates. */
    private fun evaluate(draft: GapSentenceDraft): Check<CheckedGapSentence> {
        val target = draft.target
        val entry = index.entries[target.id].takeIf { target.kind == AiTargetKind.ENTRY }
        val unit = units[target.id].takeIf { target.kind == AiTargetKind.UNIT }
        if (entry == null && unit == null) return Failed(AiRejectReason.UNKNOWN_TARGET)
        checkUnits(draft.units)?.let { return it }

        // I7.3: every word outside the marking is known. Before and after are matched apart, so no
        // phrase or form reaches across the marking.
        val markStart = draft.text.indexOf(MARK_START)
        val markEnd = draft.text.indexOf(MARK_END, markStart + MARK_START.length)
        if (markStart < 0 || markEnd < 0) return Failed(AiRejectReason.SCHEMA)
        val words =
            matcher.match(draft.text.substring(0, markStart), draft.names) +
                matcher.match(draft.text.substring(markEnd + MARK_END.length), draft.names)
        val notKnown = words.filter { it.status != WordStatus.KNOWN }
        if (notKnown.isNotEmpty()) {
            val locked = notKnown.any { it.status == WordStatus.LOCKED }
            // A word with readings that is not known any more belongs to an entry the learner does
            // not know now. A word gone from the lexicon, or one whose cells are locked although
            // unlocked units stay unlocked, means the lexicon changed.
            val lexiconChanged = notKnown.any { it.status == WordStatus.LOCKED || it.readings.isEmpty() }
            return Failed(if (locked) AiRejectReason.LOCKED_UNIT else AiRejectReason.UNKNOWN_WORD, lexiconChanged)
        }

        // I7.4: target form
        val form = draft.text.substring(markStart + MARK_START.length, markEnd)
        val formKey = index.normalize(form)
        val targetReadings =
            when (val check = if (unit == null) entryReadings(target.id, formKey) else unitReadings(unit, formKey)) {
                is Failed -> return check
                is Ok -> check.value
            }
        val targetEntries = targetReadings.mapTo(mutableSetOf()) { it.entryId }
        val contrastForm =
            if (unit?.ladder == UnitLadder.CONTRAST) {
                val contrast = draft.contrastForm
                if (contrast == null || !isContrastForm(contrast, formKey, targetReadings, unit)) {
                    return Failed(AiRejectReason.CONTRAST_FORM)
                }
                contrast
            } else {
                null
            }

        // The target unit itself: a contrast unit has no cell that would bring it in.
        val recognized = words.flatMap { it.recognizedUnits } + commonUnits(targetReadings) + listOfNotNull(unit?.id)
        val checked =
            CheckedGapSentence(
                sentence =
                    draft.copy(
                        otherForms = fittingOtherForms(draft.otherForms, formKey, contrastForm, targetEntries, unit),
                        contrastForm = contrastForm,
                        units = draft.units + recognized,
                    ),
                entryId = targetEntries.singleOrNull(),
                cell = targetReadings.map { it.cell }.distinct().singleOrNull(),
            )
        return Ok(checked)
    }

    /**
     * I7.4: further fitting forms only from the same entry; others are dropped, the sentence stays.
     * For a form or agreement unit only cells of that unit count (decision of the developer,
     * doc-12 I7.7), so a form of another tense never passes as correct. The contrast form is the
     * wrong counterpart and never counts as correct.
     */
    private fun fittingOtherForms(
        otherForms: List<String>,
        formKey: String,
        contrastForm: String?,
        targetEntries: Set<String>,
        unit: GrammarUnit?,
    ): List<String> {
        val sameEntry =
            if (unit != null && unit.ladder != UnitLadder.CONTRAST) {
                targetEntries.flatMapTo(mutableSetOf()) { id ->
                    index.formTables[id]
                        .orEmpty()
                        .filter { unit.id in it.units }
                        .map { index.normalize(it.form) }
                }
            } else {
                targetEntries.flatMapTo(mutableSetOf()) { index.formsOf(it) }
            }
        val excluded = setOfNotNull(formKey, contrastForm?.let(index::normalize))
        return otherForms
            .filter { index.normalize(it).let { key -> key.isNotEmpty() && key !in excluded && key in sameEntry } }
            .distinctBy { index.normalize(it) }
    }

    /**
     * I7.4: the contrast form has another text and is an unlocked cell of the same word, or the same
     * cell of another word from stage `unitKnownWordMinStage` on (doc-12 I7.4, decision of the
     * developer for *ser* and *estar*). Another word only counts if the two words belong to different
     * prerequisites of the contrast unit: *es* of *ser* (`es.verb.ser`) against *está* of *estar*
     * (`es.verb.estar`). So *hablé* is no counterpart of *desayuné* in a contrast of tenses.
     */
    private fun isContrastForm(
        contrast: String,
        formKey: String,
        targetReadings: Set<Reading>,
        unit: GrammarUnit,
    ): Boolean {
        val key = index.normalize(contrast)
        if (key == formKey) return false
        val targetEntries = targetReadings.mapTo(mutableSetOf()) { it.entryId }
        val targetCells = targetReadings.mapNotNullTo(mutableSetOf()) { it.cell }
        val targetUnits = targetEntries.flatMapTo(mutableSetOf()) { prerequisiteUnitsOf(it, unit) }
        return index.readingsFor(key.split(' ')).any { reading ->
            val sameWord = reading.entryId in targetEntries
            val otherWord =
                reading.cell in targetCells &&
                    reading.entryId in learner.unitWords &&
                    isOtherWordOfContrast(prerequisiteUnitsOf(reading.entryId, unit), targetUnits)
            reading.cell != null && visibility.areUnlocked(reading.units) && (sameWord || otherWord)
        }
    }

    /** Both words need prerequisites of the contrast unit, and not the same ones. */
    private fun isOtherWordOfContrast(
        units: Set<String>,
        targetUnits: Set<String>,
    ): Boolean = units.isNotEmpty() && targetUnits.isNotEmpty() && units.none { it in targetUnits }

    /** The prerequisites of the contrast [unit] that cells of the entry need, e.g. `es.verb.ser`. */
    private fun prerequisiteUnitsOf(
        entryId: String,
        unit: GrammarUnit,
    ): Set<String> =
        index.formTables[entryId]
            .orEmpty()
            .flatMapTo(mutableSetOf()) { cell -> cell.units.filter { it in unit.prerequisites } }

    /** Word ladder: lemma, alternative or an unlocked cell of the entry; verbs only the infinitive. */
    private fun entryReadings(
        entryId: String,
        formKey: String,
    ): Check<Set<Reading>> {
        val entry = index.entries.getValue(entryId)
        if (entry.kind == EntryKind.PHRASE) {
            return if (formKey in index.formsOf(entryId)) {
                Ok(setOf(Reading(entryId)))
            } else {
                Failed(AiRejectReason.TARGET_FORM)
            }
        }
        val readings =
            index
                .readingsFor(formKey.split(' '))
                .filter { it.entryId == entryId }
                .filter { entry.partOfSpeech != PartOfSpeech.VERB || it.cell == null }
                .filterTo(mutableSetOf()) { visibility.areUnlocked(it.units) }
        return if (readings.isEmpty()) Failed(AiRejectReason.TARGET_FORM) else Ok(readings)
    }

    /**
     * Unit: a cell of the unit of a word from stage `unitKnownWordMinStage` on whose other units are
     * unlocked (doc-11 G9.3, G13.2). A contrast unit has no cells of its own (doc-11 G9.1): there the
     * marked form is any unlocked cell of such a word. Only the stage of the word is learner state.
     */
    private fun unitReadings(
        unit: GrammarUnit,
        formKey: String,
    ): Check<Set<Reading>> {
        if (unit.ladder == UnitLadder.SYNTAX) return Failed(AiRejectReason.TARGET_FORM)
        val cells =
            index
                .readingsFor(formKey.split(' '))
                .filter { it.cell != null && (unit.ladder == UnitLadder.CONTRAST || unit.id in it.units) }
                .filter { visibility.areUnlocked(it.units - unit.id) }
        if (cells.isEmpty()) return Failed(AiRejectReason.TARGET_FORM)
        val ofKnownWords = cells.filterTo(mutableSetOf()) { it.entryId in learner.unitWords }
        return if (ofKnownWords.isEmpty()) {
            Failed(AiRejectReason.TARGET_FORM, lexiconChanged = false)
        } else {
            Ok(ofKnownWords)
        }
    }

    /** I7.3 point 5: every unit of the list is in the lexicon and unlocked, the list is not empty. */
    private fun checkUnits(sentenceUnits: Set<String>): Failed? {
        if (units.isEmpty()) return null
        return when {
            sentenceUnits.isEmpty() -> Failed(AiRejectReason.SCHEMA)
            sentenceUnits.any { it !in units } -> Failed(AiRejectReason.UNKNOWN_UNIT)
            !visibility.isVisible(sentenceUnits) -> Failed(AiRejectReason.LOCKED_UNIT, lexiconChanged = false)
            else -> null
        }
    }

    /** A sentence after normalization, without marking, to find duplicates (I7.4). */
    private fun sentenceKey(text: String): String =
        TextNormalizer.basic(text.replace(MARK_START, "").replace(MARK_END, ""), index.language)

    private companion object {
        const val MARK_START = "[["
        const val MARK_END = "]]"
    }
}
