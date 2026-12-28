package de.dtonal.sprachgarten.core.data.app

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class TrainingEffects(
    val animations: Boolean = true,
    val sounds: Boolean = true,
)

@Singleton
class TrainingEffectsRepository
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val preferences = context.getSharedPreferences("training_effects", Context.MODE_PRIVATE)
        private val current =
            MutableStateFlow(
                TrainingEffects(preferences.getBoolean("animations", true), preferences.getBoolean("sounds", true)),
            )
        val effects = current.asStateFlow()

        fun save(value: TrainingEffects) {
            preferences.edit {
                putBoolean("animations", value.animations)
                putBoolean("sounds", value.sounds)
            }
            current.value = value
        }
    }
