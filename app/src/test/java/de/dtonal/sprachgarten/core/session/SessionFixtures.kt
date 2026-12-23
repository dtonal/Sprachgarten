package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.data.learner.AnswerLogRepository
import de.dtonal.sprachgarten.core.data.learner.EntryHoldRepository
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.NewWordDosageRepository
import de.dtonal.sprachgarten.core.data.learner.SessionRepository
import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.LexiconSource
import de.dtonal.sprachgarten.core.model.NewWordDosage
import de.dtonal.sprachgarten.core.model.SessionRecord
import de.dtonal.sprachgarten.core.model.UnitCard
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.model.UnitSentence
import java.time.Instant

/** A planning day at 10:00 in Berlin (UTC+1 in December). */
internal val NOW: Instant = Instant.parse("2026-12-03T09:00:00Z")

/** Lexicon id with the given frequency rank, e.g. `es-000007`. */
internal fun esId(rank: Int) = "es-%06d".format(rank)

internal fun lexiconEntry(
    id: String,
    rank: Int,
) = LexiconEntry(id = id, kind = EntryKind.WORD, lemma = id, partOfSpeech = null, rank = rank, meanings = listOf("m"))

/**
 * An answer record. By default a repetition answered correctly; [stageBefore] null makes it a first
 * contact.
 */
internal fun answer(
    id: Long,
    result: AnswerResult = AnswerResult.CORRECT,
    entryId: String = esId(id.toInt()),
    stageBefore: Int? = 2,
    answeredAt: Instant = NOW.minusSeconds(3_600),
    sessionId: Long? = 1,
) = AnswerRecord(
    id = id,
    entryId = entryId,
    sessionId = sessionId,
    answeredAt = answeredAt,
    exerciseStage = stageBefore ?: 1,
    sentenceIndex = null,
    input = "x",
    result = result,
    categories = emptySet(),
    responseTimeMillis = 2_000,
    rating = null,
    stageBefore = stageBefore,
    stageAfter = 2,
    stabilityAfter = null,
    rulesVersion = 1,
    occasion = if (stageBefore == null) ExerciseOccasion.NEW_WORD else ExerciseOccasion.DUE,
    contact = if (stageBefore == null) 1 else null,
    listeningMode = null,
)

/** [hits] correct and [misses] wrong evaluable answers, newest first, with ids from [firstId] up. */
internal fun evaluableAnswers(
    hits: Int,
    misses: Int,
    firstId: Long = 1,
): List<AnswerRecord> {
    val results = List(hits) { AnswerResult.CORRECT } + List(misses) { AnswerResult.WRONG }
    return results.mapIndexed { index, result -> answer(firstId + index, result) }.reversed()
}

internal class FakeLexicon(
    private val entries: List<LexiconEntry>,
    private val sources: List<LexiconSource> = emptyList(),
    private val units: List<GrammarUnit> = emptyList(),
    private val forms: Map<String, List<FormCell>> = emptyMap(),
    private val sentences: Map<String, List<UnitSentence>> = emptyMap(),
    private val cards: Map<String, UnitCard> = emptyMap(),
) : LexiconRepository {
    override suspend fun version() = 1

    override suspend fun entriesByRank(
        language: String,
        limit: Int,
        offset: Int,
    ) = entries
        .filter { it.id.startsWith("$language-") && !it.deprecated }
        .sortedWith(compareBy({ it.rank }, { it.id }))
        .drop(offset)
        .take(limit)

    override suspend fun entry(id: String) = entries.find { it.id == id && !it.deprecated }

    override suspend fun entries(ids: Collection<String>) =
        entries.filter { it.id in ids && !it.deprecated }.associateBy { it.id }

    override suspend fun deprecated(ids: Collection<String>) =
        entries.filter { it.id in ids && it.deprecated }.associate { it.id to null }

    override suspend fun sources() = sources

    override suspend fun grammarUnits(language: String) = units.filter { it.language == language }

    override suspend fun deprecatedUnits(ids: Collection<String>) = emptySet<String>()

    override suspend fun unitCard(unitId: String): UnitCard? = cards[unitId]

    override suspend fun unitSentences(unitId: String) = sentences[unitId].orEmpty()

    override suspend fun formTables(entryIds: Collection<String>) = forms.filterKeys { it in entryIds }
}

/** Unit progress in memory; [unlock] stores a unit as unlocked. */
internal class FakeUnitProgress : UnitProgressRepository {
    val stored = mutableMapOf<String, UnitProgress>()

    override suspend fun progress(unitId: String) = stored[unitId]

    override suspend fun allProgress() = stored.values.toList()

    override suspend fun due(now: Instant) = stored.values.filter { it.card.due <= now }

    override suspend fun unlock(progress: UnitProgress) {
        check(progress.unitId !in stored) { "${progress.unitId} is unlocked already." }
        stored[progress.unitId] = progress
    }

    override suspend fun recordAnswers(
        progress: UnitProgress,
        answers: List<AnswerRecord>,
    ): List<AnswerRecord> {
        stored[progress.unitId] = progress
        return answers
    }
}

internal class FakeHolds : EntryHoldRepository {
    val stored = mutableMapOf<String, EntryHold>()

    override suspend fun hold(hold: EntryHold) {
        stored[hold.entryId] = hold
    }

    override suspend fun active(now: Instant) = stored.values.filter { it.isActive(now) }.sortedBy { it.since }

    override suspend fun release(entryId: String) {
        stored.remove(entryId)
    }
}

internal class FakeProgress : LearningProgressRepository {
    val stored = mutableMapOf<String, EntryProgress>()
    val log = mutableListOf<AnswerRecord>()

    override suspend fun progress(entryId: String) = stored[entryId]

    override suspend fun progress(entryIds: Collection<String>) = stored.filterKeys { it in entryIds }

    override suspend fun allProgress() = stored.values.toList()

    override suspend fun due(now: Instant) = stored.values.filter { !it.card.due.isAfter(now) }

    override suspend fun statusCounts() = stored.values.groupingBy { it.status }.eachCount()

    override suspend fun recordAnswer(
        progress: EntryProgress,
        answer: AnswerRecord,
    ): AnswerRecord {
        stored[progress.entryId] = progress
        return answer.copy(id = log.size + 1L).also { log += it }
    }
}

internal class FakeAnswerLog(
    private val progress: FakeProgress,
) : AnswerLogRepository {
    override suspend fun latest(limit: Int) = progress.log.sortedByDescending { it.id }.take(limit)

    override suspend fun since(from: Instant) = progress.log.filter { !it.answeredAt.isBefore(from) }

    override suspend fun forEntry(entryId: String) = progress.log.filter { it.entryId == entryId && it.unitId == null }

    override suspend fun forUnit(unitId: String) = progress.log.filter { it.unitId == unitId }

    override suspend fun forSession(sessionId: Long) = progress.log.filter { it.sessionId == sessionId }
}

internal class FakeSessions : SessionRepository {
    val stored = mutableListOf<SessionRecord>()

    override suspend fun start(session: SessionRecord) = session.copy(id = stored.size + 1L).also { stored += it }

    override suspend fun update(session: SessionRecord) {
        stored[stored.indexOfFirst { it.id == session.id }] = session
    }

    override suspend fun get(id: Long) = stored.find { it.id == id }

    override suspend fun latest() = stored.lastOrNull()

    override suspend fun unfinished() = stored.filter { it.endedAt == null }
}

internal class FakeDosage(
    var value: NewWordDosage? = null,
) : NewWordDosageRepository {
    override suspend fun get() = value

    override suspend fun save(dosage: NewWordDosage) {
        value = dosage
    }
}
