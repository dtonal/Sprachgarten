package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.lang.api.LanguageModule
import kotlin.random.Random

data class SentencePuzzle(
    val tiles: List<String>,
    val orders: List<List<String>>,
) {
    val size get() = orders.first().size
}

internal fun UnitSentence.puzzle(
    language: LanguageModule,
    withExtras: Boolean,
    random: Random,
): SentencePuzzle? {
    val words = language.sentenceTiles(plainText)
    if (words.size !in 4..8) return null
    val alternatives = alternativeOrders.map(language::sentenceTiles)
    // A name unknown to the module may appear mid-sentence in another order.
    val capitals = (words + alternatives.flatten()).filter { it.first().isUpperCase() }.associateBy(language::tileWord)
    val target = words.map { capitals[language.tileWord(it)] ?: it }
    // Express alternative sentences using the actual tiles offered to the learner.
    val orders =
        listOf(target) +
            alternatives.mapNotNull { tiles ->
                val remaining = target.toMutableList()
                val order =
                    tiles.map { word ->
                        val index = remaining.indexOfFirst { language.tileWord(it) == language.tileWord(word) }
                        if (index < 0) return@mapNotNull null
                        remaining.removeAt(index)
                    }
                order.takeIf { remaining.isEmpty() }
            }
    val extras =
        if (withExtras) {
            wrongVariants
                .flatMap { variant ->
                    val remaining = target.map(language::tileWord).toMutableList()
                    language.sentenceTiles(variant).filterNot { remaining.remove(language.tileWord(it)) }
                }.map { capitals[language.tileWord(it)] ?: it }
                .distinct()
                .shuffled(random)
                .take(2)
                .ifEmpty { return null }
        } else {
            emptyList()
        }
    // Reject even an allowed order with extra tiles interspersed.
    repeat(24) {
        val tiles = (target + extras).shuffled(random)
        if (orders.none { order ->
                var next = 0
                for (tile in tiles) {
                    if (order.getOrNull(next) == tile) next++
                }
                next == order.size
            }
        ) {
            return SentencePuzzle(tiles, orders)
        }
    }
    return null
}
