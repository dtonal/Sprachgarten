package de.dtonal.sprachgarten.core.data.content

import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiRequestQuota
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.ai.InMemoryApiKeyStore
import de.dtonal.sprachgarten.core.ai.InMemoryQuotaStore
import de.dtonal.sprachgarten.core.ai.MutableClock
import de.dtonal.sprachgarten.core.data.learner.AiReportKind
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.ReadingAnswers
import de.dtonal.sprachgarten.core.learner.ReadingRules
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingWordAction
import de.dtonal.sprachgarten.core.learner.ReadingWordState
import de.dtonal.sprachgarten.core.learner.ReadingWordTarget
import de.dtonal.sprachgarten.core.learner.WishExample
import de.dtonal.sprachgarten.core.learner.WishOrigin
import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.session.FakeHolds
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Instant

/**
 * The reading view of "Text lesen" without UI (doc-15 T4.2, T4.3, T5, T9.2, T9.3): words matched
 * anew, the actions on words with their reservations and findings, the own word and reports.
 */
internal class TextReaderServiceTest {
    private val now = Instant.parse("2026-12-28T09:00:00Z")
    private val clock = MutableClock(now)
    private val progress = FakeProgress()
    private val holds = FakeHolds()
    private val archive = InMemoryReadingTextArchive()
    private val lists = FakePhotoWordLists()
    private val textLog = InMemoryTextReadingLog()
    private val reports = InMemoryReadingLog()

    /** *camarero* and *café* are new, *barra* is only in the glossary, *pregunta* has no data. */
    private val answer =
        ReadingAnswers.answer(
            paragraphs =
                listOf(
                    ReadingAnswers.paragraph(
                        ReadingAnswers.sentence(
                            "El camarero habla en el café.",
                            "Der Kellner spricht im Café.",
                            notes = listOf(ReadingAnswers.note("habla", "Von „hablar“.")),
                        ),
                        ReadingAnswers.sentence("Mi barra es roja.", "Meine Theke ist rot."),
                    ),
                    ReadingAnswers.paragraph(
                        ReadingAnswers.sentence("Pregunta por [Name] hoy.", "Frag heute nach [Name]."),
                    ),
                ),
            glossary = listOf(ReadingAnswers.glossaryWord("barra", gender = "f", meaning = "die Theke")),
            title = "Ein Café",
        )

    init {
        progress.stored[AiEs.casa.id] = EntryProgress(AiEs.casa.id, 2, LearningStatus.IN_TRAINING, FsrsCard.new(now))
    }

    private fun texts() =
        TextReadingService(
            ai =
                AiService(
                    FakeAiClient(),
                    InMemoryApiKeyStore("sk-test"),
                    AiRequestQuota(InMemoryQuotaStore(), clock, SessionRules.DEFAULT.dayStartHour, AiLimits()),
                    Dispatchers.Unconfined,
                ),
            network = { true },
            prompts = AiPrompts { path -> File("src/main/assets/$path").takeIf { it.isFile }?.readText() },
            lexicon = lexicon,
            entryProgress = progress,
            unitProgress = FakeUnitProgress(),
            archive = archive,
            requestLog = InMemoryAiRequestLog(),
            photos = FakeReadingPhotoStore(),
            languages = languages,
            sessionRules = SessionRules.DEFAULT,
            rules = ReadingRules.DEFAULT,
            clock = clock,
        )

    private val lexicon = FakeLexicon(entries = AiEs.entries, units = AiEs.catalog, forms = AiEs.tables)
    private val languages = LanguageModules(setOf(SpanishLanguageModule))

    private fun reader() =
        TextReaderService(
            texts = texts(),
            lexicon = lexicon,
            vocabulary = TrainingVocabulary { TrainingWords(emptyMap(), lists.reserved) },
            entryProgress = progress,
            unitProgress = FakeUnitProgress(),
            holds = holds,
            wordLists = lists,
            archive = archive,
            textLog = textLog,
            reports = reports,
            languages = languages,
            sessionRules = SessionRules.DEFAULT,
            rules = ReadingRules.DEFAULT,
            clock = clock,
        )

    private suspend fun stored(): ArchivedReadingText =
        archive.add("es", "Ein Café", ReadingSource.IMAGE, answer, 7, now)

    private suspend fun opened(): ReadingTextPage {
        val text = stored()
        return requireNotNull(reader().open("es-ES", text.id))
    }

    @Test
    fun `opening matches the words with the lexicon and the glossary and suggests the new ones`() =
        runTest {
            val page = opened()

            val forms = page.words.words.associate { it.form to it.target }
            assertEquals(ReadingWordTarget.Entry(AiEs.camarero.id), forms["camarero"])
            assertEquals(ReadingWordTarget.Glossary(0), forms["barra"])
            assertEquals(ReadingWordTarget.None, forms["pregunta"])
            assertTrue("Placeholders cannot be tapped (T4.1)", page.words.words.none { "name" in it.form })
            assertTrue(AiEs.camarero.id in page.suggestions.newWords)
            assertTrue(AiEs.cafe.id in page.suggestions.newWords)
            assertEquals(listOf(0), page.suggestions.notInLexicon)
            assertEquals(now, archive.text(page.archived.id)?.openedAt)
        }

    @Test
    fun `reserving works at once, shows the waiting list and can be taken back`() =
        runTest {
            lists.reserved += AiEs.sol.id
            val target = ReadingWordTarget.Entry(AiEs.camarero.id)
            val page = opened()
            assertEquals(ReadingWordState.NEW, page.card(target).state)

            val reserved = requireNotNull(reader().act(page, ReadingWordAction.RESERVE, target, fromSuggestions = true))

            assertEquals(listOf(AiEs.sol.id, AiEs.camarero.id), lists.reserved)
            assertEquals(2, reserved.waiting)
            assertEquals(ReadingWordState.RESERVED_HERE, reserved.page.card(target).state)
            assertEquals(setOf(AiEs.camarero.id), archive.text(page.archived.id)?.reserved)
            val action = textLog.actionList.single()
            assertEquals(ReadingWordAction.RESERVE, action.action)
            assertEquals(target, action.target)
            assertTrue(action.fromSuggestions)

            val withdrawn =
                requireNotNull(reader().act(reserved.page, ReadingWordAction.WITHDRAW_RESERVATION, target, false))

            assertEquals(listOf(AiEs.sol.id), lists.reserved)
            assertEquals(ReadingWordState.NEW, withdrawn.page.card(target).state)
            assertEquals(emptySet<String>(), archive.text(page.archived.id)?.reserved)
        }

    @Test
    fun `a reservation made before stays and known or held words offer nothing`() =
        runTest {
            lists.reserved += AiEs.cafe.id
            holds.hold(EntryHold(AiEs.camarero.id, HoldKind.BLOCKED, now, null))
            val page = opened()
            val cafe = ReadingWordTarget.Entry(AiEs.cafe.id)

            assertEquals(ReadingWordState.RESERVED_BEFORE, page.card(cafe).state)
            assertNull(reader().act(page, ReadingWordAction.WITHDRAW_RESERVATION, cafe, false))
            assertEquals(listOf(AiEs.cafe.id), lists.reserved)
            assertEquals(ReadingWordState.MARKED, page.card(ReadingWordTarget.Entry(AiEs.camarero.id)).state)
            assertTrue(textLog.actionList.isEmpty())
        }

    @Test
    fun `collecting stores the glossary word with its sentence and origin text, withdrawing takes it back`() =
        runTest {
            val page = opened()
            val barra = ReadingWordTarget.Glossary(0)
            assertEquals(ReadingWordState.COLLECTABLE, page.card(barra).state)

            val collected = requireNotNull(reader().act(page, ReadingWordAction.COLLECT, barra, false))

            val finding = lists.collected.single()
            assertEquals("barra", finding.lemma)
            assertEquals(PartOfSpeech.NOUN, finding.partOfSpeech)
            assertEquals(WishOrigin.TEXT, finding.origin)
            assertEquals(WishExample("Mi barra es roja.", "Meine Theke ist rot."), finding.example)
            assertEquals(ReadingWordState.COLLECTED_HERE, collected.page.card(barra).state)
            assertEquals(setOf(0), archive.text(page.archived.id)?.collected)

            reader().act(collected.page, ReadingWordAction.WITHDRAW_FINDING, barra, false)

            assertEquals(listOf("barra" to PartOfSpeech.NOUN), lists.withdrawn)
            assertEquals(emptySet<Int>(), archive.text(page.archived.id)?.collected)
        }

    @Test
    fun `the own word is filled from the glossary with the marked sentence, without it only the form`() =
        runTest {
            val page = opened()

            val barra = requireNotNull(reader().ownWord(page, 0))
            assertEquals("barra", barra.lemma)
            assertEquals(PartOfSpeech.NOUN, barra.partOfSpeech)
            assertEquals("die Theke", barra.meaning)
            assertEquals(WishExample("Mi [[barra]] es roja.", "Meine Theke ist rot."), barra.example)

            val (sentence, word) = requireNotNull(page.firstWord(ReadingWordTarget.None))
            val unknown = requireNotNull(reader().ownWord(page, sentence, word))
            assertEquals("pregunta", unknown.lemma)
            assertNull(unknown.partOfSpeech)
            assertNull("A sentence with a placeholder gives no example (T5.3)", unknown.example)
        }

    @Test
    fun `a saved own word is linked to the text and the wish and logged`() =
        runTest {
            val page = opened()
            val barra = requireNotNull(reader().ownWord(page, 0))

            reader().ownWordSaved(barra, "personal:es:1", fromSuggestions = true)

            assertEquals(mapOf("barra" to "personal:es:1"), archive.text(page.archived.id)?.ownWords)
            assertEquals(listOf(Triple("barra", PartOfSpeech.NOUN, "personal:es:1")), lists.links)
            val action = textLog.actionList.single()
            assertEquals(ReadingWordAction.TAKE_OVER_AS_OWN, action.action)
            assertEquals(ReadingWordTarget.Entry("personal:es:1"), action.target)
        }

    @Test
    fun `a reported sentence stays marked, with a wrong explanation its explanations go`() =
        runTest {
            val page = opened()

            reader().reportSentence("es-ES", page.archived.id, 0, AiReportReason.NOTE_WRONG)

            val stored = requireNotNull(archive.text(page.archived.id))
            assertEquals(setOf(0), stored.reportedSentences)
            assertEquals(setOf(ReadingNoteRef(0, 0)), stored.reportedNotes)
            val report = reports.reportList.single()
            assertEquals(AiReportKind.READING_SENTENCE, report.kind)
            assertEquals(7L, report.requestId)
            assertEquals("0", report.targetId)
            val content = Json.parseToJsonElement(report.content).jsonObject
            assertEquals("El camarero habla en el café.", content.getValue("text").jsonPrimitive.content)

            val reopened = requireNotNull(reader().open("es-ES", page.archived.id))
            assertTrue(
                reopened.opened.text
                    .sentence(0)!!
                    .notes
                    .isEmpty(),
            )
        }

    @Test
    fun `reporting the text keeps it and stores the checked answer`() =
        runTest {
            val page = opened()

            reader().reportText(page.archived.id, AiReportReason.TEXT_MISREAD)

            val report = reports.reportList.single()
            assertEquals(AiReportKind.READING_TEXT, report.kind)
            assertEquals(answer, report.content)
            assertEquals(AiReportReason.TEXT_MISREAD, report.reason)
            assertNotNull(archive.text(page.archived.id))
        }
}
