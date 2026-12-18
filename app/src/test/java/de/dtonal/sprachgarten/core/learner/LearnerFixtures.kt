package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import java.time.Instant

internal val NOW: Instant = Instant.parse("2026-12-03T10:00:00Z")

internal fun word(
    id: String,
    lemma: String,
    pos: PartOfSpeech,
    meanings: List<String>,
    rank: Int = 100,
    genders: List<Gender> = emptyList(),
    articles: List<String> = emptyList(),
    alternatives: List<String> = emptyList(),
    synonyms: Set<String> = emptySet(),
    examples: List<ExampleSentence> = emptyList(),
    deprecated: Boolean = false,
) = LexiconEntry(
    id = id,
    kind = EntryKind.WORD,
    lemma = lemma,
    partOfSpeech = pos,
    rank = rank,
    genders = genders,
    articles = articles,
    meanings = meanings,
    alternatives = alternatives,
    synonyms = synonyms,
    examples = examples,
    deprecated = deprecated,
)

internal fun phrase(
    id: String,
    lemma: String,
    meanings: List<String>,
    rank: Int = 100,
    examples: List<ExampleSentence> = emptyList(),
) = LexiconEntry(
    id = id,
    kind = EntryKind.PHRASE,
    lemma = lemma,
    partOfSpeech = null,
    rank = rank,
    meanings = meanings,
    examples = examples,
)

/** A small Spanish lexicon with the cases from doc-4 and doc-7. */
internal object Es {
    val casa = word("es-000001", "casa", PartOfSpeech.NOUN, listOf("das Haus"), genders = listOf(Gender.FEMININE))
    val perro = word("es-000002", "perro", PartOfSpeech.NOUN, listOf("der Hund"), genders = listOf(Gender.MASCULINE))
    val pero = word("es-000003", "pero", PartOfSpeech.CONJUNCTION, listOf("aber"))
    val coche =
        word(
            "es-000004",
            "coche",
            PartOfSpeech.NOUN,
            listOf("das Auto"),
            genders = listOf(Gender.MASCULINE),
            synonyms = setOf("es-000005"),
        )
    val auto =
        word(
            "es-000005",
            "auto",
            PartOfSpeech.NOUN,
            listOf("das Auto"),
            genders = listOf(Gender.MASCULINE),
            synonyms = setOf("es-000004"),
        )
    val trabajar =
        word(
            "es-000006",
            "trabajar",
            PartOfSpeech.VERB,
            listOf("arbeiten"),
            examples =
                listOf(
                    ExampleSentence("Mi padre [[trabaja]] en un banco.", "Mein Vater arbeitet in einer Bank."),
                    // The infinitive sentence gives the verb stage 4 on the word ladder (doc-11 G11.4).
                    ExampleSentence("Hoy no quiero [[trabajar]].", "Heute will ich nicht arbeiten."),
                ),
        )
    val hablar =
        word(
            "es-000007",
            "hablar",
            PartOfSpeech.VERB,
            listOf("sprechen"),
            examples =
                listOf(
                    ExampleSentence("Ayer [[hablé]] con mi madre.", "Gestern habe ich mit meiner Mutter gesprochen."),
                    ExampleSentence(
                        "Mañana [[hablo]] con el jefe.",
                        "Morgen spreche ich mit dem Chef.",
                        otherForms = listOf("hablaré"),
                    ),
                ),
        )
    val agua =
        word(
            "es-000008",
            "agua",
            PartOfSpeech.NOUN,
            listOf("das Wasser"),
            genders = listOf(Gender.FEMININE),
            articles = listOf("el", "un"),
        )
    val video =
        word(
            "es-000009",
            "vídeo",
            PartOfSpeech.NOUN,
            listOf("das Video"),
            genders = listOf(Gender.MASCULINE),
            alternatives = listOf("video"),
        )
    val queTal =
        phrase(
            "es-000010",
            "¿qué tal?",
            listOf("wie geht's?"),
            examples = listOf(ExampleSentence("[[¿Qué tal?]]", "Wie geht's?")),
        )
    val tenerGanas =
        phrase(
            "es-000011",
            "tener ganas de",
            listOf("Lust haben auf"),
            examples =
                listOf(
                    ExampleSentence(
                        "Hoy [[tengo ganas de]] ir a la playa.",
                        "Heute habe ich Lust, an den Strand zu gehen.",
                    ),
                ),
        )
    val cafe = word("es-000012", "café", PartOfSpeech.NOUN, listOf("der Kaffee"), genders = listOf(Gender.MASCULINE))
    val si = word("es-000013", "sí", PartOfSpeech.ADVERB, listOf("ja"))
    val siConj = word("es-000014", "si", PartOfSpeech.CONJUNCTION, listOf("wenn", "ob"))
    val estudiante =
        word(
            "es-000015",
            "estudiante",
            PartOfSpeech.NOUN,
            listOf("der Student / die Studentin"),
            genders = listOf(Gender.MASCULINE, Gender.FEMININE),
        )

    /** Not in [all]: an adjective with two gap sentences whose forms differ from the lemma. */
    val rojo =
        word(
            "es-000016",
            "rojo",
            PartOfSpeech.ADJECTIVE,
            listOf("rot"),
            examples =
                listOf(
                    ExampleSentence("Tengo dos coches [[rojos]].", "Ich habe zwei rote Autos."),
                    ExampleSentence("La casa es [[roja]].", "Das Haus ist rot."),
                ),
        )
    val all =
        listOf(
            casa,
            perro,
            pero,
            coche,
            auto,
            trabajar,
            hablar,
            agua,
            video,
            queTal,
            tenerGanas,
            cafe,
            si,
            siConj,
            estudiante,
        )
}

/** A small Swedish lexicon. */
internal object Sv {
    val hus = word("sv-000001", "hus", PartOfSpeech.NOUN, listOf("das Haus"), genders = listOf(Gender.NEUTER))
    val bil = word("sv-000002", "bil", PartOfSpeech.NOUN, listOf("das Auto"), genders = listOf(Gender.COMMON))
    val prata = word("sv-000003", "prata", PartOfSpeech.VERB, listOf("sprechen, reden"))
    val far = word("sv-000004", "får", PartOfSpeech.NOUN, listOf("das Schaf"), genders = listOf(Gender.NEUTER))
    val tack = word("sv-000005", "tack", PartOfSpeech.INTERJECTION, listOf("danke"))
    val tak = word("sv-000006", "tak", PartOfSpeech.NOUN, listOf("das Dach"), genders = listOf(Gender.NEUTER))
    val hurMarDu = phrase("sv-000007", "hur mår du?", listOf("wie geht es dir?"))
    val all = listOf(hus, bil, prata, far, tack, tak, hurMarDu)
}
