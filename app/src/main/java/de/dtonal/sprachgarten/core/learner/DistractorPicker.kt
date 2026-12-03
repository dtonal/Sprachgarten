package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.lang.api.LanguageModule
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs
import kotlin.random.Random

/** Answer options of stages 1 and 2: the main meaning and distractors in random order (doc-4 R9). */
class DistractorPicker
    @Inject
    constructor(
        private val rules: LadderRules,
    ) {
        /**
         * Picks up to `distractorCount` distractors for [entry] from [candidates], the entries of the
         * same language. Fewer only if the lexicon has too few eligible entries. Call it for every
         * exercise anew, so the combination is not memorized.
         */
        fun pick(
            entry: LexiconEntry,
            candidates: Collection<LexiconEntry>,
            language: LanguageModule,
            random: Random = Random.Default,
        ): List<LexiconEntry> {
            val ownMeanings = entry.meanings.map(::meaningKey).toSet()
            val eligible = candidates.filter { isClearlyWrong(entry, ownMeanings, it) }
            val maxRankDistance = eligible.maxOfOrNull { abs(it.rank - entry.rank) } ?: 0
            val chosen = mutableListOf<LexiconEntry>()
            val shownMeanings = mutableSetOf(meaningKey(entry.mainMeaning))

            fun take(pool: List<LexiconEntry>) {
                for (candidate in pool) {
                    if (chosen.size == rules.distractorCount) return
                    if (candidate !in chosen &&
                        shownMeanings.add(meaningKey(candidate.mainMeaning))
                    ) {
                        chosen += candidate
                    }
                }
            }

            // Similarity tiers, relaxed only when the doubled rank window is not enough.
            val tiers: List<(LexiconEntry) -> Boolean> =
                listOf(
                    { it.kind == entry.kind && it.partOfSpeech == entry.partOfSpeech },
                    { it.kind == entry.kind },
                    { true },
                )
            // Lookalikes: lemma within a small distance after accent folding (pero/perro). At most
            // distractorLookalikeMax of them; they are never used to fill up the rest.
            val foldedLemma = fold(entry.lemma, language)
            val (lookalikes, others) =
                eligible.partition {
                    damerauLevenshtein(foldedLemma, fold(it.lemma, language)) <= rules.distractorLookalikeMaxDistance
                }
            for (tier in tiers) {
                val lookalikesTaken = chosen.count { it in lookalikes }
                if (lookalikesTaken < rules.distractorLookalikeMax) {
                    take(lookalikes.filter(tier).shuffled(random).take(rules.distractorLookalikeMax - lookalikesTaken))
                }
                val pool = others.filter(tier)
                var window = rules.distractorRankWindow
                while (chosen.size < rules.distractorCount) {
                    take(pool.filter { abs(it.rank - entry.rank) <= window }.shuffled(random))
                    if (window >= maxRankDistance) break
                    window *= 2
                }
                if (chosen.size == rules.distractorCount) break
            }
            return chosen
        }

        /** The main meaning of [entry] and of each distractor, shuffled. */
        fun options(
            entry: LexiconEntry,
            distractors: List<LexiconEntry>,
            random: Random = Random.Default,
        ): List<String> = (distractors.map { it.mainMeaning } + entry.mainMeaning).shuffled(random)

        /** Exclusion rules of R9: another active entry, no synonym, no shared meaning. */
        private fun isClearlyWrong(
            entry: LexiconEntry,
            ownMeanings: Set<String>,
            candidate: LexiconEntry,
        ): Boolean =
            candidate.id != entry.id &&
                !candidate.deprecated &&
                candidate.meanings.isNotEmpty() &&
                candidate.id !in entry.synonyms &&
                entry.id !in candidate.synonyms &&
                candidate.meanings.none { meaningKey(it) in ownMeanings }

        private fun fold(
            lemma: String,
            language: LanguageModule,
        ) = language.foldAccents(lemma.lowercase(language.locale))

        private fun meaningKey(meaning: String) = meaning.trim().lowercase(Locale.GERMAN)
    }
