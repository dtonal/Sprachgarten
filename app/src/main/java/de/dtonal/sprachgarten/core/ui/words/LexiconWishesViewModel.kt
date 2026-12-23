package de.dtonal.sprachgarten.core.ui.words

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.data.personal.LexiconWishRepository
import de.dtonal.sprachgarten.core.data.personal.WishExportFiles
import de.dtonal.sprachgarten.core.learner.LexiconWish
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

/**
 * What the list of lexicon wishes shows (doc-13 P5.2).
 *
 * @property wishes last seen first, null until loaded
 * @property share the export file to hand to the share sheet once, null otherwise
 * @property message string resource of the last failure
 */
internal data class LexiconWishesState(
    val wishes: List<LexiconWish>? = null,
    val busy: Boolean = false,
    val share: File? = null,
    val message: Int? = null,
)

/** The lexicon wishes under "Meine Wörter" (SG-94): delete, take over as own word, export. */
@HiltViewModel
internal class LexiconWishesViewModel
    @Inject
    constructor(
        private val repository: LexiconWishRepository,
        private val files: WishExportFiles,
    ) : ViewModel() {
        private val mutable = MutableStateFlow(LexiconWishesState())
        val state: StateFlow<LexiconWishesState> = mutable.asStateFlow()

        /** Loads the list again; wishes the lexicon contains by now disappear (P5.1). */
        fun refresh() = change { load() }

        fun delete(id: String) =
            change {
                repository.delete(id)
                load()
            }

        /** Writes the export file and asks the screen to share it (P5.3); the list stays as it is. */
        fun export() =
            change {
                val file = repository.export { files.write(it) }
                load()
                mutable.update { it.copy(share = file) }
            }

        /** The share sheet was opened for [LexiconWishesState.share]. */
        fun consumeShare() = mutable.update { it.copy(share = null) }

        private suspend fun load() {
            val wishes = repository.wishes()
            mutable.update { it.copy(wishes = wishes) }
        }

        private fun change(action: suspend () -> Unit) {
            if (mutable.value.busy) return
            mutable.update { it.copy(busy = true, message = null) }
            viewModelScope.launch {
                try {
                    action()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    mutable.update { it.copy(message = R.string.wishes_failure) }
                } finally {
                    mutable.update { it.copy(busy = false) }
                }
            }
        }
    }
