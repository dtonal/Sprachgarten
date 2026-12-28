package de.dtonal.sprachgarten.core.ai

import com.fasterxml.jackson.databind.ObjectMapper
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

internal class FakeAiClientTest {
    private val client = FakeAiClient()
    private val json = ObjectMapper()

    @Test
    fun `gap sentences come in the format of doc-12 I6`() =
        runTest {
            val text = success(AiRequestKind.GAP_SENTENCES).text
            val answer = json.readTree(text)

            assertEquals(1, answer["formatVersion"].asInt())
            val item = answer["items"][0]
            assertEquals("entry", item["target"]["kind"].asText())
            item["sentences"].forEach { sentence ->
                assertEquals(1, Regex("""\[\[[^]]+]]""").findAll(sentence["text"].asText()).count())
                assertTrue(sentence["translation"].asText().isNotBlank())
                assertTrue(sentence["units"].size() > 0)
            }
        }

    @Test
    fun `the story comes in the format of doc-12 I6`() =
        runTest {
            val answer = json.readTree(success(AiRequestKind.STORY).text)

            assertEquals(1, answer["formatVersion"].asInt())
            assertTrue(answer["title"].asText().isNotBlank())
            assertTrue(answer["sentences"].size() >= 4)
            answer["questions"].forEach { question ->
                val options = question["options"].map { it.asText() }
                assertEquals(4, options.toSet().size)
                assertTrue(question["correct"].asInt() in options.indices)
            }
        }

    @Test
    fun `the connection test gets a short answer`() =
        runTest {
            assertEquals(FakeAiClient.SAMPLE_CONNECTION_TEST, success(AiRequestKind.CONNECTION_TEST).text)
        }

    @Test
    fun `the photo lesson comes in the format of doc-13 P2_3`() =
        runTest {
            val answer = json.readTree((client.send(photoRequest(), "sk-test") as AiResult.Success).response.text)

            assertEquals(1, answer["formatVersion"].asInt())
            assertEquals("ok", answer["status"].asText())
            assertTrue(answer["scene"].asText().isNotBlank())
            val wordFields = listOf("form", "lemma", "pos", "gender", "meaning", "alternatives", "source")
            answer["words"].forEach { word ->
                wordFields.forEach { assertTrue("word without $it", word.has(it)) }
                assertTrue(word["source"].asText() in setOf("text", "image"))
                // A word from the image has no form on the photo, one from the text has.
                assertEquals(word["source"].asText() == "image", word["form"].asText().isEmpty())
            }
            assertEquals(setOf("text", "image"), answer["words"].map { it["source"].asText() }.toSet())
            answer["texts"].forEach { assertTrue(it["translation"].asText().isNotBlank()) }
            val lemmas = answer["words"].map { it["lemma"].asText() }
            val sentenceFields = listOf("target", "text", "translation", "otherForms", "units", "names", "fromPhoto")
            answer["sentences"].forEach { sentence ->
                sentenceFields.forEach { assertTrue("sentence without $it", sentence.has(it)) }
                assertTrue(sentence["target"].asText() in lemmas)
                assertEquals(1, Regex("""\[\[[^]]+]]""").findAll(sentence["text"].asText()).count())
            }
            assertEquals(lemmas.size, lemmas.toSet().size)
        }

    @Test
    fun `the reading text comes in the format of doc-15 T2_3, for an image and for a text`() =
        runTest {
            listOf(readingRequest(image = true), readingRequest(image = false)).forEach { request ->
                val text = (client.send(request, "sk-test") as AiResult.Success).response.text
                assertEquals(FakeAiClient.SAMPLE_TEXT_READING, text)
                val answer = json.readTree(text)
                assertEquals(1, answer["formatVersion"].asInt())
                assertEquals("ok", answer["status"].asText())
                assertEquals(false, answer["truncated"].asBoolean())
                assertTrue(answer["title"].asText().isNotBlank())
                val sentences = answer["paragraphs"].flatMap { it["sentences"] }
                assertTrue(sentences.size >= 3)
                sentences.forEach { sentence ->
                    assertTrue(sentence["translation"].asText().isNotBlank())
                    sentence["notes"].forEach { assertTrue(sentence["text"].asText().contains(it["phrase"].asText())) }
                }
                assertTrue("a placeholder", sentences.any { it["text"].asText().contains("[Name]") })
                assertEquals(listOf("barra"), answer["glossary"].map { it["lemma"].asText() })
            }
        }

    @Test
    fun `reading keys bring nothing_found, unsuitable and a cut off text, only for reading texts`() =
        runTest {
            FakeAiClient.READING_STATUS_KEYS.forEach { (key, status) ->
                val answer = json.readTree((client.send(readingRequest(), key) as AiResult.Success).response.text)
                assertEquals(status, answer["status"].asText())
                assertEquals(0, answer["paragraphs"].size())
                assertEquals(0, answer["glossary"].size())
                val photo = json.readTree((client.send(photoRequest(), key) as AiResult.Success).response.text)
                assertEquals("ok", photo["status"].asText())
            }
            val truncated =
                (client.send(readingRequest(), FakeAiClient.READING_TRUNCATED) as AiResult.Success).response.text
            assertEquals(FakeAiClient.SAMPLE_TEXT_READING_TRUNCATED, truncated)
            assertEquals(true, json.readTree(truncated)["truncated"].asBoolean())
            assertEquals(
                FakeAiClient.SAMPLE_PHOTO_LESSON,
                (client.send(photoRequest(), FakeAiClient.READING_TRUNCATED) as AiResult.Success).response.text,
            )
        }

    @Test
    fun `failure keys bring their error`() =
        runTest {
            FakeAiClient.FAILURE_KEYS.forEach { (key, error) ->
                assertEquals(key, AiResult.Failure(error), client.send(request(), key))
                assertEquals(key, AiResult.Failure(error), client.send(photoRequest(), key))
                assertEquals(key, AiResult.Failure(error), client.send(readingRequest(), key))
            }
        }

    @Test
    fun `the invalid json key brings text that is no json`() =
        runTest {
            val result = client.send(request(), FakeAiClient.ERROR_INVALID_JSON) as AiResult.Success

            try {
                json.readTree(result.response.text)
                fail("Expected text that is not JSON")
            } catch (expected: Exception) {
                // as intended
            }
        }

    @Test
    fun `scripted content and the received requests are available to tests`() =
        runTest {
            val scripted = FakeAiClient(content = { "{\"kind\":\"${it.kind}\"}" })

            val result = scripted.send(request(AiRequestKind.GAP_SENTENCES), "sk-test") as AiResult.Success

            assertEquals("{\"kind\":\"GAP_SENTENCES\"}", result.response.text)
            assertEquals(listOf(AiRequestKind.GAP_SENTENCES), scripted.requests.map { it.kind })
        }

    private suspend fun success(kind: AiRequestKind): AiResponse =
        (client.send(request(kind), "sk-test") as AiResult.Success).response
}
