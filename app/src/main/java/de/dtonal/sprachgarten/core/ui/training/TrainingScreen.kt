package de.dtonal.sprachgarten.core.ui.training

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.data.app.TrainingEffects
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.SessionEndReason
import de.dtonal.sprachgarten.core.session.Exercise
import de.dtonal.sprachgarten.core.session.ExerciseTask
import de.dtonal.sprachgarten.core.session.OtherWord
import de.dtonal.sprachgarten.core.session.SessionSummary
import de.dtonal.sprachgarten.core.session.SummaryWord
import de.dtonal.sprachgarten.core.ui.garden.Blossom
import de.dtonal.sprachgarten.core.ui.garden.Sprout
import de.dtonal.sprachgarten.core.ui.reading.ReportDialog
import de.dtonal.sprachgarten.core.ui.speech.SpeechHint
import de.dtonal.sprachgarten.ui.theme.LeafShape
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.util.Locale

/** Callbacks of the training screen, one per action of the learner. */
data class TrainingActions(
    val onChoose: (String) -> Unit,
    val onKnownAlready: () -> Unit,
    val onSubmit: (String) -> Unit,
    val onNext: () -> Unit,
    val onReadAloud: () -> Unit,
    val onEnd: () -> Unit,
    val onClose: () -> Unit,
    val onIntroduce: (Boolean) -> Unit = {},
    val onExample: (String) -> Unit = {},
    /** Reads a word of the feedback aloud (doc-17 D3). */
    val onReadWord: (String) -> Unit = {},
    val onReport: (AiReportReason?) -> Unit = {},
    /** Switches "ohne Ton" (SG-51); without it the switch is not shown. */
    val onSetSoundOff: ((Boolean) -> Unit)? = null,
    /** Pauses the word on screen for the given days (doc-4 R5.1); without it the word menu is not shown. */
    val onPauseWord: ((Int) -> Unit)? = null,
    /** Blocks the word on screen (doc-4 R5.1). */
    val onBlockWord: () -> Unit = {},
    /** Pause lengths offered in the word menu, in days. */
    val pauseDurationsDays: List<Int> = emptyList(),
)

/**
 * The training: one exercise of the ladder at a time (doc-2 #6), its feedback, and the end of the
 * session. Shows nothing for [TrainingUiState.Idle].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingScreen(
    state: TrainingUiState,
    actions: TrainingActions,
    modifier: Modifier = Modifier,
    effects: TrainingEffects = TrainingEffects(),
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            val title =
                when (state) {
                    is TrainingUiState.Grammar -> if (state.checking) R.string.grammar_check else R.string.grammar
                    is TrainingUiState.Question -> stageName(state.task)
                    else -> null
                }
            if (title != null) {
                val soundOff =
                    when (state) {
                        is TrainingUiState.Grammar -> state.soundOff
                        is TrainingUiState.Question -> state.soundOff
                        else -> false
                    }
                TopAppBar(
                    title = { Text(stringResource(title)) },
                    actions = {
                        actions.onSetSoundOff?.let { onSetSoundOff ->
                            FilterChip(
                                selected = soundOff,
                                onClick = { onSetSoundOff(!soundOff) },
                                label = { Text(stringResource(R.string.sound_off)) },
                            )
                        }
                        TextButton(onClick = actions.onEnd) { Text(stringResource(R.string.training_end)) }
                        if (state is TrainingUiState.Question) {
                            actions.onPauseWord?.let { onPause ->
                                WordHoldMenu(actions.pauseDurationsDays, onPause, actions.onBlockWord)
                            }
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        val contentModifier =
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        when (state) {
            is TrainingUiState.Grammar -> {
                GrammarScreen(state, actions, contentModifier, effects.animations)
            }

            is TrainingUiState.Rules -> {
                RulesScreen(state, actions, contentModifier)
            }

            TrainingUiState.Idle -> {
                Unit
            }

            TrainingUiState.Starting -> {
                Starting(contentModifier)
            }

            is TrainingUiState.Question -> {
                Question(state, actions, contentModifier, effects.animations)
            }

            is TrainingUiState.Finished -> {
                Finished(state, actions.onClose, contentModifier)
                if (effects.animations && state.reason == SessionEndReason.COMPLETED) FallingPetals()
            }
        }
    }
}

/** Menu of a word exercise: pause or block the word (doc-4 R5.1); the next exercise follows. */
@Composable
private fun WordHoldMenu(
    pauseDurationsDays: List<Int>,
    onPause: (Int) -> Unit,
    onBlock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_more_vert),
                contentDescription = stringResource(R.string.word_hold_menu),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Text(
                text = stringResource(R.string.word_hold_explanation),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(max = 280.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            )
            pauseDurationsDays.forEach { days ->
                DropdownMenuItem(
                    text = { Text(pauseLabel(days)) },
                    onClick = {
                        expanded = false
                        onPause(days)
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.word_block)) },
                onClick = {
                    expanded = false
                    onBlock()
                },
            )
        }
    }
}

/** "1 Woche pausieren", "3 Monate pausieren": whole months of 30 days and weeks read better than days. */
@Composable
private fun pauseLabel(days: Int): String =
    when {
        days % DAYS_PER_MONTH == 0 -> {
            pluralStringResource(
                R.plurals.word_pause_months,
                days / DAYS_PER_MONTH,
                days / DAYS_PER_MONTH,
            )
        }

        days % DAYS_PER_WEEK == 0 -> {
            pluralStringResource(
                R.plurals.word_pause_weeks,
                days / DAYS_PER_WEEK,
                days / DAYS_PER_WEEK,
            )
        }

        else -> {
            pluralStringResource(R.plurals.word_pause_days, days, days)
        }
    }

private const val DAYS_PER_WEEK = 7
private const val DAYS_PER_MONTH = 30

@Composable
private fun Starting(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Sprout(size = 56.dp)
        CircularProgressIndicator()
        Text(stringResource(R.string.training_starting))
    }
}

@Composable
private fun Question(
    state: TrainingUiState.Question,
    actions: TrainingActions,
    modifier: Modifier = Modifier,
    animations: Boolean = true,
) {
    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (val task = state.task) {
            is ExerciseTask.Choice -> ChoiceExercise(task, state, actions)
            is ExerciseTask.Recall -> RecallExercise(task, state, actions)
            is ExerciseTask.Gap -> GapExercise(task, state, actions)
        }
        state.feedback?.let { feedback ->
            FeedbackPanel(
                task = state.task,
                feedback = feedback,
                animations = animations,
                canSpeak = state.speech?.canSpeak != false,
                onReadWord = actions.onReadWord,
            )
            if (feedback.ai) SentenceReport(state.locale, actions)
            Button(
                onClick = actions.onNext,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
            ) {
                Text(stringResource(R.string.training_next))
            }
        }
        SpeechHint(availability = state.speech, locale = state.locale, error = state.speechError)
    }
}

/** Stages 1 and 2: see and hear, or only hear the word, then choose its meaning (doc-4 R9). */
@Composable
private fun ColumnScope.ChoiceExercise(
    task: ExerciseTask.Choice,
    state: TrainingUiState.Question,
    actions: TrainingActions,
) {
    val answered = state.feedback != null
    PromptCard {
        PromptTitle(
            stringResource(
                if (task.audioOnly) R.string.training_prompt_listen else R.string.training_prompt_recognize,
            ),
        )
        // In stage 2 the word appears only with the feedback.
        if (!task.audioOnly || answered) {
            Text(text = task.word, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        }
        ReadAloudButton(
            label = if (task.audioOnly) R.string.training_listen else R.string.training_read_aloud,
            enabled = state.canReadAloud,
            onClick = actions.onReadAloud,
        )
    }
    task.options.forEach { option ->
        OptionButton(
            option = option,
            highlight =
                when {
                    !answered -> null
                    option == task.correctOption -> OptionHighlight.CORRECT
                    option == state.feedback?.input -> OptionHighlight.WRONG
                    else -> null
                },
            enabled = !answered,
            onClick = { actions.onChoose(option) },
        )
    }
    if (task.offersKnownAlready && !answered) {
        TextButton(onClick = actions.onKnownAlready) { Text(stringResource(R.string.training_known_already)) }
    }
}

/** Stage 3: the German meaning is shown, the word is typed (doc-4 R7). */
@Composable
private fun ColumnScope.RecallExercise(
    task: ExerciseTask.Recall,
    state: TrainingUiState.Question,
    actions: TrainingActions,
) {
    // In German like the rest of the UI, whatever the system language is.
    val languageName = remember(state.locale) { state.locale.getDisplayLanguage(Locale.GERMAN) }
    PromptCard {
        PromptTitle(stringResource(R.string.training_prompt_recall, languageName))
        Text(text = task.meaning, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        task.hint?.let { Text(text = it, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center) }
        if (task.withArticle) {
            Text(
                text = stringResource(R.string.training_prompt_recall_article),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    TypedAnswer(task, state.feedback != null, state.locale, state.specialCharacters, actions.onSubmit)
    if (state.feedback != null) {
        ReadAloudButton(R.string.training_read_aloud, enabled = state.canReadAloud, onClick = actions.onReadAloud)
    }
}

/**
 * Stage 4: the form that fills the gap is typed; the translation and, if it differs from the form,
 * the base form next to the gap are the hints (doc-4 R8.1).
 */
@Composable
private fun ColumnScope.GapExercise(
    task: ExerciseTask.Gap,
    state: TrainingUiState.Question,
    actions: TrainingActions,
) {
    PromptCard {
        PromptTitle(stringResource(R.string.training_prompt_context))
        Text(
            text =
                gapSentence(
                    sentence = task.sentence,
                    filled = state.feedback != null,
                    hint = task.hint?.let { stringResource(R.string.training_gap_hint, it) },
                ),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text = task.sentence.translation,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
    TypedAnswer(task, state.feedback != null, state.locale, state.specialCharacters, actions.onSubmit)
    if (state.feedback != null) {
        ReadAloudButton(R.string.training_read_aloud, enabled = state.canReadAloud, onClick = actions.onReadAloud)
    }
}

/** Text field with the special characters of the language as extra keys (stages 3 and 4). */
@Composable
internal fun ColumnScope.TypedAnswer(
    task: Any,
    answered: Boolean,
    locale: Locale,
    specialCharacters: List<String>,
    onSubmit: (String) -> Unit,
) {
    var value by rememberSaveable(task, stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(task) { focus.requestFocus() }

    OutlinedTextField(
        value = value,
        onValueChange = { value = it },
        modifier =
            Modifier
                .fillMaxWidth()
                .focusRequester(focus),
        enabled = !answered,
        label = { Text(stringResource(R.string.training_answer_label)) },
        singleLine = true,
        keyboardOptions =
            KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
                hintLocales = LocaleList(locale.toLanguageTag()),
            ),
        keyboardActions = KeyboardActions(onDone = { if (!answered) onSubmit(value.text) }),
    )
    if (!answered) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            specialCharacters.forEach { character ->
                val description = stringResource(R.string.training_insert_character, character)
                FilledTonalButton(
                    onClick = { value = value.insert(character) },
                    modifier =
                        Modifier
                            .widthIn(min = 40.dp)
                            .semantics { contentDescription = description },
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                    Text(character, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        Button(
            onClick = { onSubmit(value.text) },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
        ) {
            Text(stringResource(R.string.training_check))
        }
    }
}

/** The card that holds the task: what to do and the word or sentence it is about (doc-9). */
@Composable
internal fun PromptCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = LeafShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

@Composable
internal fun PromptTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
    )
}

@Composable
internal fun ReadAloudButton(
    label: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    OutlinedButton(onClick = onClick, enabled = enabled) { Text(stringResource(label)) }
}

internal enum class OptionHighlight { CORRECT, WRONG }

@Composable
internal fun OptionButton(
    option: String,
    highlight: OptionHighlight?,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors =
        when (highlight) {
            null -> {
                ButtonDefaults.outlinedButtonColors()
            }

            OptionHighlight.CORRECT -> {
                ButtonDefaults.outlinedButtonColors(
                    disabledContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            OptionHighlight.WRONG -> {
                ButtonDefaults.outlinedButtonColors(
                    disabledContainerColor = MaterialTheme.colorScheme.errorContainer,
                    disabledContentColor = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        colors = colors,
        shape = MaterialTheme.shapes.medium,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
    ) {
        Text(option, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

/**
 * Result and, unless the answer was right, the solution (doc-4 R1). After a wrong answer that names
 * another word, the panel sets it against the sought one, each to be heard on request (doc-17 D3).
 */
@Composable
private fun FeedbackPanel(
    task: ExerciseTask,
    feedback: Feedback,
    animations: Boolean,
    canSpeak: Boolean,
    onReadWord: (String) -> Unit,
) {
    val result = feedback.grade.result
    Surface(
        color =
            when (result) {
                AnswerResult.WRONG -> MaterialTheme.colorScheme.errorContainer
                AnswerResult.NEAR_MISS -> MaterialTheme.colorScheme.tertiaryContainer
                else -> MaterialTheme.colorScheme.primaryContainer
            },
        shape = LeafShape,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GardenFeedback(feedback, animations) {
                Text(
                    text =
                        when (result) {
                            AnswerResult.CORRECT -> {
                                stringResource(R.string.training_result_correct)
                            }

                            AnswerResult.NEAR_MISS -> {
                                stringResource(R.string.training_result_near_miss)
                            }

                            AnswerResult.WRONG -> {
                                stringResource(R.string.training_result_wrong)
                            }

                            AnswerResult.OTHER_MATCHING_WORD -> {
                                stringResource(
                                    R.string.training_result_other_matching_word,
                                    task.word,
                                )
                            }

                            AnswerResult.KNOWN_ALREADY -> {
                                ""
                            }
                        },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (result == AnswerResult.NEAR_MISS || result == AnswerResult.WRONG) {
                if (task !is ExerciseTask.Choice) {
                    val input = feedback.input.ifBlank { stringResource(R.string.training_no_answer) }
                    Text(stringResource(R.string.training_your_answer, input))
                }
                feedback.others.forEach { other ->
                    OtherWordLine(task, feedback.input, other, canSpeak, onReadWord)
                }
                Text(stringResource(R.string.training_solution, solution(task)), fontWeight = FontWeight.Bold)
                if (feedback.others.isNotEmpty()) {
                    ListenWordButton(task.word, canSpeak) { onReadWord(task.wordSpeech) }
                }
                feedback.grade.categories.sortedBy { it.ordinal }.forEach {
                    Text(
                        stringResource(categoryHint(it)),
                    )
                }
            } else if (result == AnswerResult.OTHER_MATCHING_WORD) {
                // doc-4 R7.3: explain the sought word, so the difference to the typed one is clear.
                val meanings = task.entry.meanings.joinToString(", ")
                Text(
                    task.entry.hint?.let {
                        stringResource(
                            R.string.training_word_meaning_hint,
                            task.word,
                            meanings,
                            it,
                        )
                    }
                        ?: stringResource(R.string.training_word_meaning, task.word, meanings),
                )
            } else if (task is ExerciseTask.Choice) {
                Text(stringResource(R.string.training_word_meaning, task.word, task.correctOption))
            }
        }
    }
}

/** The other word chosen or typed, with its meaning (doc-17 D3). */
@Composable
private fun OtherWordLine(
    task: ExerciseTask,
    input: String,
    other: OtherWord,
    canSpeak: Boolean,
    onReadWord: (String) -> Unit,
) {
    Column {
        Text(
            if (task is ExerciseTask.Choice) {
                stringResource(R.string.training_chosen_other_word, input, other.word)
            } else {
                stringResource(R.string.training_typed_other_word, other.word, other.meaning)
            },
        )
        ListenWordButton(other.word, canSpeak) { onReadWord(other.wordSpeech) }
    }
}

/** Plays [word] on request only, also with the sound off (doc-4 R2). */
@Composable
private fun ListenWordButton(
    word: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    TextButton(onClick = onClick, enabled = enabled) {
        Text(stringResource(R.string.training_listen_word, word))
    }
}

@Composable
private fun solution(task: ExerciseTask): String =
    when (task) {
        is ExerciseTask.Choice -> stringResource(R.string.training_word_meaning, task.word, task.correctOption)
        is ExerciseTask.Recall -> task.word
        is ExerciseTask.Gap -> task.sentence.form
    }

@Composable
private fun Finished(
    state: TrainingUiState.Finished,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = state.summary
    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Blossom(size = 72.dp)
        Text(
            text = stringResource(R.string.training_finished_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text =
                stringResource(
                    when {
                        state.finishedForToday -> R.string.training_finished_for_today
                        state.reason == SessionEndReason.ENDED_BY_LEARNER -> R.string.training_finished_by_learner
                        state.reason == SessionEndReason.BACKGROUND_TIMEOUT -> R.string.training_finished_background
                        else -> R.string.training_finished_time_up
                    },
                ),
            textAlign = TextAlign.Center,
        )
        GrammarSummary(R.string.grammar_new, summary.newUnits)
        GrammarSummary(R.string.grammar_known, summary.knownUnits)
        GrammarSummary(R.string.grammar_practice, summary.unitsNeedingPractice)
        if (summary.practisedWords > 0) {
            Text(
                text =
                    pluralStringResource(
                        R.plurals.training_summary_practised,
                        summary.practisedWords,
                        summary.practisedWords,
                    ),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            SummarySection(
                title = R.string.training_summary_new,
                words = summary.newWords,
                icon = { Sprout(size = 28.dp) },
            )
            SummarySection(
                title = R.string.training_summary_mastered,
                words = summary.nowMastered,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                icon = { Blossom(size = 28.dp) },
            )
            SummarySection(
                title = R.string.training_summary_need_practice,
                words = summary.needPractice,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            )
            SummarySection(
                title = R.string.training_summary_known_already,
                words = summary.knownAlready,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            )
        }
        Button(onClick = onClose, modifier = Modifier.heightIn(min = 52.dp)) {
            Text(stringResource(R.string.training_back_to_start))
        }
    }
}

/** One group of words in the summary, each with its meaning; nothing if [words] is empty. */
@Composable
private fun SummarySection(
    @StringRes title: Int,
    words: List<SummaryWord>,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    icon: (@Composable () -> Unit)? = null,
) {
    if (words.isEmpty()) return
    Surface(color = containerColor, shape = LeafShape, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                icon?.invoke()
                Text(
                    text = stringResource(title, words.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            words.forEach { word ->
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(word.word) }
                        append(" – ")
                        append(word.meaning)
                    },
                )
            }
        }
    }
}

/** The sentence with a gap, or after the answer with the form in bold. */
internal fun gapSentence(
    sentence: ExampleSentence,
    filled: Boolean,
    hint: String?,
): AnnotatedString {
    val (before, after) = sentence.withGap(GAP_MARK).split(GAP_MARK, limit = 2)
    return buildAnnotatedString {
        append(before)
        if (filled) {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(sentence.form) }
        } else {
            append(GAP)
            // The hint is only shown, never read aloud: speech uses the plain sentence (R8.1).
            hint?.let { append(" $it") }
        }
        append(after)
    }
}

private fun TextFieldValue.insert(text: String): TextFieldValue {
    val start = minOf(selection.start, selection.end)
    val end = maxOf(selection.start, selection.end)
    val newText = this.text.replaceRange(start, end, text)
    return copy(text = newText, selection = TextRange(start + text.length))
}

/** Name of the exercise shown; the substitute for stage 4 is named like the recall it shows (doc-11 G11.4). */
private fun stageName(task: ExerciseTask): Int =
    when {
        task.stage == 1 -> R.string.training_stage_recognize
        task.stage == 2 -> R.string.training_stage_listen
        task.stage == 3 || task is ExerciseTask.Recall -> R.string.training_stage_recall
        else -> R.string.training_stage_context
    }

internal fun categoryHint(category: AnswerCategory): Int =
    when (category) {
        AnswerCategory.DIACRITIC -> R.string.training_near_miss_diacritic
        AnswerCategory.TYPO -> R.string.training_near_miss_typo
        AnswerCategory.ARTICLE_MISSING -> R.string.training_near_miss_article_missing
        AnswerCategory.ARTICLE_WRONG -> R.string.training_near_miss_article_wrong
        AnswerCategory.LEMMA_INSTEAD_OF_FORM -> R.string.training_near_miss_lemma_instead_of_form
        AnswerCategory.FORM_CONFUSION -> R.string.training_category_form_confusion
        AnswerCategory.AGREEMENT_CONFUSION -> R.string.training_category_agreement_confusion
        AnswerCategory.OTHER_FORM_OF_WORD -> R.string.training_category_other_form_of_word
        AnswerCategory.WORD_ORDER -> R.string.training_category_word_order
        AnswerCategory.DISTRACTOR_TILE -> R.string.training_category_distractor_tile
    }

private const val GAP_MARK = "\u0000"
private const val GAP = "_____"

private val previewEntry =
    LexiconEntry(
        id = "es-000001",
        kind = EntryKind.WORD,
        lemma = "hablar",
        partOfSpeech = PartOfSpeech.VERB,
        rank = 1,
        meanings = listOf("sprechen"),
        examples =
            listOf(
                ExampleSentence("Ayer [[hablé]] con mi madre.", "Gestern habe ich mit meiner Mutter gesprochen."),
            ),
    )

private val previewActions = TrainingActions({}, {}, {}, {}, {}, {}, {}, onSetSoundOff = {})

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ChoicePreview() {
    SprachgartenTheme {
        TrainingScreen(
            state =
                TrainingUiState.Question(
                    task =
                        ExerciseTask.Choice(
                            exercise = Exercise(previewEntry.id, ExerciseOccasion.NEW_WORD, 1),
                            entry = previewEntry,
                            stage = 1,
                            finalStage = 4,
                            word = "hablar",
                            wordSpeech = "hablar",
                            options = listOf("essen", "sprechen", "gehen", "schlafen"),
                            listening = null,
                            offersKnownAlready = true,
                        ),
                    locale = Locale.forLanguageTag("es-ES"),
                    specialCharacters = listOf("ñ", "á"),
                    feedback = Feedback("essen", Grade.WRONG),
                    speech = SpeechAvailability.AVAILABLE,
                ),
            actions = previewActions,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun GapPreview() {
    SprachgartenTheme {
        TrainingScreen(
            state =
                TrainingUiState.Question(
                    task =
                        ExerciseTask.Gap(
                            exercise = Exercise(previewEntry.id, ExerciseOccasion.DUE),
                            entry = previewEntry,
                            stage = 4,
                            finalStage = 4,
                            word = "hablar",
                            wordSpeech = "hablar",
                            sentenceIndex = 0,
                            sentence = previewEntry.examples.first(),
                            hint = "hablar",
                        ),
                    locale = Locale.forLanguageTag("es-ES"),
                    specialCharacters = listOf("ñ", "á", "é", "í", "ó", "ú", "ü"),
                    speech = SpeechAvailability.AVAILABLE,
                ),
            actions = previewActions,
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FinishedPreview() {
    val casa = SummaryWord("es-000002", "la casa", "Haus")
    val hablar = SummaryWord(previewEntry.id, "hablar", "sprechen")
    SprachgartenTheme {
        TrainingScreen(
            state =
                TrainingUiState.Finished(
                    reason = SessionEndReason.COMPLETED,
                    finishedForToday = false,
                    summary =
                        SessionSummary(
                            answers = 9,
                            practisedWords = 4,
                            newWords = listOf(hablar),
                            knownAlready = emptyList(),
                            nowMastered = listOf(casa),
                            needPractice = listOf(hablar, SummaryWord("es-000003", "el perro", "Hund")),
                        ),
                ),
            actions = previewActions,
        )
    }
}

@Composable
internal fun SentenceReport(
    locale: Locale,
    actions: TrainingActions,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    Column {
        Text(stringResource(R.string.training_ai_sentence), style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { open = true }) { Text(stringResource(R.string.training_report)) }
        if (open) {
            ReportDialog(locale, { reason ->
                open = false
                actions.onReport(reason)
            }, { open = false }, sentence = true)
        }
    }
}
