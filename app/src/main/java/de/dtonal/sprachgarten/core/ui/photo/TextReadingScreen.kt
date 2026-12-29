package de.dtonal.sprachgarten.core.ui.photo

import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.data.content.ArchivedReadingText
import de.dtonal.sprachgarten.core.data.content.TextReadingBlock
import de.dtonal.sprachgarten.core.data.photo.PendingPhoto
import de.dtonal.sprachgarten.core.data.photo.PhotoMode
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.ui.speech.ListenFirstUnavailableHint
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** What the learner can do in the mode "Text lesen" before a text is open. */
data class TextReadingActions(
    val onChoose: (ReadingInputSource) -> Unit,
    val onAcknowledgeNotice: () -> Unit,
    val onDismissNotice: () -> Unit,
    val onLaunched: () -> Unit,
    val onCaptured: (Boolean) -> Unit,
    val onPicked: (Uri?) -> Unit,
    val onPasted: (String?) -> Unit,
    val onEditText: (String) -> Unit,
    val onSend: () -> Unit,
    val onCancel: () -> Unit,
    val onAgain: () -> Unit,
    val onOpen: (String) -> Unit,
    val onDelete: (String) -> Unit,
    val onBack: () -> Unit,
    val onListen: (String) -> Unit,
)

/** The switch between "Übungen" and "Text lesen" at the top of the area "Foto" (doc-15 T1 step 1). */
@Composable
fun PhotoModeSwitch(
    mode: PhotoMode,
    onSelect: (PhotoMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val modes = PhotoMode.entries
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        modes.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == mode,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
            ) {
                Text(
                    stringResource(
                        when (option) {
                            PhotoMode.LESSONS -> R.string.photo_mode_lessons
                            PhotoMode.READING -> R.string.photo_mode_reading
                        },
                    ),
                )
            }
        }
    }
}

/**
 * The mode "Text lesen" of the area "Foto" (doc-15 T1 steps 1 to 5, T6.4, T7, T8): photo, gallery
 * and pasted text, each needing no permission of the app; the notice before the first text; the
 * preview or the field with "Text lesen", the number of characters and the replacements; waiting
 * with "Abbrechen", the problems of T7 and the list of reading texts with "Löschen", also offline.
 * Each text offers "Erst hören" if [speech] can speak for [locale] (T4.4). [header] shows the switch
 * of the mode above the choice.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextReadingScreen(
    state: TextReadingUiState,
    actions: TextReadingActions,
    locale: Locale,
    modifier: Modifier = Modifier,
    speech: SpeechAvailability? = null,
    gone: Boolean = false,
    header: @Composable () -> Unit = {},
) {
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture(), actions.onCaptured)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), actions.onPicked)
    val clipboard = LocalClipboard.current
    val context = LocalContext.current
    LaunchedEffect(state.launch) {
        when (val launch = state.launch) {
            is ReadingLaunch.Camera -> {
                camera.launch(launch.target.uri)
            }

            ReadingLaunch.Gallery -> {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }

            // Read only on this tap; Android shows that the app read the clipboard (T10).
            ReadingLaunch.Clipboard -> {
                val clip = clipboard.getClipEntry()?.clipData
                val text =
                    clip
                        ?.takeIf { it.itemCount > 0 }
                        ?.getItemAt(0)
                        ?.coerceToText(context)
                        ?.toString()
                actions.onPasted(text)
            }

            null -> {
                return@LaunchedEffect
            }
        }
        actions.onLaunched()
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.photo_title)) },
                navigationIcon = {
                    IconButton(onClick = actions.onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.navigate_back),
                        )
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
                    .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (val step = state.step) {
                TextReadingStep.Choose -> {
                    header()
                    Choose(state, actions)
                    if (gone) Hint(stringResource(R.string.text_reading_gone))
                    TextList(state.texts, speech, locale, actions)
                }

                TextReadingStep.Preparing -> {
                    Busy(stringResource(R.string.photo_preparing))
                }

                is TextReadingStep.Preview -> {
                    ImagePreview(step.photo, state.block, actions)
                }

                is TextReadingStep.Paste -> {
                    PasteField(step, state.block, actions)
                }

                TextReadingStep.Waiting -> {
                    Waiting(actions.onCancel)
                }

                is TextReadingStep.Problem -> {
                    Problem(step, state.block, actions)
                }
            }
        }
        if (state.notice) Notice(actions.onAcknowledgeNotice, actions.onDismissNotice)
    }
}

@Composable
private fun Choose(
    state: TextReadingUiState,
    actions: TextReadingActions,
    modifier: Modifier = Modifier,
) {
    StepColumn(modifier) {
        Text(stringResource(R.string.text_reading_intro), style = MaterialTheme.typography.bodyLarge)
        val enabled = state.checked && state.block == null
        Button(
            onClick = { actions.onChoose(ReadingInputSource.CAMERA) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.text_reading_take))
        }
        OutlinedButton(
            onClick = { actions.onChoose(ReadingInputSource.GALLERY) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.text_reading_pick))
        }
        OutlinedButton(
            onClick = { actions.onChoose(ReadingInputSource.PASTE) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.text_reading_paste))
        }
        BlockHint(state.block)
    }
}

/** Why sending is not possible now (T7); nothing without a block. */
@Composable
private fun BlockHint(
    block: TextReadingBlock?,
    modifier: Modifier = Modifier,
) {
    if (block == null) return
    Hint(
        stringResource(
            when (block) {
                TextReadingBlock.NO_KEY -> R.string.text_reading_block_no_key
                TextReadingBlock.KEY_REJECTED -> R.string.text_reading_block_key_rejected
                TextReadingBlock.NO_NETWORK -> R.string.text_reading_block_no_network
                TextReadingBlock.DAILY_LIMIT -> R.string.text_reading_block_daily_limit
            },
        ),
        modifier,
    )
}

@Composable
private fun Hint(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun StepColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
}

@Composable
private fun Busy(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        CircularProgressIndicator()
        Text(text, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ImagePreview(
    photo: PendingPhoto,
    block: TextReadingBlock?,
    actions: TextReadingActions,
    modifier: Modifier = Modifier,
) {
    StepColumn(modifier) {
        val bitmap =
            remember(photo) {
                BitmapFactory.decodeByteArray(photo.image.data, 0, photo.image.data.size)?.asImageBitmap()
            }
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = stringResource(R.string.photo_preview_description),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).clip(RoundedCornerShape(12.dp)),
            )
        }
        Button(
            onClick = actions.onSend,
            enabled = block == null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.text_reading_send))
        }
        BlockHint(block)
        OutlinedButton(onClick = actions.onAgain, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.photo_other))
        }
        Hint(stringResource(R.string.text_reading_send_note_image))
    }
}

/** "Text einfügen" (T1 steps 3 and 4): the field with characters, replacements and the limit. */
@Composable
private fun PasteField(
    step: TextReadingStep.Paste,
    block: TextReadingBlock?,
    actions: TextReadingActions,
    modifier: Modifier = Modifier,
) {
    StepColumn(modifier) {
        if (step.text.isEmpty()) Hint(stringResource(R.string.text_reading_field_empty))
        OutlinedTextField(
            value = step.text,
            onValueChange = actions.onEditText,
            label = { Text(stringResource(R.string.text_reading_field_label)) },
            isError = step.tooLong,
            supportingText = {
                Text(
                    if (step.tooLong) {
                        stringResource(R.string.text_reading_too_long, step.maxChars)
                    } else {
                        stringResource(R.string.text_reading_chars, step.chars, step.maxChars)
                    },
                )
            },
            minLines = 6,
            maxLines = 14,
            modifier = Modifier.fillMaxWidth(),
        )
        if (step.replacements > 0) {
            Hint(pluralStringResource(R.plurals.text_reading_replacements, step.replacements, step.replacements))
        }
        Hint(stringResource(R.string.text_reading_names_hint))
        Button(
            onClick = actions.onSend,
            enabled = block == null && step.canSend,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.text_reading_send))
        }
        BlockHint(block)
        OutlinedButton(onClick = actions.onAgain, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.text_reading_cancel))
        }
        Hint(stringResource(R.string.text_reading_send_note_text))
    }
}

@Composable
private fun Waiting(
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StepColumn(modifier) {
        Busy(stringResource(R.string.text_reading_waiting))
        Hint(stringResource(R.string.text_reading_waiting_duration))
        OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.text_reading_cancel))
        }
    }
}

@Composable
private fun Problem(
    step: TextReadingStep.Problem,
    block: TextReadingBlock?,
    actions: TextReadingActions,
    modifier: Modifier = Modifier,
) {
    StepColumn(modifier) {
        Text(stringResource(problemText(step)), color = MaterialTheme.colorScheme.error)
        if (step.input != null && step.problem.retry) {
            Button(
                onClick = actions.onSend,
                enabled = block == null,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Text(stringResource(R.string.photo_retry))
            }
            BlockHint(block)
        }
        OutlinedButton(onClick = actions.onAgain, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.text_reading_close_problem))
        }
    }
}

private fun problemText(step: TextReadingStep.Problem): Int =
    when (step.problem) {
        ReadingProblem.UNREADABLE -> R.string.photo_unreadable
        ReadingProblem.NOTHING_FOUND -> R.string.text_reading_nothing_found
        ReadingProblem.UNSUITABLE -> unsuitableText(step.fromText)
        ReadingProblem.INVALID_ANSWER -> R.string.photo_invalid_answer
        ReadingProblem.NO_CONNECTION -> R.string.photo_no_connection
        ReadingProblem.SERVICE_FAILED -> R.string.photo_service_failed
    }

private fun unsuitableText(fromText: Boolean): Int =
    if (fromText) R.string.text_reading_unsuitable_text else R.string.text_reading_unsuitable_image

/** The reading texts, opened last first, with title, source and date (T8). */
@Composable
private fun TextList(
    texts: List<ArchivedReadingText>?,
    speech: SpeechAvailability?,
    locale: Locale,
    actions: TextReadingActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.text_reading_list_heading), style = MaterialTheme.typography.titleMedium)
        texts ?: return@Column
        if (texts.isEmpty()) {
            Hint(
                stringResource(R.string.text_reading_list_empty),
            )
        } else {
            ListenFirstUnavailableHint(speech, locale)
        }
        val dates = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.GERMAN) }
        val canListen = speech?.canSpeak == true
        texts.forEach { text ->
            key(text.id) {
                TextCard(
                    text = text,
                    dates = dates,
                    onOpen = { actions.onOpen(text.id) },
                    onDelete = { actions.onDelete(text.id) },
                    onListen = if (canListen) ({ actions.onListen(text.id) }) else null,
                )
            }
        }
    }
}

@Composable
private fun TextCard(
    text: ArchivedReadingText,
    dates: DateTimeFormatter,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onListen: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text.title, style = MaterialTheme.typography.titleMedium)
                val source = stringResource(sourceText(text.source))
                val opened = text.openedAt
                Hint(
                    if (opened == null) {
                        stringResource(R.string.text_reading_unopened, source)
                    } else {
                        stringResource(
                            R.string.text_reading_opened,
                            source,
                            opened.atZone(ZoneId.systemDefault()).format(dates),
                        )
                    },
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                if (onListen != null) {
                    TextButton(onClick = onListen) { Text(stringResource(R.string.listen_first)) }
                }
                TextButton(onClick = onDelete) {
                    Text(stringResource(R.string.text_reading_delete))
                }
            }
        }
    }
}

internal fun sourceText(source: ReadingSource): Int =
    when (source) {
        ReadingSource.IMAGE -> R.string.text_reading_source_image
        ReadingSource.TEXT -> R.string.text_reading_source_text
    }

/** The notice before the first reading text (doc-15 T6.4), separate from the one of the photo lesson. */
@Composable
private fun Notice(
    onAcknowledge: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.text_reading_notice_title)) },
        text = { Text(stringResource(R.string.text_reading_notice_text)) },
        confirmButton = {
            TextButton(onClick = onAcknowledge) { Text(stringResource(R.string.photo_notice_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.photo_notice_dismiss)) }
        },
    )
}

private val previewActions =
    TextReadingActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TextReadingScreenPreview() {
    SprachgartenTheme {
        TextReadingScreen(
            state =
                TextReadingUiState(
                    mode = PhotoMode.READING,
                    checked = true,
                    block = TextReadingBlock.NO_NETWORK,
                    texts =
                        listOf(
                            ArchivedReadingText(
                                id = "1",
                                language = "es",
                                title = "Schild vor einem Café",
                                source = ReadingSource.IMAGE,
                                answer = "{}",
                                requestId = 1,
                                createdAt = Instant.parse("2026-12-28T10:00:00Z"),
                                openedAt = null,
                            ),
                        ),
                ),
            actions = previewActions,
            locale = Locale.forLanguageTag("es-ES"),
            speech = SpeechAvailability.AVAILABLE,
            header = { PhotoModeSwitch(PhotoMode.READING, {}) },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TextReadingPastePreview() {
    SprachgartenTheme {
        TextReadingScreen(
            state =
                TextReadingUiState(
                    mode = PhotoMode.READING,
                    checked = true,
                    step = TextReadingStep.Paste("Llámame al [Telefon]. Hoy abrimos a las nueve.", 3000),
                ),
            actions = previewActions,
            locale = Locale.forLanguageTag("es-ES"),
        )
    }
}
