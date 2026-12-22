package de.dtonal.sprachgarten.core.data.lexicon

import com.lemonappdev.konsist.api.Konsist
import de.dtonal.sprachgarten.core.data.learner.LearnerDatabase
import de.dtonal.sprachgarten.core.data.personal.PersonalDatabase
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
    fun `each backup mode includes exactly the two durable databases and their WAL files`() {
        val expected = listOf(LearnerDatabase.FILE_NAME, PersonalDatabase.FILE_NAME).flatMap { listOf(it, "$it-wal") }
        val modes =
            mapOf(
                "data_extraction_rules.xml" to listOf("cloud-backup", "device-transfer"),
                "backup_rules.xml" to listOf("full-backup-content"),
            )
        modes.forEach { (name, sections) ->
            val document =
                DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                    File("src/main/res/xml/$name"),
                )
            assertEquals(0, document.getElementsByTagName("exclude").length)
            assertEquals(expected.size * sections.size, document.getElementsByTagName("include").length)
            sections.forEach { section ->
                val includes =
                    (
                        document
                            .getElementsByTagName(
                                section,
                            ).item(0) as Element
                    ).getElementsByTagName("include")
                val paths =
                    (0 until includes.length).map {
                        val rule = includes.item(it) as Element
                        assertEquals("database", rule.getAttribute("domain"))
                        rule.getAttribute("path")
                    }
                assertEquals(section, expected.sorted(), paths.sorted())
            }
        }
    }

    private companion object {
        val QUERY = Regex("""@Query\(\s*"([^"]*)"""")
    }
}
