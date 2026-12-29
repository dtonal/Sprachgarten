package de.dtonal.sprachgarten.core.ui.training

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.UnitCard
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.session.FormLabel
import de.dtonal.sprachgarten.core.session.SentencePuzzle
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun GrammarSummary(
    title: Int,
    units: List<String>,
) {
    if (units.isEmpty()) return
    Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
    units.forEach { Text(it) }
}

@Composable
private fun Rule(
    title: String,
    card: UnitCard,
    actions: TrainingActions,
) {
    PromptCard {
        PromptTitle(title)
        Text(card.rule)
        (listOf(card.tableHeader) + card.tableRows).filter { it.isNotEmpty() }.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { Text(it, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium) }
            }
        }
        card.examples.forEach {
            Text(it.plainText, style = MaterialTheme.typography.titleMedium)
            Text(it.translation)
            TextButton(
                onClick = { actions.onExample(it.plainText) },
            ) { Text(stringResource(R.string.training_read_aloud)) }
        }
    }
}

@Composable
internal fun RulesScreen(
    state: TrainingUiState.Rules,
    actions: TrainingActions,
    modifier: Modifier = Modifier,
) {
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val card = selected?.let { state.cards.getOrNull(it) }
    val back = { if (card == null) actions.onClose() else selected = null }
    BackHandler(onBack = back)
    key(selected) {
        Column(
            modifier.verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextButton(onClick = back) { Text(stringResource(R.string.navigate_back)) }
            if (card == null) {
                PromptTitle(stringResource(R.string.grammar))
                Text(
                    stringResource(R.string.grammar_counts, state.cards.size, state.cards.count { it.mastered }),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(stringResource(R.string.grammar_hint), style = MaterialTheme.typography.bodyMedium)
                if (state.cards.isEmpty()) Text(stringResource(R.string.grammar_empty))
                state.cards.forEachIndexed { index, topic ->
                    OutlinedButton(
                        onClick = { selected = index },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text(topic.name, style = MaterialTheme.typography.titleMedium)
                            val status = if (topic.mastered) R.string.grammar_mastered else R.string.grammar_learning
                            Text(stringResource(R.string.grammar_stage, stringResource(status), topic.progress.stage))
                            val due =
                                topic.progress.card.due
                                    .atZone(ZoneId.systemDefault())
                            Text(
                                if (topic.dueNow(state.now)) {
                                    stringResource(R.string.grammar_due_now)
                                } else {
                                    stringResource(
                                        R.string.detail_due,
                                        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).format(due),
                                    )
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                Rule(card.name, card.card, actions)
            }
        }
    }
}

@Composable
internal fun GrammarScreen(
    state: TrainingUiState.Grammar,
    actions: TrainingActions,
    modifier: Modifier = Modifier,
    animations: Boolean = true,
) {
    val item = state.item
    key(state.unit.id, item) {
        var open by rememberSaveable { mutableStateOf(false) }
        Column(
            modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (item == null) {
                Rule(state.unit.name, state.card, actions)
                if (state.review) {
                    Button(
                        onClick = actions.onNext,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.training_next)) }
                } else {
                    Button(onClick = {
                        actions.onIntroduce(false)
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.grammar_unlock)) }
                    if (state.checkSize > 0) {
                        OutlinedButton(onClick = {
                            actions.onIntroduce(true)
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                stringResource(R.string.training_known_already),
                            )
                        }
                    }
                }
                return@Column
            }
            val feedback = state.feedback
            val choice = item.options.isNotEmpty()
            if (state.checking) Text(stringResource(R.string.grammar_step, item.stage, state.checkSize))
            PromptCard {
                Text(state.unit.name, style = MaterialTheme.typography.labelLarge)
                if (state.unit.ladder == UnitLadder.SYNTAX) {
                    Text(
                        stringResource(
                            when {
                                choice -> R.string.grammar_sentence_choice
                                item.puzzle?.tiles?.size == item.puzzle?.size -> R.string.grammar_puzzle
                                else -> R.string.grammar_puzzle_extra
                            },
                        ),
                    )
                    PromptTitle(checkNotNull(item.sentence).translation)
                } else {
                    Text(stringResource(if (choice) R.string.grammar_choose else R.string.grammar_type))
                    PromptTitle(item.gap ?: item.phrase ?: item.form.entry!!.lemma)
                    item.sentence?.let { Text(it.translation) }
                    if (item.sentence == null) state.cell?.let { Text(it) }
                    if (!choice && (item.sentence != null || item.phrase != null)) {
                        val hint = state.lemmaHint
                        if (hint != null) {
                            Text(stringResource(R.string.grammar_lemma, hint))
                        } else if (item.phrase != null) {
                            item.form.entry?.let { Text(it.mainMeaning) }
                        }
                    }
                }
            }
            if (feedback == null) {
                if (item.puzzle != null) {
                    Puzzle(item.puzzle, actions.onSubmit)
                } else if (choice) {
                    item.options.forEach { option ->
                        OutlinedButton(
                            onClick = { actions.onChoose(option) },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(option) }
                    }
                } else {
                    TypedAnswer(item, false, state.locale, state.specialCharacters, actions.onSubmit)
                }
            } else {
                val result = feedback.grade.result
                val alternative =
                    result == AnswerResult.CORRECT && item.puzzle != null &&
                        feedback.input !=
                        item.puzzle.orders
                            .first()
                            .joinToString(" ")
                val label =
                    when (result) {
                        AnswerResult.CORRECT -> R.string.training_result_correct
                        AnswerResult.NEAR_MISS -> R.string.training_result_near_miss
                        else -> R.string.training_result_wrong
                    }
                GardenFeedback(feedback, animations) {
                    Text(
                        stringResource(if (alternative) R.string.puzzle_also_correct else label),
                        style = MaterialTheme.typography.titleLarge,
                        color =
                            if (result == AnswerResult.WRONG) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                    )
                }
                val forms = feedback.forms
                if (forms == null) {
                    Text(feedback.input)
                    val solution = if (alternative) R.string.puzzle_other_order else R.string.training_solution
                    Text(stringResource(solution, item.sentence?.plainText ?: item.form.expectedForm))
                } else {
                    // doc-17 D3, doc-11 G14.3: the chosen form with its cell next to the sought one.
                    Text(stringResource(R.string.grammar_your_choice, formLabel(forms.chosen)))
                    val sentence = item.sentence?.plainText
                    if (sentence == null) {
                        Text(stringResource(R.string.training_solution, formLabel(forms.expected)))
                    } else {
                        // The whole sentence stays the solution; the sought form comes with its cell.
                        Text(stringResource(R.string.training_solution, sentence))
                        Text(stringResource(R.string.grammar_sought_form, formLabel(forms.expected)))
                    }
                }
                if (feedback.ai) SentenceReport(state.locale, actions)
                feedback.grade.categories.forEach { Text(stringResource(categoryHint(it))) }
                if (state.checking && item.stage == state.checkSize &&
                    result != AnswerResult.WRONG
                ) {
                    Text(stringResource(R.string.grammar_passed))
                }
                Button(
                    onClick = actions.onNext,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.training_next)) }
            }
            if (!state.checking || feedback?.grade?.result == AnswerResult.WRONG) {
                TextButton(onClick = { open = true }) { Text(stringResource(R.string.grammar_rule)) }
            }
        }
        if (open) {
            Dialog(onDismissRequest = { open = false }) {
                androidx.compose.material3.Surface(shape = MaterialTheme.shapes.large) {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(12.dp)) {
                        TextButton(onClick = { open = false }) { Text(stringResource(R.string.navigate_back)) }
                        Rule(state.unit.name, state.card, actions)
                    }
                }
            }
        }
    }
}

/** A form as the feedback names it, with base form and cell if it has one (doc-11 G14.3). */
@Composable
private fun formLabel(label: FormLabel): String =
    if (label.lemma == null || label.cell == null) {
        label.form
    } else {
        stringResource(R.string.grammar_form_cell, label.form, label.lemma, label.cell)
    }

@Composable
private fun Puzzle(
    puzzle: SentencePuzzle,
    submit: (String) -> Unit,
) {
    // Indices distinguish identical tiles, e.g. two occurrences of "no".
    var placed by rememberSaveable(puzzle) { mutableStateOf(listOf<Int>()) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.grammar_placed))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            placed.forEach { index ->
                Button(onClick = { placed = placed - index }) { Text(puzzle.tiles[index]) }
            }
        }
        Text(stringResource(R.string.grammar_bank))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            puzzle.tiles.forEachIndexed { index, tile ->
                OutlinedButton(onClick = { placed = placed + index }, enabled = index !in placed) {
                    Text(tile)
                }
            }
        }
        Button(
            onClick = { submit(placed.joinToString(" ") { puzzle.tiles[it] }) },
            enabled = placed.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.training_check)) }
    }
}
