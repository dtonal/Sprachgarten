package de.dtonal.sprachgarten.core.ui.photo

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.data.content.ArchivedReadingText
import de.dtonal.sprachgarten.core.data.content.OpenedReadingText
import de.dtonal.sprachgarten.core.data.content.ReadingTextPage
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.learner.CheckedReadingText
import de.dtonal.sprachgarten.core.learner.PhotoWordMark
import de.dtonal.sprachgarten.core.learner.ReadingDisplay
import de.dtonal.sprachgarten.core.learner.ReadingNote
import de.dtonal.sprachgarten.core.learner.ReadingParagraph
import de.dtonal.sprachgarten.core.learner.ReadingPlaceholders
import de.dtonal.sprachgarten.core.learner.ReadingSentence
import de.dtonal.sprachgarten.core.learner.ReadingSentenceWords
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingSuggestions
import de.dtonal.sprachgarten.core.learner.ReadingTextWords
import de.dtonal.sprachgarten.core.learner.ReadingWord
import de.dtonal.sprachgarten.core.learner.ReadingWordAction
import de.dtonal.sprachgarten.core.learner.ReadingWordCard
import de.dtonal.sprachgarten.core.learner.ReadingWordState
import de.dtonal.sprachgarten.core.learner.ReadingWordTarget
import de.dtonal.sprachgarten.core.learner.StoryToken
import de.dtonal.sprachgarten.core.learner.WordInfo
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.ui.reading.ListeningActions
import de.dtonal.sprachgarten.core.ui.reading.ListeningPanel
import de.dtonal.sprachgarten.core.ui.reading.ReportDialog
import de.dtonal.sprachgarten.core.ui.speech.SpeechHint
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.time.Instant
import java.util.Locale

/** What the learner can do in the reading view of "Text lesen". */
data class TextReaderActions(
    val onClose: () -> Unit,
    val onToggleTranslation: (Int) -> Unit,
    val onToggleAll: () -> Unit,
    val onTapWord: (sentence: Int, word: Int) -> Unit,
    val onDismissWord: () -> Unit,
    val onAct: (ReadingWordAction, ReadingWordTarget, fromSuggestions: Boolean) -> Unit,
    val onOwnWord: () -> Unit,
    val onOwnWordSuggestion: (Int) -> Unit,
    val onReadAloud: (Int?) -> Unit,
    val onScrolledToEnd: () -> Unit,
    val onStartReport: (ReadingReportTarget) -> Unit,
    val onCancelReport: () -> Unit,
    val onReport: (AiReportReason?) -> Unit,
    val onStartDelete: () -> Unit,
    val onCancelDelete: () -> Unit,
    val onDelete: () -> Unit,
    val onStartListening: () -> Unit,
    val listening: ListeningActions,
)

/**
 * The reading view of "Text lesen" (doc-15 T4, T5, T9.3): title, source and the note that
 * translation and explanations come from the AI; the Spanish text in its paragraphs, sentence by
 * sentence, with the translation and explanations to reveal one by one or all at once; tappable
 * words with the card of T5.2, placeholders grey and not tappable; reading aloud; the list "Wörter
 * aus diesem Text"; "Melden" per sentence and for the text, and "Löschen". "Erst hören" hides the
 * text until it is revealed, only with a voice (T4.4). Nothing is ticked, no points, no pressure.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextReaderScreen(
    open: OpenReadingText,
    state: TextReaderUiState,
    actions: TextReaderActions,
    modifier: Modifier = Modifier,
) {
    val page = open.page
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(page.archived.title) },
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
        bottomBar = {
            open.selected?.let { selected ->
                val word = page.word(selected.sentence, selected.word) ?: return@let
                ReaderWordCard(word, page.card(word.target), open.waiting, actions)
            }
        },
    ) { innerPadding ->
        val listening = open.listening
        if (listening != null) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            innerPadding,
                        ).verticalScroll(rememberScrollState())
                        .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Hint(stringResource(sourceText(page.archived.source)) + " · " + stringResource(R.string.text_reader_ai))
                ListeningPanel(listening, actions.listening)
                SpeechHint(availability = state.speech, locale = state.locale)
            }
        } else {
            Reader(open, state, actions, Modifier.fillMaxSize().padding(innerPadding))
        }
        when (open.reporting) {
            is ReadingReportTarget.Sentence -> {
                ReportDialog(
                    locale = state.locale,
                    onReport = actions.onReport,
                    onCancel = actions.onCancelReport,
                    reasons = AiReportReason.READING,
                    title = stringResource(R.string.text_reader_report_sentence_title),
                    explanation = stringResource(R.string.text_reader_report_sentence_text),
                )
            }

            ReadingReportTarget.Text -> {
                ReportDialog(
                    locale = state.locale,
                    onReport = actions.onReport,
                    onCancel = actions.onCancelReport,
                    reasons = AiReportReason.READING,
                    title = stringResource(R.string.text_reader_report_text),
                    explanation = stringResource(R.string.text_reader_report_text_text),
                )
            }

            null -> {
                Unit
            }
        }
        if (open.confirmDelete) DeleteDialog(actions.onDelete, actions.onCancelDelete)
    }
}

@Composable
private fun Reader(
    open: OpenReadingText,
    state: TextReaderUiState,
    actions: TextReaderActions,
    modifier: Modifier = Modifier,
) {
    val page = open.page
    val text = page.opened.text
    val scroll = rememberScrollState()
    // Reaching the end counts once per opening; a text that fits the screen counts at once.
    LaunchedEffect(page.archived.id) {
        snapshotFlow { scroll.value >= scroll.maxValue }.collect { atEnd -> if (atEnd) actions.onScrolledToEnd() }
    }
    val words = remember(page.words) { page.words.sentences.associateBy { it.sentence } }
    Column(
        modifier = modifier.verticalScroll(scroll).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Hint(stringResource(sourceText(page.archived.source)) + " · " + stringResource(R.string.text_reader_ai))
            if (text.truncated) {
                Text(
                    stringResource(R.string.text_reader_truncated, text.sentences.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            Hint(stringResource(R.string.text_reader_tap_hint))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = actions.onToggleAll, modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(if (open.allShown) R.string.text_reader_hide_all else R.string.text_reader_show_all),
                )
            }
            OutlinedButton(onClick = { actions.onReadAloud(null) }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.text_reader_read_all))
            }
        }
        if (state.speech?.canSpeak == true) {
            OutlinedButton(onClick = actions.onStartListening, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.listen_first))
            }
        }
        SpeechHint(availability = state.speech, locale = state.locale)
        text.paragraphs.forEach { paragraph ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                paragraph.sentences.forEach { sentence ->
                    val sentenceWords = words[sentence.number] ?: return@forEach
                    ReaderSentence(
                        sentence = sentence,
                        words = sentenceWords,
                        open = sentence.number in open.translations,
                        reported = sentence.number in page.archived.reportedSentences,
                        selectedWord = open.selected?.takeIf { it.sentence == sentence.number }?.word,
                        actions = actions,
                    )
                }
            }
            HorizontalDivider()
        }
        Suggestions(page, actions)
        HorizontalDivider()
        if (open.textReported) Hint(stringResource(R.string.text_reader_text_reported))
        Row(modifier = Modifier.align(Alignment.End)) {
            TextButton(onClick = { actions.onStartReport(ReadingReportTarget.Text) }) {
                Text(stringResource(R.string.text_reader_report_text))
            }
            TextButton(onClick = actions.onStartDelete) { Text(stringResource(R.string.text_reader_delete)) }
        }
    }
}

@Composable
private fun ReaderSentence(
    sentence: ReadingSentence,
    words: ReadingSentenceWords,
    open: Boolean,
    reported: Boolean,
    selectedWord: Int?,
    actions: TextReaderActions,
    modifier: Modifier = Modifier,
) {
    // The places of the explanations are highlighted while the translation is open (T4.1).
    val highlighted =
        remember(words, sentence.notes, open) {
            if (open) {
                sentence.notes.flatMapTo(mutableSetOf()) {
                    ReadingDisplay.phraseTokens(words.tokens, it.phrase)
                }
            } else {
                emptySet()
            }
        }
    Column(modifier = modifier.fillMaxWidth()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            words.tokens.forEachIndexed { index, token ->
                ReaderToken(
                    token = token,
                    selected = token.word != null && token.word == selectedWord,
                    highlighted = index in highlighted,
                    onTap = { token.word?.let { actions.onTapWord(sentence.number, it) } },
                )
            }
        }
        if (sentence.notes.isNotEmpty() || reported) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (sentence.notes.isNotEmpty()) Mark(stringResource(R.string.text_reader_has_notes))
                if (reported) Mark(stringResource(R.string.text_reader_reported))
            }
        }
        if (open) {
            Text(
                sentence.translation,
                style = MaterialTheme.typography.bodyLarge,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            sentence.notes.forEach { Note(it) }
        }
        Row {
            TextButton(onClick = { actions.onToggleTranslation(sentence.number) }) {
                Text(stringResource(if (open) R.string.reading_hide_translation else R.string.reading_show_translation))
            }
            TextButton(onClick = { actions.onReadAloud(sentence.number) }) {
                Text(stringResource(R.string.photo_text_read))
            }
            TextButton(onClick = { actions.onStartReport(ReadingReportTarget.Sentence(sentence.number)) }) {
                Text(stringResource(R.string.text_reader_report))
            }
        }
    }
}

@Composable
private fun ReaderToken(
    token: StoryToken,
    selected: Boolean,
    highlighted: Boolean,
    onTap: () -> Unit,
) {
    val placeholder = ReadingPlaceholders.containsAny(token.text)
    val base = Modifier.padding(vertical = 4.dp)
    val shaded =
        if (highlighted) {
            Modifier.background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp))
        } else {
            Modifier
        }
    Text(
        text = token.text,
        style = MaterialTheme.typography.titleLarge,
        color =
            when {
                placeholder -> MaterialTheme.colorScheme.outline
                selected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            },
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        modifier =
            if (token.word == null) {
                shaded.then(base)
            } else {
                shaded.clickable(role = Role.Button, onClick = onTap).then(base)
            },
    )
}

@Composable
private fun Mark(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.tertiary,
    )
}

@Composable
private fun Note(note: ReadingNote) {
    Column(modifier = Modifier.padding(top = 6.dp)) {
        Text(note.phrase, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        Text(note.explanation, style = MaterialTheme.typography.bodyMedium)
    }
}

/** The list "Wörter aus diesem Text" (T5.5): nothing ticked, the same actions as the card. */
@Composable
private fun Suggestions(
    page: ReadingTextPage,
    actions: TextReaderActions,
    modifier: Modifier = Modifier,
) {
    val suggestions = page.suggestions
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.text_reader_suggestions_heading), style = MaterialTheme.typography.titleMedium)
        if (suggestions.newWords.isEmpty() && suggestions.notInLexicon.isEmpty()) {
            Hint(stringResource(R.string.text_reader_suggestions_empty))
            return@Column
        }
        Hint(stringResource(R.string.text_reader_suggestions_hint))
        if (suggestions.newWords.isNotEmpty()) {
            Text(stringResource(R.string.photo_group_new), style = MaterialTheme.typography.titleSmall)
            suggestions.newWords.forEach { id ->
                val target = ReadingWordTarget.Entry(id)
                val info =
                    page.words.words
                        .firstOrNull { it.target == target }
                        ?.info
                SuggestionRow(
                    lemma = (info as? WordInfo.Lexicon)?.baseForm ?: (info as? WordInfo.Personal)?.baseForm.orEmpty(),
                    meaning = (info as? WordInfo.Lexicon)?.meaning ?: (info as? WordInfo.Personal)?.meaning.orEmpty(),
                    card = page.card(target),
                    onAct = { actions.onAct(it, target, true) },
                    onOwnWord = {},
                )
            }
        }
        if (suggestions.notInLexicon.isNotEmpty()) {
            Text(stringResource(R.string.photo_group_missing), style = MaterialTheme.typography.titleSmall)
            suggestions.notInLexicon.forEach { number ->
                val word = page.glossaryWord(number) ?: return@forEach
                val target = ReadingWordTarget.Glossary(number)
                SuggestionRow(
                    lemma = word.lemma,
                    meaning = word.meaning,
                    card = page.card(target),
                    onAct = { actions.onAct(it, target, true) },
                    onOwnWord = { actions.onOwnWordSuggestion(number) },
                )
            }
        }
    }
}

@Composable
private fun SuggestionRow(
    lemma: String,
    meaning: String,
    card: ReadingWordCard,
    onAct: (ReadingWordAction) -> Unit,
    onOwnWord: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(lemma, style = MaterialTheme.typography.titleMedium)
            Text(meaning, style = MaterialTheme.typography.bodyMedium)
            WordActions(card, waiting = null, onAct = onAct, onOwnWord = onOwnWord)
        }
    }
}

/** The card of a tapped word (T4.2): its data, its state and the actions of T5.2. */
@Composable
private fun ReaderWordCard(
    word: ReadingWord,
    card: ReadingWordCard,
    waiting: Int?,
    actions: TextReaderActions,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                when (val info = word.info) {
                    is WordInfo.Lexicon -> {
                        Text(info.baseForm, style = MaterialTheme.typography.titleLarge)
                        Text(info.meaning, style = MaterialTheme.typography.bodyLarge)
                        info.cells.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
                    }

                    is WordInfo.Personal -> {
                        Text(info.baseForm, style = MaterialTheme.typography.titleLarge)
                        Text(info.meaning, style = MaterialTheme.typography.bodyLarge)
                        info.cells.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
                        Source(stringResource(R.string.reading_word_personal))
                    }

                    is WordInfo.Glossary -> {
                        Text(info.lemma, style = MaterialTheme.typography.titleLarge)
                        Text(info.meaning, style = MaterialTheme.typography.bodyLarge)
                        Source(stringResource(R.string.reading_word_ai))
                    }

                    null -> {
                        Text(word.form, style = MaterialTheme.typography.titleLarge)
                        Text(stringResource(R.string.text_reader_word_none))
                    }
                }
                WordActions(
                    card,
                    waiting,
                    onAct = { actions.onAct(it, word.target, false) },
                    onOwnWord = actions.onOwnWord,
                )
            }
            TextButton(onClick = actions.onDismissWord) { Text(stringResource(R.string.reading_word_close)) }
        }
    }
}

@Composable
private fun Source(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic)
}

/** The state line and the buttons of a word after the table in T5.2. */
@Composable
private fun WordActions(
    card: ReadingWordCard,
    waiting: Int?,
    onAct: (ReadingWordAction) -> Unit,
    onOwnWord: () -> Unit,
) {
    stateText(card)?.let { Hint(it) }
    if (waiting != null && card.state == ReadingWordState.RESERVED_HERE) {
        Hint(pluralStringResource(R.plurals.text_reader_waiting_list, waiting, waiting))
    }
    if (card.actions.isEmpty()) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        card.actions.forEach { action ->
            TextButton(onClick = { if (action == ReadingWordAction.TAKE_OVER_AS_OWN) onOwnWord() else onAct(action) }) {
                Text(stringResource(actionText(action)))
            }
        }
    }
}

@Composable
private fun stateText(card: ReadingWordCard): String? =
    when (card.state) {
        ReadingWordState.RESERVED_HERE -> {
            stringResource(R.string.text_reader_word_reserved_here)
        }

        ReadingWordState.RESERVED_BEFORE -> {
            stringResource(R.string.photo_word_reserved)
        }

        ReadingWordState.KNOWN -> {
            stringResource(
                if (card.status ==
                    LearningStatus.MASTERED
                ) {
                    R.string.text_reader_word_mastered
                } else {
                    R.string.text_reader_word_in_training
                },
            )
        }

        ReadingWordState.MARKED -> {
            stringResource(
                when (card.mark) {
                    PhotoWordMark.PAUSED -> R.string.photo_word_paused
                    PhotoWordMark.BLOCKED -> R.string.photo_word_blocked
                    PhotoWordMark.IGNORED, null -> R.string.photo_word_ignored
                },
            )
        }

        ReadingWordState.COLLECTED_HERE -> {
            stringResource(R.string.text_reader_word_collected_here)
        }

        ReadingWordState.NEW, ReadingWordState.COLLECTABLE, ReadingWordState.NO_INFO -> {
            null
        }
    }

private fun actionText(action: ReadingWordAction): Int =
    when (action) {
        ReadingWordAction.RESERVE -> R.string.photo_word_reserve
        ReadingWordAction.WITHDRAW_RESERVATION, ReadingWordAction.WITHDRAW_FINDING -> R.string.text_reader_word_withdraw
        ReadingWordAction.COLLECT -> R.string.photo_word_collect
        ReadingWordAction.TAKE_OVER_AS_OWN -> R.string.photo_word_own
    }

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun DeleteDialog(
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.text_reader_delete_title)) },
        text = { Text(stringResource(R.string.text_reader_delete_text)) },
        confirmButton = { TextButton(onClick = onDelete) { Text(stringResource(R.string.text_reading_delete)) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.text_reading_cancel)) } },
    )
}

/** The word [word] of sentence [sentence], null if there is none. */
private fun ReadingTextPage.word(
    sentence: Int,
    word: Int,
): ReadingWord? =
    words.sentences
        .find { it.sentence == sentence }
        ?.words
        ?.getOrNull(word)

private val previewActions =
    TextReaderActions(
        {},
        {},
        {},
        { _, _ -> },
        {},
        { _, _, _ -> },
        {},
        {},
        {},
        {},
        {},
        {},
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
private fun TextReaderPreview() {
    val sentence =
        ReadingSentence(
            number = 0,
            text = "Se puede pedir media ración, dice [Name].",
            translation = "Man kann eine halbe Portion bestellen, sagt [Name].",
            notes = listOf(ReadingNote("Se puede", "Unpersönliches „se“: „man kann“.")),
        )
    val tokens = sentence.text.split(" ")
    val words =
        ReadingSentenceWords(
            sentence = 0,
            tokens = tokens.mapIndexed { index, token -> StoryToken(token, index.takeIf { it < 5 }) },
            words = tokens.take(5).map { ReadingWord(it.lowercase(), ReadingWordTarget.None, null) },
        )
    val archived =
        ArchivedReadingText(
            id = "1",
            language = "es",
            title = "Speisekarte eines Restaurants",
            source = ReadingSource.IMAGE,
            answer = "{}",
            requestId = 1,
            createdAt = Instant.parse("2026-12-28T10:00:00Z"),
            openedAt = null,
        )
    val page =
        ReadingTextPage(
            opened =
                OpenedReadingText(
                    archived,
                    CheckedReadingText("Speisekarte", false, listOf(ReadingParagraph(listOf(sentence))), emptyList()),
                ),
            words = ReadingTextWords(listOf(words), emptyMap()),
            suggestions = ReadingSuggestions(emptyList(), emptyList()),
            states = emptyMap(),
        )
    SprachgartenTheme {
        TextReaderScreen(
            open = OpenReadingText(page, translations = setOf(0), selected = TappedReadingWord(0, 2)),
            state = TextReaderUiState(locale = Locale.forLanguageTag("es-ES")),
            actions = previewActions,
        )
    }
}
