package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.AiEs.AR
import de.dtonal.sprachgarten.core.learner.AiEs.INDEF
import de.dtonal.sprachgarten.core.learner.AiEs.PERF
import de.dtonal.sprachgarten.core.learner.WordStatus.KNOWN
import de.dtonal.sprachgarten.core.learner.WordStatus.LOCKED
import de.dtonal.sprachgarten.core.learner.WordStatus.UNKNOWN
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The form matching of doc-12 I7.2 and I7.3. */
class FormMatchingTest {
    private fun matcher(
        known: Set<String> = AiEs.known,
        unlocked: Set<String> = AiEs.unlocked,
    ) = FormMatcher(AiEs.index, known, SentenceVisibility(AiEs.catalog, unlocked))

    private fun List<MatchedWord>.forms() = map { it.form }

    private fun List<MatchedWord>.statuses() = map { it.status }

    @Test
    fun `a known phrase counts as one known word without units`() {
        val words = matcher().match("Hoy tengo ganas de hablar.")

        assertEquals(listOf("hoy", "tengo ganas de", "hablar"), words.forms())
        assertEquals(listOf(KNOWN, KNOWN, KNOWN), words.statuses())
        assertEquals(emptySet<String>(), words[1].recognizedUnits)
    }

    @Test
    fun `the words of an unknown phrase are matched one by one`() {
        val words = matcher(known = AiEs.known - AiEs.tenerGanas.id).match("Hoy tengo ganas de hablar.")

        assertEquals(listOf("hoy", "tengo", "ganas", "de", "hablar"), words.forms())
        assertEquals(listOf(KNOWN, KNOWN, UNKNOWN, UNKNOWN, KNOWN), words.statuses())
    }

    @Test
    fun `the longest form wins and is locked while its unit is locked`() {
        val locked = matcher().match("He hablado con mi casa.")
        assertEquals(listOf("he hablado", "con", "mi", "casa"), locked.forms())
        assertEquals(LOCKED, locked.first().status)

        val unlocked = matcher(unlocked = AiEs.unlocked + PERF).match("He hablado con mi casa.").first()
        assertEquals(KNOWN, unlocked.status)
        assertEquals(setOf(PERF), unlocked.recognizedUnits)
    }

    @Test
    fun `one fitting reading of several is enough`() {
        // hablamos: Präsens or Indefinido (doc-12 I7.3 point 3)
        val presentOnly = matcher(unlocked = AiEs.unlocked - INDEF).match("hablamos").single()
        assertEquals(KNOWN, presentOnly.status)
        assertEquals(setOf(AR), presentOnly.recognizedUnits)

        // Both fit: the cell is not recognized unambiguously, so no unit is added.
        val both = matcher().match("hablamos").single()
        assertEquals(KNOWN, both.status)
        assertEquals(emptySet<String>(), both.recognizedUnits)
    }

    @Test
    fun `a form only in cells of locked units is locked`() {
        val word = matcher(unlocked = AiEs.unlocked - INDEF).match("Hablé").single()

        assertEquals(LOCKED, word.status)
    }

    @Test
    fun `a word of an unknown entry and a word missing from the lexicon are unknown`() {
        val words = matcher().match("Un café y un perro.")

        assertEquals(listOf(KNOWN, UNKNOWN, KNOWN, KNOWN, UNKNOWN), words.statuses())
        assertTrue(words[1].readings.isNotEmpty())
        assertTrue(words[4].readings.isEmpty())
    }

    @Test
    fun `a lemma without form table and an alternative are known without units`() {
        val words = matcher().match("Mi video.")

        assertEquals(listOf(KNOWN, KNOWN), words.statuses())
        assertEquals(emptySet<String>(), words[0].recognizedUnits)
    }

    @Test
    fun `numbers and proper names are no words, unless the name is in the lexicon`() {
        // doc-12 I7.2
        assertEquals(listOf("y", "casas"), matcher().match("¡Ana y 25 casas!", names = listOf("Ana")).forms())
        assertEquals(listOf("sol", "y"), matcher().match("Sol y Ana.", names = listOf("Sol", "Ana")).forms())
        assertEquals(listOf("y", "casas"), matcher().match("Ana Pérez y casas", names = listOf("Ana Pérez")).forms())
    }

    @Test
    fun `the index knows the forms of an entry`() {
        assertEquals(
            setOf("hablar", "hablo", "habla", "hablamos", "hablé", "he hablado"),
            AiEs.index.formsOf(AiEs.hablar.id),
        )
        assertEquals(setOf("tener ganas de", "tengo ganas de"), AiEs.index.formsOf(AiEs.tenerGanas.id))
        assertEquals(setOf("vídeo", "video"), AiEs.index.formsOf(AiEs.video.id))
    }
}
