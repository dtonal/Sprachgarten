package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import de.dtonal.sprachgarten.lang.sv.SwedishLanguageModule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class WordOverviewTest {
    private val progress = FakeProgress()
    private val lexicon =
        FakeLexicon(
            listOf(
                lexiconEntry(esId(1), rank = 1).copy(lemma = "hablar", meanings = listOf("sprechen", "reden")),
                lexiconEntry(esId(2), rank = 2).copy(
                    lemma = "casa",
                    partOfSpeech = PartOfSpeech.NOUN,
                    genders = listOf(Gender.FEMININE),
                    meanings = listOf("Haus"),
                ),
                lexiconEntry(
                    esId(3),
                    rank = 3,
                ).copy(kind = EntryKind.PHRASE, lemma = "por favor", meanings = listOf("bitte")),
                lexiconEntry(esId(4), rank = 4).copy(lemma = "árbol", meanings = listOf("Baum")),
                lexiconEntry(esId(5), rank = 5).copy(lemma = "zapato", meanings = listOf("Schuh")),
                lexiconEntry(
                    esId(7),
                    rank = 7,
                ).copy(kind = EntryKind.PHRASE, lemma = "¿qué tal?", meanings = listOf("wie geht's?")),
                lexiconEntry(esId(6), rank = 6).copy(lemma = "viejo", meanings = listOf("alt"), deprecated = true),
                lexiconEntry("sv-000001", rank = 1).copy(lemma = "hus", meanings = listOf("Haus")),
            ),
        )
    private val overview = WordOverview(progress, lexicon)

    @Test
    fun `personal words count and appear only in Spanish after first contact`() =
        runTest {
            val id = "personal:es:test"
            val word = PersonalWord("brillar", PartOfSpeech.VERB, listOf("leuchten"))
            val source = TrainingVocabulary { TrainingWords(mapOf(id to word)) }
            val list = WordOverview(progress, lexicon, source)
            val counts = ProgressOverview(progress, lexicon, source)
            assertEquals(emptyList<LearnedWord>(), list.learnedWords(SpanishLanguageModule))
            store(id, LearningStatus.IN_TRAINING)
            assertEquals("brillar", list.learnedWords(SpanishLanguageModule).single().word)
            assertEquals(1, counts.progress("es").inTraining)
            assertEquals(0, counts.progress("sv").inTraining)
            assertEquals(emptyList<LearnedWord>(), list.learnedWords(SwedishLanguageModule))
        }

    @Test
    fun `nothing learned yet`() =
        runTest {
            assertEquals(emptyList<LearnedWord>(), overview.learnedWords(SpanishLanguageModule))
        }

    @Test
    fun `joins progress and lexicon with display form, main meaning and status`() =
        runTest {
            store(esId(1), LearningStatus.IN_TRAINING)
            store(esId(2), LearningStatus.MASTERED)
            store(esId(3), LearningStatus.IN_TRAINING)

            assertEquals(
                listOf(
                    LearnedWord(esId(2), "la casa", "Haus", LearningStatus.MASTERED),
                    LearnedWord(esId(1), "hablar", "sprechen", LearningStatus.IN_TRAINING),
                    LearnedWord(esId(3), "por favor", "bitte", LearningStatus.IN_TRAINING),
                ),
                overview.learnedWords(SpanishLanguageModule),
            )
        }

    @Test
    fun `sorts by lemma in the locale of the language, not by article`() =
        runTest {
            listOf(5, 7, 2, 4, 1).forEach { store(esId(it), LearningStatus.IN_TRAINING) }

            // "árbol" belongs to the a's, "la casa" to the c's, "¿qué tal?" to the q's.
            assertEquals(
                listOf("árbol", "la casa", "hablar", "¿qué tal?", "zapato"),
                overview.learnedWords(SpanishLanguageModule).map { it.word },
            )
        }

    @Test
    fun `leaves out unknown, ignored, deprecated and missing entries and other languages`() =
        runTest {
            store(esId(1), LearningStatus.MASTERED)
            store(esId(4), LearningStatus.IGNORED)
            store(esId(5), LearningStatus.UNKNOWN)
            store(esId(6), LearningStatus.IN_TRAINING)
            store("es-999999", LearningStatus.IN_TRAINING)
            store("sv-000001", LearningStatus.IN_TRAINING)

            assertEquals(listOf(esId(1)), overview.learnedWords(SpanishLanguageModule).map { it.entryId })
            assertEquals(listOf("sv-000001"), overview.learnedWords(SwedishLanguageModule).map { it.entryId })
        }

    @Test
    fun `lists paused and blocked words with the date a pause ends, also before their first answer`() =
        runTest {
            val holds = FakeHolds()
            val berlin = ZoneId.of("Europe/Berlin")
            val list = WordOverview(progress, lexicon, holds = holds, clock = Clock.fixed(NOW, berlin))
            store(esId(1), LearningStatus.IN_TRAINING)
            store(esId(2), LearningStatus.MASTERED)
            val end = Instant.parse("2026-12-10T03:00:00Z")
            holds.hold(EntryHold(esId(2), HoldKind.PAUSED, NOW, end))
            holds.hold(EntryHold(esId(5), HoldKind.BLOCKED, NOW, null))
            // An ended pause no longer counts.
            holds.hold(EntryHold(esId(4), HoldKind.PAUSED, NOW.minusSeconds(120), NOW.minusSeconds(60)))

            assertEquals(
                listOf(
                    LearnedWord(
                        esId(2),
                        "la casa",
                        "Haus",
                        LearningStatus.MASTERED,
                        HoldKind.PAUSED,
                        LocalDate.of(2026, 12, 10),
                    ),
                    LearnedWord(esId(1), "hablar", "sprechen", LearningStatus.IN_TRAINING),
                    LearnedWord(esId(5), "zapato", "Schuh", LearningStatus.UNKNOWN, HoldKind.BLOCKED),
                ),
                list.learnedWords(SpanishLanguageModule),
            )
        }

    @Test
    fun `does not change the learning progress`() =
        runTest {
            store(esId(1), LearningStatus.IN_TRAINING)
            store(esId(2), LearningStatus.MASTERED)
            val before = progress.stored.toMap()

            overview.learnedWords(SpanishLanguageModule)

            assertEquals(before, progress.stored)
            assertEquals(emptyList<Any>(), progress.log)
        }

    private fun store(
        entryId: String,
        status: LearningStatus,
    ) {
        progress.stored[entryId] = EntryProgress(entryId, stage = 2, status = status, card = FsrsCard.new(NOW))
    }
}
