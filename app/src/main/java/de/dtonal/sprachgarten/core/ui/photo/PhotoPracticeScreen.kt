package de.dtonal.sprachgarten.core.ui.photo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.session.PhotoTask
import de.dtonal.sprachgarten.core.ui.reading.ReportDialog
import de.dtonal.sprachgarten.core.ui.speech.SpeechHint
import de.dtonal.sprachgarten.core.ui.training.OptionButton
import de.dtonal.sprachgarten.core.ui.training.OptionHighlight
import de.dtonal.sprachgarten.core.ui.training.PromptCard
import de.dtonal.sprachgarten.core.ui.training.PromptTitle
import de.dtonal.sprachgarten.core.ui.training.ReadAloudButton
import de.dtonal.sprachgarten.core.ui.training.TypedAnswer
import de.dtonal.sprachgarten.core.ui.training.categoryHint
import de.dtonal.sprachgarten.core.ui.training.gapSentence
import de.dtonal.sprachgarten.ui.theme.LeafShape
import java.util.Locale

/** What the learner can do in a practice of a photo lesson. */
data class PhotoPracticeActions(
    val onChoose: (String) -> Unit,
    val onSubmit: (String) -> Unit,
    val onNext: () -> Unit,
    val onReadAloud: () -> Unit,
    val onReport: (AiReportReason?) -> Unit,
    val onClose: () -> Unit,
)

/**
 * A practice of a photo lesson (doc-13 P7): one exercise at a time, "Beenden" at any time, the line
 * at the end without points (P1 step 8).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoPracticeScreen(
    state: PhotoPracticeUiState,
    actions: PhotoPracticeActions,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(state.scene.ifBlank { stringResource(R.string.photo_lesson_untitled) }) },
                actions = {
                    if (state.step !is PhotoPracticeStep.Finished) {
                        TextButton(onClick = actions.onClose) { Text(stringResource(R.string.photo_practice_end)) }
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (val step = state.step) {
                PhotoPracticeStep.Loading -> {
                    Text(stringResource(R.string.photo_practice_loading))
                }

                is PhotoPracticeStep.Question -> {
                    SpeechHint(availability = state.speech, locale = state.locale)
                    Exercise(state, step, actions)
                }

                is PhotoPracticeStep.Finished -> {
                    Finished(step, actions.onClose)
                }

                PhotoPracticeStep.Gone -> {
                    Text(stringResource(R.string.photo_practice_gone), textAlign = TextAlign.Center)
                    Button(onClick = actions.onClose) { Text(stringResource(R.string.photo_practice_back)) }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.Exercise(
    state: PhotoPracticeUiState,
    step: PhotoPracticeStep.Question,
    actions: PhotoPracticeActions,
) {
    val task = step.task
    val feedback = step.feedback
    val answered = feedback != null
    val canSpeak = state.speech?.canSpeak == true
    when (task) {
        is PhotoTask.Recognize -> {
            PromptCard {
                PromptTitle(stringResource(R.string.training_prompt_recognize))
                Text(task.word, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                AiNote(task)
                ReadAloudButton(R.string.training_read_aloud, enabled = canSpeak, onClick = actions.onReadAloud)
            }
            task.options.forEach { option ->
                OptionButton(
                    option = option,
                    highlight =
                        when {
                            !answered -> null
                            option == task.correctOption -> OptionHighlight.CORRECT
                            option == feedback?.input -> OptionHighlight.WRONG
                            else -> null
                        },
                    enabled = !answered,
                    onClick = { actions.onChoose(option) },
                )
            }
        }

        is PhotoTask.Recall -> {
            val languageName = remember(state.locale) { state.locale.getDisplayLanguage(Locale.GERMAN) }
            PromptCard {
                PromptTitle(stringResource(R.string.training_prompt_recall, languageName))
                Text(task.meaning, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                task.hint?.let { Text(it, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center) }
                if (task.withArticle) {
                    Text(
                        stringResource(R.string.training_prompt_recall_article),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AiNote(task)
            }
            TypedAnswer(task, answered, state.locale, state.specialCharacters, actions.onSubmit)
        }

        is PhotoTask.Sentence -> {
            PromptCard {
                PromptTitle(stringResource(R.string.training_prompt_context))
                Text(
                    gapSentence(
                        sentence = task.sentence,
                        filled = answered,
                        hint = task.hint?.let { stringResource(R.string.training_gap_hint, it) },
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    task.sentence.translation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                AiNote(task)
            }
            TypedAnswer(task, answered, state.locale, state.specialCharacters, actions.onSubmit)
        }
    }
    if (feedback != null) {
        if (task !is PhotoTask.Recognize) {
            ReadAloudButton(R.string.training_read_aloud, enabled = canSpeak, onClick = actions.onReadAloud)
        }
        Result(task, feedback)
        PracticeReport(state.locale, feedback.reported, actions.onReport)
        Button(onClick = actions.onNext, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(stringResource(R.string.training_next))
        }
    }
}

@Composable
private fun AiNote(task: PhotoTask) {
    if (task.explainedByAi) {
        Text(
            stringResource(R.string.photo_practice_ai),
            style = MaterialTheme.typography.bodySmall,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Result and, unless the answer was right, the solution (doc-4 R1). */
@Composable
private fun Result(
    task: PhotoTask,
    feedback: PhotoFeedback,
    modifier: Modifier = Modifier,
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
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                when (result) {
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

                    else -> {
                        stringResource(R.string.training_result_correct)
                    }
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            if (result == AnswerResult.NEAR_MISS || result == AnswerResult.WRONG) {
                if (task !is PhotoTask.Recognize) {
                    val input = feedback.input.ifBlank { stringResource(R.string.training_no_answer) }
                    Text(stringResource(R.string.training_your_answer, input))
                }
                Text(stringResource(R.string.training_solution, solution(task)), fontWeight = FontWeight.Bold)
                feedback.grade.categories
                    .sortedBy { it.ordinal }
                    .forEach { Text(stringResource(categoryHint(it))) }
            } else {
                Text(stringResource(R.string.training_word_meaning, task.word, task.entry.mainMeaning))
            }
        }
    }
}

@Composable
private fun solution(task: PhotoTask): String =
    when (task) {
        is PhotoTask.Recognize -> stringResource(R.string.training_word_meaning, task.word, task.correctOption)
        is PhotoTask.Recall -> task.word
        is PhotoTask.Sentence -> task.sentence.form
    }

/** "Melden" in the result of an exercise (P7.4); once reported, only the note stays. */
@Composable
private fun PracticeReport(
    locale: Locale,
    reported: Boolean,
    onReport: (AiReportReason?) -> Unit,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    if (reported) {
        Text(stringResource(R.string.photo_practice_reported), style = MaterialTheme.typography.bodyMedium)
        return
    }
    TextButton(onClick = { open = true }) { Text(stringResource(R.string.photo_practice_report)) }
    if (open) {
        ReportDialog(
            locale = locale,
            onReport = { reason ->
                open = false
                onReport(reason)
            },
            onCancel = { open = false },
            reasons = AiReportReason.PHOTO,
            title = stringResource(R.string.photo_practice_report_title),
            explanation = stringResource(R.string.photo_practice_report_text),
        )
    }
}

@Composable
private fun Finished(
    step: PhotoPracticeStep.Finished,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = step.summary
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.photo_practice_finished), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(
                R.string.photo_practice_summary,
                pluralStringResource(R.plurals.photo_practised_count, summary.practised, summary.practised),
                pluralStringResource(R.plurals.photo_reserved_count, summary.reserved, summary.reserved),
                pluralStringResource(R.plurals.photo_collected_count, summary.collected, summary.collected),
            ),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(R.string.photo_practice_summary_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onClose, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(stringResource(R.string.photo_practice_back))
        }
    }
}
