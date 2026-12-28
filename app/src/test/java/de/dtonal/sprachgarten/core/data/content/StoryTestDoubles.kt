package de.dtonal.sprachgarten.core.data.content

import android.net.Uri
import de.dtonal.sprachgarten.core.ai.AiImage
import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiRequestQuota
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.ai.InMemoryApiKeyStore
import de.dtonal.sprachgarten.core.ai.InMemoryQuotaStore
import de.dtonal.sprachgarten.core.ai.MutableClock
import de.dtonal.sprachgarten.core.data.learner.AiReport
import de.dtonal.sprachgarten.core.data.learner.AiRequestLogRepository
import de.dtonal.sprachgarten.core.data.learner.AiRequestRecord
import de.dtonal.sprachgarten.core.data.learner.PhotoLessonAnswer
import de.dtonal.sprachgarten.core.data.learner.PhotoLessonLogRepository
import de.dtonal.sprachgarten.core.data.learner.PhotoLessonTake
import de.dtonal.sprachgarten.core.data.learner.ReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.StoryQuestionAnswer
import de.dtonal.sprachgarten.core.data.learner.StoryReading
import de.dtonal.sprachgarten.core.data.learner.StoryWordTap
import de.dtonal.sprachgarten.core.data.learner.TextReading
import de.dtonal.sprachgarten.core.data.learner.TextReadingAction
import de.dtonal.sprachgarten.core.data.learner.TextReadingLogRepository
import de.dtonal.sprachgarten.core.data.learner.TextReadingTap
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.data.photo.CameraTarget
import de.dtonal.sprachgarten.core.data.photo.PendingPhoto
import de.dtonal.sprachgarten.core.data.photo.PhotoStore
import de.dtonal.sprachgarten.core.data.photo.PixelSize
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.CheckedStory
import de.dtonal.sprachgarten.core.learner.ReadingRules
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingTakeovers
import de.dtonal.sprachgarten.core.learner.WishFinding
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.session.StoryRules
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import java.io.File
import java.time.Instant

/** Story archive in memory, read last first. */
internal class InMemoryStoryArchive(
    private val size: Int = 20,
) : StoryArchiveRepository {
    val stored = mutableListOf<ArchivedStory>()

    override suspend fun latest(language: String) =
        stored.filter { it.language == language }.sortedByDescending { it.readAt }

    override suspend fun story(id: String) = stored.find { it.id == id }

    override suspend fun add(
        language: String,
        story: CheckedStory,
        targetWords: Set<String>,
        requestId: Long,
        now: Instant,
    ): ArchivedStory {
        val archived = ArchivedStory("story-${stored.size + 1}", language, story, targetWords, requestId, now, now)
        stored += archived
        latest(language).drop(size).forEach { old -> stored.removeAll { it.id == old.id } }
        return archived
    }

    override suspend fun markRead(
        id: String,
        now: Instant,
    ) {
        val index = stored.indexOfFirst { it.id == id }
        if (index >= 0) stored[index] = stored[index].copy(readAt = now)
    }

    override suspend fun delete(id: String) {
        stored.removeAll { it.id == id }
    }
}

/** Photo lesson archive in memory, opened last first; a lesson never opened counts from its creation. */
internal class InMemoryPhotoLessonArchive(
    private val size: Int = 20,
) : PhotoLessonArchiveRepository {
    val stored = mutableListOf<ArchivedPhotoLesson>()

    override suspend fun latest(language: String) =
        stored.filter { it.language == language }.sortedByDescending { it.openedAt ?: it.createdAt }

    override suspend fun lesson(id: String) = stored.find { it.id == id }

    override suspend fun add(
        language: String,
        scene: String,
        answer: String,
        requestId: Long,
        now: Instant,
    ): ArchivedPhotoLesson {
        val lesson =
            ArchivedPhotoLesson(
                "photo-${stored.size + 1}",
                language,
                scene,
                answer,
                emptyMap(),
                emptySet(),
                requestId,
                now,
                null,
            )
        stored += lesson
        latest(language).drop(size).forEach { old -> stored.removeAll { it.id == old.id } }
        return lesson
    }

    override suspend fun markOpened(
        id: String,
        now: Instant,
    ) = update(id) { it.copy(openedAt = now) }

    override suspend fun updateSelection(
        id: String,
        choices: Map<Int, String>,
        excluded: Set<Int>,
    ) = update(id) { it.copy(choices = choices, excluded = excluded) }

    override suspend fun markOwnWord(
        id: String,
        number: Int,
        entryId: String,
    ) = update(id) { it.copy(choices = it.choices + (number to entryId), ownWords = it.ownWords + number) }

    override suspend fun markReserved(
        id: String,
        numbers: Set<Int>,
    ) = update(id) { it.copy(reserved = it.reserved + numbers) }

    override suspend fun markWordReported(
        id: String,
        number: Int,
    ) = update(id) { it.copy(reportedWords = it.reportedWords + number) }

    override suspend fun markSentenceReported(
        id: String,
        number: Int,
    ) = update(id) { it.copy(reportedSentences = it.reportedSentences + number) }

    override suspend fun delete(id: String) {
        stored.removeAll { it.id == id }
    }

    private fun update(
        id: String,
        change: (ArchivedPhotoLesson) -> ArchivedPhotoLesson,
    ) {
        val index = stored.indexOfFirst { it.id == id }
        if (index >= 0) stored[index] = change(stored[index])
    }
}

/** Reading data, unlocking and reports in memory. */
internal class InMemoryPhotoLessonLog : PhotoLessonLogRepository {
    val stored = mutableListOf<PhotoLessonTake>()
    val given = mutableListOf<PhotoLessonAnswer>()

    override suspend fun recordTake(take: PhotoLessonTake) = take.copy(id = stored.size + 1L).also { stored += it }

    override suspend fun recordAnswer(answer: PhotoLessonAnswer) {
        given += answer
    }

    override suspend fun takes() = stored.toList()

    override suspend fun latestTake(lessonId: String) = stored.lastOrNull { it.lessonId == lessonId }

    override suspend fun answers(lessonId: String) = given.filter { it.lessonId == lessonId }
}

/** Reservations and collection list in memory; [reserved] is shared with the training words of a test. */
internal class FakePhotoWordLists(
    val reserved: MutableList<String> = mutableListOf(),
) : PhotoWordLists {
    val collected = mutableListOf<WishFinding>()
    val links = mutableListOf<Triple<String, PartOfSpeech, String>>()

    override suspend fun reserved() = reserved.toList()

    override suspend fun reserve(entryId: String) {
        if (entryId !in reserved) reserved += entryId
    }

    override suspend fun collect(finding: WishFinding) {
        collected += finding
    }

    val withdrawn = mutableListOf<Pair<String, PartOfSpeech>>()

    override suspend fun cancelReservation(entryId: String) {
        reserved -= entryId
    }

    override suspend fun withdraw(
        language: String,
        lemma: String,
        partOfSpeech: PartOfSpeech,
    ) {
        withdrawn += lemma to partOfSpeech
    }

    override suspend fun linkOwnWord(
        language: String,
        lemma: String,
        partOfSpeech: PartOfSpeech,
        personalId: String,
    ) {
        links += Triple(lemma, partOfSpeech, personalId)
    }
}

internal class InMemoryReadingLog : ReadingLogRepository {
    val unlocked = mutableMapOf<String, Instant>()
    val stored = mutableListOf<StoryReading>()
    val tapList = mutableListOf<StoryWordTap>()
    val answerList = mutableListOf<StoryQuestionAnswer>()
    val reportList = mutableListOf<AiReport>()

    override suspend fun unlockedAt(language: String) = unlocked[language]

    override suspend fun unlock(
        language: String,
        at: Instant,
    ) {
        unlocked.putIfAbsent(language, at)
    }

    override suspend fun openReading(reading: StoryReading) = reading.copy(id = stored.size + 1L).also { stored += it }

    override suspend fun updateReading(reading: StoryReading) {
        stored[stored.indexOfFirst { it.id == reading.id }] = reading
    }

    override suspend fun recordTap(tap: StoryWordTap) {
        tapList += tap
    }

    override suspend fun recordAnswer(answer: StoryQuestionAnswer) {
        answerList += answer
    }

    override suspend fun report(report: AiReport) = report.copy(id = reportList.size + 1L).also { reportList += it }

    override suspend fun readings() = stored.toList()

    override suspend fun taps(readingId: Long) = tapList.filter { it.readingId == readingId }

    override suspend fun answers(readingId: Long) = answerList.filter { it.readingId == readingId }

    override suspend fun reports() = reportList.toList()
}

/** Request log in memory. */
internal class InMemoryAiRequestLog : AiRequestLogRepository {
    val records = mutableListOf<AiRequestRecord>()

    override suspend fun record(request: AiRequestRecord) = request.copy(id = records.size + 1L).also { records += it }

    override suspend fun since(from: Instant) = records.filter { !it.requestedAt.isBefore(from) }
}

/**
 * A [StoryService] on the small lexicon of [AiEs] with fakes behind it: 22 known entries, five of
 * them on stage 2, the units for simple sentences unlocked and reading unlocked from 20 words.
 */
internal class StoryFixture(
    now: Instant = Instant.parse("2026-12-22T09:00:00Z"),
) {
    val clock = MutableClock(now)
    val archive = InMemoryStoryArchive()
    val requestLog = InMemoryAiRequestLog()
    val readingLog = InMemoryReadingLog()
    val keyStore = InMemoryApiKeyStore("sk-test")
    var online = true
    var client = FakeAiClient()
    private val progress = FakeProgress()
    private val units = FakeUnitProgress()

    init {
        val stage2 = setOf(AiEs.hablar.id, AiEs.casa.id, AiEs.rojo.id, AiEs.sol.id, AiEs.pequeno.id)
        AiEs.known.forEach {
            progress.stored[it] =
                EntryProgress(it, if (it in stage2) 2 else 1, LearningStatus.IN_TRAINING, FsrsCard.new(now))
        }
        AiEs.unlocked.forEach {
            units.stored[it] = UnitProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now), now)
        }
    }

    fun service(rules: StoryRules = StoryRules(storyMinKnownWords = 20)) =
        StoryService(
            ai =
                AiService(
                    client,
                    keyStore,
                    AiRequestQuota(InMemoryQuotaStore(), clock, SessionRules.DEFAULT.dayStartHour, AiLimits()),
                    Dispatchers.Unconfined,
                ),
            network = { online },
            prompts = AiPrompts { path -> File("src/main/assets/$path").takeIf { it.isFile }?.readText() },
            lexicon = FakeLexicon(entries = AiEs.entries, units = AiEs.catalog, forms = AiEs.tables),
            vocabulary = { TrainingWords() },
            entryProgress = progress,
            unitProgress = units,
            archive = archive,
            requestLog = requestLog,
            readingLog = readingLog,
            languages = LanguageModules(setOf(SpanishLanguageModule)),
            sessionRules = SessionRules.DEFAULT,
            scheduler = FsrsScheduler(),
            rules = rules,
            clock = clock,
        )
}

/** Reading text archive in memory, opened last first; a text never opened counts from its creation. */
internal class InMemoryReadingTextArchive(
    private val size: Int = ReadingRules.DEFAULT.readingArchiveSize,
) : ReadingTextArchiveRepository {
    val stored = mutableListOf<ArchivedReadingText>()

    override suspend fun latest(language: String) =
        stored.filter { it.language == language }.sortedByDescending { it.openedAt ?: it.createdAt }

    override suspend fun text(id: String) = stored.find { it.id == id }

    override suspend fun add(
        language: String,
        title: String,
        source: ReadingSource,
        answer: String,
        requestId: Long,
        now: Instant,
    ): ArchivedReadingText {
        val text =
            ArchivedReadingText("reading-${stored.size + 1}", language, title, source, answer, requestId, now, null)
        stored += text
        latest(language).drop(size).forEach { old -> stored.removeAll { it.id == old.id } }
        return text
    }

    override suspend fun markOpened(
        id: String,
        now: Instant,
    ) = update(id) { it.copy(openedAt = now) }

    override suspend fun updateTakeovers(
        id: String,
        takeovers: ReadingTakeovers,
    ) = update(id) { it.copy(reserved = takeovers.reserved, collected = takeovers.collected) }

    override suspend fun markOwnWord(
        id: String,
        form: String,
        entryId: String,
    ) = update(id) { it.copy(ownWords = it.ownWords + (form to entryId)) }

    override suspend fun markSentenceReported(
        id: String,
        number: Int,
    ) = update(id) { it.copy(reportedSentences = it.reportedSentences + number) }

    override suspend fun markNoteReported(
        id: String,
        note: ReadingNoteRef,
    ) = update(id) { it.copy(reportedNotes = it.reportedNotes + note) }

    override suspend fun delete(id: String) {
        stored.removeAll { it.id == id }
    }

    private fun update(
        id: String,
        change: (ArchivedReadingText) -> ArchivedReadingText,
    ) {
        val index = stored.indexOfFirst { it.id == id }
        if (index >= 0) stored[index] = change(stored[index])
    }
}

/** Photos of reading texts in memory: the edge they were prepared with and which ones were deleted. */
internal class FakeReadingPhotoStore : PhotoStore {
    val edges = mutableListOf<Int>()
    val targets = mutableListOf<CameraTarget?>()
    private val deletedPhotos = mutableListOf<PendingPhoto>()

    fun deleted(photo: PendingPhoto) = photo in deletedPhotos

    override suspend fun newCameraTarget(): CameraTarget = error("not used")

    override suspend fun prepare(
        source: Uri,
        target: CameraTarget?,
        maxEdgePx: Int,
    ): PendingPhoto {
        edges += maxEdgePx
        targets += target
        return PendingPhoto(File("prepared-${edges.size}.jpg"), AiImage(byteArrayOf(9)), PixelSize(2, 1))
    }

    override suspend fun delete(photo: PendingPhoto) {
        deletedPhotos += photo
    }

    override suspend fun discard(target: CameraTarget) = Unit

    override suspend fun clear() = Unit
}

/** Reading data of reading texts in memory (doc-15 T9.2). */
internal class InMemoryTextReadingLog : TextReadingLogRepository {
    val stored = mutableListOf<TextReading>()
    val tapList = mutableListOf<TextReadingTap>()
    val actionList = mutableListOf<TextReadingAction>()

    override suspend fun openReading(reading: TextReading) = reading.copy(id = stored.size + 1L).also { stored += it }

    override suspend fun updateReading(reading: TextReading) {
        stored[stored.indexOfFirst { it.id == reading.id }] = reading
    }

    override suspend fun recordTap(tap: TextReadingTap) {
        tapList += tap
    }

    override suspend fun recordAction(action: TextReadingAction) {
        actionList += action
    }

    override suspend fun readings() = stored.toList()

    override suspend fun taps(readingId: Long) = tapList.filter { it.readingId == readingId }

    override suspend fun actions(readingTextId: String) = actionList.filter { it.readingTextId == readingTextId }
}
