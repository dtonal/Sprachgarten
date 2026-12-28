package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.AiEs.BASE
import de.dtonal.sprachgarten.core.learner.AiEs.PERF
import de.dtonal.sprachgarten.core.learner.AiEs.PLURAL
import de.dtonal.sprachgarten.core.learner.Photo.answer
import de.dtonal.sprachgarten.core.learner.Photo.photoWord
import de.dtonal.sprachgarten.core.learner.Photo.sentence
import de.dtonal.sprachgarten.core.learner.Photo.text
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Check of an answer to a photo, match with the lexicon and check of its sentences (doc-13 P3.1, P3.2, P6.3). */
class PhotoLessonCheckTest {
    private fun index(vararg extra: LexiconEntry) = FormIndex(AiEs.entries + extra, AiEs.tables, SpanishLanguageModule)

    private fun match(
        word: JsonObject,
        checker: PhotoLessonChecker = Photo.checker(),
        choices: Map<Int, String> = emptyMap(),
    ): PhotoWordMatch {
        val result = checker.check(answer(listOf(word)), choices)
        return requireNotNull(result.lesson) { "Not accepted: $result" }.words.single().match
    }

    /** The single sentence of an answer with [words]: the accepted sentence or the reason it was dropped. */
    private fun sentenceResult(
        words: List<JsonObject>,
        sentence: JsonObject,
        checker: PhotoLessonChecker = Photo.checker(),
    ): Pair<CheckedPhotoSentence?, AiRejectReason?> {
        val result = checker.check(answer(words, sentences = listOf(sentence)))
        val lesson = requireNotNull(result.lesson) { "Not accepted: $result" }
        val reason = result.rejections.singleOrNull { it.part == PhotoPart.SENTENCE }?.reason
        return lesson.sentences.singleOrNull() to reason
    }

    private fun accepted(
        words: List<JsonObject>,
        sentence: JsonObject,
        checker: PhotoLessonChecker = Photo.checker(),
    ): CheckedPhotoSentence {
        val (accepted, reason) = sentenceResult(words, sentence, checker)
        assertNull(reason)
        return requireNotNull(accepted)
    }

    private fun rejected(
        words: List<JsonObject>,
        sentence: JsonObject,
        checker: PhotoLessonChecker = Photo.checker(),
    ): AiRejectReason {
        val (accepted, reason) = sentenceResult(words, sentence, checker)
        assertNull(accepted)
        return requireNotNull(reason)
    }

    // P3.1: the answer as a whole

    @Test
    fun `an answer that does not fit as a whole is invalid`() {
        val casa = photoWord("casa", gender = "f", meaning = "das Haus")
        val answers =
            listOf(
                "no json",
                "[]",
                answer(listOf(casa), formatVersion = 2),
                answer(listOf(casa), status = "maybe"),
                answer(listOf(casa), scene = " "),
                """{"formatVersion": 1, "status": "ok", "scene": "Markt", "words": [], "texts": []}""",
                answer(List(13) { photoWord("palabra$it") }),
                answer(listOf(casa), texts = List(7) { text("Texto $it") }),
                answer(listOf(casa), sentences = List(9) { sentence("casa", "Mi [[casa]] $it.") }),
            )
        answers.forEach { json ->
            val result = Photo.checker().check(json)
            assertEquals(json, PhotoCheckOutcome.INVALID, result.outcome)
            assertNull(result.lesson)
        }
    }

    @Test
    fun `nothing_found, unsuitable and an answer without valid words are told apart`() {
        val checker = Photo.checker()
        assertEquals(
            PhotoCheckOutcome.NOTHING_FOUND,
            checker
                .check(
                    """{"formatVersion": 1, "status": "nothing_found", "scene": "", "words": [], "texts": [], "sentences": []}""",
                ).outcome,
        )
        assertEquals(PhotoCheckOutcome.UNSUITABLE, checker.check(answer(emptyList(), status = "unsuitable")).outcome)
        assertEquals(PhotoCheckOutcome.NO_WORDS, checker.check(answer(emptyList())).outcome)
        val allFail = checker.check(answer(listOf(photoWord(""), photoWord("rojo", pos = "colour"))))
        assertEquals(PhotoCheckOutcome.NO_WORDS, allFail.outcome)
        assertEquals(2, allFail.rejections.size)
        assertNull(allFail.lesson)
    }

    // P3.1: single words, texts

    @Test
    fun `a word that fails is dropped alone with its reason`() {
        val result =
            Photo.checker().check(
                answer(
                    listOf(
                        photoWord("casa", gender = "f", meaning = "das Haus"),
                        photoWord("", meaning = "leer"),
                        photoWord("sol", pos = "thing"),
                        photoWord("rojo", pos = "adjective", gender = "m"),
                        photoWord("Casa ", gender = "f", meaning = "das Haus"),
                        photoWord("sol", meaning = " "),
                        photoWord("sol", gender = "x"),
                    ),
                ),
            )
        assertEquals(PhotoCheckOutcome.ACCEPTED, result.outcome)
        assertEquals(listOf(0), result.lesson!!.words.map { it.number })
        assertEquals(
            listOf(
                PhotoRejection(PhotoPart.WORD, 1, AiRejectReason.SCHEMA),
                PhotoRejection(PhotoPart.WORD, 2, AiRejectReason.SCHEMA),
                PhotoRejection(PhotoPart.WORD, 3, AiRejectReason.FIELD_MISMATCH),
                PhotoRejection(PhotoPart.WORD, 4, AiRejectReason.DUPLICATE),
                PhotoRejection(PhotoPart.WORD, 5, AiRejectReason.SCHEMA),
                PhotoRejection(PhotoPart.WORD, 6, AiRejectReason.SCHEMA),
            ),
            result.rejections,
        )
    }

    @Test
    fun `fields of a word are read as the service gave them, alternatives cleaned`() {
        val lesson =
            Photo.lesson(
                answer(
                    listOf(
                        photoWord(
                            "kiwi",
                            gender = "m",
                            meaning = "die Kiwi",
                            form = "Kiwis",
                            alternatives = listOf("kivi", "Kiwi", "kivi"),
                        ),
                    ),
                ),
            )
        val draft = lesson.words.single().draft
        assertEquals("Kiwis", draft.form)
        assertEquals(PartOfSpeech.NOUN, draft.partOfSpeech)
        assertEquals(Gender.MASCULINE, draft.gender)
        assertEquals(listOf("kivi"), draft.alternatives)
        assertEquals(PhotoWordSource.TEXT, draft.source)
    }

    @Test
    fun `texts need a translation and are dropped alone`() {
        val result =
            Photo.checker().check(
                answer(
                    listOf(photoWord("casa", gender = "f", meaning = "das Haus")),
                    texts = listOf(text("Casa en venta", "Haus zu verkaufen"), text("Sin traducción", " ")),
                ),
            )
        assertEquals(listOf(PhotoText("Casa en venta", "Haus zu verkaufen")), result.lesson!!.texts)
        assertEquals(listOf(PhotoRejection(PhotoPart.TEXT, 1, AiRejectReason.SCHEMA)), result.rejections)
    }

    @Test
    fun `a photo without text is a full lesson with words in the lemma`() {
        val json =
            answer(
                listOf(
                    photoWord("sol", gender = "m", meaning = "die Sonne"),
                    photoWord("rojo", pos = "adjective", meaning = "rot"),
                ),
                sentences = listOf(sentence("sol", "El [[sol]] es rojo.")),
            )
        val lesson = Photo.lesson(json)
        assertEquals(emptyList<PhotoText>(), lesson.texts)
        assertEquals(listOf(AiEs.sol.id, AiEs.rojo.id), lesson.words.map { it.entryId })
        assertTrue(lesson.words.all { it.draft.source == PhotoWordSource.IMAGE && it.draft.form == null })
        assertEquals(
            "El [[sol]] es rojo.",
            lesson.sentences
                .single()
                .sentence.text,
        )
    }

    // P3.2: match

    @Test
    fun `the form on the photo goes before the lemma`() {
        assertEquals(PhotoWordMatch.Found(AiEs.casa.id), match(photoWord("casa", form = "casas")))
        assertEquals(PhotoWordMatch.Found(AiEs.hablar.id), match(photoWord("hablar", pos = "verb", form = "Habla")))
        // A form of another part of speech does not count; the lemma decides.
        assertEquals(PhotoWordMatch.Found(AiEs.sol.id), match(photoWord("sol", form = "habla")))
        // The lemma is found among the alternatives as well.
        assertEquals(PhotoWordMatch.Found(AiEs.video.id), match(photoWord("video")))
    }

    @Test
    fun `only the part of speech of the service counts`() {
        assertEquals(PhotoWordMatch.NotFound, match(photoWord("rojo", pos = "noun", meaning = "das Rot")))
    }

    @Test
    fun `a lemma without a form looks at lemmas only, not at cells`() {
        // "roja" is only a cell of rojo, so the image word "roja" is not found; the form on the photo is.
        assertEquals(PhotoWordMatch.NotFound, match(photoWord("roja", pos = "adjective", meaning = "rot")))
        assertEquals(
            PhotoWordMatch.Found(AiEs.rojo.id),
            match(photoWord("rojo", pos = "adjective", form = "roja", meaning = "rot")),
        )
    }

    @Test
    fun `a homograph is decided by the meaning, otherwise the learner picks`() {
        val seat =
            word(
                "es-200",
                "banco",
                PartOfSpeech.NOUN,
                listOf("die Bank", "die Sitzbank"),
                genders = listOf(Gender.MASCULINE),
            )
        val money =
            word(
                "es-201",
                "banco",
                PartOfSpeech.NOUN,
                listOf("die Bank", "das Geldinstitut"),
                genders = listOf(Gender.MASCULINE),
            )
        val checker = Photo.checker(index(seat, money))
        assertEquals(PhotoWordMatch.Found(money.id), match(photoWord("banco", meaning = "das Geldinstitut"), checker))
        assertEquals(PhotoWordMatch.Found(seat.id), match(photoWord("banco", meaning = "Sitzbank"), checker))
        val both = PhotoWordMatch.Ambiguous(listOf(seat.id, money.id))
        assertEquals(both, match(photoWord("banco", meaning = "die Bank"), checker))
        assertEquals(both, match(photoWord("banco", meaning = "der Stuhl"), checker))
        // The pick of the learner, also when the lesson is opened again; a pick that does not fit is ignored.
        assertEquals(
            PhotoWordMatch.Found(seat.id),
            match(
                photoWord("banco", meaning = "die Bank"),
                checker,
                mapOf(0 to seat.id),
            ),
        )
        assertEquals(both, match(photoWord("banco", meaning = "die Bank"), checker, mapOf(0 to AiEs.sol.id)))
    }

    @Test
    fun `an own word in training or put aside goes before the same lexicon word`() {
        val lexicon = word("es-210", "mesa", PartOfSpeech.NOUN, listOf("der Tisch"), genders = listOf(Gender.FEMININE))
        val own =
            word("personal:es:1", "mesa", PartOfSpeech.NOUN, listOf("der Tisch"), genders = listOf(Gender.FEMININE))
        val index = index(lexicon, own)
        val mesa = photoWord("mesa", gender = "f", meaning = "der Tisch")
        assertEquals(PhotoWordMatch.Found(own.id), match(mesa, Photo.checker(index, preferredOwnWords = setOf(own.id))))
        assertEquals(PhotoWordMatch.Ambiguous(listOf(lexicon.id, own.id)), match(mesa, Photo.checker(index)))
        // Another meaning is another word: the lexicon entry stays a candidate.
        val otherOwn = own.copy(meanings = listOf("die Tafel"))
        val withOther = Photo.checker(index(lexicon, otherOwn), preferredOwnWords = setOf(own.id))
        assertEquals(PhotoWordMatch.Found(lexicon.id), match(mesa, withOther))
    }

    @Test
    fun `an own word taken over with another lemma is found through the choice of the lesson`() {
        val own =
            word(
                "personal:es:2",
                "mesita",
                PartOfSpeech.NOUN,
                listOf("der kleine Tisch"),
                genders = listOf(Gender.FEMININE),
            )
        val checker = Photo.checker(index(own))
        val mesa = photoWord("mesa", gender = "f", meaning = "der Tisch")
        assertEquals(PhotoWordMatch.NotFound, match(mesa, checker))
        assertEquals(PhotoWordMatch.Found(own.id), match(mesa, checker, mapOf(0 to own.id)))
        // Another part of speech, a lexicon id or an own word that is gone does not count.
        assertEquals(PhotoWordMatch.NotFound, match(photoWord("mesa", pos = "verb"), checker, mapOf(0 to own.id)))
        assertEquals(PhotoWordMatch.NotFound, match(mesa, checker, mapOf(0 to AiEs.casa.id)))
        assertEquals(PhotoWordMatch.NotFound, match(mesa, checker, mapOf(0 to "personal:es:gone")))
    }

    @Test
    fun `a deprecated entry counts as not found`() {
        val tomate = word("es-220", "tomate", PartOfSpeech.NOUN, listOf("die Tomate"), deprecated = true)
        assertEquals(
            PhotoWordMatch.NotFound,
            match(photoWord("tomate", meaning = "die Tomate"), Photo.checker(index(tomate))),
        )
    }

    @Test
    fun `a word not found is matched again with the lexicon of a later opening`() {
        val json = answer(listOf(photoWord("mesa", gender = "f", meaning = "der Tisch")))
        assertEquals(
            PhotoWordMatch.NotFound,
            Photo
                .lesson(json)
                .words
                .single()
                .match,
        )
        val mesa = word("es-210", "mesa", PartOfSpeech.NOUN, listOf("der Tisch"))
        assertEquals(
            PhotoWordMatch.Found(mesa.id),
            Photo
                .lesson(json, Photo.checker(index(mesa)))
                .words
                .single()
                .match,
        )
    }

    // P6.3: sentences

    @Test
    fun `words of the lesson count as known in its sentences`() {
        val camarero = photoWord("camarero", gender = "m", meaning = "der Kellner")
        val cafe = photoWord("café", gender = "m", meaning = "das Café")
        val sentence = sentence("camarero", "El [[camarero]] entra en el café.", fromPhoto = true)
        val checked = accepted(listOf(camarero, cafe), sentence)
        assertEquals(0, checked.word)
        assertTrue(checked.fromPhoto)
        assertEquals(listOf("camarero"), checked.acceptedForms)
        // Without café in the lesson the sentence has an unknown word.
        assertEquals(AiRejectReason.UNKNOWN_WORD, rejected(listOf(camarero), sentence))
    }

    @Test
    fun `a word not found counts as known outside the gap`() {
        val rojo = photoWord("rojo", pos = "adjective", form = "roja", meaning = "rot")
        val mesa = photoWord("mesa", gender = "f", meaning = "der Tisch")
        val checked = accepted(listOf(rojo, mesa), sentence("rojo", "La mesa es [[roja]]."))
        assertEquals("f.sg", checked.cell)
        assertTrue(BASE in checked.sentence.units && AiEs.ADJ in checked.sentence.units)
    }

    @Test
    fun `a word not found is marked only in its lemma or an alternative`() {
        val kiwi = photoWord("kiwi", gender = "m", meaning = "die Kiwi", alternatives = listOf("kivi"))
        val words = listOf(kiwi)
        assertEquals(listOf("kiwi"), accepted(words, sentence("kiwi", "El [[kiwi]] es rojo.")).acceptedForms)
        val alternative =
            accepted(words, sentence("kiwi", "El [[kivi]] es rojo.", otherForms = listOf("kiwi", "kiwis")))
        assertEquals(listOf("kivi", "kiwi"), alternative.acceptedForms)
        // An inflected form cannot be checked without a form table.
        assertEquals(AiRejectReason.TARGET_FORM, rejected(words, sentence("kiwi", "El [[kiwis]] es rojo.")))
    }

    @Test
    fun `a form with a locked unit is never graded`() {
        val casa = photoWord("casa", gender = "f", meaning = "das Haus", form = "casas")
        val plural = sentence("casa", "Mi [[casas]] es pequeña.", units = listOf(BASE, PLURAL))
        assertEquals("pl", accepted(listOf(casa), plural).cell)
        // The marked form needs a locked unit.
        val withoutPlural = Photo.checker(learner = AiEs.learner.copy(unlockedUnits = AiEs.unlocked - PLURAL))
        assertEquals(
            AiRejectReason.TARGET_FORM,
            rejected(listOf(casa), sentence("casa", "Mi [[casas]] es pequeña."), withoutPlural),
        )
        // A word outside the gap or a unit of the list is locked: the perfect.
        val camarero = photoWord("camarero", gender = "m", meaning = "der Kellner")
        assertEquals(
            AiRejectReason.LOCKED_UNIT,
            rejected(listOf(camarero), sentence("camarero", "Ayer he hablado con el [[camarero]].")),
        )
        assertEquals(
            AiRejectReason.LOCKED_UNIT,
            rejected(listOf(camarero), sentence("camarero", "El [[camarero]] habla.", units = listOf(BASE, PERF))),
        )
    }

    @Test
    fun `sentences are dropped one by one with their reason`() {
        val result =
            Photo.checker().check(
                answer(
                    listOf(
                        photoWord("sol", gender = "m", meaning = "die Sonne"),
                        photoWord("rojo", pos = "adjective", meaning = "rot"),
                    ),
                    sentences =
                        listOf(
                            sentence("sol", "El [[sol]] es rojo."),
                            sentence("perro", "El [[perro]] es rojo."),
                            sentence("sol", "Mi [[sol]] es rojo."),
                            sentence("rojo", "El sol es [[rojo]]."),
                            sentence("rojo", "El sol es rojo."),
                            sentence("rojo", "El sol es [[rojo]].", units = listOf("es.unbekannt")),
                        ),
                ),
            )
        assertEquals(listOf(0), result.lesson!!.sentences.map { it.word })
        assertEquals(
            listOf(
                PhotoRejection(PhotoPart.SENTENCE, 1, AiRejectReason.UNKNOWN_TARGET),
                PhotoRejection(PhotoPart.SENTENCE, 2, AiRejectReason.NO_ROOM),
                PhotoRejection(PhotoPart.SENTENCE, 3, AiRejectReason.DUPLICATE),
                PhotoRejection(PhotoPart.SENTENCE, 4, AiRejectReason.SCHEMA),
                PhotoRejection(PhotoPart.SENTENCE, 5, AiRejectReason.UNKNOWN_UNIT),
            ),
            result.rejections,
        )
    }

    @Test
    fun `a verb is marked only in the infinitive`() {
        val hablar = photoWord("hablar", pos = "verb", form = "habla", meaning = "sprechen")
        assertEquals(AiRejectReason.TARGET_FORM, rejected(listOf(hablar), sentence("hablar", "Hoy [[habla]].")))
    }

    @Test
    fun `a sentence of an ambiguous word fits if one of its entries fits`() {
        val seat = word("es-200", "banco", PartOfSpeech.NOUN, listOf("die Bank"), genders = listOf(Gender.MASCULINE))
        val money = word("es-201", "banco", PartOfSpeech.NOUN, listOf("die Bank"), genders = listOf(Gender.MASCULINE))
        val checker = Photo.checker(index(seat, money))
        val checked =
            accepted(
                listOf(photoWord("banco", meaning = "die Bank")),
                sentence("banco", "El [[banco]] es rojo."),
                checker,
            )
        assertEquals(listOf("banco"), checked.acceptedForms)
    }
}
