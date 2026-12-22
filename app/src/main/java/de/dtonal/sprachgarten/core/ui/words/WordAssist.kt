package de.dtonal.sprachgarten.core.ui.words

import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiProvider
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionResult
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionSource
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem
import de.dtonal.sprachgarten.core.learner.WordSuggestionQuery
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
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
 * @property sendKind whether the confirmed request includes the part of speech of [preview]
 * @property sendMeaning whether it includes the meaning of [preview]
 * @property suggestions checked suggestions of the last answer, each taken over on its own
 * @property accepted indexes of [suggestions] taken over
 * @property invalid the last try to save found a missing or unfitting field
 * @property message string resource of the last outcome of the aid
 */
internal data class AssistState(
    val draft: WordDraft = WordDraft(),
    val preview: WordSuggestionQuery? = null,
    val provider: AiProvider? = null,
    val sendKind: Boolean = true,
    val sendMeaning: Boolean = true,
    val waiting: Boolean = false,
    val suggestions: List<WordSuggestionItem> = emptyList(),
    val accepted: Set<Int> = emptySet(),
    val invalid: Boolean = false,
    val message: Int? = null,
)

/**
 * Holds the input form and runs the AI aid for it. Nothing leaves the device before [send], which
 * sends exactly the confirmed preview once. Cancelling, a missing key and every error leave the
 * form as it is; suggestions change it only through [accept].
 */
internal class WordAssist(
    private val scope: CoroutineScope,
    private val source: WordSuggestionSource,
) {
    private val mutable = MutableStateFlow(AssistState())
    val state: StateFlow<AssistState> = mutable.asStateFlow()
    private var job: Job? = null

    /** Opens an empty form with [lemma] typed in, e.g. the search query. */
    fun start(lemma: String) {
        stop()
        mutable.value = AssistState(draft = WordDraft(lemma = lemma.trim()))
    }

    fun update(draft: WordDraft) = mutable.update { it.copy(draft = draft, invalid = false) }

    /** Opens the preview, or says why nothing can be sent; sends nothing. */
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
        mutable.value =
            current.copy(
                preview = query,
                provider = source.provider,
                sendKind = true,
                sendMeaning = true,
                message = null,
            )
    }

    /** Leaves out or puts back the optional fields of the preview. */
    fun choose(
        kind: Boolean,
        meaning: Boolean,
    ) = mutable.update { it.copy(sendKind = kind, sendMeaning = meaning) }

    fun dismiss() = mutable.update { it.copy(preview = null) }

    /** Sends the confirmed preview once; no automatic retry. */
    fun send() {
        val current = mutable.value
        val preview = current.preview ?: return
        if (current.waiting) return
        val query =
            preview.copy(
                kind = preview.kind.takeIf { current.sendKind },
                meaning = preview.meaning.takeIf { current.sendMeaning },
            )
        mutable.value = current.copy(preview = null, waiting = true, message = null)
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
