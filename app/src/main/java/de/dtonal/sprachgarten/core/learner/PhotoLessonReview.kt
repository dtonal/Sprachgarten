package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus

/** The groups of the result of a photo lesson (doc-13 P1 step 6). */
enum class PhotoWordGroup {
    /** "Neu für dich": found, without progress; reserved for the training if ticked (P3.3). */
    NEW,

    /** "Kennst du schon": found, in training or mastered; information only. */
    KNOWN,

    /** "Nicht im Lexikon": neither in the lexicon nor an own word; collected if ticked (P4.2). */
    NOT_IN_LEXICON,
}

/** Why a found word is not reserved again (P3.3, doc-4 R5.1); the result shows the mark. */
enum class PhotoWordMark {
    PAUSED,
    BLOCKED,
    IGNORED,
}

/**
 * What the result shows of an entry a photo word can be (doc-13 P1 step 6, P3.2).
 *
 * @property baseForm as the language module shows it, nouns with article
 * @property reserved the entry is on the waiting list already; it keeps its place (P3.3)
 */
data class PhotoEntryInfo(
    val entryId: String,
    val baseForm: String,
    val meaning: String,
    val status: LearningStatus,
    val mark: PhotoWordMark?,
    val reserved: Boolean,
) {
    val personal: Boolean get() = entryId.startsWith("personal:")

    /** The word can go on the waiting list: no progress, not held, not ignored (P3.3). */
    val reservable: Boolean get() = status == LearningStatus.UNKNOWN && mark == null
}

/**
 * The decisions of an earlier taking over of the lesson (P7.3), by word number; the latest one counts.
 *
 * @property collected numbers already on the collection list; a further taking over does not count them again
 */
data class PhotoPreviousTake(
    val practised: Set<Int>,
    val reserved: Set<Int>,
    val collected: Set<Int>,
)

/**
 * The ticks of Person A on the result (P1 step 6): which words are practised ("Nicht üben" takes a
 * word out), reserved, collected, and the reading picked for an ambiguous word (P3.2).
 */
data class PhotoSelection(
    val practised: Set<Int>,
    val reserve: Set<Int>,
    val collect: Set<Int>,
    val choices: Map<Int, String>,
)

/**
 * The result of a photo lesson before practising (doc-13 P1 step 6, P3.2, P3.3, P4): the words with
 * what is known about their entries, grouped by the entry that counts now, and the rules for the
 * ticks. Pure logic without storage; the service applies a [PhotoSelection] (P10.4).
 *
 * @property entries what is known about every entry a word was matched to or can be picked as
 * @property previous the latest taking over of the lesson, null before the first one
 * @property ownWords numbers of the words taken over as an own word (P4.3)
 */
data class PhotoLessonReview(
    val lesson: CheckedPhotoLesson,
    val entries: Map<String, PhotoEntryInfo>,
    val previous: PhotoPreviousTake?,
    val ownWords: Set<Int> = emptySet(),
) {
    /** The entry that counts for [word] with [selection]: the found one or the picked reading. */
    fun entryOf(
        word: PhotoLessonWord,
        selection: PhotoSelection,
    ): PhotoEntryInfo? =
        when (val match = word.match) {
            is PhotoWordMatch.Found -> {
                entries[match.entryId]
            }

            is PhotoWordMatch.Ambiguous -> {
                selection.choices[word.number]?.takeIf { it in match.entryIds }?.let(
                    entries::get,
                )
            }

            PhotoWordMatch.NotFound -> {
                null
            }
        }

    /** The readings to pick from for an ambiguous word, in the order of the match; empty otherwise. */
    fun readings(word: PhotoLessonWord): List<PhotoEntryInfo> =
        (word.match as? PhotoWordMatch.Ambiguous)?.entryIds?.mapNotNull(entries::get).orEmpty()

    /**
     * The group of [word] with [selection]. An ambiguous word without a pick shows in [PhotoWordGroup.NEW]
     * with its readings, so Person A can pick one.
     */
    fun group(
        word: PhotoLessonWord,
        selection: PhotoSelection,
    ): PhotoWordGroup {
        if (word.match == PhotoWordMatch.NotFound) return PhotoWordGroup.NOT_IN_LEXICON
        val entry = entryOf(word, selection) ?: return PhotoWordGroup.NEW
        return if (entry.status == LearningStatus.IN_TRAINING || entry.status == LearningStatus.MASTERED) {
            PhotoWordGroup.KNOWN
        } else {
            PhotoWordGroup.NEW
        }
    }

    /** The ticks shown first: from the archive (deselected words, picks) and the latest taking over. */
    fun initialSelection(
        excluded: Set<Int>,
        choices: Map<Int, String>,
    ): PhotoSelection {
        val base = PhotoSelection(emptySet(), emptySet(), emptySet(), choices)
        val practised = mutableSetOf<Int>()
        val reserve = mutableSetOf<Int>()
        val collect = mutableSetOf<Int>()
        lesson.words.forEach { word ->
            val number = word.number
            val ambiguousWithoutPick = word.match is PhotoWordMatch.Ambiguous && entryOf(word, base) == null
            if (number !in excluded && !ambiguousWithoutPick) practised += number
            val entry = entryOf(word, base)
            when {
                entry?.reserved == true -> reserve += number
                entry?.reservable == true && (previous == null || number in previous.reserved) -> reserve += number
            }
            if (collectable(word) && (previous == null || number in previous.collected)) collect += number
        }
        return PhotoSelection(practised, reserve, collect, choices)
    }

    /** "Nicht üben" or practising again; a word that is not practised is neither reserved nor collected. */
    fun withPractised(
        selection: PhotoSelection,
        number: Int,
        practised: Boolean,
    ): PhotoSelection {
        val word = lesson.word(number) ?: return selection
        if (practised && word.match is PhotoWordMatch.Ambiguous && entryOf(word, selection) == null) return selection
        return selection.copy(practised = if (practised) selection.practised + number else selection.practised - number)
    }

    /** Ticks or unticks "Zum Training vormerken"; an entry already reserved or not reservable stays as it is. */
    fun withReserve(
        selection: PhotoSelection,
        number: Int,
        reserve: Boolean,
    ): PhotoSelection {
        val entry = lesson.word(number)?.let { entryOf(it, selection) } ?: return selection
        if (entry.reserved || !entry.reservable) return selection
        return selection.copy(reserve = if (reserve) selection.reserve + number else selection.reserve - number)
    }

    /** A word that goes on the collection list if ticked: not in the lexicon, or taken over as an own word (P4.2). */
    fun collectable(word: PhotoLessonWord): Boolean = word.match == PhotoWordMatch.NotFound || ownWord(word.number)

    /** Ticks or unticks "Für das Lexikon sammeln"; only for a [collectable] word not collected before. */
    fun withCollect(
        selection: PhotoSelection,
        number: Int,
        collect: Boolean,
    ): PhotoSelection {
        val word = lesson.word(number) ?: return selection
        if (!collectable(word) || alreadyCollected(number)) return selection
        return selection.copy(collect = if (collect) selection.collect + number else selection.collect - number)
    }

    /**
     * Picks [entryId] for an ambiguous word, or no reading for null (P3.2). Without a pick the word
     * is not practised; with one it is, and it is reserved if it can be.
     */
    fun withChoice(
        selection: PhotoSelection,
        number: Int,
        entryId: String?,
    ): PhotoSelection {
        val word = lesson.word(number) ?: return selection
        val match = word.match as? PhotoWordMatch.Ambiguous ?: return selection
        if (entryId != null && entryId !in match.entryIds) return selection
        val choices = if (entryId == null) selection.choices - number else selection.choices + (number to entryId)
        val picked = selection.copy(choices = choices, reserve = selection.reserve - number)
        if (entryId == null) return picked.copy(practised = picked.practised - number)
        val entry = entries[entryId]
        return picked.copy(
            practised = picked.practised + number,
            reserve =
                if (entry?.reserved == true ||
                    entry?.reservable == true
                ) {
                    picked.reserve + number
                } else {
                    picked.reserve
                },
        )
    }

    /** The word was collected with an earlier taking over (P7.3); it is not counted again. */
    fun alreadyCollected(number: Int): Boolean = previous?.collected?.contains(number) == true

    /** The word was taken over as an own word (P4.3). */
    fun ownWord(number: Int): Boolean = number in ownWords

    /**
     * The words to put on the waiting list with [selection], in the order of the lesson (P3.3): ticked,
     * practised, reservable and not reserved yet. Returns their entry ids.
     */
    fun toReserve(selection: PhotoSelection): List<String> =
        lesson.words
            .filter { it.number in selection.practised && it.number in selection.reserve }
            .mapNotNull { entryOf(it, selection) }
            .filter { it.reservable && !it.reserved }
            .map { it.entryId }
            .distinct()

    /** The words to collect with [selection] (P4.2): ticked, practised, [collectable], not collected before. */
    fun toCollect(selection: PhotoSelection): List<PhotoLessonWord> =
        lesson.words.filter {
            collectable(it) &&
                it.number in selection.practised &&
                it.number in selection.collect &&
                !alreadyCollected(it.number)
        }

    companion object {
        /** The mark of an entry from its status and its hold (doc-4 R5, R5.1). */
        fun mark(
            status: LearningStatus,
            hold: HoldKind?,
        ): PhotoWordMark? =
            when {
                hold == HoldKind.BLOCKED -> PhotoWordMark.BLOCKED
                hold == HoldKind.PAUSED -> PhotoWordMark.PAUSED
                status == LearningStatus.IGNORED -> PhotoWordMark.IGNORED
                else -> null
            }
    }
}
