package de.dtonal.sprachgarten.core.ai

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Reads a text file the app ships as an asset, e.g. `ai/v1/gap-sentences.md`. */
fun interface AiAssets {
    /** The file at [path] below the asset folder, or null if there is none. */
    fun read(path: String): String?
}

/**
 * A target of a gap sentence request with the data doc-12 I5 allows to send. Only Spanish (or the
 * language learned) and German from lexicon and catalog; no stages, FSRS data or answers.
 */
sealed interface GapTargetInput {
    val id: String

    /** Sentences the target has already, from lexicon and sentence pool, so none is repeated. */
    val existingSentences: List<String>

    /** A lexicon entry: id, lemma, part of speech, gender and German main meaning. */
    data class Entry(
        override val id: String,
        val lemma: String,
        val partOfSpeech: String?,
        val genders: List<String>,
        val meaning: String,
        override val existingSentences: List<String> = emptyList(),
    ) : GapTargetInput

    /**
     * A grammar unit: id, name, short rule of its card and the forms of known words in its cells.
     *
     * @property contrast the unit is on the contrast ladder and its sentences need a contrast form
     * @property forms per known word its lemma and its forms in the cells of the unit; for a contrast
     *   unit the forms of the words it contrasts
     */
    data class Unit(
        override val id: String,
        val name: String,
        val rule: String?,
        val contrast: Boolean,
        val forms: List<WordForms>,
        override val existingSentences: List<String> = emptyList(),
    ) : GapTargetInput
}

/** Forms of one known word, by lemma. */
data class WordForms(
    val lemma: String,
    val forms: List<String>,
)

/** An unlocked unit; [rule] only for units of the class "Hinweis" (doc-12 I5, doc-11 G12.2). */
data class UnlockedUnitInput(
    val id: String,
    val name: String,
    val rule: String? = null,
)

/**
 * Everything one gap sentence request sends (doc-12 I5).
 *
 * @property languageTag BCP 47 tag of the language learned, e.g. `es-ES`
 * @property knownWords lemmas of known entries, at most `aiMaxVocabularyWords`, the targets included
 */
data class GapSentenceInput(
    val languageTag: String,
    val sentencesPerTarget: Int,
    val targets: List<GapTargetInput>,
    val knownWords: List<String>,
    val unlockedUnits: List<UnlockedUnitInput>,
)

/**
 * Everything one story request sends (doc-12 I3.2, I5).
 *
 * @property languageTag BCP 47 tag of the language learned, e.g. `es-ES`
 * @property sentences allowed number of sentences, shorter below `storyFullMinKnownWords` (I3.2)
 * @property questions allowed number of comprehension questions (I3.4)
 * @property minTargetWords how many of the target words must occur (I7.5)
 * @property targetWords the target words (I3.2), with the data of a word target (I5)
 * @property knownWords lemmas of known entries, at most `aiMaxVocabularyWords`, the targets included
 * @property recentTitles titles of the latest stories, so the topic changes (I3.2)
 */
data class StoryInput(
    val languageTag: String,
    val sentences: IntRange,
    val questions: IntRange,
    val minTargetWords: Int,
    val maxUnknownWords: Int,
    val targetWords: List<GapTargetInput.Entry>,
    val knownWords: List<String>,
    val unlockedUnits: List<UnlockedUnitInput>,
    val recentTitles: List<String>,
)

/**
 * Everything one request of the input aid for own words sends (doc-3 E20): the lemma and, if the
 * user leaves them in the preview, the part of speech and one German meaning. Nothing else.
 *
 * @property partOfSpeech e.g. `noun`, or `phrase` for a fixed phrase
 */
data class WordSuggestionInput(
    val languageTag: String,
    val lemma: String,
    val partOfSpeech: String?,
    val meaning: String?,
    val fromGerman: Boolean = false,
)

/**
 * Everything one photo lesson request sends besides the photo (doc-13 P2.1): the limits of the answer,
 * the known lemmas and the unlocked units. No stages, FSRS data, answers, wishes or names.
 *
 * @property knownWords lemmas of known entries, at most `aiMaxVocabularyWords`; own words only as lemma
 */
data class PhotoLessonInput(
    val languageTag: String,
    val maxWords: Int,
    val maxTexts: Int,
    val maxSentences: Int,
    val knownWords: List<String>,
    val unlockedUnits: List<UnlockedUnitInput>,
)

/**
 * What a reading text sends besides the instructions (doc-15 T2.1): a prepared image of a photo or
 * screenshot, or pasted or shared text after the replacement of doc-15 T6.2.
 */
sealed interface TextReadingContent {
    /** A photo or screenshot, prepared without metadata (doc-13 P9.1, doc-15 T2.1). */
    class Image(
        val image: AiImage,
    ) : TextReadingContent

    /** Pasted or shared text; no image goes to the service. */
    data class Text(
        val text: String,
    ) : TextReadingContent {
        init {
            require(text.isNotBlank()) { "A text to read must not be blank." }
        }
    }
}

/**
 * Everything one reading text request sends besides image or text (doc-15 T2.1): the limits of the
 * answer (T2.3) and the unlocked units, so the explanations pick up forms Person A has not learned
 * yet. No known words, stages, FSRS data, answers, wishes or names.
 *
 * @property maxOutputTokens upper bound of the answer (`readingMaxOutputTokens`)
 */
data class TextReadingInput(
    val languageTag: String,
    val maxSentences: Int,
    val maxNotesPerSentence: Int,
    val maxNoteChars: Int,
    val maxGlossaryWords: Int,
    val maxOutputTokens: Int,
    val unlockedUnits: List<UnlockedUnitInput>,
)

/**
 * The working instructions and the answer schema for AI content (doc-12 I5, I6), versioned as assets
 * under `ai/v<aiPromptVersion>/`. The instructions are language independent; the notes of a language
 * come from `gap-sentences.<language>.md` next to them, so the core knows no language (doc-2
 * section 7). Raise [PROMPT_VERSION] with every change of the texts and put them in a new folder,
 * so the request log (doc-12 I11.3) tells the versions apart.
 */
class AiPrompts(
    private val assets: AiAssets,
) {
    /** Builds the request for gap sentences; fails if an asset of this version is missing. */
    fun gapSentences(input: GapSentenceInput): AiRequest {
        val language = input.languageTag.substringBefore('-')
        val instructions =
            listOfNotNull(require("gap-sentences.md"), assets.read(path("gap-sentences.$language.md")))
                .joinToString("\n\n") { it.trim() }
        return AiRequest(
            kind = AiRequestKind.GAP_SENTENCES,
            instructions = instructions,
            input = inputJson(input).toString(),
            jsonSchema = require("gap-sentences.schema.json"),
        )
    }

    /** Builds the request for a mini story (doc-12 I3); fails if an asset of this version is missing. */
    fun story(input: StoryInput): AiRequest {
        val language = input.languageTag.substringBefore('-')
        val instructions =
            listOfNotNull(require("story.md"), assets.read(path("story.$language.md")))
                .joinToString("\n\n") { it.trim() }
        return AiRequest(
            kind = AiRequestKind.STORY,
            instructions = instructions,
            input = storyJson(input).toString(),
            jsonSchema = require("story.schema.json"),
        )
    }

    /** Builds the request of the input aid for own words (SG-86); fails if an asset is missing. */
    fun wordSuggestion(input: WordSuggestionInput): AiRequest {
        val language = input.languageTag.substringBefore('-')
        val instructions =
            listOfNotNull(
                require(if (input.fromGerman) "translate.md" else "word-suggestion.md"),
                assets.read(path("word-suggestion.$language.md")),
            ).joinToString("\n\n") { it.trim() }
        return AiRequest(
            kind = AiRequestKind.WORD_SUGGESTION,
            instructions = instructions,
            input =
                buildJsonObject {
                    put("language", input.languageTag)
                    put(if (input.fromGerman) "german" else "lemma", input.lemma)
                    input.partOfSpeech?.let { put("partOfSpeech", it) }
                    input.meaning?.let { put("meaning", it) }
                }.toString(),
            jsonSchema = require(if (input.fromGerman) "translate.schema.json" else "word-suggestion.schema.json"),
            maxOutputTokens = WORD_SUGGESTION_MAX_OUTPUT_TOKENS,
        )
    }

    /**
     * Builds the request for a photo lesson (doc-13 P2) with the prepared [image]; fails if an asset
     * of this version is missing.
     */
    fun photoLesson(
        input: PhotoLessonInput,
        image: AiImage,
    ): AiRequest {
        val language = input.languageTag.substringBefore('-')
        val instructions =
            listOfNotNull(require("photo-lesson.md"), assets.read(path("photo-lesson.$language.md")))
                .joinToString("\n\n") { it.trim() }
        return AiRequest(
            kind = AiRequestKind.PHOTO_LESSON,
            instructions = instructions,
            input =
                buildJsonObject {
                    put("language", input.languageTag)
                    put("maxWords", input.maxWords)
                    put("maxTexts", input.maxTexts)
                    put("maxSentences", input.maxSentences)
                    put("knownWords", strings(input.knownWords))
                    put("unlockedUnits", unitsJson(input.unlockedUnits))
                }.toString(),
            jsonSchema = require("photo-lesson.schema.json"),
            image = image,
        )
    }

    /**
     * Builds the request for a reading text (doc-15 T2) with an image or a text; fails if an asset of
     * this version is missing. The text goes in the field `text` of the request data, an image as the
     * image of the request.
     */
    fun textReading(
        input: TextReadingInput,
        content: TextReadingContent,
    ): AiRequest {
        val language = input.languageTag.substringBefore('-')
        val instructions =
            listOfNotNull(require("text-reading.md"), assets.read(path("text-reading.$language.md")))
                .joinToString("\n\n") { it.trim() }
        return AiRequest(
            kind = AiRequestKind.TEXT_READING,
            instructions = instructions,
            input =
                buildJsonObject {
                    put("language", input.languageTag)
                    put(
                        "source",
                        when (content) {
                            is TextReadingContent.Image -> "image"
                            is TextReadingContent.Text -> "text"
                        },
                    )
                    put("maxSentences", input.maxSentences)
                    put("maxNotesPerSentence", input.maxNotesPerSentence)
                    put("maxNoteChars", input.maxNoteChars)
                    put("maxGlossaryWords", input.maxGlossaryWords)
                    put("unlockedUnits", unitsJson(input.unlockedUnits))
                    if (content is TextReadingContent.Text) put("text", content.text)
                }.toString(),
            jsonSchema = require("text-reading.schema.json"),
            maxOutputTokens = input.maxOutputTokens,
            image = (content as? TextReadingContent.Image)?.image,
        )
    }

    private fun require(name: String): String =
        checkNotNull(assets.read(path(name))) { "Missing asset ${path(name)} of prompt version $PROMPT_VERSION." }

    private fun path(name: String) = "ai/v$PROMPT_VERSION/$name"

    private fun inputJson(input: GapSentenceInput): JsonObject =
        buildJsonObject {
            put("language", input.languageTag)
            put("sentencesPerTarget", input.sentencesPerTarget)
            put("targets", JsonArray(input.targets.map(::targetJson)))
            put("knownWords", strings(input.knownWords))
            put("unlockedUnits", unitsJson(input.unlockedUnits))
        }

    private fun storyJson(input: StoryInput): JsonObject =
        buildJsonObject {
            put("language", input.languageTag)
            put("minSentences", input.sentences.first)
            put("maxSentences", input.sentences.last)
            put("minQuestions", input.questions.first)
            put("maxQuestions", input.questions.last)
            put("minTargetWords", input.minTargetWords)
            put("maxUnknownWords", input.maxUnknownWords)
            put(
                "targetWords",
                JsonArray(
                    input.targetWords.map { target ->
                        buildJsonObject {
                            put("id", target.id)
                            put("lemma", target.lemma)
                            target.partOfSpeech?.let { put("partOfSpeech", it) }
                            if (target.genders.isNotEmpty()) put("genders", strings(target.genders))
                            put("meaning", target.meaning)
                        }
                    },
                ),
            )
            put("knownWords", strings(input.knownWords))
            put("unlockedUnits", unitsJson(input.unlockedUnits))
            put("recentTitles", strings(input.recentTitles))
        }

    private fun unitsJson(units: List<UnlockedUnitInput>): JsonArray =
        JsonArray(
            units.map { unit ->
                buildJsonObject {
                    put("id", unit.id)
                    put("name", unit.name)
                    unit.rule?.let { put("rule", it) }
                }
            },
        )

    private fun targetJson(target: GapTargetInput): JsonObject =
        buildJsonObject {
            when (target) {
                is GapTargetInput.Entry -> {
                    put("kind", "entry")
                    put("id", target.id)
                    put("lemma", target.lemma)
                    target.partOfSpeech?.let { put("partOfSpeech", it) }
                    if (target.genders.isNotEmpty()) put("genders", strings(target.genders))
                    put("meaning", target.meaning)
                }

                is GapTargetInput.Unit -> {
                    put("kind", "unit")
                    put("id", target.id)
                    put("name", target.name)
                    target.rule?.let { put("rule", it) }
                    put("contrast", target.contrast)
                    put(
                        "forms",
                        JsonArray(
                            target.forms.map {
                                buildJsonObject {
                                    put("lemma", it.lemma)
                                    put("forms", strings(it.forms))
                                }
                            },
                        ),
                    )
                }
            }
            put("existingSentences", strings(target.existingSentences))
        }

    private fun strings(values: List<String>): JsonArray = buildJsonArray { values.forEach { add(JsonPrimitive(it)) } }

    companion object {
        /** `aiPromptVersion` (doc-12 I13), logged with every request (I11.3). */
        const val PROMPT_VERSION = 3

        /** A word with forms and two sentences needs far less than a story. */
        const val WORD_SUGGESTION_MAX_OUTPUT_TOKENS = 4_000
    }
}
