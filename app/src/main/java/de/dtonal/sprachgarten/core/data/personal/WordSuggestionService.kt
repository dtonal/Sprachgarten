package de.dtonal.sprachgarten.core.data.personal

import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiProvider
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.ai.AiResult
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.ai.NetworkStatus
import de.dtonal.sprachgarten.core.ai.WordSuggestionInput
import de.dtonal.sprachgarten.core.data.learner.AiRejectionRecord
import de.dtonal.sprachgarten.core.data.learner.AiRequestLogRepository
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AiRequestOutcome
import de.dtonal.sprachgarten.core.data.learner.AiRequestRecord
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.learner.FormIndex
import de.dtonal.sprachgarten.core.learner.WordSuggestionChecker
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem
import de.dtonal.sprachgarten.core.learner.WordSuggestionQuery
import de.dtonal.sprachgarten.core.learner.WordSuggestionSense
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Clock
import javax.inject.Inject

/** Result of one request of the input aid. */
sealed interface WordSuggestionResult {
    /**
     * The checked suggestions; empty if none passed. [items] are for taking over one by one,
     * [common] and [senses] for the quick mode (SG-105), [readings] as in `WordSuggestionCheck`.
     */
    data class Suggested(
        val items: List<WordSuggestionItem>,
        val common: List<WordSuggestionItem> = emptyList(),
        val senses: List<WordSuggestionSense> = emptyList(),
        val readings: Int = senses.size,
    ) : WordSuggestionResult {
        /** Whether the user must pick the reading before anything is saved. */
        val unclear: Boolean get() = senses.size > 1 || (senses.isNotEmpty() && readings > senses.size)
    }

    /** No answer; [AiError.INVALID_RESPONSE] also for an answer outside the schema. */
    data class Failed(
        val error: AiError,
    ) : WordSuggestionResult
}

/** Where the input form gets suggestions from; a fake in tests. */
interface WordSuggestionSource {
    /** Without a key no preview is needed: nothing can be sent. */
    val keyState: ApiKeyState

    /** The provider the preview names. */
    val provider: AiProvider

    suspend fun suggest(query: WordSuggestionQuery): WordSuggestionResult
}

/**
 * The optional input aid for own Spanish words (doc-3 E20, SG-86). Sends exactly the confirmed
 * [WordSuggestionQuery] through [AiService], once and only when called: no automatic retry, nothing
 * stored but the request log. The log holds counts and reasons only, never the word or the answer,
 * because the learner database keeps no word contents.
 */
class WordSuggestionService
    @Inject
    constructor(
        private val ai: AiService,
        private val network: NetworkStatus,
        private val prompts: AiPrompts,
        private val lexicon: LexiconRepository,
        private val languages: LanguageModules,
        private val requestLog: AiRequestLogRepository,
        private val clock: Clock,
    ) : WordSuggestionSource {
        private var checker: WordSuggestionChecker? = null

        override val keyState: ApiKeyState get() = ai.keyState

        override val provider: AiProvider get() = ai.provider

        override suspend fun suggest(query: WordSuggestionQuery): WordSuggestionResult {
            when (ai.keyState) {
                ApiKeyState.MISSING -> return WordSuggestionResult.Failed(AiError.NO_KEY)
                ApiKeyState.REJECTED -> return WordSuggestionResult.Failed(AiError.KEY_REJECTED)
                ApiKeyState.SET -> Unit
            }
            // Offline nothing is sent, so the request does not count against the daily limit.
            if (!network.isOnline()) return WordSuggestionResult.Failed(AiError.NO_NETWORK)
            val request =
                prompts.wordSuggestion(
                    WordSuggestionInput(LANGUAGE_TAG, query.lemma, query.kind?.json, query.meaning, query.fromGerman),
                )
            val record =
                AiRequestRecord(
                    requestedAt = clock.instant(),
                    kind = AiRequestKind.WORD_SUGGESTION,
                    occasion = AiRequestOccasion.ON_DEMAND,
                    language = LANGUAGE,
                    model = null,
                    effort = null,
                    promptVersion = AiPrompts.PROMPT_VERSION,
                    formatVersion = WordSuggestionChecker.FORMAT_VERSION,
                    inputTokens = null,
                    outputTokens = null,
                    durationMillis = null,
                    outcome = AiRequestOutcome.SUCCESS,
                    delivered = 0,
                    accepted = 0,
                )
            return when (val result = ai.send(request)) {
                is AiResult.Failure -> {
                    AiRequestOutcome.of(result.error)?.let { requestLog.record(record.copy(outcome = it)) }
                    WordSuggestionResult.Failed(result.error)
                }

                is AiResult.Success -> {
                    val response = result.response
                    val check = checker().check(query, response.text)
                    val answered =
                        record.copy(
                            model = response.model,
                            effort = response.effort,
                            inputTokens = response.inputTokens,
                            outputTokens = response.outputTokens,
                            durationMillis = response.durationMillis,
                        )
                    if (check == null) {
                        requestLog.record(answered.copy(outcome = AiRequestOutcome.INVALID_FORMAT))
                        WordSuggestionResult.Failed(AiError.INVALID_RESPONSE)
                    } else {
                        requestLog.record(
                            answered.copy(
                                delivered = check.delivered,
                                accepted = check.items.size,
                                rejections = check.rejections.map { AiRejectionRecord(it) },
                            ),
                        )
                        WordSuggestionResult.Suggested(check.items, check.common, check.senses, check.readings)
                    }
                }
            }
        }

        /** Built once: the bundled lexicon cannot change while the app runs (doc-3 E7). */
        private suspend fun checker(): WordSuggestionChecker =
            checker ?: withContext(Dispatchers.Default) {
                val entries = lexicon.entriesByRank(LANGUAGE)
                val index = FormIndex(entries, lexicon.formTables(entries.map { it.id }), languages[LANGUAGE_TAG])
                WordSuggestionChecker(index, lexicon.grammarUnits(LANGUAGE))
            }.also { checker = it }

        private companion object {
            /** Own words exist only for Spanish (doc-3 E20). */
            const val LANGUAGE_TAG = "es-ES"
            const val LANGUAGE = "es"
        }
    }
