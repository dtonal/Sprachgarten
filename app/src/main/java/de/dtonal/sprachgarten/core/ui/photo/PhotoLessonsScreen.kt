package de.dtonal.sprachgarten.core.ui.photo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.data.content.ArchivedPhotoLesson
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.learner.PhotoEntryInfo
import de.dtonal.sprachgarten.core.learner.PhotoLessonWord
import de.dtonal.sprachgarten.core.learner.PhotoWordGroup
import de.dtonal.sprachgarten.core.learner.PhotoWordMark
import de.dtonal.sprachgarten.core.learner.PhotoWordMatch
import de.dtonal.sprachgarten.core.learner.StorySentenceWords
import de.dtonal.sprachgarten.core.ui.reading.ReportDialog
import de.dtonal.sprachgarten.core.ui.reading.WordCard
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** What the learner can do with the lessons of "Foto". */
data class PhotoLessonsActions(
    val onOpen: (String) -> Unit,
    val onClose: () -> Unit,
    val onDismissMessage: () -> Unit,
    val onPractised: (Int, Boolean) -> Unit,
    val onReserve: (Int, Boolean) -> Unit,
    val onCollect: (Int, Boolean) -> Unit,
    val onChoose: (Int, String?) -> Unit,
    val onOwnWord: (Int) -> Unit,
    val onStartPractice: () -> Unit,
    val onLater: () -> Unit,
    val onToggleTranslation: (Int) -> Unit,
    val onReadAloud: (Int) -> Unit,
    val onTapWord: (Int, Int) -> Unit,
    val onDismissWord: () -> Unit,
    val onReportLesson: (String, AiReportReason?) -> Unit,
)

/** The list of photo lessons below the choice of a photo (doc-13 P1 step 1, P11), also without network. */
@Composable
fun PhotoLessonList(
    state: PhotoLessonsUiState,
    actions: PhotoLessonsActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        state.message?.let { Message(it, actions.onDismissMessage) }
        Text(stringResource(R.string.photo_lessons_heading), style = MaterialTheme.typography.titleMedium)
        val lessons = state.lessons ?: return@Column
        if (lessons.isEmpty()) {
            Text(
                stringResource(R.string.photo_lessons_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val dates = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.GERMAN) }
        lessons.forEach { lesson ->
            // Keeps an open report dialog with its lesson when the order of the list changes.
            key(lesson.id) {
                LessonCard(
                    lesson = lesson,
                    dates = dates,
                    locale = state.locale,
                    onOpen = { actions.onOpen(lesson.id) },
                    onReport = { reason -> actions.onReportLesson(lesson.id, reason) },
                )
            }
        }
    }
}

@Composable
private fun LessonCard(
    lesson: ArchivedPhotoLesson,
    dates: DateTimeFormatter,
    locale: Locale,
    onOpen: () -> Unit,
    onReport: (AiReportReason?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var reporting by rememberSaveable { mutableStateOf(false) }
    if (reporting) {
        ReportDialog(
            locale = locale,
            onReport = { reason ->
                reporting = false
                onReport(reason)
            },
            onCancel = { reporting = false },
            reasons = AiReportReason.PHOTO,
            title = stringResource(R.string.photo_lesson_report),
            explanation = stringResource(R.string.photo_lesson_report_text),
        )
    }
    Card(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                lesson.scene.ifBlank { stringResource(R.string.photo_lesson_untitled) },
                style = MaterialTheme.typography.titleMedium,
            )
            val date = (lesson.openedAt ?: lesson.createdAt).atZone(ZoneId.systemDefault()).format(dates)
            Text(
                if (lesson.openedAt == null) {
                    stringResource(R.string.photo_lesson_new)
                } else {
                    stringResource(R.string.photo_lesson_date, date)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = { reporting = true }) { Text(stringResource(R.string.photo_lesson_report)) }
        }
    }
}

@Composable
private fun Message(
    message: PhotoLessonsMessage,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val text =
        when (message) {
            PhotoLessonsMessage.Removed -> {
                stringResource(R.string.photo_lessons_removed)
            }

            is PhotoLessonsMessage.Taken -> {
                stringResource(
                    R.string.photo_lessons_taken,
                    pluralStringResource(R.plurals.photo_reserved_count, message.reserved, message.reserved),
                    pluralStringResource(R.plurals.photo_collected_count, message.collected, message.collected),
                )
            }

            PhotoLessonsMessage.Reported -> {
                stringResource(R.string.photo_lessons_reported)
            }
        }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Text(text, modifier = Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.reading_word_close)) }
        }
    }
}

/**
 * The result of a photo lesson (doc-13 P1 step 6): "Neu für dich", "Kennst du schon", "Nicht im
 * Lexikon" and "Texte auf dem Foto", each word with its ticks, then "Übungen starten" and "Später üben".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoReviewScreen(
    open: OpenPhotoLesson,
    actions: PhotoLessonsActions,
    modifier: Modifier = Modifier,
) {
    val review = open.opened.review
    val selection = open.selection
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        open.opened.archived.scene
                            .ifBlank { stringResource(R.string.photo_lesson_untitled) },
                    )
                },
                navigationIcon = {
                    IconButton(onClick = actions.onClose) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.navigate_back),
                        )
                    }
                },
            )
        },
        bottomBar = { open.selected?.let { WordCard(it.info, onDismiss = actions.onDismissWord) } },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.photo_review_intro), style = MaterialTheme.typography.bodyLarge)
            val byGroup =
                open.opened.lesson.words
                    .groupBy { review.group(it, selection) }
            listOf(
                PhotoWordGroup.NEW to R.string.photo_group_new,
                PhotoWordGroup.KNOWN to R.string.photo_group_known,
                PhotoWordGroup.NOT_IN_LEXICON to R.string.photo_group_missing,
            ).forEach { (group, heading) ->
                val words = byGroup[group].orEmpty()
                if (words.isNotEmpty()) {
                    Text(stringResource(heading), style = MaterialTheme.typography.titleMedium)
                    words.forEach { WordResult(open, it, actions) }
                }
            }
            if (open.opened.texts.isNotEmpty()) {
                Text(stringResource(R.string.photo_group_texts), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.photo_text_tap_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                open.opened.texts.forEachIndexed { index, words ->
                    PhotoTextCard(
                        words = words,
                        translation =
                            open.opened.lesson.texts[index]
                                .translation,
                        showTranslation = index in open.translations,
                        selectedWord = open.selected?.takeIf { it.text == index }?.word,
                        onTapWord = { actions.onTapWord(index, it) },
                        onToggleTranslation = { actions.onToggleTranslation(index) },
                        onReadAloud = { actions.onReadAloud(index) },
                    )
                }
            }
            Button(
                onClick = actions.onStartPractice,
                enabled = !open.busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Text(stringResource(R.string.photo_start_practice))
            }
            OutlinedButton(onClick = actions.onLater, enabled = !open.busy, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.photo_later))
            }
        }
    }
}

/** One word of the result with its ticks (P1 step 6, P3.2, P3.3, P4). */
@Composable
private fun WordResult(
    open: OpenPhotoLesson,
    word: PhotoLessonWord,
    actions: PhotoLessonsActions,
    modifier: Modifier = Modifier,
) {
    val review = open.opened.review
    val selection = open.selection
    val number = word.number
    val practised = number in selection.practised
    val entry = review.entryOf(word, selection)
    val readings = review.readings(word)
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Column(modifier = Modifier.alpha(if (practised || readings.isNotEmpty()) 1f else DIMMED)) {
                Text(entry?.baseForm ?: word.draft.lemma, style = MaterialTheme.typography.titleMedium)
                Text(entry?.meaning ?: word.draft.meaning, style = MaterialTheme.typography.bodyLarge)
                when {
                    entry?.personal == true -> Note(stringResource(R.string.photo_word_personal))
                    word.match == PhotoWordMatch.NotFound -> Note(stringResource(R.string.photo_word_ai))
                }
                entry?.mark?.let { Note(stringResource(markText(it)), color = MaterialTheme.colorScheme.error) }
            }
            if (readings.isNotEmpty()) Readings(number, readings, selection.choices[number], actions.onChoose)
            if (!practised) {
                Note(stringResource(R.string.photo_word_skipped))
            } else {
                WordTicks(open, word, entry, actions)
            }
            if (readings.isEmpty() || practised) {
                TextButton(onClick = { actions.onPractised(number, !practised) }, enabled = !open.busy) {
                    Text(stringResource(if (practised) R.string.photo_word_skip else R.string.photo_word_practise))
                }
            }
        }
    }
}

/** Reserving, collecting and taking over as an own word for a practised word. */
@Composable
private fun WordTicks(
    open: OpenPhotoLesson,
    word: PhotoLessonWord,
    entry: PhotoEntryInfo?,
    actions: PhotoLessonsActions,
) {
    val review = open.opened.review
    val number = word.number
    if (entry != null && review.group(word, open.selection) == PhotoWordGroup.NEW) {
        if (entry.reserved) {
            Note(stringResource(R.string.photo_word_reserved))
        } else {
            Tick(
                label = stringResource(R.string.photo_word_reserve),
                checked = number in open.selection.reserve,
                enabled = entry.reservable && !open.busy,
                onChange = { actions.onReserve(number, it) },
            )
        }
    }
    if (review.collectable(word)) {
        if (review.alreadyCollected(number)) {
            Note(stringResource(R.string.photo_word_collected))
        } else {
            Tick(
                label = stringResource(R.string.photo_word_collect),
                checked = number in open.selection.collect,
                enabled = !open.busy,
                onChange = { actions.onCollect(number, it) },
            )
        }
    }
    if (word.match == PhotoWordMatch.NotFound && !review.ownWord(number)) {
        TextButton(onClick = { actions.onOwnWord(number) }, enabled = !open.busy) {
            Text(stringResource(R.string.photo_word_own))
        }
    }
}

/** The readings of an ambiguous word to pick from, or none (P3.2). */
@Composable
private fun Readings(
    number: Int,
    readings: List<PhotoEntryInfo>,
    chosen: String?,
    onChoose: (Int, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.selectableGroup()) {
        Text(stringResource(R.string.photo_word_readings), style = MaterialTheme.typography.bodyMedium)
        readings.forEach { reading ->
            Choice(
                label = "${reading.baseForm} – ${reading.meaning}",
                selected = chosen == reading.entryId,
                onSelect = { onChoose(number, reading.entryId) },
            )
        }
        Choice(stringResource(R.string.photo_word_no_reading), chosen == null, onSelect = { onChoose(number, null) })
    }
}

@Composable
private fun Choice(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
                .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun Tick(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onChange)
                .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun Note(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Text(
        text,
        modifier = modifier,
        style = MaterialTheme.typography.bodySmall,
        fontStyle = FontStyle.Italic,
        color = color,
    )
}

private fun markText(mark: PhotoWordMark): Int =
    when (mark) {
        PhotoWordMark.PAUSED -> R.string.photo_word_paused
        PhotoWordMark.BLOCKED -> R.string.photo_word_blocked
        PhotoWordMark.IGNORED -> R.string.photo_word_ignored
    }

/** A text from the photo: words to tap, translation to show and reading aloud (P6.2); never graded. */
@Composable
private fun PhotoTextCard(
    words: StorySentenceWords,
    translation: String,
    showTranslation: Boolean,
    selectedWord: Int?,
    onTapWord: (Int) -> Unit,
    onToggleTranslation: () -> Unit,
    onReadAloud: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            val colors = MaterialTheme.colorScheme
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                words.tokens.forEach { token ->
                    val word = token.word
                    val selected = word != null && word == selectedWord
                    Text(
                        text = token.text,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (selected) colors.primary else colors.onSurface,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        modifier =
                            if (word == null) {
                                Modifier.padding(vertical = 4.dp)
                            } else {
                                Modifier.clickable(role = Role.Button) { onTapWord(word) }.padding(vertical = 4.dp)
                            },
                    )
                }
            }
            if (showTranslation) {
                Text(translation, style = MaterialTheme.typography.bodyLarge, fontStyle = FontStyle.Italic)
            }
            Row {
                TextButton(onClick = onToggleTranslation) {
                    val label =
                        if (showTranslation) R.string.photo_text_hide_translation else R.string.photo_text_translation
                    Text(stringResource(label))
                }
                TextButton(onClick = onReadAloud) { Text(stringResource(R.string.photo_text_read)) }
            }
        }
    }
}

private const val DIMMED = 0.5f
