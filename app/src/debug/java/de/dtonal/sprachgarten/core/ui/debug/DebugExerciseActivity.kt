package de.dtonal.sprachgarten.core.ui.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dagger.hilt.android.AndroidEntryPoint
import de.dtonal.sprachgarten.core.ui.training.TrainingActions
import de.dtonal.sprachgarten.core.ui.training.TrainingScreen
import de.dtonal.sprachgarten.core.ui.training.TrainingUiState
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme

/**
 * Debug mode for the exercise screens (SG-44), only in the debug build (source set `debug`). It has
 * its own launcher icon and can be started directly, e.g. stage 4 with a forced near miss:
 *
 * ```
 * adb shell am start -n de.dtonal.sprachgarten/.core.ui.debug.DebugExerciseActivity \
 *     --ei stage 4 --es feedback near_miss --es entry hablar
 * ```
 *
 * Without `entry` the entry is random; `feedback` is one of [DebugFeedback] (default: real grading).
 */
@AndroidEntryPoint
class DebugExerciseActivity : ComponentActivity() {
    private val viewModel: DebugExerciseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null && intent.hasExtra(EXTRA_STAGE)) {
            viewModel.startWith(
                stage = intent.getIntExtra(EXTRA_STAGE, 0),
                feedback = DebugFeedback.parse(intent.getStringExtra(EXTRA_FEEDBACK)),
                query = intent.getStringExtra(EXTRA_ENTRY),
            )
        }
        setContent {
            SprachgartenTheme {
                val training by viewModel.training.collectAsState()
                if (training != TrainingUiState.Idle) {
                    BackHandler(onBack = viewModel::end)
                    TrainingScreen(
                        state = training,
                        actions =
                            TrainingActions(
                                onChoose = viewModel::choose,
                                // Never offered: the debug exercise always has learning progress.
                                onKnownAlready = {},
                                onSubmit = viewModel::submit,
                                onNext = viewModel::next,
                                onReadAloud = viewModel::readAloud,
                                onReadWord = viewModel::readWord,
                                onEnd = viewModel::end,
                                onClose = viewModel::end,
                            ),
                    )
                } else {
                    val picker by viewModel.picker.collectAsState()
                    DebugPickerScreen(
                        state = picker,
                        stages = viewModel.stages,
                        actions =
                            DebugPickerActions(
                                onSelectStage = viewModel::selectStage,
                                onSelectFeedback = viewModel::selectFeedback,
                                onQueryChange = viewModel::updateQuery,
                                onStartRandom = { viewModel.start(null) },
                                onStartEntry = viewModel::start,
                            ),
                    )
                }
            }
        }
    }

    override fun onStop() {
        viewModel.stopSpeech()
        super.onStop()
    }

    private companion object {
        const val EXTRA_STAGE = "stage"
        const val EXTRA_ENTRY = "entry"
        const val EXTRA_FEEDBACK = "feedback"
    }
}
