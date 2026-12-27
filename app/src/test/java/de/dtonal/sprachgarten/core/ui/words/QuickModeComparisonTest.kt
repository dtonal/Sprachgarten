package de.dtonal.sprachgarten.core.ui.words

import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiProvider
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionResult
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionSource
import de.dtonal.sprachgarten.core.learner.WordSuggestionChecker
import de.dtonal.sprachgarten.core.learner.WordSuggestionQuery
import de.dtonal.sprachgarten.core.model.hasGermanArticle
import de.dtonal.sprachgarten.core.model.validNounArticle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The quick mode on a fixed set of typical Spanish words (SG-105, AC 1). */
@OptIn(ExperimentalCoroutinesApi::class)
class QuickModeComparisonTest {
    private class JsonSource(
        private val json: String,
    ) : WordSuggestionSource {
        override val keyState = ApiKeyState.SET
        override val provider = AiProvider.FAKE
        private val checker = WordSuggestionChecker(null, emptyList())

        override suspend fun suggest(query: WordSuggestionQuery): WordSuggestionResult {
            val check = checker.check(query, json) ?: return WordSuggestionResult.Failed(AiError.INVALID_RESPONSE)
            return WordSuggestionResult.Suggested(check.items, check.common, check.senses, check.readings)
        }
    }

    /** Required fields still to fill by hand: part of speech, gender and article, meaning. */
    private fun missing(
        draft: WordDraft,
        noun: Boolean,
    ): Int {
        var count = 0
        if (draft.kind < 0) count++
        if (noun && !validNounArticle(draft.lemma, draft.gender, draft.article)) count++
        if (draft.meaning.isBlank() || (noun && !draft.noGermanArticle && !hasGermanArticle(draft.meaning))) {
            count++
        }
        return count
    }

    /**
     * Before and after on the samples of [QuickModeSamples] (SG-105). Before: the logic of SG-86.1 at
     * commit e7fbbee with the answers in the format of prompt version 1, measured with this count:
     * 2 of 12 words saved, no question, 26 required fields left to fill by hand. After: the answers
     * in the format of version 2; the user picks the first reading where the app asks.
     */
    @Test
    fun `the quick mode leaves at most half of the manual fields`() =
        runTest(UnconfinedTestDispatcher()) {
            var saved = 0
            var questions = 0
            var manual = 0
            val open = mutableMapOf<String, Set<DraftField>>()
            QuickModeSamples.all.forEach { sample ->
                var done: WordDraft? = null
                val assist = WordAssist(backgroundScope, JsonSource(sample.v2), { true }) { done = it }
                assist.start(sample.lemma)
                assist.submit()
                if (assist.state.value.senses
                        .isNotEmpty()
                ) {
                    questions++
                    assist.chooseSense(0)
                }
                if (done != null) {
                    saved++
                } else {
                    manual += missing(assist.state.value.draft, sample.noun)
                    open[sample.lemma] = assist.state.value.missing
                }
            }

            assertEquals(10, saved)
            assertEquals(3, questions)
            assertEquals(2, manual)
            assertTrue(manual * 2 <= BEFORE_MANUAL)
            // The app names exactly what is open.
            assertEquals(
                mapOf("agua" to setOf(DraftField.MEANING), "mano" to setOf(DraftField.ARTICLE)),
                open,
            )
        }

    private companion object {
        const val BEFORE_MANUAL = 26
    }
}
