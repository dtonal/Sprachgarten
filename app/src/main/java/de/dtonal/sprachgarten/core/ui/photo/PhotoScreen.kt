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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.data.content.PhotoLessonBlock
import de.dtonal.sprachgarten.core.data.photo.PendingPhoto
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme

/** What the learner can do in "Foto". */
data class PhotoActions(
    val onChoose: (PhotoSource) -> Unit,
    val onAcknowledgeNotice: () -> Unit,
    val onDismissNotice: () -> Unit,
    val onLaunched: () -> Unit,
    val onCaptured: (Boolean) -> Unit,
    val onPicked: (Uri?) -> Unit,
    val onSend: () -> Unit,
    val onCancel: () -> Unit,
    val onAgain: () -> Unit,
    val onBack: () -> Unit,
)

/**
 * The area "Foto" (doc-13 P1 steps 1 to 5): taking a photo with the camera app of the system or
 * choosing one with the photo picker of Android, neither needing a permission of the app (P1 step
 * 3); the preview with "Senden" and the line that the photo goes to Anthropic (step 4); waiting with
 * "Abbrechen" (step 5) and the problems of P8. Above the choice [header] shows the switch to "Text
 * lesen" (doc-15 T1), below it [lessons] the list of lessons (SG-95.4, P11).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoScreen(
    state: PhotoUiState,
    actions: PhotoActions,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
    lessons: @Composable () -> Unit = {},
) {
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture(), actions.onCaptured)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), actions.onPicked)
    LaunchedEffect(state.launch) {
        when (val launch = state.launch) {
            is PhotoLaunch.Camera -> {
                camera.launch(launch.target.uri)
            }

            PhotoLaunch.Gallery -> {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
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
                PhotoStep.Choose -> {
                    header()
                    Choose(state, actions)
                    lessons()
                }

                PhotoStep.Preparing -> {
                    Busy(stringResource(R.string.photo_preparing))
                }

                is PhotoStep.Preview -> {
                    PhotoPreview(step.photo, state.block, actions)
                }

                PhotoStep.Waiting -> {
                    Waiting(actions.onCancel)
                }

                is PhotoStep.Problem -> {
                    Problem(step, state.block, actions)
                }

                is PhotoStep.Done -> {
                    Done(step, actions.onAgain)
                }
            }
        }
        if (state.notice) Notice(actions.onAcknowledgeNotice, actions.onDismissNotice)
    }
}

@Composable
private fun Choose(
    state: PhotoUiState,
    actions: PhotoActions,
    modifier: Modifier = Modifier,
) {
    StepColumn(modifier) {
        Text(stringResource(R.string.photo_intro), style = MaterialTheme.typography.bodyLarge)
        val enabled = state.checked && state.block == null
        Button(
            onClick = { actions.onChoose(PhotoSource.CAMERA) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.photo_take))
        }
        OutlinedButton(
            onClick = { actions.onChoose(PhotoSource.GALLERY) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.photo_pick))
        }
        BlockHint(state.block)
    }
}

/** Why sending is not possible now (P8), nothing without a block. */
@Composable
private fun BlockHint(
    block: PhotoLessonBlock?,
    modifier: Modifier = Modifier,
) {
    if (block == null) return
    Text(
        text = stringResource(blockText(block)),
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private fun blockText(block: PhotoLessonBlock): Int =
    when (block) {
        PhotoLessonBlock.NO_KEY -> R.string.photo_block_no_key
        PhotoLessonBlock.KEY_REJECTED -> R.string.photo_block_key_rejected
        PhotoLessonBlock.NO_NETWORK -> R.string.photo_block_no_network
        PhotoLessonBlock.DAILY_LIMIT -> R.string.photo_block_daily_limit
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
private fun PhotoPreview(
    photo: PendingPhoto,
    block: PhotoLessonBlock?,
    actions: PhotoActions,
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
            Text(stringResource(R.string.photo_send))
        }
        BlockHint(block)
        OutlinedButton(onClick = actions.onAgain, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.photo_other))
        }
        Text(
            stringResource(R.string.photo_send_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Waiting(
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StepColumn(modifier) {
        Busy(stringResource(R.string.photo_waiting))
        Text(
            stringResource(R.string.photo_waiting_duration),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.photo_cancel))
        }
    }
}

@Composable
private fun Problem(
    step: PhotoStep.Problem,
    block: PhotoLessonBlock?,
    actions: PhotoActions,
    modifier: Modifier = Modifier,
) {
    StepColumn(modifier) {
        Text(stringResource(problemText(step.problem)), color = MaterialTheme.colorScheme.error)
        if (step.photo != null && step.problem.retry) {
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
            Text(stringResource(R.string.photo_close_problem))
        }
    }
}

private fun problemText(problem: PhotoProblem): Int =
    when (problem) {
        PhotoProblem.UNREADABLE -> R.string.photo_unreadable
        PhotoProblem.NOTHING_FOUND -> R.string.photo_nothing_found
        PhotoProblem.UNSUITABLE -> R.string.photo_unsuitable
        PhotoProblem.INVALID_ANSWER -> R.string.photo_invalid_answer
        PhotoProblem.NO_CONNECTION -> R.string.photo_no_connection
        PhotoProblem.SERVICE_FAILED -> R.string.photo_service_failed
    }

@Composable
private fun Done(
    step: PhotoStep.Done,
    onAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StepColumn(modifier) {
        val scene = step.lesson.scene
        Text(
            if (scene.isBlank()) {
                stringResource(
                    R.string.photo_done_untitled,
                )
            } else {
                stringResource(R.string.photo_done, scene)
            },
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = onAgain, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.photo_done_next))
        }
    }
}

/** The privacy notice before the first photo (doc-13 P9.3). */
@Composable
private fun Notice(
    onAcknowledge: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.photo_notice_title)) },
        text = { Text(stringResource(R.string.photo_notice_text)) },
        confirmButton = {
            TextButton(onClick = onAcknowledge) { Text(stringResource(R.string.photo_notice_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.photo_notice_dismiss)) }
        },
    )
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PhotoScreenPreview() {
    SprachgartenTheme {
        PhotoScreen(
            state = PhotoUiState(block = PhotoLessonBlock.NO_NETWORK, checked = true),
            actions = PhotoActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {}),
        )
    }
}
