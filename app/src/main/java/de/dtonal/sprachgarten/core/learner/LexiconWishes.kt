package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.text.Normalizer
import java.time.Instant

/**
 * Where a lexicon wish comes from (doc-13 P5.1): a photo lesson or a reading text (doc-15 T5.2, T10).
 * The export schema allows both at `formatVersion` 1; the tools treat them alike.
 */
enum class WishOrigin(
    val json: String,
) {
    PHOTO("photo"),

    /** A glossary word of a reading text, from a photo, a screenshot or pasted text. */
    TEXT("text"),
}

/**
 * An example of a wish: Spanish text or sentence of the lesson or of the reading text, with
 * translation (doc-13 P5.1, doc-15 T5.2).
 */
data class WishExample(
    val text: String,
    val translation: String,
)

/**
 * A word found on a photo or in a reading text that is not in the lexicon (doc-13 P4.2, doc-15
 * T5.2). Several findings of the same word become one [LexiconWish]; the origin of the first stays.
 */
data class WishFinding(
    val language: String,
    val lemma: String,
    val partOfSpeech: PartOfSpeech,
    val gender: Gender?,
    val meaning: String,
    val example: WishExample?,
    val at: Instant,
    val origin: WishOrigin = WishOrigin.PHOTO,
)

/**
 * A word that should come into the lexicon with its next extension (doc-13 P5.1).
 *
 * @property id local UUID, never derived from the text
 * @property personalWordId the own word taken over from this wish (P4.3), if any
 */
data class LexiconWish(
    val id: String,
    val language: String,
    val lemma: String,
    val partOfSpeech: PartOfSpeech,
    val gender: Gender?,
    val meaning: String,
    val example: WishExample?,
    val origin: WishOrigin,
    val firstSeen: Instant,
    val lastSeen: Instant,
    val finds: Int,
    val lastExportedAt: Instant?,
    val personalWordId: String?,
) {
    val key: WishKey get() = WishKey.of(language, lemma, partOfSpeech)

    /**
     * Counts one more [finding] of the same word: the number of finds goes up and the last
     * occurrence moves on. Meaning and gender of the first finding stay; an example is only added
     * when there was none.
     */
    fun counted(finding: WishFinding): LexiconWish {
        require(finding.key == key)
        return copy(
            finds = finds + 1,
            firstSeen = minOf(firstSeen, finding.at),
            lastSeen = maxOf(lastSeen, finding.at),
            example = example ?: finding.example,
        )
    }

    companion object {
        /** The first finding of a word as a new wish with [id]. */
        fun first(
            id: String,
            finding: WishFinding,
        ) = LexiconWish(
            id = id,
            language = finding.language,
            lemma = finding.lemma.trim(),
            partOfSpeech = finding.partOfSpeech,
            gender = finding.gender,
            meaning = finding.meaning.trim(),
            example = finding.example,
            origin = finding.origin,
            firstSeen = finding.at,
            lastSeen = finding.at,
            finds = 1,
            lastExportedAt = null,
            personalWordId = null,
        )
    }
}

val WishFinding.key: WishKey get() = WishKey.of(language, lemma, partOfSpeech)

/**
 * Identity of a wish: language, lemma normalized after doc-4 R6.1 (NFC, spaces, case, punctuation)
 * and part of speech (doc-13 P5.1). The language specific rules of R6.4 do not apply to lemmas.
 */
data class WishKey(
    val language: String,
    val lemma: String,
    val partOfSpeech: PartOfSpeech?,
) {
    companion object {
        private val punctuation = Regex("""[.,;:!?¡¿"'„“”‚‘’«»–—]""")
        private val spaces = Regex("""[\s\p{Z}]+""")

        fun normalize(lemma: String): String =
            Normalizer
                .normalize(lemma, Normalizer.Form.NFC)
                .replace(punctuation, " ")
                .replace(spaces, " ")
                .trim()
                .lowercase()

        fun of(
            language: String,
            lemma: String,
            partOfSpeech: PartOfSpeech?,
        ) = WishKey(language, normalize(lemma), partOfSpeech)
    }
}

/**
 * The wishes the lexicon now contains as an active entry with the same lemma and part of speech
 * (doc-13 P5.1). [lexicon] holds the keys of the active entries; an own word taken over from a wish
 * does not count, it stays untouched (doc-3 E20).
 */
fun List<LexiconWish>.settledBy(lexicon: Set<WishKey>): List<LexiconWish> = filter { it.key in lexicon }

/** The export file for the developer (doc-13 P5.3, schema in `tools/lexicon/schema/`). */
object LexiconWishExport {
    const val FORMAT_VERSION = 1

    private val json = Json { prettyPrint = true }

    /**
     * Writes [wishes] of [language] as JSON: no ids of learning progress or device, no own words,
     * no photos. Sorted by number of finds, then lemma, so the most wanted words come first.
     */
    fun encode(
        language: String,
        exportedAt: Instant,
        wishes: List<LexiconWish>,
    ): String {
        val sorted =
            wishes
                .filter { it.language == language }
                .sortedWith(compareByDescending<LexiconWish> { it.finds }.thenBy { it.key.lemma })
        val root =
            buildJsonObject {
                put("formatVersion", FORMAT_VERSION)
                put("language", language)
                put("exportedAt", exportedAt.toString())
                put("wishes", buildJsonArray { sorted.forEach { add(it.toJson()) } })
            }
        return json.encodeToString(JsonObject.serializer(), root)
    }

    private fun LexiconWish.toJson() =
        buildJsonObject {
            put("lemma", lemma)
            put("pos", partOfSpeech.name.lowercase())
            put("gender", gender?.name?.lowercase()?.let(::JsonPrimitive) ?: JsonNull)
            put("meaning", meaning)
            put(
                "example",
                example?.let {
                    buildJsonObject {
                        put("text", it.text)
                        put("translation", it.translation)
                    }
                } ?: JsonNull,
            )
            put("origin", origin.json)
            put("finds", finds)
            put("firstSeen", firstSeen.toString())
            put("lastSeen", lastSeen.toString())
        }
}
