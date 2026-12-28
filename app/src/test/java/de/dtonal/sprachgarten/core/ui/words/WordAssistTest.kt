package de.dtonal.sprachgarten.core.ui.words

import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.ai.AiAssets
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiProvider
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.ai.WordSuggestionInput
import de.dtonal.sprachgarten.core.data.personal.ManualSharing
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionResult
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionSource
import de.dtonal.sprachgarten.core.learner.WordKind
import de.dtonal.sprachgarten.core.learner.WordSuggestionChecker
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem
import de.dtonal.sprachgarten.core.learner.WordSuggestionQuery
import de.dtonal.sprachgarten.core.learner.WordSuggestionSense
import de.dtonal.sprachgarten.core.model.FormCell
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
import java.io.File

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

    private fun translated(word: String): WordSuggestionResult.Suggested {
        val prompts = AiPrompts(AiAssets { File("src/main/assets/$it").readText() })
        val request = prompts.wordSuggestion(WordSuggestionInput("es-ES", word, null, null, fromGerman = true))
        assertEquals("""{"language":"es-ES","german":"$word"}""", request.input)
        assertTrue(requireNotNull(request.jsonSchema).contains("entries"))
        val json = requireNotNull(FakeAiClient.echoWordSuggestion(request.input))
        val checker = WordSuggestionChecker(null, emptyList())
        val query = WordSuggestionQuery(word, fromGerman = true)
        assertNull(checker.check(query, json.replaceFirst("banco", "123").replaceFirst("casa", "123")))
        val checked = requireNotNull(checker.check(query, json))
        return WordSuggestionResult.Suggested(checked.items, checked.common, checked.senses, checked.readings)
    }

    @Test
    fun germanQuickModeChecksTheTranslationBeforeSaving() =
        runTest(UnconfinedTestDispatcher()) {
            val saved = mutableListOf<WordDraft>()
            val assist = WordAssist(this, source, quickEnabled = { true }, onComplete = { saved.add(it) })
            assist.start(WordDraft(meaning = "Haus"))
            source.answer.complete(translated("Haus"))
            assist.submit()
            assertTrue(source.queries.isEmpty())
            assist.send()
            assertEquals(WordSuggestionQuery("Haus", fromGerman = true), source.queries.single())
            assertEquals("casa", saved.single().lemma)
            assertEquals("la", saved.single().article)
            assertEquals("das Haus", saved.single().meaning)
            source.answer = CompletableDeferred()
            source.answer.complete(translated("Bank"))
            assist.start(WordDraft(meaning = "Bank"))
            assist.submit()
            assist.send()
            assertEquals(1, saved.size)
            assertEquals(2, assist.state.value.senses.size)
            assist.ask()
            assertNull(assist.state.value.preview)
            assist.dismiss()
            assist.chooseSense(1)
            assertEquals(2, saved.size)
            assertEquals("das Geldinstitut", saved.last().meaning)
            assertEquals("banco", saved.last().lemma)
        }

    @Test
    fun germanManualRequestHasSeparateConsentAndKeepsInputOnFailure() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(this, source, loadSharing = { ManualSharing(allowed = true, meaning = false) })
            val draft = WordDraft(meaning = "Haus", hint = "private")
            assist.start(draft)
            source.answer.complete(WordSuggestionResult.Failed(AiError.NO_NETWORK))
            assist.ask()
            assertTrue(source.queries.isEmpty())
            assist.send()
            assertEquals(draft, assist.state.value.draft)
            assertEquals(R.string.v_ai_offline, assist.state.value.message)
            source.answer = CompletableDeferred()
            source.answer.complete(translated("Haus"))
            assist.ask()
            assist.send()
            assist.chooseSense(0)
            assertEquals(draft.copy(lemma = "casa"), assist.state.value.draft)
            assertTrue(
                assist.state.value.suggestions
                    .contains(WordSuggestionItem.MainMeaning("das Haus")),
            )
        }

    private val common =
        listOf(
            WordSuggestionItem.Kind(WordKind(PartOfSpeech.NOUN)),
            WordSuggestionItem.Article(Gender.FEMININE, "la"),
        )
    private val complete = common + WordSuggestionItem.MainMeaning("der Tisch")

    /** A quick answer as the service gives it: fields of the lemma and its readings (SG-105). */
    private fun quick(
        vararg senses: WordSuggestionSense,
        common: List<WordSuggestionItem> = this.common,
    ) = WordSuggestionResult.Suggested(common + senses.flatMap { it.items }, common, senses.toList())

    private val table = WordSuggestionSense("der Tisch")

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
            source.answer.complete(quick(table))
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
            source.answer.complete(quick(table))
            source.answer = CompletableDeferred()
            assist.submit()
            assist.update(typed)
            source.answer.complete(quick(table))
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
                WordSuggestionResult.Failed(AiError.DAILY_LIMIT_REACHED) to R.string.v_ai_limit,
                WordSuggestionResult.Failed(AiError.NO_NETWORK) to R.string.v_ai_offline,
                WordSuggestionResult.Failed(AiError.INVALID_RESPONSE) to R.string.v_ai_nothing,
                WordSuggestionResult.Failed(AiError.SERVICE_ERROR) to R.string.v_ai_failed,
            ).forEach { (answer, message) ->
                assist.start("mesa")
                source.answer = CompletableDeferred(answer)
                assist.submit()
                assertEquals(message, assist.state.value.message)
                assertEquals(WordDraft("mesa"), assist.state.value.draft)
                assertFalse(assist.state.value.waiting)
            }
        }

    @Test
    fun `translations that mean the same are saved together without a question`() =
        runTest(UnconfinedTestDispatcher()) {
            val saved = mutableListOf<WordDraft>()
            val assist = WordAssist(backgroundScope, source, { true }) { saved.add(it) }
            assist.start("mesa")
            assist.submit()
            source.answer.complete(quick(WordSuggestionSense("der Tisch", listOf("die Tafel"))))

            assertEquals(listOf("der Tisch", "die Tafel"), saved.single().toWord().meanings)
            assertTrue(
                assist.state.value.senses
                    .isEmpty(),
            )
        }

    @Test
    fun `different readings wait for a choice by their German meaning`() =
        runTest(UnconfinedTestDispatcher()) {
            val saved = mutableListOf<WordDraft>()
            val assist = WordAssist(backgroundScope, source, { true }) { saved.add(it) }
            val money = WordSuggestionSense("die Bank", listOf("das Geldinstitut"))
            val seat = WordSuggestionSense("die Sitzbank")
            val masculine = listOf(common.first(), WordSuggestionItem.Article(Gender.MASCULINE, "el"))
            assist.start("banco")
            assist.submit()
            source.answer.complete(quick(money, seat, common = masculine))

            // Nothing with an unclear meaning is saved; the fields of the lemma are in the form already.
            assertTrue(saved.isEmpty())
            assertEquals(listOf(money, seat), assist.state.value.senses)
            assertEquals("el", assist.state.value.draft.article)
            assertEquals("", assist.state.value.draft.meaning)
            assertFalse(assist.state.value.canSubmit)

            assist.chooseSense(1)

            assertEquals("die Sitzbank", saved.single().meaning)
            assertTrue(
                assist.state.value.senses
                    .isEmpty(),
            )
        }

    @Test
    fun `a single reading left after the check still waits for a choice`() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(backgroundScope, source, { true }) { error("Unexpected save") }
            assist.start("tiempo")
            assist.submit()
            val time = WordSuggestionSense("die Zeit")
            source.answer.complete(
                WordSuggestionResult.Suggested(common + time.items, common, listOf(time), readings = 2),
            )

            assertEquals(listOf(time), assist.state.value.senses)
        }

    @Test
    fun `the choice of readings shows no outcome of an earlier try`() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(backgroundScope, source, { true }) { error("Unexpected save") }
            assist.start("banco")
            assist.submit()
            assist.cancel()
            assertEquals(R.string.v_ai_cancelled, assist.state.value.message)
            source.answer = CompletableDeferred(quick(common = emptyList()))
            assist.submit()
            assertEquals(setOf(DraftField.KIND, DraftField.MEANING), assist.state.value.missing)

            source.answer =
                CompletableDeferred(quick(WordSuggestionSense("die Bank"), WordSuggestionSense("die Sitzbank")))
            assist.submit()

            val state = assist.state.value
            assertEquals(2, state.senses.size)
            assertNull(state.message)
            assertTrue(state.missing.isEmpty())
        }

    @Test
    fun `without a fitting reading the user types the meaning`() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(backgroundScope, source, { true }) { error("Unexpected save") }
            assist.start("banco")
            assist.submit()
            source.answer.complete(quick(WordSuggestionSense("die Bank"), WordSuggestionSense("die Sitzbank")))

            assist.skipSenses()

            assertEquals(setOf(DraftField.MEANING), assist.state.value.missing)
            assertTrue(
                assist.state.value.senses
                    .isEmpty(),
            )
        }

    @Test
    fun `a chosen reading does not overwrite what the user typed meanwhile`() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(backgroundScope, source, { true }) { error("Unexpected save") }
            assist.start("banco")
            assist.submit()
            source.answer.complete(quick(WordSuggestionSense("die Bank"), WordSuggestionSense("die Sitzbank")))
            assist.update(
                assist.state.value.draft
                    .copy(gender = Gender.MASCULINE, article = "los", meaning = "Bänkchen"),
            )

            assist.chooseSense(0)

            val draft = assist.state.value.draft
            assertEquals("los", draft.article)
            assertEquals("Bänkchen", draft.meaning)
            assertEquals(setOf(DraftField.GERMAN_ARTICLE), assist.state.value.missing)
        }

    @Test
    fun `an incomplete answer fills the rest and names the open fields`() =
        runTest(UnconfinedTestDispatcher()) {
            val saved = mutableListOf<WordDraft>()
            val assist = WordAssist(backgroundScope, source, { true }) { saved.add(it) }
            assist.start("mesa")
            assist.submit()
            val form = WordSuggestionItem.Form(FormCell("pl", "mesas", emptySet()))
            source.answer.complete(quick(table, common = listOf(common.first(), form)))

            assertTrue(saved.isEmpty())
            val state = assist.state.value
            assertEquals(setOf(DraftField.ARTICLE), state.missing)
            assertEquals("der Tisch", state.draft.meaning)
            assertEquals("pl = mesas", state.draft.forms)
            assertNull(state.message)

            assist.update(state.draft.copy(gender = Gender.FEMININE, article = "la"))

            assertTrue(
                assist.state.value.missing
                    .isEmpty(),
            )
            // Saving is the user's step now, as for any typed word.
            assertTrue(saved.isEmpty())
        }

    @Test
    fun `an answer without any reading names the meaning and the missing fields`() =
        runTest(UnconfinedTestDispatcher()) {
            val assist = WordAssist(backgroundScope, source, { true }) { error("Unexpected save") }
            assist.start("mesa")
            assist.submit()
            source.answer.complete(quick(common = emptyList()))

            assertEquals(setOf(DraftField.KIND, DraftField.MEANING), assist.state.value.missing)
            assertEquals(WordDraft("mesa"), assist.state.value.draft)
        }

    @Test
    fun `a meaning that needs a hint or an existing lemma keeps the answer in the form`() =
        runTest(UnconfinedTestDispatcher()) {
            val saved = mutableListOf<WordDraft>()
            val assist = WordAssist(backgroundScope, source, { true }) { saved.add(it) }
            assist.start("mesa")
            assist.submit()
            source.answer.complete(quick(table))
            assist.needsHint()

            assertEquals(setOf(DraftField.HINT), assist.state.value.missing)
            assertEquals("der Tisch", assist.state.value.draft.meaning)
            assist.update(
                assist.state.value.draft
                    .copy(hint = "Möbel"),
            )
            assertTrue(
                assist.state.value.missing
                    .isEmpty(),
            )

            source.answer = CompletableDeferred(quick(table))
            assist.start("mesa")
            assist.submit()
            assist.existingLemma()

            assertEquals(R.string.v_quick_existing, assist.state.value.message)
            assertEquals("der Tisch", assist.state.value.draft.meaning)
            assertFalse(assist.state.value.canSubmit)
            assertEquals(2, saved.size)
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
            source.answer.complete(WordSuggestionResult.Suggested(items))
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
