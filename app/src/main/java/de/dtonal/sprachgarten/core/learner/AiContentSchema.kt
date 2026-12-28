package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.Marking
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull

/**
 * The schema check of doc-12 I7.1: reads the JSON of an answer (I6) and checks what can be checked
 * without the lexicon. What the lexicon and the learner decide is up to [AiContentChecker].
 */
internal class AiContentSchema(
    private val rules: AiContentRules,
) {
    /** Answer with gap sentences: the sentences to check further and those rejected already. */
    data class GapAnswer(
        val drafts: List<GapSentenceDraft>,
        val rejections: List<AiRejection>,
    )

    /** A story whose fields fit the schema; units, words and target words are checked later. */
    data class StoryDraft(
        val title: String,
        val sentences: List<StorySentence>,
        val units: Set<String>,
        val names: List<String>,
        val glossary: List<GlossaryEntry>,
        val questions: List<StoryQuestion>,
    )

    /** Reads gap sentences; null if the answer as a whole does not fit (I7.1). */
    fun gapSentences(json: String): GapAnswer? {
        val root = answer(json) ?: return null
        val items = (root["items"] as? JsonArray)?.takeIf { it.isNotEmpty() } ?: return null
        val drafts = mutableListOf<GapSentenceDraft>()
        val rejections = mutableListOf<AiRejection>()
        items.forEach { element ->
            val item = element as? JsonObject
            val target = item?.get("target")?.let(::target)
            val sentences = (item?.get("sentences") as? JsonArray)?.takeIf { it.isNotEmpty() }
            if (target == null || sentences == null) {
                val count = sentences?.size ?: 1
                repeat(count) { rejections += AiRejection(AiRejectReason.SCHEMA, target) }
                return@forEach
            }
            sentences.forEach { sentence ->
                val draft = (sentence as? JsonObject)?.let { gapSentence(target, it) }
                if (draft == null) {
                    val text = ((sentence as? JsonObject)?.get("text") as? JsonPrimitive)?.contentOrNullIfNotString()
                    rejections += AiRejection(AiRejectReason.SCHEMA, target, text)
                } else {
                    drafts += draft
                }
            }
        }
        return GapAnswer(drafts, rejections)
    }

    /** Reads a story for a learner with [knownWords] known entries; null if it does not fit (I7.1). */
    fun story(
        json: String,
        knownWords: Int,
    ): StoryDraft? {
        val root = answer(json) ?: return null
        val title = root.text("title") ?: return null
        val sentences =
            root.objects("sentences")?.map { sentence ->
                StorySentence(
                    sentence.text("text") ?: return null,
                    sentence.text("translation") ?: return null,
                )
            } ?: return null
        if (sentences.size !in rules.storySentences(knownWords)) return null
        val units = root.texts("units") ?: return null
        val names = root.optionalTexts("names") ?: return null
        val glossary =
            root.optionalObjects("glossary")?.map { entry ->
                GlossaryEntry(
                    entry.text("form") ?: return null,
                    entry.text("lemma") ?: return null,
                    entry.text("meaning") ?: return null,
                )
            } ?: return null
        val questions = root.objects("questions")?.map { question(it) ?: return null } ?: return null
        if (questions.size !in rules.storyMinQuestions..rules.storyMaxQuestions) return null
        return StoryDraft(title, sentences, units.toSet(), names, glossary, questions)
    }

    /** One word, text or sentence of a photo answer: the value or why it was dropped. */
    data class Parsed<T>(
        val value: T?,
        val reason: AiRejectReason? = null,
    )

    /** An answer to a photo that fits as a whole; words, texts and sentences still one by one. */
    data class PhotoAnswer(
        val status: PhotoLessonStatus,
        val scene: String,
        val words: List<Parsed<PhotoWordDraft>>,
        val texts: List<Parsed<PhotoText>>,
        val sentences: List<Parsed<PhotoSentenceDraft>>,
        val counts: PhotoAnswerCounts = PhotoAnswerCounts(),
    )

    /**
     * Reads an answer to a photo (doc-13 P2.3, P3.1); null if it does not fit as a whole. For
     * `nothing_found` and `unsuitable` only version and status count; the lists stay empty.
     *
     * @param partsOfSpeech the parts of speech of the language module
     */
    fun photoLesson(
        json: String,
        partsOfSpeech: Set<PartOfSpeech>,
    ): PhotoAnswer? {
        val root = answer(json) ?: return null
        val status = PhotoLessonStatus.entries.find { it.json == root.text("status") } ?: return null
        if (status != PhotoLessonStatus.OK) return PhotoAnswer(status, "", emptyList(), emptyList(), emptyList())
        val scene = root.text("scene") ?: return null
        val words = root["words"] as? JsonArray ?: return null
        val texts = root["texts"] as? JsonArray ?: return null
        val sentences = root["sentences"] as? JsonArray ?: return null
        if (words.size > rules.photoMaxWords ||
            texts.size > rules.photoMaxTexts ||
            sentences.size > rules.photoMaxSentences
        ) {
            return null
        }
        val counts =
            PhotoAnswerCounts(
                words = words.size,
                wordsFromText = words.count { (it as? JsonObject)?.text("source") == PhotoWordSource.TEXT.json },
                wordsFromImage = words.count { (it as? JsonObject)?.text("source") == PhotoWordSource.IMAGE.json },
                texts = texts.size,
                sentences = sentences.size,
                sentencesFromPhoto = sentences.count { (it as? JsonObject)?.get("fromPhoto") == JsonPrimitive(true) },
            )
        return PhotoAnswer(
            status = status,
            scene = scene,
            counts = counts,
            words = words.map { photoWord(it as? JsonObject, partsOfSpeech) },
            texts =
                texts.map { element ->
                    val text = element as? JsonObject
                    val value = text?.text("text")?.let { t -> text.text("translation")?.let { PhotoText(t, it) } }
                    Parsed(value, if (value == null) AiRejectReason.SCHEMA else null)
                },
            sentences =
                sentences.map { element ->
                    val value = (element as? JsonObject)?.let(::photoSentence)
                    Parsed(value, if (value == null) AiRejectReason.SCHEMA else null)
                },
        )
    }

    /** A sentence of a reading answer: text, translation and its notes still one by one. */
    data class ReadingSentenceDraft(
        val text: String,
        val translation: String,
        val notes: List<Parsed<ReadingNote>>,
    )

    /** An answer to a reading text that fits as a whole; sentences and glossary words still one by one. */
    data class ReadingAnswer(
        val status: ReadingStatus,
        val title: String,
        val truncated: Boolean,
        val paragraphs: List<List<Parsed<ReadingSentenceDraft>>>,
        val glossary: List<Parsed<ReadingGlossaryWord>>,
        val counts: ReadingAnswerCounts = ReadingAnswerCounts(),
    )

    /**
     * Reads an answer to a reading text (doc-15 T2.3, T3); null if it does not fit as a whole: not
     * valid JSON, unknown `formatVersion`, a required field missing, a paragraph without a list of
     * sentences or a limit of T2.3 exceeded. For `nothing_found` and `unsuitable` only version and
     * status count. Empty texts, missing fields of a sentence, a note or a glossary word drop only
     * that part; what needs the text is up to [ReadingTextChecker].
     */
    fun readingText(
        json: String,
        reading: ReadingRules,
        partsOfSpeech: Set<PartOfSpeech>,
    ): ReadingAnswer? {
        val root = answer(json) ?: return null
        val status = ReadingStatus.entries.find { it.json == root.text("status") } ?: return null
        if (status != ReadingStatus.OK) return ReadingAnswer(status, "", false, emptyList(), emptyList())
        val title = root.text("title") ?: return null
        val truncated = (root["truncated"] as? JsonPrimitive)?.takeUnless { it.isString }?.booleanOrNull ?: return null
        val paragraphs =
            (root["paragraphs"] as? JsonArray)?.map { paragraph ->
                (paragraph as? JsonObject)?.get("sentences") as? JsonArray ?: return null
            } ?: return null
        val glossary = root["glossary"] as? JsonArray ?: return null
        val sentences = paragraphs.flatten()
        if (sentences.size > reading.readingMaxSentences || glossary.size > reading.readingMaxGlossaryWords) return null
        val notes = sentences.map { ((it as? JsonObject)?.get("notes") as? JsonArray)?.size ?: 0 }
        if (notes.any { it > reading.readingMaxNotesPerSentence }) return null
        return ReadingAnswer(
            status = status,
            title = title,
            truncated = truncated,
            paragraphs =
                paragraphs.map { paragraph ->
                    paragraph.map { element ->
                        val value = (element as? JsonObject)?.let { readingSentence(it, reading) }
                        Parsed(value, if (value == null) AiRejectReason.SCHEMA else null)
                    }
                },
            glossary = glossary.map { glossaryWord(it as? JsonObject, partsOfSpeech) },
            counts = ReadingAnswerCounts(sentences.size, notes.sum(), glossary.size),
        )
    }

    private fun readingSentence(
        sentence: JsonObject,
        reading: ReadingRules,
    ): ReadingSentenceDraft? {
        val notes = sentence["notes"] as? JsonArray ?: return null
        return ReadingSentenceDraft(
            text = sentence.text("text") ?: return null,
            translation = sentence.text("translation") ?: return null,
            notes =
                notes.map { element ->
                    val note = element as? JsonObject
                    val value =
                        note?.text("phrase")?.let { phrase ->
                            note.text("explanation")?.let { ReadingNote(phrase, it) }
                        }
                    when {
                        value == null -> Parsed(null, AiRejectReason.SCHEMA)
                        value.explanation.length > reading.readingMaxNoteChars -> Parsed(null, AiRejectReason.SCHEMA)
                        else -> Parsed(value)
                    }
                },
        )
    }

    /**
     * doc-15 T3 for the glossary, as doc-13 P3.1: form, lemma and meaning not empty, part of speech
     * of the language, gender only for nouns. The number is set by the position in the answer.
     */
    private fun glossaryWord(
        word: JsonObject?,
        partsOfSpeech: Set<PartOfSpeech>,
    ): Parsed<ReadingGlossaryWord> {
        val schema = Parsed<ReadingGlossaryWord>(null, AiRejectReason.SCHEMA)
        if (word == null) return schema
        val form = word.text("form") ?: return schema
        val lemma = word.text("lemma") ?: return schema
        val pos = PartOfSpeech.entries.find { it.name.lowercase() == word.text("pos") } ?: return schema
        if (pos !in partsOfSpeech) return schema
        val meaning = word.text("meaning") ?: return schema
        val alternatives = word.optionalTexts("alternatives") ?: return schema
        val gender =
            when (val value = word["gender"]) {
                null, JsonNull -> null
                else -> GENDERS[(value as? JsonPrimitive)?.contentOrNullIfNotString()?.trim()] ?: return schema
            }
        if (gender != null && pos != PartOfSpeech.NOUN) return Parsed(null, AiRejectReason.FIELD_MISMATCH)
        return Parsed(ReadingGlossaryWord(0, form, lemma, pos, gender, meaning, alternatives))
    }

    /** P3.1: lemma and meaning not empty, part of speech of the language, gender only for nouns. */
    private fun photoWord(
        word: JsonObject?,
        partsOfSpeech: Set<PartOfSpeech>,
    ): Parsed<PhotoWordDraft> {
        val schema = Parsed<PhotoWordDraft>(null, AiRejectReason.SCHEMA)
        if (word == null) return schema
        val form = (word["form"] as? JsonPrimitive)?.contentOrNullIfNotString() ?: return schema
        val lemma = word.text("lemma") ?: return schema
        val pos = PartOfSpeech.entries.find { it.name.lowercase() == word.text("pos") } ?: return schema
        if (pos !in partsOfSpeech) return schema
        val meaning = word.text("meaning") ?: return schema
        val alternatives = word.optionalTexts("alternatives") ?: return schema
        val source = PhotoWordSource.entries.find { it.json == word.text("source") } ?: return schema
        val gender =
            when (val value = word["gender"]) {
                null, JsonNull -> null
                else -> GENDERS[(value as? JsonPrimitive)?.contentOrNullIfNotString()?.trim()] ?: return schema
            }
        if (gender != null && pos != PartOfSpeech.NOUN) return Parsed(null, AiRejectReason.FIELD_MISMATCH)
        val draft =
            PhotoWordDraft(
                form = form.trim().ifEmpty { null },
                lemma = lemma,
                partOfSpeech = pos,
                gender = gender,
                meaning = meaning,
                alternatives = alternatives,
                source = source,
            )
        return Parsed(draft)
    }

    private fun photoSentence(sentence: JsonObject): PhotoSentenceDraft? {
        val text = sentence.text("text") ?: return null
        if (!hasOneMarking(text)) return null
        val fromPhoto =
            when (val value = sentence["fromPhoto"]) {
                null, JsonNull -> false
                else -> (value as? JsonPrimitive)?.takeUnless { it.isString }?.booleanOrNull ?: return null
            }
        return PhotoSentenceDraft(
            target = sentence.text("target") ?: return null,
            text = text,
            translation = sentence.text("translation") ?: return null,
            otherForms = sentence.optionalTexts("otherForms") ?: return null,
            units = sentence.texts("units")?.toSet() ?: return null,
            names = sentence.optionalTexts("names") ?: return null,
            fromPhoto = fromPhoto,
        )
    }

    private fun answer(json: String): JsonObject? {
        val root =
            try {
                Json.parseToJsonElement(json) as? JsonObject
            } catch (_: SerializationException) {
                null
            } ?: return null
        val version = (root["formatVersion"] as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull
        return root.takeIf { version == rules.aiFormatVersion }
    }

    private fun target(element: JsonElement): AiTarget? {
        val target = element as? JsonObject ?: return null
        val kind = AiTargetKind.entries.find { it.json == target.text("kind") } ?: return null
        return AiTarget(kind, target.text("id") ?: return null)
    }

    private fun gapSentence(
        target: AiTarget,
        sentence: JsonObject,
    ): GapSentenceDraft? {
        val text = sentence.text("text") ?: return null
        if (!hasOneMarking(text)) return null
        val contrast = sentence["contrastForm"]
        return GapSentenceDraft(
            target = target,
            text = text,
            translation = sentence.text("translation") ?: return null,
            otherForms = sentence.optionalTexts("otherForms") ?: return null,
            contrastForm =
                when (contrast) {
                    null, JsonNull -> null
                    else -> (contrast as? JsonPrimitive)?.contentOrNullIfNotString()?.trim()?.ifEmpty { null }
                },
            units = sentence.texts("units")?.toSet() ?: return null,
            names = sentence.optionalTexts("names") ?: return null,
        )
    }

    /** Exactly one marking, not empty and shorter than the sentence (doc-7 F6). */
    private fun hasOneMarking(text: String): Boolean {
        val marking =
            try {
                Marking.find(text)
            } catch (_: IllegalArgumentException) {
                null
            } ?: return false
        return marking.form.isNotBlank() && marking.withGap("").any { it.isLetter() }
    }

    private fun question(question: JsonObject): StoryQuestion? {
        val text = question.text("question") ?: return null
        val options = question.texts("options") ?: return null
        if (options.size != rules.storyQuestionOptions) return null
        if (options.map { it.trim().lowercase() }.toSet().size != options.size) return null
        val correct = (question["correct"] as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull ?: return null
        if (correct !in options.indices) return null
        return StoryQuestion(text, options, correct)
    }

    private fun JsonPrimitive.contentOrNullIfNotString(): String? = content.takeIf { isString }

    /** A required text field, trimmed and not empty. */
    private fun JsonObject.text(name: String): String? =
        (this[name] as? JsonPrimitive)?.contentOrNullIfNotString()?.trim()?.ifEmpty { null }

    /** A required list of texts, every one not empty; the list may be empty. */
    private fun JsonObject.texts(name: String): List<String>? {
        val array = this[name] as? JsonArray ?: return null
        return array.map { (it as? JsonPrimitive)?.contentOrNullIfNotString()?.trim()?.ifEmpty { null } ?: return null }
    }

    /** Like [texts], but a missing field or `null` is an empty list. */
    private fun JsonObject.optionalTexts(name: String): List<String>? =
        if (this[name] == null || this[name] == JsonNull) emptyList() else texts(name)

    /** A required, non-empty list of objects. */
    private fun JsonObject.objects(name: String): List<JsonObject>? {
        val array = (this[name] as? JsonArray)?.takeIf { it.isNotEmpty() } ?: return null
        return array.map { it as? JsonObject ?: return null }
    }

    /** A list of objects that may be missing or empty. */
    private fun JsonObject.optionalObjects(name: String): List<JsonObject>? =
        when (val value = this[name]) {
            null, JsonNull -> emptyList()
            is JsonArray -> value.map { it as? JsonObject ?: return null }
            else -> null
        }

    private companion object {
        /** Gender in a photo or reading answer (doc-13 P2.3, doc-15 T2.3); both are Spanish only for now. */
        val GENDERS = mapOf("m" to Gender.MASCULINE, "f" to Gender.FEMININE)
    }
}
