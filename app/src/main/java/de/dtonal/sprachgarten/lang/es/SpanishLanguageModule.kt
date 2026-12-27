package de.dtonal.sprachgarten.lang.es

import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.lang.api.LanguageModule

/**
 * European Spanish (doc-3 E14). Nouns are shown with the definite article (*la casa*); definite and
 * indefinite singular articles are accepted (doc-4 R6.4, R7.2).
 */
object SpanishLanguageModule : LanguageModule {
    private val cells =
        mapOf(
            "pres" to "Präsens",
            "impf" to "Imperfecto",
            "indef" to "Indefinido",
            "perf" to "Perfekt",
            "imp" to "Imperativ",
            "ger" to "Gerundium",
            "part" to "Partizip",
            "m" to "männlich",
            "f" to "weiblich",
            "sg" to "Einzahl",
            "pl" to "Mehrzahl",
            "1sg" to "yo",
            "2sg" to "tú",
            "3sg" to "él / ella / usted",
            "1pl" to "nosotros",
            "2pl" to "vosotros",
            "3pl" to "ellos / ellas / ustedes",
        )

    override fun cellLabel(cell: String): String = cell.split('.').asReversed().joinToString(" · ") { cells[it] ?: it }

    // Puzzle sentences have no proper-name annotations. Include names that occur only at the start.
    private val puzzleNames =
        setOf(
            "Ana",
            "Barcelona",
            "Bilbao",
            "Cádiz",
            "Carlos",
            "Elena",
            "España",
            "Granada",
            "Italia",
            "Juan",
            "Lucía",
            "Luis",
            "Madrid",
            "Málaga",
            "Marta",
            "María",
            "Pablo",
            "Pedro",
            "Salamanca",
            "Sara",
            "Sevilla",
            "Toledo",
            "Valencia",
        )

    override fun keepsCapital(word: String): Boolean = word in puzzleNames || super.keepsCapital(word)

    override val languageTag = "es-ES"

    /** Mirrors `STRICT_UNITS` and `STRICT_PREFIXES` of `tools/lexicon/lexicon_tools/es_unitcheck.py`. */
    private val strictUnits =
        setOf(
            "es.satz.aussage",
            "es.verb.ser",
            "es.verb.estar",
            "es.verb.ir",
            "es.verb.hay",
            "es.neg.no",
            "es.neg.doppelt",
            "es.nomen.genus-artikel",
            "es.nomen.plural",
            "es.futur.ir-a",
            "es.verb.tener-que",
            "es.pron.usted",
            "es.impf",
            "es.imperativ.tu",
            "es.imperativ.usted",
            "es.verb.estar-gerundio",
        )
    private val strictPrefixes = listOf("es.praes.", "es.perf.", "es.indef.", "es.frage.", "es.det.")

    override fun isStrictUnit(unitId: String): Boolean =
        unitId in strictUnits || strictPrefixes.any { unitId.startsWith(it) }

    /** Present-tense statements with articles, -ar verbs and *ser* (doc-12 I3.6). */
    override val readingUnlockUnits = setOf("es.satz.aussage", "es.nomen.genus-artikel", "es.praes.ar", "es.verb.ser")

    override val recognizedArticles = setOf("el", "la", "los", "las", "un", "una", "unos", "unas")

    override val specialCharacters = listOf("ñ", "á", "é", "í", "ó", "ú", "ü")

    private val accentFolding =
        mapOf(
            'á' to 'a',
            'é' to 'e',
            'í' to 'i',
            'ó' to 'o',
            'ú' to 'u',
            'ü' to 'u',
            'ñ' to 'n',
            'Á' to 'A',
            'É' to 'E',
            'Í' to 'I',
            'Ó' to 'O',
            'Ú' to 'U',
            'Ü' to 'U',
            'Ñ' to 'N',
        )

    private val definiteArticle = mapOf(Gender.MASCULINE to "el", Gender.FEMININE to "la")
    private val indefiniteArticle = mapOf(Gender.MASCULINE to "un", Gender.FEMININE to "una")

    override fun foldAccents(text: String): String = text.map { accentFolding[it] ?: it }.joinToString("")

    override fun acceptedArticles(
        genders: List<Gender>,
        explicitArticles: List<String>,
    ): List<String> =
        explicitArticles.ifEmpty {
            genders.flatMap { listOfNotNull(definiteArticle[it], indefiniteArticle[it]) }.distinct()
        }

    override fun displayArticles(
        genders: List<Gender>,
        explicitArticles: List<String>,
    ): List<String> =
        if (explicitArticles.isNotEmpty()) {
            listOf(explicitArticles.first())
        } else {
            genders.mapNotNull { definiteArticle[it] }.distinct()
        }
}
