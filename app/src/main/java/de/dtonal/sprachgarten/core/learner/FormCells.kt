package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.api.LanguageModule

/**
 * The cells of a form table keyed by their normalized form (doc-4 R6.1). Several cells can share a
 * form (*hablamos*: `pres.1pl` and `indef.1pl`); the first in table order is kept.
 */
internal fun cellsByForm(
    cells: List<FormCell>,
    language: LanguageModule,
    partOfSpeech: PartOfSpeech?,
): Map<String, String> {
    val byForm = linkedMapOf<String, String>()
    cells.forEach { cell ->
        val form = TextNormalizer.normalize(cell.form, language, partOfSpeech)
        if (form.isNotEmpty()) byForm.putIfAbsent(form, cell.cell)
    }
    return byForm
}
