package de.dtonal.sprachgarten.core.ui.garden

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.data.app.GardenVisit
import de.dtonal.sprachgarten.core.data.app.GardenVisitRepository
import de.dtonal.sprachgarten.core.data.learner.AnswerLogRepository
import de.dtonal.sprachgarten.core.session.LearningDay
import de.dtonal.sprachgarten.core.session.ProgressOverview
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.ui.LearningLanguage
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * @property view null until counted
 * @property visit counts the openings, so the plants new since the last visit grow out each time;
 *   0 while the garden is only loaded ahead
 */
data class GardenUiState(
    val view: GardenView? = null,
    val visit: Int = 0,
)

/**
 * The garden view next to the start screen (SG-109). Each [open] counts the progress again,
 * compares it with the last visit and keeps the new counts for the next one.
 */
@HiltViewModel
class GardenViewModel
    @Inject
    constructor(
        private val overview: ProgressOverview,
        private val visits: GardenVisitRepository,
        private val answers: AnswerLogRepository,
        private val rules: SessionRules,
        private val clock: Clock,
        languageModules: LanguageModules,
    ) : ViewModel() {
        private val language = languageModules[LearningLanguage.TAG].locale.language
        private val mutableState = MutableStateFlow(GardenUiState())
        val state: StateFlow<GardenUiState> = mutableState.asStateFlow()
        private var preload: Job? = null
        private var opening: Job? = null

        init {
            // Ready before the first swipe; the plants new since the last visit wait for [open].
            preload = viewModelScope.launch { mutableState.value = GardenUiState(view = load()) }
        }

        /** The garden is shown (again): counts anew and keeps the counts for the next visit. */
        fun open() {
            if (opening?.isActive == true) return
            preload?.cancel()
            opening =
                viewModelScope.launch {
                    val view = load()
                    visits.saveVisit(GardenVisit(mastered = view.mastered, inTraining = view.inTraining))
                    mutableState.value = GardenUiState(view = view, visit = mutableState.value.visit + 1)
                }
        }

        private suspend fun load(): GardenView {
            val progress = overview.progress(language)
            val now = clock.instant()
            val dayStart = LearningDay.start(now, clock.zone, rules.dayStartHour)
            return gardenView(
                seed = visits.seed(),
                current = GardenVisit(mastered = progress.mastered, inTraining = progress.inTraining),
                last = visits.lastVisit(),
                now = LocalDateTime.ofInstant(now, clock.zone),
                trainedToday = answers.since(dayStart).isNotEmpty(),
            )
        }
    }
