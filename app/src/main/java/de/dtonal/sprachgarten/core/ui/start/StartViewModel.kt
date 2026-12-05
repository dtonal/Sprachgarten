package de.dtonal.sprachgarten.core.ui.start

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechOutput
import de.dtonal.sprachgarten.core.session.LearningProgress
import de.dtonal.sprachgarten.core.session.ProgressOverview
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.ui.LearningLanguage
import de.dtonal.sprachgarten.lang.api.LanguageModule
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

/**
 * What the start screen shows: the choice of the session duration (doc-2 #10), the progress in the
 * language taught (doc-2 #11) and whether speech output works for it.
 *
 * @property budgetsMinutes durations offered, shortest first (doc-8 S1)
 * @property selectedBudgetMinutes duration the next session starts with
 * @property progress null until counted
 * @property speech null until checked
 */
data class StartUiState(
    val locale: Locale,
    val budgetsMinutes: List<Int>,
    val selectedBudgetMinutes: Int,
    val progress: LearningProgress? = null,
    val speech: SpeechAvailability? = null,
)

/**
 * Start screen of the app (SG-27). Checks the speech output on start, so a missing voice is pointed
 * out before the training needs it (SG-24). The progress is counted on start and again through
 * [refreshProgress] after each session.
 */
@HiltViewModel
class StartViewModel
    @Inject
    constructor(
        private val overview: ProgressOverview,
        speech: SpeechOutput,
        rules: SessionRules,
        languageModules: LanguageModules,
    ) : ViewModel() {
        private val language: LanguageModule = languageModules[LearningLanguage.TAG]

        private val mutableState =
            MutableStateFlow(
                rules.sessionBudgetsMinutes.sorted().let { budgets ->
                    StartUiState(
                        locale = language.locale,
                        budgetsMinutes = budgets,
                        selectedBudgetMinutes = DEFAULT_BUDGET_MINUTES.takeIf { it in budgets } ?: budgets.first(),
                    )
                },
            )
        val state: StateFlow<StartUiState> = mutableState.asStateFlow()

        init {
            refreshProgress()
            viewModelScope.launch {
                val availability = speech.availability(language.locale)
                mutableState.update { it.copy(speech = availability) }
            }
        }

        /** Chooses the duration of the next session; durations not offered are ignored. */
        fun selectBudget(minutes: Int) {
            mutableState.update { state ->
                if (minutes in state.budgetsMinutes) state.copy(selectedBudgetMinutes = minutes) else state
            }
        }

        /** Counts the progress again, e.g. after a session. */
        fun refreshProgress() {
            viewModelScope.launch {
                val progress = overview.progress(language.locale.language)
                mutableState.update { it.copy(progress = progress) }
            }
        }

        companion object {
            /** Duration chosen until the learner picks another one (doc-2 #10). */
            internal const val DEFAULT_BUDGET_MINUTES = 10
        }
    }
