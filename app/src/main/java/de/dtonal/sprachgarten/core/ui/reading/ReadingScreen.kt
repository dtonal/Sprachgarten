package de.dtonal.sprachgarten.core.ui.reading

import android.content.res.Configuration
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.data.content.ArchivedStory
import de.dtonal.sprachgarten.core.data.content.ReadingOverview
import de.dtonal.sprachgarten.core.data.content.StoryBlock
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.learner.CheckedStory
import de.dtonal.sprachgarten.core.learner.ListeningProgress
import de.dtonal.sprachgarten.core.learner.StoryQuestion
import de.dtonal.sprachgarten.core.learner.StorySentence
import de.dtonal.sprachgarten.core.learner.StorySentenceWords
import de.dtonal.sprachgarten.core.learner.StoryToken
import de.dtonal.sprachgarten.core.learner.StoryWord
import de.dtonal.sprachgarten.core.learner.WordInfo
import de.dtonal.sprachgarten.core.session.ReadingUnlock
import de.dtonal.sprachgarten.core.ui.speech.ListenFirstUnavailableHint
import de.dtonal.sprachgarten.core.ui.speech.SpeechHint
import de.dtonal.sprachgarten.ui.theme.LeafShape
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.time.Instant
import java.util.Locale

/** What the learner can do in "Lesen". */
data class ReadingActions(
    val onNewStory: () -> Unit,
    val onCancelRequest: () -> Unit,
    val onOpen: (String) -> Unit,
    val onClose: () -> Unit,
    val onBack: () -> Unit,
    val onTapWord: (sentence: Int, word: Int) -> Unit,
    val onDismissWord: () -> Unit,
    val onToggleTranslation: (Int) -> Unit,
    val onReadAloud: (Int?) -> Unit,
    val onScrolledToEnd: () -> Unit,
    val onAnswer: (question: Int, option: Int) -> Unit,
    val onStartReport: () -> Unit,
    val onCancelReport: () -> Unit,
    val onReport: (AiReportReason?) -> Unit,
    val onListen: (String) -> Unit,
    val onStartListening: () -> Unit,
    val listening: ListeningActions,
)

/**
 * The area "Lesen" (doc-12 I3): before unlocking only the progress there (I3.6), then "Neue
 * Geschichte" and the stories read last (I3.1, I3.5); an open story with tappable words,
 * translations, reading aloud and comprehension questions (I3.3, I3.4); "Erst hören" with the
 * text hidden, from the archive or the open story, only with a voice (I3.8). No points, no pressure
 * (doc-2, non-goals).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen(
    state: ReadingUiState,
    actions: ReadingActions,
    modifier: Modifier = Modifier,
) {
    val open = state.open
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(open?.story?.story?.title ?: stringResource(R.string.reading_title)) },
                navigationIcon = {
                    IconButton(onClick = if (open == null) actions.onBack else actions.onClose) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.navigate_back),
                        )
                    }
                },
            )
        },
        bottomBar = {
            open?.selected?.let { WordCard(it.info, onDismiss = actions.onDismissWord) }
        },
    ) { innerPadding ->
        val content = Modifier.fillMaxSize().padding(innerPadding)
        if (open == null) {
            Overview(state, actions, content)
        } else {
            Story(open, state, actions, content)
            if (open.reporting) ReportDialog(state.locale, actions.onReport, actions.onCancelReport)
        }
    }
}

@Composable
private fun Overview(
    state: ReadingUiState,
    actions: ReadingActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.reading_intro), style = MaterialTheme.typography.bodyLarge)
        val overview = state.overview ?: return@Column
        if (state.reported) {
            Text(stringResource(R.string.reading_reported), color = MaterialTheme.colorScheme.primary)
        }
        if (overview.unlock.unlocked) {
            NewStory(overview.block, state.request, actions)
        } else {
            LockedProgress(overview)
        }
        val canListen = state.speech?.canSpeak == true
        if (overview.archive.isNotEmpty()) ListenFirstUnavailableHint(state.speech, state.locale)
        Archive(overview.archive, canListen, actions)
    }
}

/** The way there, without points or pressure (doc-12 I3.6). */
@Composable
private fun LockedProgress(
    overview: ReadingOverview,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = LeafShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val unlock = overview.unlock
            Text(stringResource(R.string.reading_locked_words, unlock.minKnownWords, unlock.knownWords))
            if (overview.missingUnitNames.isNotEmpty()) {
                Text(stringResource(R.string.reading_locked_units, overview.missingUnitNames.joinToString(", ")))
            }
        }
    }
}

@Composable
private fun NewStory(
    block: StoryBlock?,
    request: StoryRequestState,
    actions: ReadingActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (request == StoryRequestState.Waiting) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CircularProgressIndicator()
                Text(stringResource(R.string.reading_waiting), modifier = Modifier.weight(1f))
            }
            OutlinedButton(onClick = actions.onCancelRequest, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.reading_cancel))
            }
            return@Column
        }
        val failure =
            when (request) {
                StoryRequestState.NoFittingStory -> R.string.reading_no_fitting_story
                is StoryRequestState.Failed -> failedText(request)
                else -> null
            }
        failure?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = actions.onNewStory,
            enabled = block == null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(if (failure == null) R.string.reading_new_story else R.string.reading_retry))
        }
        block?.let {
            Text(
                text = stringResource(blockText(it)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun failedText(request: StoryRequestState.Failed): Int =
    if (request.noNetwork) R.string.reading_failed_no_network else R.string.reading_failed

private fun blockText(block: StoryBlock): Int =
    when (block) {
        StoryBlock.NO_KEY -> R.string.reading_block_no_key
        StoryBlock.KEY_REJECTED -> R.string.reading_block_key_rejected
        StoryBlock.NO_NETWORK -> R.string.reading_block_no_network
        StoryBlock.DAILY_LIMIT -> R.string.reading_block_daily_limit
    }

@Composable
private fun Archive(
    stories: List<ArchivedStory>,
    canListen: Boolean,
    actions: ReadingActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.reading_archive_heading), style = MaterialTheme.typography.titleMedium)
        if (stories.isEmpty()) {
            Text(
                stringResource(R.string.reading_archive_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        stories.forEach { story ->
            Card(
                onClick = { actions.onOpen(story.id) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        story.story.title,
                        modifier = Modifier.weight(1f).padding(16.dp),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (canListen) {
                        TextButton(onClick = { actions.onListen(story.id) }, modifier = Modifier.padding(end = 8.dp)) {
                            Text(stringResource(R.string.listen_first))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Story(
    open: OpenStory,
    state: ReadingUiState,
    actions: ReadingActions,
    modifier: Modifier = Modifier,
) {
    val listening = open.listening
    if (listening != null) {
        HiddenStory(open, listening, state, actions, modifier)
        return
    }
    val scroll = rememberScrollState()
    // Reaching the end counts once per opening; a story that fits the screen counts at once.
    LaunchedEffect(open.story.id) {
        snapshotFlow { scroll.value >= scroll.maxValue }.collect { atEnd -> if (atEnd) actions.onScrolledToEnd() }
    }
    Column(
        modifier = modifier.verticalScroll(scroll).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            stringResource(R.string.reading_tap_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { actions.onReadAloud(null) }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.reading_read_all))
            }
            if (state.speech?.canSpeak == true) {
                OutlinedButton(onClick = actions.onStartListening, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.listen_first))
                }
            }
        }
        SpeechHint(availability = state.speech, locale = state.locale)
        open.sentences.forEachIndexed { index, sentence ->
            Sentence(
                sentence = sentence,
                translation =
                    open.story.story.sentences[index]
                        .translation,
                showTranslation = index in open.translations,
                selectedWord = open.selected?.takeIf { it.sentence == index }?.word,
                onTapWord = { word -> actions.onTapWord(index, word) },
                onToggleTranslation = { actions.onToggleTranslation(index) },
                onReadAloud = { actions.onReadAloud(index) },
            )
        }
        Questions(open, actions, hint = R.string.reading_questions_optional)
        TextButton(onClick = actions.onStartReport, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.reading_report))
        }
    }
}

/** "Erst hören" (I3.8): the text hidden, the questions can be answered before revealing it. */
@Composable
private fun HiddenStory(
    open: OpenStory,
    listening: ListeningProgress,
    state: ReadingUiState,
    actions: ReadingActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ListeningPanel(listening, actions.listening)
        SpeechHint(availability = state.speech, locale = state.locale)
        Questions(open, actions, hint = R.string.listen_questions_hint)
        TextButton(onClick = actions.onStartReport, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.reading_report))
        }
    }
}

@Composable
private fun Questions(
    open: OpenStory,
    actions: ReadingActions,
    hint: Int,
    modifier: Modifier = Modifier,
) {
    val questions = open.story.story.questions
    if (questions.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HorizontalDivider()
        Text(stringResource(R.string.reading_questions_heading), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        questions.forEachIndexed { index, question ->
            Question(question, open.answers[index], onAnswer = { actions.onAnswer(index, it) })
        }
    }
}

@Composable
private fun Sentence(
    sentence: StorySentenceWords,
    translation: String,
    showTranslation: Boolean,
    selectedWord: Int?,
    onTapWord: (Int) -> Unit,
    onToggleTranslation: () -> Unit,
    onReadAloud: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            sentence.tokens.forEach { token ->
                val word = token.word
                val selected = word != null && word == selectedWord
                Text(
                    text = token.text,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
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
            Text(
                translation,
                style = MaterialTheme.typography.bodyLarge,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row {
            TextButton(onClick = onToggleTranslation) {
                Text(
                    stringResource(
                        if (showTranslation) R.string.reading_hide_translation else R.string.reading_show_translation,
                    ),
                )
            }
            TextButton(onClick = onReadAloud) { Text(stringResource(R.string.reading_read_sentence)) }
        }
    }
}

@Composable
private fun Question(
    question: StoryQuestion,
    chosen: Int?,
    onAnswer: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(question.question, style = MaterialTheme.typography.titleSmall)
        question.options.forEachIndexed { index, option ->
            val highlighted = chosen != null && (index == question.correct || index == chosen)
            OutlinedButton(
                onClick = { onAnswer(index) },
                enabled = chosen == null || highlighted,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(option)
            }
        }
        if (chosen != null) {
            if (chosen == question.correct) {
                Text(stringResource(R.string.reading_answer_correct), color = MaterialTheme.colorScheme.primary)
            } else {
                Text(
                    stringResource(R.string.reading_answer_wrong, question.options[question.correct]),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

/** The data of a tapped word (doc-12 I3.3), also of a word in a text from a photo (doc-13 P6.2). */
@Composable
internal fun WordCard(
    info: WordInfo?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                when (info) {
                    is WordInfo.Lexicon -> {
                        Text(info.baseForm, style = MaterialTheme.typography.titleLarge)
                        Text(info.meaning, style = MaterialTheme.typography.bodyLarge)
                        info.cells.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
                    }

                    is WordInfo.Personal -> {
                        Text(info.baseForm, style = MaterialTheme.typography.titleLarge)
                        Text(info.meaning, style = MaterialTheme.typography.bodyLarge)
                        info.cells.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
                        Text(
                            stringResource(R.string.reading_word_personal),
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                        )
                    }

                    is WordInfo.Glossary -> {
                        Text(info.lemma, style = MaterialTheme.typography.titleLarge)
                        Text(info.meaning, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            stringResource(R.string.reading_word_ai),
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                        )
                    }

                    null -> {
                        Text(stringResource(R.string.reading_word_unknown))
                    }
                }
            }
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.reading_word_close)) }
        }
    }
}

/** Report with an optional reason (doc-12 I8.3, the reasons of I8.1). */
@Composable
internal fun ReportDialog(
    locale: Locale,
    onReport: (AiReportReason?) -> Unit,
    onCancel: () -> Unit,
    sentence: Boolean = false,
    reasons: List<AiReportReason> = AiReportReason.CONTENT,
    title: String? = null,
    explanation: String? = null,
) {
    var reason by rememberSaveable { mutableStateOf<AiReportReason?>(null) }
    val language = remember(locale) { locale.getDisplayLanguage(Locale.GERMAN) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = {
            Text(title ?: stringResource(if (sentence) R.string.training_report else R.string.reading_report_title))
        },
        text = {
            Column(modifier = Modifier.selectableGroup()) {
                Text(
                    explanation
                        ?: stringResource(
                            if (sentence) R.string.training_report_text else R.string.reading_report_text,
                        ),
                )
                reasons.forEach { option ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = reason == option,
                                    onClick = { reason = if (reason == option) null else option },
                                    role = Role.RadioButton,
                                ).padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = reason == option, onClick = null)
                        Text(reasonText(option, language), modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onReport(reason) }) { Text(stringResource(R.string.reading_report_confirm)) }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.reading_cancel)) } },
    )
}

@Composable
private fun reasonText(
    reason: AiReportReason,
    language: String,
): String =
    when (reason) {
        AiReportReason.LANGUAGE_WRONG -> stringResource(R.string.report_reason_language, language)
        AiReportReason.TRANSLATION_WRONG -> stringResource(R.string.report_reason_translation)
        AiReportReason.SOLUTION_WRONG -> stringResource(R.string.report_reason_solution)
        AiReportReason.UNKNOWN_GRAMMAR -> stringResource(R.string.report_reason_grammar)
        AiReportReason.OTHER -> stringResource(R.string.report_reason_other)
        AiReportReason.WORD_MISRECOGNIZED -> stringResource(R.string.report_reason_word)
        AiReportReason.TEXT_MISREAD -> stringResource(R.string.report_reason_text_misread)
        AiReportReason.NOTE_WRONG -> stringResource(R.string.report_reason_note)
    }

private val previewActions =
    ReadingActions(
        {},
        {},
        {},
        {},
        {},
        { _, _ -> },
        {},
        {},
        {},
        {},
        { _, _ -> },
        {},
        {},
        {},
        {},
        {},
        ListeningActions({}, {}, {}, {}, {}),
    )

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ReadingLockedPreview() {
    SprachgartenTheme {
        ReadingScreen(
            state =
                ReadingUiState(
                    locale = Locale.forLanguageTag("es-ES"),
                    overview =
                        ReadingOverview(
                            unlock = ReadingUnlock(false, 87, 150, listOf("es.praes.ar")),
                            missingUnitNames = listOf("Präsens der Verben auf -ar"),
                            block = null,
                            archive = emptyList(),
                        ),
                ),
            actions = previewActions,
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ReadingListeningPreview() {
    SprachgartenTheme {
        ReadingScreen(state = previewListeningState(), actions = previewActions)
    }
}

/** A story of three sentences heard up to the second one with "Erst hören" (I3.8). */
private fun previewListeningState(): ReadingUiState {
    val story =
        CheckedStory(
            title = "Im Café",
            sentences =
                listOf(
                    StorySentence("Ana entra en un café.", "Ana geht in ein Café."),
                    StorySentence("Pide un té.", "Sie bestellt einen Tee."),
                    StorySentence("El té está caliente.", "Der Tee ist heiß."),
                ),
            units = emptySet(),
            names = listOf("Ana"),
            glossary = emptyList(),
            questions = listOf(StoryQuestion("Was bestellt Ana?", listOf("Tee", "Kaffee", "Wasser", "Saft"), 0)),
            targetWordsUsed = emptySet(),
        )
    val now = Instant.parse("2026-12-22T10:00:00Z")
    return ReadingUiState(
        locale = Locale.forLanguageTag("es-ES"),
        speech = SpeechAvailability.AVAILABLE,
        open =
            OpenStory(
                story = ArchivedStory("s", "es", story, emptySet(), 1, now, now),
                sentences = emptyList(),
                listening = ListeningProgress(sentenceCount = 3, current = 1, heard = setOf(0, 1), slow = true),
            ),
    )
}

@Preview(showBackground = true)
@Composable
private fun ReadingStoryPreview() {
    val story =
        CheckedStory(
            title = "Im Café",
            sentences = listOf(StorySentence("Ana entra en un café.", "Ana geht in ein Café.")),
            units = emptySet(),
            names = listOf("Ana"),
            glossary = emptyList(),
            questions = listOf(StoryQuestion("Wo ist Ana?", listOf("im Café", "zu Hause", "im Bus", "im Park"), 0)),
            targetWordsUsed = emptySet(),
        )
    val words =
        StorySentenceWords(
            tokens =
                listOf("Ana", "entra", "en", "un", "café.").mapIndexed { i, t ->
                    StoryToken(
                        t,
                        if (i ==
                            0
                        ) {
                            null
                        } else {
                            i - 1
                        },
                    )
                },
            words =
                listOf("entra", "en", "un", "café").map {
                    StoryWord(it, WordInfo.Lexicon("es-1", it, "Bedeutung", emptyList(), false))
                },
        )
    val now = Instant.parse("2026-12-22T10:00:00Z")
    SprachgartenTheme {
        ReadingScreen(
            state =
                ReadingUiState(
                    locale = Locale.forLanguageTag("es-ES"),
                    open =
                        OpenStory(
                            story = ArchivedStory("s", "es", story, emptySet(), 1, now, now),
                            sentences = listOf(words),
                            translations = setOf(0),
                            answers = mapOf(0 to 1),
                            selected = SelectedWord(0, 0, words.words[0].info),
                        ),
                ),
            actions = previewActions,
        )
    }
}
