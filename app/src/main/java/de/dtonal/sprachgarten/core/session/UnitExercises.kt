package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.CheckedGapSentence
import de.dtonal.sprachgarten.core.learner.FormTask
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.learner.SentenceVisibility
import de.dtonal.sprachgarten.core.learner.gapHint
import de.dtonal.sprachgarten.core.model.AiSentenceRef
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.Marking
import de.dtonal.sprachgarten.core.model.SentenceSource
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.lang.api.LanguageModule
import kotlin.random.Random

data class UnitExercise(
    val stage: Int,
    val form: FormTask,
    val options: List<String> = emptyList(),
    val sentence: UnitSentence? = null,
    val source: SentenceSource? = null,
    val index: Int? = null,
    val phrase: String? = null,
    val puzzle: SentencePuzzle? = null,
    val aiSentence: AiSentenceRef? = null,
    val hintEntries: List<LexiconEntry> = listOfNotNull(form.entry),
) {
    fun lemmaHint(language: LanguageModule): String? {
        if (hintEntries.isEmpty()) return null
        val accepted = listOf(form.expectedForm) + form.otherForms
        return hintEntries.map { it.gapHint(accepted, language) ?: return null }.sorted().joinToString(" / ")
    }

    val gap get() = sentence?.let { Marking.find(it.text)?.withGap("_____") }
    internal val key get() = sentence?.plainText ?: "${form.entry?.id}:${form.expectedCell ?: form.expectedForm}"

    internal fun matches(record: AnswerRecord) =
        record.aiSentence == aiSentence && record.sentenceSource == source && record.sentenceIndex == index &&
            (
                source == SentenceSource.UNIT_SENTENCE ||
                    (record.entryId == form.entry?.id && record.expectedCell == form.expectedCell)
            )
}

/**
 * A form as the feedback to a form choice names it (doc-11 G14.3): the form, and if it has a cell in
 * the form table of the word its base form and the learner-facing [cell], e.g. *hablo: hablar · yo
 * · Präsens*. A contrast form of another word has neither.
 */
data class FormLabel(
    val form: String,
    val lemma: String? = null,
    val cell: String? = null,
)

/** The chosen and the sought form after a wrong form choice (doc-17 D3). */
data class FormContrast(
    val chosen: FormLabel,
    val expected: FormLabel,
)

/**
 * Chosen and sought form of a wrong form choice ([UnitExercise.options], ladders form, contrast and
 * agreement); null for a right answer and for other exercises. Uses the cell the grade has found
 * (doc-11 G14.3), never grades again.
 */
fun UnitExercise.formContrast(
    input: String,
    grade: Grade,
    language: LanguageModule,
): FormContrast? {
    if (options.isEmpty() || puzzle != null || grade.result != AnswerResult.WRONG) return null

    fun label(
        text: String,
        cell: String?,
    ) = if (cell == null || form.entry == null) {
        FormLabel(text)
    } else {
        FormLabel(text, form.entry.lemma, language.cellLabel(cell))
    }
    return FormContrast(label(input, grade.givenCell), label(form.expectedForm, form.expectedCell))
}

/** A session's used items, including the items of failed checks (G9.4). */
class UnitExercises(
    private val catalog: List<GrammarUnit>,
    private val entries: Map<String, LexiconEntry>,
    private val tables: Map<String, List<FormCell>>,
    private val known: Set<String>,
    private val random: Random = Random.Default,
    private val language: LanguageModule,
) {
    private val used = mutableSetOf<String>()
    private val last = mutableMapOf<String, FormTask>()

    fun remember(
        unit: GrammarUnit,
        item: UnitExercise,
    ) {
        used += item.key
        last[unit.id] = item.form
    }

    /** Reserve distinct items for a check before offering it. */
    fun select(
        unit: GrammarUnit,
        unlocked: Set<String>,
        sentences: List<UnitSentence>,
        history: List<AnswerRecord>,
        stages: IntRange,
        check: Boolean,
        extraSentences: Map<AiSentenceRef, CheckedGapSentence> = emptyMap(),
    ): List<UnitExercise> {
        val visibility = SentenceVisibility(catalog, unlocked)
        val agreement = unit.ladder == UnitLadder.AGREEMENT
        val contrast = unit.ladder == UnitLadder.CONTRAST

        fun visible(
            ids: Set<String>,
            own: Boolean = false,
        ) = visibility.isVisibleInUnit(ids, unit.id, own, check)

        val syntax = unit.ladder == UnitLadder.SYNTAX

        fun syntaxPool(stage: Int): List<UnitExercise> {
            val material =
                sentences.mapIndexedNotNull { i, sentence ->
                    if (!visible(sentence.units, true)) return@mapIndexedNotNull null
                    UnitExercise(
                        stage,
                        FormTask(sentence.plainText),
                        sentence = sentence,
                        source = SentenceSource.UNIT_SENTENCE,
                        index = i,
                    )
                }
            if (stage != 2) return material
            return material +
                entries.values.flatMap { entry ->
                    entry.examples.mapIndexedNotNull { i, example ->
                        if (unit.id !in example.units || !visible(example.units)) return@mapIndexedNotNull null
                        UnitExercise(
                            stage,
                            FormTask(example.plainText, entry = entry),
                            sentence = UnitSentence(example.text, example.translation, example.units),
                            source = SentenceSource.ENTRY_EXAMPLE,
                            index = i,
                            hintEntries = emptyList(),
                        )
                    }
                }
        }

        val forms =
            if (syntax) {
                emptyList()
            } else {
                tables.flatMap { (id, cells) ->
                    val entry = entries[id] ?: return@flatMap emptyList()
                    val visibleCells = cells.filter { unit.id in it.units && visible(it.units) }
                    if (agreement) {
                        // A marker such as "joven" does not distinguish the two genders. Never guess one.
                        visibleCells.groupBy { it.form }.map { (text, matching) ->
                            FormTask(
                                text,
                                expectedCell = matching.singleOrNull()?.cell,
                                entry = entry,
                                wordCells = cells,
                                agreement = true,
                            )
                        }
                    } else {
                        visibleCells.map { FormTask(it.form, expectedCell = it.cell, entry = entry, wordCells = cells) }
                    }
                }
            }
        val familiar = forms.filter { it.entry?.id in known }
        val extra =
            if (!check && !syntax &&
                (contrast || stages.first == 3)
            ) {
                extraSentences.entries.toList()
            } else {
                emptyList()
            }
        val additional =
            extra.map {
                it.value.sentence.run { UnitSentence(text, translation, units, otherForms, contrastForm) }
            }
        val own =
            (sentences + additional).mapIndexedNotNull { i, sentence ->
                val target = sentence.form ?: return@mapIndexedNotNull null
                if (!visible(sentence.units, true)) return@mapIndexedNotNull null
                val candidate = extra.getOrNull(i - sentences.size)
                val checked = candidate?.value
                val form =
                    if (checked != null && !contrast) {
                        // Only the recheck knows which readings still meet the learner's word stage.
                        FormTask(
                            target,
                            expectedCell = checked.cell,
                            entry = entries[checked.entryId],
                            wordCells = tables[checked.entryId].orEmpty(),
                            agreement = agreement,
                        )
                    } else if (contrast) {
                        val pair =
                            tables.entries.firstOrNull { (id, cells) ->
                                (checked == null || checked.entryId == id) &&
                                    cells.any { it.form.equals(target, true) } &&
                                    cells.any { it.form.equals(sentence.contrastForm, true) }
                            }
                        FormTask(target, entry = entries[pair?.key], wordCells = pair?.value.orEmpty())
                    } else {
                        forms.firstOrNull { it.expectedForm.equals(target, true) } ?: return@mapIndexedNotNull null
                    }
                val ref = candidate?.key
                val expected = if (agreement || contrast) target.lowercase() else target
                UnitExercise(
                    0,
                    form.copy(expectedForm = expected, otherForms = sentence.otherForms),
                    sentence = sentence,
                    source = if (ref == null) SentenceSource.UNIT_SENTENCE else SentenceSource.AI_SENTENCE,
                    aiSentence = ref,
                    index = i.takeIf { ref == null },
                    hintEntries =
                        form.entry?.let { listOf(it) } ?: sentence.contrastForm
                            ?.let { other ->
                                // Two different verbs: show both lemmas in stable order without revealing the answer.
                                listOf(target, other)
                                    .mapNotNull { word ->
                                        val id =
                                            tables.entries
                                                .firstOrNull { (_, cells) ->
                                                    cells.any { it.form.equals(word, true) }
                                                }?.key
                                        entries[id]
                                    }.distinct()
                                    .takeIf { it.size == 2 }
                            }.orEmpty(),
                )
            }
        val examples =
            familiar.flatMap { form ->
                checkNotNull(form.entry).examples.mapIndexedNotNull { i, example ->
                    if (!example.form.equals(form.expectedForm, true) ||
                        !visible(example.units)
                    ) {
                        return@mapIndexedNotNull null
                    }
                    val sentence = UnitSentence(example.text, example.translation, example.units, example.otherForms)
                    UnitExercise(
                        0,
                        form.copy(expectedForm = example.form, otherForms = example.otherForms),
                        sentence = sentence,
                        source = SentenceSource.ENTRY_EXAMPLE,
                        index = i,
                    )
                }
            }

        fun pool(stage: Int): List<UnitExercise> =
            when {
                syntax -> {
                    syntaxPool(stage)
                }

                contrast -> {
                    own.filter { it.sentence?.contrastForm != null }
                }

                stage == 3 -> {
                    own + examples
                }

                agreement && stage == 1 -> {
                    own.filter { it.form.entry?.id in known }
                }

                agreement -> {
                    familiar.mapNotNull { form ->
                        val context =
                            (own + examples).firstOrNull {
                                it.form.entry == form.entry &&
                                    it.form.expectedForm.equals(form.expectedForm, true)
                            }
                        val gap = context?.gap ?: return@mapNotNull null
                        val before =
                            gap
                                .substringBefore("_____")
                                .trim()
                                .split(' ')
                                .takeLast(3)
                                .joinToString(" ")
                        val after =
                            gap
                                .substringAfter("_____")
                                .trim()
                                .split(' ')
                                .take(2)
                                .joinToString(" ")
                        val suffix = if (after.firstOrNull()?.isLetterOrDigit() == true) " $after" else after
                        UnitExercise(
                            stage,
                            form.copy(otherForms = context.form.otherForms),
                            phrase = "$before _____$suffix".trim(),
                        )
                    }
                }

                else -> {
                    familiar.map { UnitExercise(stage, it) }
                }
            }

        val selected = mutableListOf<UnitExercise>()
        for (stage in stages) {
            val previous = selected.lastOrNull()?.form ?: last[unit.id]
            val candidates = if (check) stage downTo stage else stage downTo 1
            val item =
                candidates.firstNotNullOfOrNull { shown ->
                    pool(shown)
                        .filter { it.key !in used && selected.none { other -> other.key == it.key } }
                        .shuffled(random)
                        .sortedByDescending {
                            val wrong = history.lastOrNull(it::matches)?.result == AnswerResult.WRONG
                            if (syntax) return@sortedByDescending if (wrong) 1 else 0
                            (if (wrong) 4 else 0) + (if (it.form.entry != previous?.entry) 1 else 0) +
                                (if (it.form.expectedCell != previous?.expectedCell) 1 else 0)
                        }.firstNotNullOfOrNull pick@{ candidate ->
                            if (syntax) {
                                val sentence = checkNotNull(candidate.sentence)
                                if (shown == 1) {
                                    val wrong = sentence.wrongVariants.distinct() - sentence.plainText
                                    if (wrong.size < 2) return@pick null
                                    return@pick candidate.copy(
                                        stage = stage,
                                        options = (wrong.take(2) + sentence.plainText).shuffled(random),
                                    )
                                }
                                val puzzle = sentence.puzzle(language, shown == 3, random) ?: return@pick null
                                return@pick candidate.copy(stage = stage, puzzle = puzzle)
                            }
                            if (shown != 1) return@pick candidate.copy(stage = stage)
                            val choices = options(candidate, unlocked + unit.id) ?: return@pick null
                            candidate.copy(stage = stage, options = choices)
                        }
                } ?: return emptyList()
            selected += item
        }
        return selected
    }

    private fun options(
        item: UnitExercise,
        available: Set<String>,
    ): List<String>? {
        val target = item.form.expectedForm
        item.sentence?.contrastForm?.let { return listOf(target, it.lowercase()).shuffled(random) }
        val alternatives =
            item.form.wordCells
                .shuffled(random)
                .sortedByDescending { available.containsAll(it.units) }
                .map { it.form }
                .distinctBy { it.lowercase() }
                .filterNot { word -> (item.form.otherForms + target).any { it.equals(word, true) } }
                .take(3)
        if (alternatives.size < 3) return null
        return (alternatives + target).shuffled(random)
    }
}
