package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitType
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** A small Spanish lexicon with form tables and a catalog for the checks of doc-12 I7. */
internal object AiEs {
    const val BASE = "es.satz.aussage"
    const val ART = "es.nomen.genus-artikel"
    const val AR = "es.praes.ar"
    const val SER = "es.verb.ser"
    const val IRR = "es.praes.irreg"
    const val INDEF = "es.indef.ar"
    const val PERF = "es.perf"
    const val ADJ = "es.adj.kongruenz"
    const val PLURAL = "es.nomen.plural"
    const val CONTRAST = "es.indef.perf-kontrast"
    const val NEG = "es.neg.no"
    const val ESTAR = "es.verb.estar"
    const val SER_ESTAR = "es.verb.ser-estar-adj"

    private fun unit(
        id: String,
        position: Int,
        ladder: UnitLadder = UnitLadder.FORM,
        prerequisites: List<String> = emptyList(),
    ) = GrammarUnit(
        id,
        "es",
        "Einheit $id",
        if (ladder == UnitLadder.SYNTAX) UnitType.SYNTAX else UnitType.FORM,
        ladder,
        "A1",
        position,
        prerequisites,
    )

    val catalog =
        listOf(
            unit(BASE, 1, UnitLadder.SYNTAX),
            unit(ART, 2),
            unit(AR, 3),
            unit(SER, 4),
            unit(IRR, 5),
            unit(INDEF, 6),
            unit(PERF, 7),
            unit(ADJ, 8, UnitLadder.AGREEMENT),
            unit(PLURAL, 9),
            unit(CONTRAST, 10, UnitLadder.CONTRAST, listOf(INDEF)),
            unit(NEG, 11, UnitLadder.SYNTAX),
            unit(ESTAR, 12),
            unit(SER_ESTAR, 13, UnitLadder.CONTRAST, listOf(SER, ADJ, ESTAR)),
        )

    private fun noun(
        id: String,
        lemma: String,
        meaning: String,
        gender: Gender,
    ) = word(id, lemma, PartOfSpeech.NOUN, listOf(meaning), genders = listOf(gender))

    val ser = word("es-100", "ser", PartOfSpeech.VERB, listOf("sein"))
    val hablar = word("es-101", "hablar", PartOfSpeech.VERB, listOf("sprechen"))
    val tener = word("es-102", "tener", PartOfSpeech.VERB, listOf("haben"))
    val desayunar = word("es-103", "desayunar", PartOfSpeech.VERB, listOf("frühstücken"))
    val entrar = word("es-104", "entrar", PartOfSpeech.VERB, listOf("hineingehen"))
    val estar = word("es-105", "estar", PartOfSpeech.VERB, listOf("sein, sich befinden"))
    val casa = noun("es-110", "casa", "das Haus", Gender.FEMININE)
    val cafe = noun("es-111", "café", "das Café", Gender.MASCULINE)
    val sol = noun("es-112", "sol", "die Sonne", Gender.MASCULINE)
    val video = word("es-113", "vídeo", PartOfSpeech.NOUN, listOf("das Video"), alternatives = listOf("video"))
    val camarero = noun("es-114", "camarero", "der Kellner", Gender.MASCULINE)
    val rojo = word("es-120", "rojo", PartOfSpeech.ADJECTIVE, listOf("rot"))
    val pequeno = word("es-121", "pequeño", PartOfSpeech.ADJECTIVE, listOf("klein"))
    val mi = word("es-130", "mi", PartOfSpeech.DETERMINER, listOf("mein"))
    val el = word("es-131", "el", PartOfSpeech.DETERMINER, listOf("der"))
    val la = word("es-132", "la", PartOfSpeech.DETERMINER, listOf("die"))
    val un = word("es-133", "un", PartOfSpeech.DETERMINER, listOf("ein"))
    val con = word("es-140", "con", PartOfSpeech.PREPOSITION, listOf("mit"))
    val en = word("es-141", "en", PartOfSpeech.PREPOSITION, listOf("in"))
    val ayer = word("es-150", "ayer", PartOfSpeech.ADVERB, listOf("gestern"))
    val hoy = word("es-151", "hoy", PartOfSpeech.ADVERB, listOf("heute"))
    val no = word("es-152", "no", PartOfSpeech.ADVERB, listOf("nicht"))
    val y = word("es-160", "y", PartOfSpeech.CONJUNCTION, listOf("und"))
    val tenerGanas =
        phrase(
            "es-170",
            "tener ganas de",
            listOf("Lust haben auf"),
            examples = listOf(ExampleSentence("Hoy [[tengo ganas de]] hablar.", "Heute habe ich Lust zu sprechen.")),
        )

    val entries =
        listOf(
            ser,
            hablar,
            tener,
            desayunar,
            entrar,
            estar,
            casa,
            cafe,
            sol,
            video,
            camarero,
            rojo,
            pequeno,
            mi,
            el,
            la,
            un,
            con,
            en,
            ayer,
            hoy,
            no,
            y,
            tenerGanas,
        )

    val tables =
        mapOf(
            ser.id to listOf(FormCell("pres.1sg", "soy", setOf(SER)), FormCell("pres.3sg", "es", setOf(SER))),
            hablar.id to
                listOf(
                    FormCell("pres.1sg", "hablo", setOf(AR)),
                    FormCell("pres.3sg", "habla", setOf(AR)),
                    FormCell("pres.1pl", "hablamos", setOf(AR)),
                    FormCell("indef.1sg", "hablé", setOf(INDEF)),
                    FormCell("indef.1pl", "hablamos", setOf(INDEF)),
                    FormCell("perf.1sg", "he hablado", setOf(PERF)),
                ),
            tener.id to listOf(FormCell("pres.1sg", "tengo", setOf(IRR))),
            desayunar.id to
                listOf(
                    FormCell("pres.1sg", "desayuno", setOf(AR)),
                    FormCell("indef.1sg", "desayuné", setOf(INDEF)),
                    FormCell("perf.1sg", "he desayunado", setOf(PERF)),
                ),
            entrar.id to listOf(FormCell("pres.3sg", "entra", setOf(AR))),
            estar.id to listOf(FormCell("pres.1sg", "estoy", setOf(ESTAR)), FormCell("pres.3sg", "está", setOf(ESTAR))),
            casa.id to listOf(FormCell("pl", "casas", setOf(PLURAL))),
            rojo.id to
                listOf(
                    FormCell("m.sg", "rojo", setOf(ADJ)),
                    FormCell("f.sg", "roja", setOf(ADJ)),
                    FormCell("m.pl", "rojos", setOf(ADJ, PLURAL)),
                    FormCell("f.pl", "rojas", setOf(ADJ, PLURAL)),
                ),
            pequeno.id to listOf(FormCell("m.sg", "pequeño", setOf(ADJ)), FormCell("f.sg", "pequeña", setOf(ADJ))),
        )

    val index = FormIndex(entries, tables, SpanishLanguageModule)

    /** Everything known except *café* and *camarero*; the perfect is locked. */
    val known = entries.map { it.id }.toSet() - cafe.id - camarero.id
    val unlocked = setOf(BASE, ART, AR, SER, IRR, INDEF, ADJ, PLURAL, CONTRAST, NEG)
    val unitWords = setOf(hablar.id, rojo.id, desayunar.id, pequeno.id)
    val learner = AiLearnerState(known, unitWords, unlocked)

    fun checker(
        state: AiLearnerState = learner,
        index: FormIndex = this.index,
        rules: AiContentRules = AiContentRules.DEFAULT,
    ) = AiContentChecker(index, catalog, state, rules)

    fun entryTarget(id: String) = AiTarget(AiTargetKind.ENTRY, id)

    fun unitTarget(id: String) = AiTarget(AiTargetKind.UNIT, id)
}

internal fun gapSentence(
    text: String,
    translation: String = "Übersetzung",
    units: List<String> = listOf(AiEs.BASE),
    otherForms: List<String> = emptyList(),
    contrastForm: String? = null,
    names: List<String>? = null,
): JsonObject =
    buildJsonObject {
        put("text", text)
        put("translation", translation)
        put("otherForms", strings(otherForms))
        put("contrastForm", contrastForm?.let(::JsonPrimitive) ?: JsonNull)
        put("units", strings(units))
        names?.let { put("names", strings(it)) }
    }

internal fun gapItem(
    target: AiTarget,
    vararg sentences: JsonObject,
): JsonObject =
    buildJsonObject {
        put(
            "target",
            buildJsonObject {
                put("kind", target.kind.json)
                put("id", target.id)
            },
        )
        put("sentences", JsonArray(sentences.toList()))
    }

internal fun gapAnswer(
    vararg items: JsonObject,
    formatVersion: Int = 1,
): String =
    buildJsonObject {
        put("formatVersion", formatVersion)
        put("items", JsonArray(items.toList()))
    }.toString()

internal fun question(
    question: String = "Wo ist Ana?",
    options: List<String> = listOf("im Café", "zu Hause", "im Bus", "im Park"),
    correct: Int = 0,
): JsonObject =
    buildJsonObject {
        put("question", question)
        put("options", strings(options))
        put("correct", correct)
    }

internal fun glossary(
    form: String,
    lemma: String = form,
    meaning: String = "Bedeutung",
): JsonObject =
    buildJsonObject {
        put("form", form)
        put("lemma", lemma)
        put("meaning", meaning)
    }

internal fun storyAnswer(
    sentences: List<String>,
    title: String = "Im Café",
    units: List<String> = listOf(AiEs.BASE),
    names: List<String> = listOf("Ana"),
    glossary: List<JsonObject> = emptyList(),
    questions: List<JsonObject> = listOf(question(), question("Was macht Ana?")),
    formatVersion: Int = 1,
): String =
    buildJsonObject {
        put("formatVersion", formatVersion)
        put("title", title)
        put(
            "sentences",
            buildJsonArray {
                sentences.forEach { text ->
                    add(
                        buildJsonObject {
                            put("text", text)
                            put("translation", "Übersetzung")
                        },
                    )
                }
            },
        )
        put("units", strings(units))
        put("names", strings(names))
        put("glossary", JsonArray(glossary))
        put("questions", JsonArray(questions))
    }.toString()

private fun strings(values: List<String>) = JsonArray(values.map(::JsonPrimitive))
