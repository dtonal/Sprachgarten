package de.dtonal.sprachgarten.core.data.personal

import de.dtonal.sprachgarten.core.data.DataDispatcher
import de.dtonal.sprachgarten.core.data.learner.LearnerDatabase
import de.dtonal.sprachgarten.core.data.lexicon.LexiconDatabase
import de.dtonal.sprachgarten.core.data.lexicon.jsonList
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.SearchWord
import de.dtonal.sprachgarten.lang.api.LanguageModules
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class VocabularyIndex
    @Inject
    constructor(
        database: LexiconDatabase,
        learner: LearnerDatabase,
        modules: LanguageModules,
        private val vocabulary: VocabularyRepository,
        @param:DataDispatcher private val dispatcher: CoroutineDispatcher,
    ) {
        private val language = modules["es-ES"]
        private val lexicon = database.lexiconDao()
        private val progress = learner.entryProgressDao()

        suspend fun statuses() = withContext(dispatcher) { progress.getAll().associate { it.entryId to it.status } }

        // The whole lexicon: mapped on the data dispatcher, never in the caller's context (SG-154).
        suspend fun bundled(): List<SearchWord> = withContext(dispatcher) { bundledRows() }

        private suspend fun bundledRows(): List<SearchWord> =
            lexicon.spanishWords().chunked(500).flatMap { rows ->
                val forms = lexicon.formCells(rows.map { it.id }).groupBy({ it.entryId }, { it.form })
                rows.map { row ->
                    val genders = jsonList(row.genders).map { Gender.valueOf(it.uppercase()) }
                    SearchWord(
                        row.id,
                        row.lemma,
                        row.pos?.let { PartOfSpeech.valueOf(it.uppercase()) },
                        jsonList(row.meanings),
                        row.hint,
                        language.acceptedArticles(genders, jsonList(row.articles)),
                        jsonList(row.alternatives),
                        forms[row.id].orEmpty(),
                    )
                }
            }

        suspend fun personal() =
            withContext(dispatcher) {
                vocabulary.personalWords().map { (id, word) ->
                    SearchWord(
                        id,
                        word.lemma,
                        word.partOfSpeech,
                        word.meanings,
                        word.hint,
                        listOfNotNull(word.article),
                        word.alternatives,
                        word.forms.map { it.form },
                    )
                }
            }
    }
