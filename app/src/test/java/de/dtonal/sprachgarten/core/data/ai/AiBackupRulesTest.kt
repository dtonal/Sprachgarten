package de.dtonal.sprachgarten.core.data.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** The API key and the daily count stay out of the backup (doc-3 E16): the rules only include databases. */
internal class AiBackupRulesTest {
    @Test
    fun `the backup rules include neither preferences nor the files of the ai connection`() {
        listOf("data_extraction_rules.xml", "backup_rules.xml").forEach { name ->
            val document =
                DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                    File("src/main/res/xml/$name"),
                )
            assertEquals("$name must not use exclude rules", 0, document.getElementsByTagName("exclude").length)
            val includes = document.getElementsByTagName("include")
            val rules = (0 until includes.length).map { includes.item(it) as Element }

            assertTrue("$name includes more than databases", rules.all { it.getAttribute("domain") == "database" })
            val paths = rules.map { it.getAttribute("path") }
            listOf(EncryptedApiKeyStore.FILE_NAME, PreferencesAiQuotaStore.FILE_NAME).forEach { file ->
                assertTrue("$name includes $file", paths.none { it.startsWith(file) })
            }
        }
    }
}
