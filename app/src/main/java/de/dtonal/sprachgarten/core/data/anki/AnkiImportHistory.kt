package de.dtonal.sprachgarten.core.data.anki

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject

data class AnkiImportSummary(
    val finished: Instant,
    val counts: AnkiImportResult.Done,
)

data class AnkiImportStatus(
    val last: AnkiImportSummary? = null,
    val running: Boolean = false,
    val failure: AnkiFailure? = null,
)

/** Only the last completed run, local to this installation. */
class AnkiImportHistory
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val preferences by lazy { context.getSharedPreferences("anki_import", Context.MODE_PRIVATE) }

        fun load(): AnkiImportSummary? {
            if (!preferences.contains("finished")) return null
            return AnkiImportSummary(
                Instant.ofEpochMilli(preferences.getLong("finished", 0)),
                AnkiImportResult.Done(
                    imported = preferences.getInt("imported", 0),
                    reserved = preferences.getInt("reserved", 0),
                    existing = preferences.getInt("existing", 0),
                    pending = preferences.getInt("pending", 0),
                    postponed = preferences.getInt("postponed", 0),
                    suspendFailed = preferences.getInt("suspend_failed", 0),
                ),
            )
        }

        fun save(summary: AnkiImportSummary) {
            preferences.edit {
                putLong("finished", summary.finished.toEpochMilli())
                putInt("imported", summary.counts.imported)
                putInt("reserved", summary.counts.reserved)
                putInt("existing", summary.counts.existing)
                putInt("pending", summary.counts.pending)
                putInt("postponed", summary.counts.postponed)
                putInt("suspend_failed", summary.counts.suspendFailed)
            }
        }
    }
