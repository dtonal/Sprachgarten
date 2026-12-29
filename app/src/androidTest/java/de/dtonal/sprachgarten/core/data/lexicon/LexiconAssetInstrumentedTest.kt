package de.dtonal.sprachgarten.core.data.lexicon

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The lexicon asset in the APK, built by the lexicon tool (SG-10.5), opens on a device the way the
 * app opens it (doc-3 E8). Holds for the test lexicon and for the real lexicon from the private
 * folder alike (tools/lexicon/README.md), so it checks only what every lexicon file must satisfy.
 */
@RunWith(AndroidJUnit4::class)
internal class LexiconAssetInstrumentedTest {
    @Test
    fun theShippedLexiconOpensAndEveryEntryReads() =
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val database = LexiconDatabase.open(context)
            try {
                val repository = RoomLexiconRepository(database, Dispatchers.Unconfined)

                assertTrue(repository.version() >= 1)
                assertEquals(LexiconDatabase.VERSION, database.openHelper.readableDatabase.version)
                val spanish = repository.entriesByRank("es")
                assertTrue("No Spanish entries in the asset", spanish.isNotEmpty())
                // Mapping every row checks the column values against the contract.
                (spanish + repository.entriesByRank("sv")).forEach { entry ->
                    assertTrue(entry.id, entry.meanings.isNotEmpty())
                }
            } finally {
                database.close()
            }
        }
}
