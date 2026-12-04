package de.dtonal.sprachgarten.core.data.lexicon

import com.lemonappdev.konsist.api.Konsist
import de.dtonal.sprachgarten.core.data.learner.LearnerDatabase
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Rules around the lexicon database that no query test covers: the exported schema as contract for
 * the lexicon tool (doc-3 E8), no writes from the app (doc-3 E7) and no backup (doc-3 E9).
 *
 * Runs with Robolectric only for `org.json`.
 */
@RunWith(RobolectricTestRunner::class)
internal class LexiconDatabaseRulesTest {
    private val lexiconSources =
        Konsist
            .scopeFromProduction()
            .files
            .filter { it.packagee?.name == LexiconDatabase::class.java.name.substringBeforeLast('.') }

    @Test
    fun `the schema of the current version is exported`() {
        val schema = File("schemas/${LexiconDatabase::class.java.name}/${LexiconDatabase.VERSION}.json")

        assertTrue("Commit the exported schema $schema (contract for SG-10.5)", schema.isFile)
        assertEquals(LexiconDatabase.VERSION, JSONObject(schema.readText()).getJSONObject("database").getInt("version"))
    }

    @Test
    fun `the lexicon sources are found`() {
        assertTrue(lexiconSources.any { it.name == "LexiconDao" })
    }

    @Test
    fun `the app has no code that writes to the lexicon database`() {
        val writing = listOf("Insert", "Update", "Delete", "Upsert", "RawQuery").map { "androidx.room.$it" }
        val offenders =
            lexiconSources.filter { file ->
                file.imports.any { it.name in writing } || "execSQL" in file.text || "writableDatabase" in file.text
            }

        assertTrue("The lexicon is read-only (doc-3 E7): ${offenders.map { it.path }}", offenders.isEmpty())
    }

    @Test
    fun `every lexicon query is a SELECT`() {
        val queries =
            lexiconSources
                .flatMap { QUERY.findAll(it.text).map { match -> match.groupValues[1] }.toList() }

        assertTrue("No queries found", queries.isNotEmpty())
        queries.forEach { assertTrue("Not a read query: $it", it.trimStart().startsWith("SELECT ")) }
    }

    @Test
    fun `auto backup includes the learner database and nothing of the lexicon`() {
        listOf("data_extraction_rules.xml", "backup_rules.xml").forEach { name ->
            val paths = includedPaths(File("src/main/res/xml/$name"))

            assertTrue("$name does not back up the learner database", LearnerDatabase.FILE_NAME in paths)
            assertTrue(
                "$name backs up more than the learner database: $paths",
                paths.all { it == LearnerDatabase.FILE_NAME || it.startsWith("${LearnerDatabase.FILE_NAME}-") },
            )
            assertTrue("$name mentions the lexicon", paths.none { it.startsWith(LexiconDatabase.FILE_NAME) })
        }
    }

    /** Paths of all include rules; the rules only include, so everything else is not backed up. */
    private fun includedPaths(file: File): List<String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val includes = document.getElementsByTagName("include")
        assertEquals("$file must not use exclude rules", 0, document.getElementsByTagName("exclude").length)
        return (0 until includes.length).map { (includes.item(it) as Element).getAttribute("path") }
    }

    private companion object {
        val QUERY = Regex("""@Query\(\s*"([^"]*)"""")
    }
}
