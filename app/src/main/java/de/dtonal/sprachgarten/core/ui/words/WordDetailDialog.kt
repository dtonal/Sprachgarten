package de.dtonal.sprachgarten.core.ui.words

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.core.session.Mastery
import de.dtonal.sprachgarten.core.session.WordDetails
import de.dtonal.sprachgarten.core.ui.training.categoryHint
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun WordDetailDialog(
    details: WordDetails,
    onClose: () -> Unit,
) {
    val word = details.word
    Dialog(onDismissRequest = onClose) {
        Surface(shape = MaterialTheme.shapes.large) {
            Column {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text(word.word, style = MaterialTheme.typography.headlineSmall)
                        Text(word.meaning)
                        if (word.hold != null) Text(holdText(word))
                    }
                    item {
                        if (details.mastery == null) {
                            Text(stringResource(R.string.detail_new))
                        } else {
                            MasterySummary(details.mastery, word.status == LearningStatus.MASTERED)
                        }
                    }
                    if (details.answers.isNotEmpty()) {
                        item {
                            Text(stringResource(R.string.detail_answers), style = MaterialTheme.typography.titleMedium)
                        }
                        items(details.answers, key = { it.record.id }) { AnswerRow(it.record, it.retracted) }
                    }
                }
                TextButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.reading_word_close))
                }
            }
        }
    }
}

@Composable
private fun MasterySummary(
    progress: Mastery,
    mastered: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val status = if (mastered) R.string.words_status_mastered else R.string.words_status_in_training
        Text(stringResource(status), color = MaterialTheme.colorScheme.primary)
        Text(stringResource(R.string.detail_due, date(progress.due)))
        HorizontalDivider()
        Text(stringResource(R.string.detail_goal), style = MaterialTheme.typography.titleMedium)
        val reached = condition(progress.atFinalStage)
        Text(stringResource(R.string.detail_stage, progress.stage, progress.finalStage, reached))
        val current = days(progress.stability)
        val goal = days(progress.threshold)
        Text(stringResource(R.string.detail_stability, current, goal, condition(progress.stable)))
        Text(stringResource(R.string.detail_help), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun condition(met: Boolean) = stringResource(if (met) R.string.detail_met else R.string.detail_open)

private fun date(time: Instant) =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).format(time.atZone(ZoneId.systemDefault()))

private fun days(value: Double) =
    NumberFormat
        .getNumberInstance()
        .apply {
            maximumFractionDigits = 2
            roundingMode = RoundingMode.DOWN
        }.format(value)

@Composable
private fun AnswerRow(
    answer: AnswerRecord,
    retracted: Boolean,
) {
    val exercise =
        when (answer.exerciseStage) {
            1 -> {
                R.string.training_stage_recognize
            }

            2 -> {
                when (answer.listeningMode) {
                    null, ListeningMode.HEARD -> R.string.training_stage_listen
                    else -> R.string.training_stage_recognize
                }
            }

            3 -> {
                R.string.training_stage_recall
            }

            else -> {
                if (answer.sentenceIndex == null && answer.aiSentence == null) {
                    R.string.training_stage_recall
                } else {
                    R.string.training_stage_context
                }
            }
        }
    val result =
        when (answer.result) {
            AnswerResult.CORRECT -> R.string.training_result_correct
            AnswerResult.WRONG -> R.string.training_result_wrong
            AnswerResult.NEAR_MISS -> R.string.training_result_near_miss
            AnswerResult.KNOWN_ALREADY -> R.string.training_known_already
            AnswerResult.OTHER_MATCHING_WORD -> R.string.detail_other
        }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        HorizontalDivider()
        if (retracted) Text(stringResource(R.string.detail_retracted), color = MaterialTheme.colorScheme.error)
        val title = stringResource(R.string.detail_answer, date(answer.answeredAt), stringResource(exercise))
        Text(title, style = MaterialTheme.typography.labelLarge)
        Text(stringResource(result), style = MaterialTheme.typography.titleMedium)
        if (answer.result != AnswerResult.KNOWN_ALREADY) {
            if (answer.input.isBlank()) {
                Text(stringResource(R.string.detail_blank))
            } else {
                Text(stringResource(R.string.detail_input, answer.input))
            }
        }
        answer.categories.forEach { Text(stringResource(categoryHint(it))) }
        if (answer.stageBefore == null) {
            Text(stringResource(R.string.detail_first, answer.stageAfter))
        } else {
            Text(stringResource(R.string.detail_change, answer.stageBefore, answer.stageAfter))
        }
        answer.stabilityAfter?.let {
            Text(stringResource(R.string.detail_after, days(it)), style = MaterialTheme.typography.bodySmall)
        }
    }
}
