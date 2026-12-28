package de.dtonal.sprachgarten.core.ui.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.audio.TrainingSounds
import de.dtonal.sprachgarten.core.data.app.TrainingEffects
import de.dtonal.sprachgarten.core.data.app.TrainingEffectsRepository
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EffectsViewModel
    @Inject
    constructor(
        private val repository: TrainingEffectsRepository,
        sounds: TrainingSounds,
    ) : ViewModel() {
        val effects = repository.effects
        val soundsAvailable = sounds.available

        init {
            viewModelScope.launch { repository.load() }
            viewModelScope.launch { sounds.prepare() }
        }

        fun select(value: TrainingEffects) = repository.save(value)
    }
