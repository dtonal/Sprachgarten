package de.dtonal.sprachgarten.core.ui.anki

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.data.anki.AnkiFailure
import de.dtonal.sprachgarten.core.data.anki.AnkiPendingCandidate
import de.dtonal.sprachgarten.core.data.anki.AnkiPendingNote
import de.dtonal.sprachgarten.core.data.anki.AnkiPendingReason
import de.dtonal.sprachgarten.core.data.anki.AnkiResult
import de.dtonal.sprachgarten.core.data.anki.AnkiReview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * A note of the review list with the side the learner reads as Spanish.
 *
 * @property spanishField 0 or 1; preset from the note, changed by swapping the sides
 */
data class AnkiReviewItem(
    val pending: AnkiPendingNote,
    val spanishField: Int = pending.spanishField,
) {
    val guid: String get() = pending.note.guid
    val reason: AnkiPendingReason get() = pending.reason
    val supported: Boolean get() = reason != AnkiPendingReason.UNSUPPORTED
    val spanish: String get() = pending.fields.getOrElse(spanishField) { "" }
    val german: String get() = pending.fields.getOrElse(1 - spanishField) { "" }

    /** Entries that fit with the sides as they are now. */
    val candidates: List<AnkiPendingCandidate>
        get() = pending.candidates.filter { it.spanishField == spanishField }
}

/**
 * @property notes null while loading
 * @property failure AnkiDroid could not be read
 */
data class AnkiReviewUiState(
    val notes: List<AnkiReviewItem>? = null,
    val failure: AnkiFailure? = null,
    val busy: Boolean = false,
)

/** The review list „Aus Anki: bitte prüfen“ (SG-81.3, doc-3 E21), read live from AnkiDroid. */
@HiltViewModel
class AnkiReviewViewModel
    @Inject
    constructor(
        private val review: AnkiReview,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(AnkiReviewUiState())
        val state: StateFlow<AnkiReviewUiState> = mutableState.asStateFlow()

        /** Reads the list again; notes linked meanwhile drop out, the chosen sides stay. */
        fun refresh() {
            viewModelScope.launch {
                when (val read = review.pendingNotes()) {
                    is AnkiResult.Success -> {
                        val sides =
                            mutableState.value.notes
                                .orEmpty()
                                .associate { it.guid to it.spanishField }
                        val notes =
                            read.value.map { note ->
                                AnkiReviewItem(
                                    note,
                                    sides[note.note.guid] ?: note.spanishField,
                                )
                            }
                        mutableState.update { it.copy(notes = notes, failure = null) }
                    }

                    is AnkiResult.Failure -> {
                        mutableState.update { it.copy(notes = emptyList(), failure = read.reason) }
                    }
                }
            }
        }

        fun swap(guid: String) =
            mutableState.update { state ->
                state.copy(
                    notes =
                        state.notes?.map { item ->
                            if (item.guid == guid &&
                                item.supported
                            ) {
                                item.copy(spanishField = 1 - item.spanishField)
                            } else {
                                item
                            }
                        },
                )
            }

        fun choose(
            guid: String,
            entryId: String,
        ) = act(guid) { item -> review.assign(item.pending, entryId, item.spanishField) }

        fun skip(guid: String) = act(guid) { item -> review.skip(item.pending) }

        /** The own word for the note [guid] was saved as [entryId]: the note is taken over with it. */
        suspend fun ownWordSaved(
            guid: String,
            entryId: String,
        ) {
            val item = item(guid) ?: return
            review.assign(item.pending, entryId, item.spanishField)
            remove(guid)
        }

        fun item(guid: String): AnkiReviewItem? = mutableState.value.notes?.firstOrNull { it.guid == guid }

        private fun act(
            guid: String,
            action: suspend (AnkiReviewItem) -> Boolean,
        ) {
            val item = item(guid) ?: return
            if (mutableState.value.busy) return
            mutableState.update { it.copy(busy = true) }
            viewModelScope.launch {
                try {
                    action(item)
                    // Linked now or meanwhile: either way the note is no longer open.
                    remove(guid)
                } finally {
                    mutableState.update { it.copy(busy = false) }
                }
            }
        }

        private fun remove(guid: String) =
            mutableState.update { state -> state.copy(notes = state.notes?.filterNot { it.guid == guid }) }
    }
