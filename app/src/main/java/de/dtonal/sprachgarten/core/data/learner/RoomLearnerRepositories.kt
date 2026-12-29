package de.dtonal.sprachgarten.core.data.learner

import androidx.room.withTransaction
import de.dtonal.sprachgarten.core.data.DataDispatcher
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.NewWordDosage
import de.dtonal.sprachgarten.core.model.SessionRecord
import de.dtonal.sprachgarten.core.model.UnitProgress
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.time.Instant
import javax.inject.Inject

/** Lists that grow with every learned word are mapped on [dispatcher], not in the caller's context (SG-154). */
internal class RoomLearningProgressRepository
    @Inject
    constructor(
        private val database: LearnerDatabase,
        @param:DataDispatcher private val dispatcher: CoroutineDispatcher,
    ) : LearningProgressRepository {
        private val progressDao = database.entryProgressDao()
        private val answerLogDao = database.answerLogDao()

        override suspend fun progress(entryId: String): EntryProgress? = progressDao.get(entryId)?.toModel()

        override suspend fun progress(entryIds: Collection<String>): Map<String, EntryProgress> =
            withContext(dispatcher) {
                entryIds
                    .distinct()
                    // SQLite allows a limited number of bound parameters per statement.
                    .chunked(MAX_IDS_PER_QUERY)
                    .flatMap { progressDao.getAll(it) }
                    .associate { it.entryId to it.toModel() }
            }

        override suspend fun allProgress(): List<EntryProgress> =
            withContext(dispatcher) { progressDao.getAll().map { it.toModel() } }

        override suspend fun due(now: Instant): List<EntryProgress> =
            withContext(dispatcher) { progressDao.due(now).map { it.toModel() } }

        override suspend fun statusCounts(): Map<LearningStatus, Int> =
            progressDao.countByStatus().associate { it.status to it.count }

        override suspend fun recordAnswer(
            progress: EntryProgress,
            answer: AnswerRecord,
        ): AnswerRecord {
            require(answer.unitId == null) { "Answers to unit ${answer.unitId} are recorded with its progress." }
            require(answer.entryId == progress.entryId) {
                "Answer for ${answer.entryId} does not match progress of ${progress.entryId}."
            }
            require(progress.status != LearningStatus.UNKNOWN) { "An entry with progress is never UNKNOWN (doc-4 R5)." }
            require(answer.id == 0L) { "Answer ${answer.id} is already stored." }
            return database.withTransaction {
                progressDao.upsert(progress.toEntity())
                if (answer.stageBefore == null) database.reservations().cancel(answer.entryId)
                answer.copy(id = answerLogDao.insert(answer.toEntity()))
            }
        }

        private companion object {
            const val MAX_IDS_PER_QUERY = 500
        }
    }

internal class RoomUnitProgressRepository
    @Inject
    constructor(
        private val database: LearnerDatabase,
    ) : UnitProgressRepository {
        private val progressDao = database.unitProgressDao()
        private val answerLogDao = database.answerLogDao()

        override suspend fun progress(unitId: String): UnitProgress? = progressDao.get(unitId)?.toModel()

        override suspend fun allProgress(): List<UnitProgress> = progressDao.getAll().map { it.toModel() }

        override suspend fun due(now: Instant): List<UnitProgress> = progressDao.due(now).map { it.toModel() }

        override suspend fun unlock(progress: UnitProgress) {
            requireKnown(progress)
            database.withTransaction {
                check(progressDao.get(progress.unitId) == null) { "Unit ${progress.unitId} is already unlocked." }
                progressDao.upsert(progress.toEntity())
            }
        }

        override suspend fun recordAnswers(
            progress: UnitProgress,
            answers: List<AnswerRecord>,
        ): List<AnswerRecord> {
            requireKnown(progress)
            require(answers.isNotEmpty()) { "No answer to record for unit ${progress.unitId}." }
            answers.forEach { answer ->
                require(answer.unitId == progress.unitId) {
                    "Answer for unit ${answer.unitId} does not match progress of ${progress.unitId}."
                }
                require(answer.id == 0L) { "Answer ${answer.id} is already stored." }
            }
            return database.withTransaction {
                progressDao.upsert(progress.toEntity())
                answers.map { it.copy(id = answerLogDao.insert(it.toEntity())) }
            }
        }

        private fun requireKnown(progress: UnitProgress) =
            require(progress.status != LearningStatus.UNKNOWN) { "A unit with progress is never UNKNOWN (doc-11 G8)." }
    }

internal class RoomAnswerLogRepository
    @Inject
    constructor(
        database: LearnerDatabase,
    ) : AnswerLogRepository {
        private val dao = database.answerLogDao()

        override suspend fun latest(limit: Int): List<AnswerRecord> = dao.latest(limit).map { it.toModel() }

        override suspend fun since(from: Instant): List<AnswerRecord> = dao.since(from).map { it.toModel() }

        override suspend fun history(entryId: String): List<WordAnswer> =
            dao.history(entryId).map { WordAnswer(it.answer.toModel(), it.retracted) }

        override suspend fun forEntry(entryId: String): List<AnswerRecord> = dao.forEntry(entryId).map { it.toModel() }

        override suspend fun forUnit(unitId: String): List<AnswerRecord> = dao.forUnit(unitId).map { it.toModel() }

        override suspend fun forSession(sessionId: Long): List<AnswerRecord> =
            dao.forSession(sessionId).map { it.toModel() }
    }

internal class RoomSessionRepository
    @Inject
    constructor(
        database: LearnerDatabase,
    ) : SessionRepository {
        private val dao = database.sessionDao()

        override suspend fun start(session: SessionRecord): SessionRecord {
            require(session.id == 0L) { "Session ${session.id} is already stored." }
            return session.copy(id = dao.insert(session.toEntity()))
        }

        override suspend fun update(session: SessionRecord) {
            check(dao.update(session.toEntity()) == 1) { "Session ${session.id} is not stored." }
        }

        override suspend fun get(id: Long): SessionRecord? = dao.get(id)?.toModel()

        override suspend fun latest(): SessionRecord? = dao.latest()?.toModel()

        override suspend fun unfinished(): List<SessionRecord> = dao.unfinished().map { it.toModel() }
    }

internal class RoomNewWordDosageRepository
    @Inject
    constructor(
        database: LearnerDatabase,
    ) : NewWordDosageRepository {
        private val dao = database.newWordDosageDao()

        override suspend fun get(): NewWordDosage? = dao.get()?.toModel()

        override suspend fun save(dosage: NewWordDosage) = dao.upsert(dosage.toEntity())
    }
