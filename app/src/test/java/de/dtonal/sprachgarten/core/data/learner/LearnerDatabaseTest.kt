package de.dtonal.sprachgarten.core.data.learner

import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Base for tests against a fresh in-memory learner database, run on the JVM with Robolectric. */
@RunWith(RobolectricTestRunner::class)
internal abstract class LearnerDatabaseTest {
    protected lateinit var database: LearnerDatabase

    @Before
    fun openDatabase() {
        database = LearnerDatabase.inMemory(ApplicationProvider.getApplicationContext())
    }

    @After
    fun closeDatabase() {
        database.close()
    }
}
