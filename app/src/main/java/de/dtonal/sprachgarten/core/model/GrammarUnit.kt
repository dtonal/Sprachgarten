package de.dtonal.sprachgarten.core.model

/** What the pattern of a grammar unit consists of (doc-11 G1). */
enum class UnitType {
    FORM,
    SYNTAX,
    AGREEMENT,
}

/** Exercise ladder of a grammar unit (doc-11 G9.1); contrast is a form unit without own forms. */
enum class UnitLadder {
    FORM,
    CONTRAST,
    SYNTAX,
    AGREEMENT,
}

/**
 * One grammar unit of the catalog (doc-11 G1, G3). The lexicon database only holds units whose intro
 * card is reviewed (doc-7 F10, P15). Unit ids are opaque texts for the core (doc-11 G18.1).
 *
 * @property id stable unit id, e.g. `es.neg.no`
 * @property language language code of the catalog, `es` or `sv`
 * @property name short German name for the intro card and the progress display
 * @property level CEFR level `A1` … `C2`
 * @property position place in the progression, 1 comes first (doc-11 G4)
 * @property prerequisites ids of units that must be unlocked first; some may be missing from the
 *   lexicon database when their card is not reviewed yet
 * @property core part of the core units (catalog field `coreUnits`, doc-11 G10.3): in the exercises
 *   and the check of a unit, its own sentences may use them even when they are not unlocked (G11.2)
 */
data class GrammarUnit(
    val id: String,
    val language: String,
    val name: String,
    val type: UnitType,
    val ladder: UnitLadder,
    val level: String,
    val position: Int,
    val prerequisites: List<String> = emptyList(),
    val core: Boolean = false,
)

/**
 * Intro card of a grammar unit (doc-11 G10.1).
 *
 * @property rule one to three German sentences
 * @property tableHeader optional header of [tableRows], empty if there is none
 * @property tableRows optional table of at most six rows, empty if the card has none
 * @property examples two to four sentences that show the pattern
 */
data class UnitCard(
    val unitId: String,
    val rule: String,
    val tableHeader: List<String> = emptyList(),
    val tableRows: List<List<String>> = emptyList(),
    val examples: List<UnitSentence> = emptyList(),
)

/**
 * A sentence written for a grammar unit (doc-11 G10.3, G15.1) or an example on its intro card. It
 * marks the place of the pattern with `[[…]]`; sentences of the syntax ladder and card examples
 * may have no marking.
 *
 * @property units grammar units the sentence presupposes (doc-11 G11.1)
 * @property otherForms further forms that fit the marked place and count as correct
 * @property contrastForm contrast ladder only: the wrong counterpart of the marked form
 * @property wrongVariants syntax ladder only: wrong variants of the whole sentence
 * @property alternativeOrders syntax ladder only: further correct word orders
 */
data class UnitSentence(
    val text: String,
    val translation: String,
    val units: Set<String>,
    val otherForms: List<String> = emptyList(),
    val contrastForm: String? = null,
    val wrongVariants: List<String> = emptyList(),
    val alternativeOrders: List<String> = emptyList(),
) {
    private val marking = Marking.find(text)

    /** The marked form (*hablé*), or null if the sentence has no marking. */
    val form: String? get() = marking?.form

    /** The sentence without the marking. */
    val plainText: String get() = marking?.plainText ?: text
}

/**
 * One cell of the form table of a lexicon entry (doc-11 G15.1), e.g. `pres.1pl` → *hablamos*.
 *
 * @property cell opaque cell name; the language module names it for display (doc-11 G18.1)
 * @property units grammar units needed for this form (doc-11 G9.3)
 */
data class FormCell(
    val cell: String,
    val form: String,
    val units: Set<String>,
)
