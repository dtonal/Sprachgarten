package de.dtonal.sprachgarten

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dagger.hilt.android.AndroidEntryPoint
import de.dtonal.sprachgarten.core.ui.licenses.LicensesScreen
import de.dtonal.sprachgarten.core.ui.licenses.LicensesViewModel
import de.dtonal.sprachgarten.core.ui.start.StartScreen
import de.dtonal.sprachgarten.core.ui.start.StartViewModel
import de.dtonal.sprachgarten.core.ui.training.TrainingActions
import de.dtonal.sprachgarten.core.ui.training.TrainingScreen
import de.dtonal.sprachgarten.core.ui.training.TrainingUiState
import de.dtonal.sprachgarten.core.ui.training.TrainingViewModel
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val startViewModel: StartViewModel by viewModels()
    private val licensesViewModel: LicensesViewModel by viewModels()
    private val trainingViewModel: TrainingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SprachgartenTheme {
                // Few screens, so flags are enough until the session start (SG-27) needs more.
                var showLicenses by rememberSaveable { mutableStateOf(false) }
                val training by trainingViewModel.state.collectAsState()
                when {
                    training != TrainingUiState.Idle -> {
                        val viewModel = trainingViewModel
                        BackHandler {
                            if (training is TrainingUiState.Finished) viewModel.close() else viewModel.end()
                        }
                        TrainingScreen(
                            state = training,
                            actions =
                                TrainingActions(
                                    onChoose = viewModel::choose,
                                    onKnownAlready = viewModel::knownAlready,
                                    onSubmit = viewModel::submit,
                                    onNext = viewModel::next,
                                    onReadAloud = viewModel::readAloud,
                                    onEnd = viewModel::end,
                                    onClose = viewModel::close,
                                ),
                        )
                    }

                    showLicenses -> {
                        BackHandler { showLicenses = false }
                        val state by licensesViewModel.state.collectAsState()
                        LicensesScreen(
                            state = state,
                            onToggleLibrary = licensesViewModel::toggleLibrary,
                            onBack = { showLicenses = false },
                        )
                    }

                    else -> {
                        val state by startViewModel.state.collectAsState()
                        StartScreen(
                            state = state,
                            onSpeakWord = startViewModel::speakWord,
                            onSpeakSentence = startViewModel::speakSentence,
                            trainingBudgetMinutes = PRELIMINARY_BUDGET_MINUTES,
                            onStartTraining = { trainingViewModel.start(PRELIMINARY_BUDGET_MINUTES) },
                            onShowLicenses = { showLicenses = true },
                        )
                    }
                }
            }
        }
    }

    // Only time in the foreground counts for the session (doc-8 S1, S6).
    override fun onStart() {
        super.onStart()
        trainingViewModel.onForeground()
    }

    override fun onStop() {
        trainingViewModel.onBackground()
        super.onStop()
    }

    private companion object {
        /** Until SG-27 lets the learner choose the duration, the training starts with the shortest one. */
        const val PRELIMINARY_BUDGET_MINUTES = 5
    }
}
