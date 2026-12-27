package de.dtonal.sprachgarten.core.ui.words

import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiProvider
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.data.personal.ManualSharing
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionResult
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionSource
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem
import de.dtonal.sprachgarten.core.learner.WordSuggestionQuery
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The input form with the optional AI aid (doc-3 E20, SG-86).
 *
 * @property preview what a request would send, shown for confirmation; null while no preview is open
 * @property provider who would get the request of [preview]
 * @property sharing device consent and optional fields for explicit manual requests
 * @property suggestions checked suggestions of the last answer, each taken over on its own
 * @property accepted indexes of [suggestions] taken over
 * @property invalid the last try to save found a missing or unfitting field
 * @property message string resource of the last outcome of the aid
 */
internal data class AssistState(
    val draft: WordDraft = WordDraft(),
    val quick: Boolean = false,
    val correctionId: String? = null,
    val preview: WordSuggestionQuery? = null,
    val provider: AiProvider? = null,
    val sharing: ManualSharing = ManualSharing(),
    val waiting: Boolean = false,
    val suggestions: List<WordSuggestionItem> = emptyList(),
    val accepted: Set<Int> = emptySet(),
    val invalid: Boolean = false,
    val message: Int? = null,
) {
    val canSubmit: Boolean
        get() =
            quick && correctionId == null && preview == null && suggestions.isEmpty() &&
                draft == WordDraft(lemma = draft.lemma, reserve = draft.reserve, more = draft.more)
}

/**
 * Only explicit submission sends a preview or, with quick mode enabled, the lemma alone.
 */
internal class WordAssist(
    private val scope: CoroutineScope,
    private val source: WordSuggestionSource,
    private val quickEnabled: () -> Boolean = { false },
    private val loadSharing: () -> ManualSharing = { ManualSharing() },
    private val saveSharing: (ManualSharing) -> Unit = {},
    private val onComplete: (WordDraft) -> Unit = {},
) {
    private val mutable = MutableStateFlow(AssistState())
    val state: StateFlow<AssistState> = mutable.asStateFlow()
    private var job: Job? = null

    /** Opens an empty form with [lemma] typed in, e.g. the search query. */
    fun start(lemma: String) = start(WordDraft(lemma = lemma.trim()))

    /** Opens the form filled with [draft], e.g. from a lexicon wish (doc-13 P4.3). */
    fun start(draft: WordDraft) {
        stop()
        mutable.value =
            AssistState(draft = draft, quick = quickEnabled(), provider = source.provider, sharing = loadSharing())
    }

    fun update(draft: WordDraft) {
        cancel()
        mutable.update {
            if (draft.lemma != it.draft.lemma) {
                it.copy(
                    draft = draft,
                    invalid = false,
                    message = null,
                    suggestions = emptyList(),
                    accepted = emptySet(),
                )
            } else {
                it.copy(draft = draft, invalid = false)
            }
        }
    }

    fun existingLemma() {
        mutable.update { it.copy(message = R.string.v_quick_existing) }
    }

    fun setQuick(enabled: Boolean) {
        cancel()
        mutable.update { it.copy(quick = enabled) }
    }

    fun saved(
        id: String,
        draft: WordDraft,
    ) {
        mutable.value = AssistState(draft = draft, correctionId = id)
    }

    fun submit() {
        val current = mutable.value
        if (!current.canSubmit || current.waiting) return
        val lemma = current.draft.lemma.trim()
        when {
            lemma.isEmpty() -> {
                mutable.value = current.copy(message = R.string.v_ai_lemma_needed)
            }

            source.keyState == ApiKeyState.MISSING -> {
                mutable.value = current.copy(message = R.string.v_ai_no_key)
            }

            source.keyState == ApiKeyState.REJECTED -> {
                mutable.value =
                    current.copy(message = R.string.v_ai_key_rejected)
            }

            else -> {
                request(WordSuggestionQuery(lemma), quick = true)
            }
        }
    }

    /** Requires consent before the first manual request. */
    fun ask() {
        val current = mutable.value
        if (current.waiting) return
        val draft = current.draft
        val message =
            when {
                draft.lemma.isBlank() -> R.string.v_ai_lemma_needed
                source.keyState == ApiKeyState.MISSING -> R.string.v_ai_no_key
                source.keyState == ApiKeyState.REJECTED -> R.string.v_ai_key_rejected
                else -> null
            }
        if (message != null) {
            mutable.value = current.copy(message = message)
            return
        }
        val query =
            WordSuggestionQuery(
                lemma = draft.lemma.trim(),
                kind = draft.wordKind,
                meaning = draft.meaning.trim().takeIf { it.isNotEmpty() },
            )
        if (current.sharing.allowed && current.sharing == loadSharing()) {
            sendManual(query)
        } else {
            mutable.value = current.copy(preview = query, provider = source.provider, message = null)
        }
    }

    fun choose(
        kind: Boolean,
        meaning: Boolean,
    ) {
        val current = mutable.value
        val sharing = current.sharing.copy(kind = kind, meaning = meaning)
        if (current.preview == null) {
            val stored = loadSharing()
            if (stored != current.sharing) {
                mutable.value = current.copy(sharing = stored)
                return
            }
            saveSharing(sharing)
        }
        mutable.value = current.copy(sharing = sharing)
    }

    fun revoke() {
        val sharing = mutable.value.sharing.copy(allowed = false)
        saveSharing(sharing)
        mutable.update { it.copy(sharing = sharing, preview = null) }
    }

    fun dismiss() = mutable.update { it.copy(preview = null, sharing = loadSharing()) }

    fun send() {
        val current = mutable.value
        val preview = current.preview ?: return
        if (current.waiting) return
        val sharing = current.sharing.copy(allowed = true)
        saveSharing(sharing)
        mutable.value = current.copy(sharing = sharing)
        sendManual(preview)
    }

    private fun sendManual(preview: WordSuggestionQuery) {
        val sharing = mutable.value.sharing
        val query =
            preview.copy(
                kind = preview.kind.takeIf { sharing.kind },
                meaning = preview.meaning.takeIf { sharing.meaning },
            )
        request(query, quick = false)
    }

    private fun request(
        query: WordSuggestionQuery,
        quick: Boolean,
    ) {
        val current = mutable.value
        mutable.value = current.copy(preview = null, waiting = true, message = null, invalid = false)
        job =
            scope.launch {
                val result =
                    try {
                        source.suggest(query)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        WordSuggestionResult.Failed(AiError.SERVICE_ERROR)
                    }
                ensureActive()
                if (quick && result is WordSuggestionResult.Suggested) {
                    val candidate = result.items.fold(current.draft, WordDraft::accept)
                    val valid =
                        result.singleMeaning && result.items.none { it is WordSuggestionItem.FurtherMeaning } &&
                            try {
                                candidate.toWord()
                                true
                            } catch (_: IllegalArgumentException) {
                                false
                            }
                    mutable.value =
                        current.copy(
                            invalid = false,
                            suggestions = if (valid) emptyList() else result.items,
                            message = if (valid) null else R.string.v_quick_manual,
                        )
                    if (valid) onComplete(candidate)
                    return@launch
                }
                mutable.update { state ->
                    when (result) {
                        is WordSuggestionResult.Suggested -> {
                            state.copy(
                                waiting = false,
                                suggestions = result.items,
                                accepted = emptySet(),
                                message = if (result.items.isEmpty()) R.string.v_ai_nothing else null,
                            )
                        }

                        is WordSuggestionResult.Failed -> {
                            state.copy(waiting = false, message = message(result.error))
                        }
                    }
                }
            }
    }

    /** Stops waiting; the answer, if it still comes, is dropped. */
    fun cancel() {
        if (!mutable.value.waiting) return
        job?.cancel()
        job = null
        mutable.update { it.copy(waiting = false, message = R.string.v_ai_cancelled) }
    }

    fun accept(index: Int) =
        mutable.update { state ->
            val item = state.suggestions.getOrNull(index)
            if (item == null || index in state.accepted) {
                state
            } else {
                state.copy(draft = state.draft.accept(item), accepted = state.accepted + index, invalid = false)
            }
        }

    /** Hides the suggestions; taken over fields stay in the form. */
    fun close() = mutable.update { it.copy(suggestions = emptyList(), accepted = emptySet(), message = null) }

    fun markInvalid() = mutable.update { it.copy(invalid = true) }

    /** Ends a request still running, e.g. when the form closes. */
    fun stop() {
        job?.cancel()
        job = null
        mutable.update { it.copy(waiting = false, preview = null) }
    }

    private fun message(error: AiError): Int =
        when (error) {
            AiError.NO_KEY -> R.string.v_ai_no_key
            AiError.KEY_REJECTED -> R.string.v_ai_key_rejected
            AiError.DAILY_LIMIT_REACHED -> R.string.v_ai_limit
            AiError.NO_NETWORK -> R.string.v_ai_offline
            AiError.TIMEOUT, AiError.RATE_LIMITED, AiError.SERVICE_ERROR -> R.string.v_ai_failed
            AiError.INVALID_RESPONSE -> R.string.v_ai_nothing
        }
}
