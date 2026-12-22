package de.dtonal.sprachgarten.core.data.content

import de.dtonal.sprachgarten.core.learner.CheckedStory
import de.dtonal.sprachgarten.core.learner.GlossaryEntry
import de.dtonal.sprachgarten.core.learner.StoryQuestion
import de.dtonal.sprachgarten.core.learner.StorySentence
import de.dtonal.sprachgarten.core.session.StoryRules
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/**
 * A story of the archive of "Lesen" (doc-12 I3.5).
 *
 * @property id stable id of the content, logged with reading data and reports (I11)
 * @property targetWords ids of the target words the request asked for (I3.2)
 * @property requestId the request it comes from (I11.3)
 * @property readAt when it was shown last
 */
data class ArchivedStory(
    val id: String,
    val language: String,
    val story: CheckedStory,
    val targetWords: Set<String>,
    val requestId: Long,
    val createdAt: Instant,
    val readAt: Instant,
)

/** The archive of stories in the content database (doc-12 I3.5, I12). */
interface StoryArchiveRepository {
    /** Stories of a language (`es`), read last first. */
    suspend fun latest(language: String): List<ArchivedStory>

    suspend fun story(id: String): ArchivedStory?

    /**
     * Stores a story that is shown now and keeps only the latest `storyArchiveSize` stories of its
     * language; returns it with its new id.
     */
    suspend fun add(
        language: String,
        story: CheckedStory,
        targetWords: Set<String>,
        requestId: Long,
        now: Instant,
    ): ArchivedStory

    /** The story is shown again; it moves to the top of the archive. */
    suspend fun markRead(
        id: String,
        now: Instant,
    )

    /** Removes a story, e.g. after it was reported (I8.3). */
    suspend fun delete(id: String)
}

internal class RoomStoryArchiveRepository
    @Inject
    constructor(
        database: ContentDatabase,
        private val rules: StoryRules,
    ) : StoryArchiveRepository {
        private val dao = database.stories()

        override suspend fun latest(language: String): List<ArchivedStory> = dao.latest(language).map { it.toModel() }

        override suspend fun story(id: String): ArchivedStory? = dao.byId(id)?.toModel()

        override suspend fun add(
            language: String,
            story: CheckedStory,
            targetWords: Set<String>,
            requestId: Long,
            now: Instant,
        ): ArchivedStory {
            val id = UUID.randomUUID().toString()
            val archived = ArchivedStory(id, language, story, targetWords, requestId, now, now)
            dao.insert(
                StoryRow(
                    id = archived.id,
                    language = language,
                    title = story.title,
                    content = StoryJson.encode(story),
                    targetWords = targetWords.sorted().toJson(),
                    requestId = requestId,
                    createdAt = now.toEpochMilli(),
                    readAt = now.toEpochMilli(),
                ),
            )
            dao.trim(language, rules.storyArchiveSize)
            return archived
        }

        override suspend fun markRead(
            id: String,
            now: Instant,
        ) = dao.markRead(id, now.toEpochMilli())

        override suspend fun delete(id: String) = dao.delete(id)

        private fun StoryRow.toModel() =
            ArchivedStory(
                id = id,
                language = language,
                story = StoryJson.decode(content),
                targetWords = targetWords.jsonStrings().toSet(),
                requestId = requestId,
                createdAt = Instant.ofEpochMilli(createdAt),
                readAt = Instant.ofEpochMilli(readAt),
            )
    }

/**
 * A checked story as JSON in the format of doc-12 I6, plus the target words it uses. The archive
 * stores it so, and a report keeps it as its full content (I11.1).
 */
object StoryJson {
    fun encode(story: CheckedStory): String =
        buildJsonObject {
            put("formatVersion", 1)
            put("title", story.title)
            put(
                "sentences",
                buildJsonArray {
                    story.sentences.forEach {
                        add(
                            buildJsonObject {
                                put("text", it.text)
                                put("translation", it.translation)
                            },
                        )
                    }
                },
            )
            put("units", strings(story.units.sorted()))
            put("names", strings(story.names))
            put(
                "glossary",
                buildJsonArray {
                    story.glossary.forEach {
                        add(
                            buildJsonObject {
                                put("form", it.form)
                                put("lemma", it.lemma)
                                put("meaning", it.meaning)
                            },
                        )
                    }
                },
            )
            put(
                "questions",
                buildJsonArray {
                    story.questions.forEach {
                        add(
                            buildJsonObject {
                                put("question", it.question)
                                put("options", strings(it.options))
                                put("correct", it.correct)
                            },
                        )
                    }
                },
            )
            put("targetWordsUsed", strings(story.targetWordsUsed.sorted()))
        }.toString()

    fun decode(json: String): CheckedStory {
        val root = Json.parseToJsonElement(json).jsonObject
        return CheckedStory(
            title = root.text("title"),
            sentences = root.objects("sentences").map { StorySentence(it.text("text"), it.text("translation")) },
            units = root.texts("units").toSet(),
            names = root.texts("names"),
            glossary =
                root
                    .objects(
                        "glossary",
                    ).map { GlossaryEntry(it.text("form"), it.text("lemma"), it.text("meaning")) },
            questions =
                root.objects("questions").map {
                    StoryQuestion(it.text("question"), it.texts("options"), it.getValue("correct").jsonPrimitive.int)
                },
            targetWordsUsed = root.texts("targetWordsUsed").toSet(),
        )
    }

    private fun strings(values: List<String>) = JsonArray(values.map(::JsonPrimitive))

    private fun JsonObject.text(name: String) = getValue(name).jsonPrimitive.content

    private fun JsonObject.texts(name: String) = getValue(name).jsonArray.map { it.jsonPrimitive.content }

    private fun JsonObject.objects(name: String) = getValue(name).jsonArray.map { it.jsonObject }
}
