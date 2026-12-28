package de.dtonal.sprachgarten.core.data.anki

import de.dtonal.sprachgarten.core.model.AnkiDeck
import de.dtonal.sprachgarten.core.model.AnkiNote

/** Whether AnkiDroid can be read on this device (doc-3 E21). */
enum class AnkiAvailability {
    READY,
    NOT_INSTALLED,

    /** Older than 2.24.0: the learning-state columns are missing. */
    TOO_OLD,

    /** The learner has not granted the access to AnkiDroid's database. */
    NO_PERMISSION,
}

/** Why an access to AnkiDroid failed. */
enum class AnkiFailure {
    NOT_INSTALLED,
    TOO_OLD,
    NO_PERMISSION,

    /** The note has no cards any more, e.g. it was deleted in Anki. */
    NOTE_MISSING,

    /** AnkiDroid accepted the request, but a card is still not suspended afterwards. */
    NOT_SUSPENDED,

    /** AnkiDroid refused or broke off the request, e.g. its storage is not set up. */
    FAILED,
}

/** Outcome of an access to AnkiDroid; failures are reported, never swallowed. */
sealed interface AnkiResult<out T> {
    data class Success<T>(
        val value: T,
    ) : AnkiResult<T>

    data class Failure(
        val reason: AnkiFailure,
    ) : AnkiResult<Nothing>
}

/**
 * Access to AnkiDroid on the same device (doc-3 E21). Reads decks, notes and their cards with the
 * learning state; writes only to suspend the cards of a note taken over. Never stores Anki content.
 */
interface AnkiDroid {
    /** Checked on every call; the learner may install, update or revoke meanwhile. */
    fun availability(): AnkiAvailability

    /** The decks to choose from, without filtered decks, sorted by name. */
    suspend fun decks(): AnkiResult<List<AnkiDeck>>

    /** The notes with a card in one of [deckIds] and their cards from these decks; empty for no decks. */
    suspend fun notes(deckIds: Set<Long>): AnkiResult<List<AnkiNote>>

    /**
     * Suspends all cards of the note [noteId] and reads them back: succeeds only if every card is
     * suspended afterwards, because AnkiDroid catches errors while suspending silently.
     */
    suspend fun suspendNote(noteId: Long): AnkiResult<Unit>
}

/** Version check of AnkiDroid by its version name, e.g. "2.24.0" or "2.24.0beta2". */
internal object AnkiDroidVersion {
    private val leadingNumbers = Regex("""^(\d+)\.(\d+)(?:\.(\d+))?""")

    /** False for an unreadable name: then the learning-state columns cannot be relied on. */
    fun supportsLearningState(versionName: String?): Boolean {
        val match = versionName?.let { leadingNumbers.find(it.trim()) } ?: return false
        val version = match.groupValues.drop(1).map { it.toIntOrNull() ?: 0 }
        val minimum = AnkiDroidContract.MIN_VERSION
        for (index in minimum.indices) {
            if (version[index] != minimum[index]) return version[index] > minimum[index]
        }
        return true
    }
}
