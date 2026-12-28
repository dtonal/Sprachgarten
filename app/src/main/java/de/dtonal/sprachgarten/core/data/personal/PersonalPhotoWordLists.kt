package de.dtonal.sprachgarten.core.data.personal

import de.dtonal.sprachgarten.core.data.content.PhotoWordLists
import de.dtonal.sprachgarten.core.learner.WishFinding
import de.dtonal.sprachgarten.core.learner.WishKey
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import javax.inject.Inject

/** [PhotoWordLists] on the reservations of [VocabularyRepository] and the wishes of [LexiconWishRepository]. */
internal class PersonalPhotoWordLists
    @Inject
    constructor(
        private val vocabulary: VocabularyRepository,
        private val wishes: LexiconWishRepository,
    ) : PhotoWordLists {
        override suspend fun reserved(): List<String> = vocabulary.reservedIds()

        override suspend fun reserve(entryId: String) = vocabulary.reserve(entryId)

        override suspend fun collect(finding: WishFinding) {
            wishes.add(finding)
        }

        override suspend fun cancelReservation(entryId: String) {
            vocabulary.cancel(entryId)
        }

        override suspend fun withdraw(
            language: String,
            lemma: String,
            partOfSpeech: PartOfSpeech,
        ) = wishes.withdraw(WishKey.of(language, lemma, partOfSpeech))

        override suspend fun linkOwnWord(
            language: String,
            lemma: String,
            partOfSpeech: PartOfSpeech,
            personalId: String,
        ) {
            val key = WishKey.of(language, lemma, partOfSpeech)
            wishes.wishes(language).find { it.key == key }?.let { wishes.link(it.id, personalId) }
        }
    }
