package de.dtonal.sprachgarten.core.ui.words

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.data.personal.LexiconWishRepository
import de.dtonal.sprachgarten.core.data.personal.SaveResult
import de.dtonal.sprachgarten.core.data.personal.VocabularyIndex
import de.dtonal.sprachgarten.core.data.personal.VocabularyRepository
import de.dtonal.sprachgarten.core.data.personal.WordAssistPreferences
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionService
import de.dtonal.sprachgarten.core.learner.LexiconWish
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.SearchHit
import de.dtonal.sprachgarten.core.model.SearchWord
import de.dtonal.sprachgarten.core.model.search
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal data class SearchState(
    val query: String = "",
    val hits: List<SearchHit> = emptyList(),
    val reserved: Set<String> = emptySet(),
    val statuses: Map<String, LearningStatus> = emptyMap(),
    val overlaps: Set<String> = emptySet(),
    val missing: Boolean = false,
    val busy: Boolean = false,
    val editing: Boolean = false,
    val message: Int? = null,
)

@HiltViewModel
internal class SearchViewModel
    @Inject
    constructor(
        private val vocabulary: VocabularyRepository,
        private val index: VocabularyIndex,
        suggestions: WordSuggestionService,
        private val preferences: WordAssistPreferences,
        limits: AiLimits,
        private val wishes: LexiconWishRepository,
    ) : ViewModel() {
        private val mutable = MutableStateFlow(SearchState())
        val state = mutable.asStateFlow()

        /** The input form and its optional AI aid (SG-86). */
        val dailyLimit = limits.wordRequestLimit
        val assist: WordAssist =
            WordAssist(
                viewModelScope,
                suggestions,
                quickEnabled = { preferences.quick },
                loadSharing = { preferences.manual },
                saveSharing = { preferences.manual = it },
                onComplete = ::saveQuick,
            )

        fun setQuick(enabled: Boolean) {
            preferences.quick = enabled
            assist.setQuick(enabled)
        }

        private fun saveQuick(draft: WordDraft) =
            change {
                val word = draft.toWord()
                when (val result = vocabulary.create(word, draft.reserve, requireNewLemma = true)) {
                    is SaveResult.Saved -> {
                        assist.saved(result.id, draft)
                        mutable.value = mutable.value.copy(query = word.lemma)
                        load()
                    }

                    is SaveResult.Existing -> {
                        assist.existingLemma()
                    }

                    // Nothing is saved; the form keeps the answer and names the open field (SG-105).
                    SaveResult.NeedsHint -> {
                        assist.needsHint()
                    }
                }
            }

        /** The lexicon wish the open form was filled from (doc-13 P4.3), null otherwise. */
        private var wishId: String? = null

        /** Told the id of the own word saved from a word of a photo lesson (doc-13 P4.3), null otherwise. */
        private var photoLink: (suspend (String) -> Unit)? = null

        private var bundled: List<SearchWord>? = null
        private var words = emptyList<SearchWord>()
        private var searchJob: Job? = null

        fun refresh() {
            if (!mutable.value.editing) change { load() }
        }

        private suspend fun load() {
            // The bundled asset cannot change during this activity's lifetime.
            val lexicon = bundled ?: withContext(Dispatchers.Default) { index.bundled() }.also { bundled = it }
            val all = withContext(Dispatchers.Default) { lexicon + index.personal() }
            val reserved = vocabulary.reservedIds().toSet()
            val statuses = index.statuses()
            val current = mutable.value
            val updated =
                withContext(Dispatchers.Default) {
                    val byId = all.associateBy { it.id }
                    val privateKeys = all.filter { it.personal }.map { it.key }.toSet()
                    val common = all.filter { !it.personal && it.key in privateKeys }.map { it.key }.toSet()
                    current.copy(
                        reserved = reserved,
                        statuses = statuses,
                        missing = reserved.any { it !in byId },
                        overlaps = all.filter { it.key in common }.map { it.id }.toSet(),
                        hits = results(all, current.query, reserved),
                    )
                }
            words = all
            mutable.value = updated
        }

        private fun results(
            all: List<SearchWord>,
            query: String,
            reserved: Set<String>,
        ) = if (query.isBlank()) {
            all.filter { it.id in reserved }.map { SearchHit(it, it.lemma, 0) }
        } else {
            all.search(query)
        }

        fun search(query: String) {
            if (mutable.value.busy) return
            searchJob?.cancel()
            mutable.value = mutable.value.copy(query = query, message = null, hits = emptyList())
            searchJob =
                viewModelScope.launch {
                    val current = mutable.value
                    val hits = withContext(Dispatchers.Default) { results(words, query, current.reserved) }
                    mutable.value = current.copy(hits = hits)
                }
        }

        /**
         * Opens the form filled from [wish] (doc-13 P4.3). Saving follows E20 as always; the wish
         * then refers to the own word and stays in the list.
         */
        fun takeOver(wish: LexiconWish) {
            if (mutable.value.busy) return
            searchJob?.cancel()
            assist.start(WordDraft.fromWish(wish))
            wishId = wish.id
            photoLink = null
            mutable.value = mutable.value.copy(query = wish.lemma, editing = true, message = null)
        }

        /**
         * Opens the form filled from a word of a photo lesson (doc-13 P4.3), without a request to the
         * AI. Saving follows E20 as always; [onSaved] gets the id of the own word, also of an existing
         * one the app offers instead of a copy.
         */
        fun takeOverPhotoWord(
            draft: WordDraft,
            onSaved: suspend (String) -> Unit,
        ) {
            if (mutable.value.busy) return
            searchJob?.cancel()
            assist.start(draft)
            wishId = null
            photoLink = onSaved
            mutable.value = mutable.value.copy(query = draft.lemma, editing = true, message = null)
        }

        fun edit(open: Boolean) {
            if (!mutable.value.busy) {
                wishId = null
                photoLink = null
                searchJob?.cancel()
                if (open) assist.start(mutable.value.query) else assist.stop()
                mutable.value = mutable.value.copy(editing = open, message = null)
                if (!open) search(mutable.value.query)
            }
        }

        fun toggle(id: String) =
            change {
                if (id in mutable.value.reserved) {
                    vocabulary.cancel(id)
                } else if ((index.statuses()[id] ?: LearningStatus.UNKNOWN) == LearningStatus.UNKNOWN) {
                    vocabulary.reserve(id)
                }
                val reserved = vocabulary.reservedIds().toSet()
                val current = mutable.value
                mutable.value =
                    current.copy(
                        reserved = reserved,
                        hits = withContext(Dispatchers.Default) { results(words, current.query, reserved) },
                    )
            }

        fun save() {
            val draft = assist.state.value.draft
            val word =
                try {
                    draft.toWord()
                } catch (_: IllegalArgumentException) {
                    assist.markInvalid()
                    return
                }
            save(word, draft.reserve)
        }

        private fun save(
            word: PersonalWord,
            reserve: Boolean,
        ) = change {
            val id = assist.state.value.correctionId
            val result = if (id == null) vocabulary.create(word, reserve) else vocabulary.correct(id, word)
            when (result) {
                SaveResult.NeedsHint -> {
                    mutable.value = mutable.value.copy(message = R.string.v_hint_needed)
                }

                else -> {
                    val existing = result is SaveResult.Existing
                    val savedId =
                        when (result) {
                            is SaveResult.Saved -> result.id
                            is SaveResult.Existing -> result.id
                            SaveResult.NeedsHint -> null
                        }
                    wishId?.let { if (savedId?.startsWith("personal:") == true) wishes.link(it, savedId) }
                    photoLink?.let { if (savedId?.startsWith("personal:") == true) it(savedId) }
                    wishId = null
                    photoLink = null
                    assist.stop()
                    mutable.value =
                        mutable.value.copy(
                            query = word.lemma,
                            editing = false,
                            message = if (existing) R.string.v_duplicate else R.string.v_saved,
                        )
                    load()
                    if (result is SaveResult.Existing) {
                        val sorted = mutable.value.hits.sortedBy { it.word.id != result.id }
                        mutable.value = mutable.value.copy(hits = sorted)
                    }
                }
            }
        }

        private fun change(action: suspend () -> Unit) {
            if (mutable.value.busy) return
            searchJob?.cancel()
            mutable.value = mutable.value.copy(busy = true, message = null)
            viewModelScope.launch {
                try {
                    action()
                } catch (
                    e: CancellationException,
                ) {
                    throw e
                } catch (
                    _: Exception,
                ) {
                    mutable.value = mutable.value.copy(message = R.string.v_failure)
                } finally {
                    mutable.value = mutable.value.copy(busy = false)
                }
            }
        }
    }
