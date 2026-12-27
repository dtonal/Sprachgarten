package de.dtonal.sprachgarten.core.ui.words

import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiProvider
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.data.personal.ManualSharing
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionResult
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionSource
import de.dtonal.sprachgarten.core.learner.WordKind
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem
import de.dtonal.sprachgarten.core.learner.WordSuggestionQuery
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The AI aid of the input form: preview, confirmation and errors that keep the input (SG-86). */
@OptIn(ExperimentalCoroutinesApi::class)
class WordAssistTest {
    private class FakeSource : WordSuggestionSource {
        override var keyState = ApiKeyState.SET
        override val provider = AiProvider.FAKE
        val queries = mutableListOf<WordSuggestionQuery>()
        var answer = CompletableDeferred<WordSuggestionResult>()

        override suspend fun suggest(query: WordSuggestionQuery): WordSuggestionResult {
            queries += query
            return answer.await()
        }
    }

    private val source = FakeSource()
    private val complete =
        listOf(
            WordSuggestionItem.Kind(WordKind(PartOfSpeech.NOUN)),
            WordSuggestionItem.Article(Gender.FEMININE, "la"),
            WordSuggestionItem.MainMeaning("der Tisch"),
        )

    @Test
    fun duplicateWarningBelongsOnlyToTheSubmittedLemma() =
        runTest {
            val assist = WordAssist(backgroundScope, source)
            assist.start("mesa")
            assist.existingLemma()
            assertEquals(R.string.v_quick_existing, assist.state.value.message)
            assist.update(WordDraft("tetera"))
            assertNull(assist.state.value.message)
        }

    @Test
    fun quickSubmissionSendsOnlyLemmaOnceAndSavesCheckedDraft() =
        runTest(UnconfinedTestDispatcher()) {
            val saved = mutableListOf<WordDraft>()
            val assist = WordAssist(backgroundScope, source, { true }) { saved.add(it) }
            assist.start("mesa")
            assist.setQuick(false)
            assist.submit()
            assist.setQuick(true)
            assist.update(WordDraft(" mesa ", reserve = false))
            assertTrue(source.queries.isEmpty())
            assist.submit()
            assist.submit()
            source.answer.complete(WordSuggestionResult.Suggested(complete, true))
            assertEquals(listOf(WordSuggestionQuery("mesa")), source.queries)
            assertEquals(
                "der Tisch",
                saved
                    .single()
                    .toWord()
                    .meanings
                    .single(),
            )
            assertFalse(saved.single().reserve)
            assist.saved("id", saved.single())
            assist.submit()
            assertEquals(1, source.queries.size)
        }

    @Test
    fun quickSubmissionNeverOverwritesEditsOrSavesAfterCancellation() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(backgroundScope, source, { true }) { error("Unexpected save") }
            assist.start("mesa")
            assist.submit()
            assist.cancel()
            source.answer.complete(WordSuggestionResult.Suggested(complete, true))
            source.answer = CompletableDeferred()
            assist.submit()
            assist.update(typed)
            source.answer.complete(WordSuggestionResult.Suggested(complete, true))
            assist.submit()
            assertEquals(typed, assist.state.value.draft)
            assertEquals(2, source.queries.size)
        }

    @Test
    fun quickFailuresKeepManualInputAvailable() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(backgroundScope, source, { true }) { error("Unexpected save") }
            assist.start("mesa")
            source.keyState = ApiKeyState.MISSING
            assist.submit()
            assertEquals(R.string.v_ai_no_key, assist.state.value.message)
            assertTrue(source.queries.isEmpty())
            source.keyState = ApiKeyState.SET
            listOf(
                WordSuggestionResult.Suggested(complete, false) to R.string.v_quick_manual,
                WordSuggestionResult.Suggested(complete.dropLast(1), true) to R.string.v_quick_manual,
                WordSuggestionResult.Suggested(complete.filterNot { it is WordSuggestionItem.Article }, true) to
                    R.string.v_quick_manual,
                WordSuggestionResult.Failed(AiError.DAILY_LIMIT_REACHED) to R.string.v_ai_limit,
                WordSuggestionResult.Failed(AiError.NO_NETWORK) to R.string.v_ai_offline,
            ).forEach { (answer, message) ->
                assist.start("mesa")
                source.answer = CompletableDeferred(answer)
                assist.submit()
                assertEquals(message, assist.state.value.message)
                assertEquals(WordDraft("mesa"), assist.state.value.draft)
                assertFalse(assist.state.value.waiting)
            }
        }

    private val typed =
        WordDraft(
            lemma = "mesa",
            kind = PartOfSpeech.NOUN.ordinal,
            meaning = "der Tisch",
            hint = "Möbel",
            examples = "x",
        )

    @Test
    fun manualConsentSurvivesRestartUntilRevoked() =
        runTest(UnconfinedTestDispatcher()) {
            var stored = ManualSharing()

            fun open() = WordAssist(backgroundScope, source, loadSharing = { stored }, saveSharing = { stored = it })
            val assist = open()
            assist.start(typed)
            assist.ask()
            assist.dismiss()
            assist.ask()
            assertFalse(stored.allowed)
            assertTrue(source.queries.isEmpty())
            assist.choose(kind = false, meaning = false)
            assist.send()
            assist.send()
            assist.ask()
            assertEquals(listOf(WordSuggestionQuery("mesa")), source.queries)
            source.answer.complete(WordSuggestionResult.Suggested(items, true))
            assertEquals(typed, assist.state.value.draft)
            assist.start(typed.copy(lemma = "casa"))
            assist.ask()
            assertEquals(WordSuggestionQuery("casa"), source.queries.last())
            val restarted = open()
            restarted.start(typed)
            restarted.choose(kind = false, meaning = true)
            assertEquals(2, source.queries.size)
            restarted.ask()
            assertNull(restarted.state.value.preview)
            assertEquals(WordSuggestionQuery("mesa", meaning = "der Tisch"), source.queries.last())
            restarted.revoke()
            restarted.ask()
            assertEquals(
                "mesa",
                restarted.state.value.preview
                    ?.lemma,
            )
            open().apply {
                start(typed)
                ask()
                assertFalse(state.value.sharing.allowed)
                assertEquals("mesa", state.value.preview?.lemma)
            }
            assertEquals(3, source.queries.size)
        }

    private val items =
        listOf(
            WordSuggestionItem.Article(Gender.FEMININE, "la"),
            WordSuggestionItem.FurtherMeaning("die Tafel"),
        )

    @Test
    fun `nothing is sent before the preview is confirmed`() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(backgroundScope, source).apply { update(typed) }

            assist.ask()

            val state = assist.state.value
            assertEquals(WordSuggestionQuery("mesa", WordKind(PartOfSpeech.NOUN), "der Tisch"), state.preview)
            assertEquals(AiProvider.FAKE, state.provider)
            assertEquals(emptyList<WordSuggestionQuery>(), source.queries)

            assist.dismiss()

            assertNull(assist.state.value.preview)
            assertEquals(emptyList<WordSuggestionQuery>(), source.queries)
            assertEquals(typed, assist.state.value.draft)
        }

    @Test
    fun `the confirmed request sends only the fields left in the preview`() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(backgroundScope, source).apply { update(typed) }

            assist.ask()
            assist.choose(kind = false, meaning = false)
            assist.send()

            assertEquals(listOf(WordSuggestionQuery("mesa")), source.queries)
            assertTrue(assist.state.value.waiting)
        }

    @Test
    fun `without a lemma or a key no preview opens and nothing is sent`() =
        runTest(UnconfinedTestDispatcher()) {
            val empty = WordAssist(backgroundScope, source)
            empty.ask()
            source.keyState = ApiKeyState.MISSING
            val noKey = WordAssist(backgroundScope, source).apply { update(typed) }
            noKey.ask()
            source.keyState = ApiKeyState.REJECTED
            val rejected = WordAssist(backgroundScope, source).apply { update(typed) }
            rejected.ask()

            assertEquals(R.string.v_ai_lemma_needed, empty.state.value.message)
            assertEquals(R.string.v_ai_no_key, noKey.state.value.message)
            assertEquals(R.string.v_ai_key_rejected, rejected.state.value.message)
            listOf(empty, noKey, rejected).forEach { assertNull(it.state.value.preview) }
            assertEquals(typed, noKey.state.value.draft)
            assertEquals(emptyList<WordSuggestionQuery>(), source.queries)
        }

    @Test
    fun `errors keep the input and are not retried`() =
        runTest(UnconfinedTestDispatcher()) {
            val errors =
                mapOf(
                    AiError.NO_NETWORK to R.string.v_ai_offline,
                    AiError.NO_KEY to R.string.v_ai_no_key,
                    AiError.TIMEOUT to R.string.v_ai_failed,
                    AiError.DAILY_LIMIT_REACHED to R.string.v_ai_limit,
                    AiError.INVALID_RESPONSE to R.string.v_ai_nothing,
                )
            errors.forEach { (error, message) ->
                source.answer = CompletableDeferred(WordSuggestionResult.Failed(error))
                source.queries.clear()
                val assist = WordAssist(backgroundScope, source).apply { update(typed) }

                assist.ask()
                assist.send()

                val state = assist.state.value
                assertEquals(message, state.message)
                assertEquals(typed, state.draft)
                assertFalse(state.waiting)
                assertEquals(1, source.queries.size)
            }
        }

    @Test
    fun `cancelling keeps the input and drops a late answer`() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(backgroundScope, source).apply { update(typed) }
            assist.ask()
            assist.send()

            assist.cancel()
            source.answer.complete(WordSuggestionResult.Suggested(items))

            val state = assist.state.value
            assertFalse(state.waiting)
            assertEquals(R.string.v_ai_cancelled, state.message)
            assertEquals(emptyList<WordSuggestionItem>(), state.suggestions)
            assertEquals(typed, state.draft)
        }

    @Test
    fun `suggestions change the form only when taken over one by one`() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(backgroundScope, source).apply { update(typed) }
            assist.ask()
            assist.send()
            source.answer.complete(WordSuggestionResult.Suggested(items))

            assertEquals(items, assist.state.value.suggestions)
            assertEquals(typed, assist.state.value.draft)

            assist.accept(1)
            assist.accept(1)

            val state = assist.state.value
            assertEquals(typed.copy(meanings = "die Tafel", more = true), state.draft)
            assertEquals(setOf(1), state.accepted)

            assist.close()

            assertEquals(emptyList<WordSuggestionItem>(), assist.state.value.suggestions)
            assertEquals(typed.copy(meanings = "die Tafel", more = true), assist.state.value.draft)
        }

    @Test
    fun `an answer without usable suggestions says so`() =
        runTest(UnconfinedTestDispatcher()) {
            source.answer = CompletableDeferred(WordSuggestionResult.Suggested(emptyList()))
            val assist = WordAssist(backgroundScope, source).apply { update(typed) }
            assist.ask()
            assist.send()

            assertEquals(R.string.v_ai_nothing, assist.state.value.message)
            assertEquals(typed, assist.state.value.draft)
        }
}
