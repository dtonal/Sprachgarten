package de.dtonal.sprachgarten.core.ai

import com.anthropic.client.AnthropicClientAsync
import com.anthropic.client.okhttp.AnthropicOkHttpClientAsync
import com.anthropic.core.JsonValue
import com.anthropic.core.RequestOptions
import com.anthropic.errors.AnthropicException
import com.anthropic.errors.AnthropicIoException
import com.anthropic.errors.AnthropicServiceException
import com.anthropic.errors.RateLimitException
import com.anthropic.errors.UnauthorizedException
import com.anthropic.models.messages.Base64ImageSource
import com.anthropic.models.messages.ContentBlockParam
import com.anthropic.models.messages.ImageBlockParam
import com.anthropic.models.messages.JsonOutputFormat
import com.anthropic.models.messages.Message
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.OutputConfig
import com.anthropic.models.messages.StopReason
import com.anthropic.models.messages.TextBlockParam
import com.fasterxml.jackson.databind.ObjectMapper
import kotlinx.coroutines.future.await
import java.io.InterruptedIOException
import java.util.Base64

/**
 * [AiClient] for the Claude API (doc-3 E16), with the official Anthropic SDK. Model, effort and
 * time limit per request kind come from [ClaudeSettings]. The key comes with each request from
 * [AiService]; this class keeps it only in the SDK client it builds for it. An image of the request
 * goes as a base64 image block in front of the text of the user message (doc-13 P2.1).
 *
 * The SDK does not retry: after a timeout, a server error or 429 the next occasion tries again,
 * not this request (doc-12 I9). Tests point [baseUrl] at a mock server and never call the API.
 */
class ClaudeAiClient(
    private val settings: ClaudeSettings,
    private val baseUrl: String? = null,
) : AiClient {
    override val provider = AiProvider.ANTHROPIC

    private var cached: Pair<String, AnthropicClientAsync>? = null

    override suspend fun send(
        request: AiRequest,
        apiKey: String,
    ): AiResult {
        val params =
            try {
                params(request)
            } catch (e: IllegalArgumentException) {
                // A schema that is not JSON is a programming error, not an error of the service.
                throw IllegalStateException("Invalid JSON schema for ${request.kind}", e)
            }
        val started = System.nanoTime()
        return try {
            val options = RequestOptions.builder().timeout(settings.timeoutFor(request.kind)).build()
            val message = clientFor(apiKey).messages().create(params, options).await()
            toResult(message, durationMillis = (System.nanoTime() - started) / NANOS_PER_MILLI)
        } catch (e: UnauthorizedException) {
            AiResult.Failure(AiError.KEY_REJECTED)
        } catch (e: RateLimitException) {
            AiResult.Failure(AiError.RATE_LIMITED)
        } catch (e: AnthropicServiceException) {
            AiResult.Failure(AiError.SERVICE_ERROR)
        } catch (e: AnthropicIoException) {
            AiResult.Failure(
                if (e.causes().any { it is InterruptedIOException }) AiError.TIMEOUT else AiError.NO_NETWORK,
            )
        } catch (e: AnthropicException) {
            // E.g. an answer that does not parse as a message.
            AiResult.Failure(AiError.INVALID_RESPONSE)
        }
    }

    private fun params(request: AiRequest): MessageCreateParams {
        val outputConfig = OutputConfig.builder().effort(OutputConfig.Effort.of(settings.effort))
        request.jsonSchema?.let { outputConfig.format(jsonFormat(it)) }
        val builder =
            MessageCreateParams
                .builder()
                .model(settings.model)
                .maxTokens(request.maxOutputTokens.toLong())
                .system(request.instructions)
                .outputConfig(outputConfig.build())
        val image = request.image
        if (image == null) {
            builder.addUserMessage(request.input)
        } else {
            // Image first, then the text: the documented order for questions about an image.
            builder.addUserMessageOfContentBlockParams(
                listOf(
                    ContentBlockParam.ofImage(imageBlock(image)),
                    ContentBlockParam.ofText(TextBlockParam.builder().text(request.input).build()),
                ),
            )
        }
        return builder.build()
    }

    private fun imageBlock(image: AiImage): ImageBlockParam =
        ImageBlockParam.of(
            Base64ImageSource
                .builder()
                .mediaType(Base64ImageSource.MediaType.of(image.mediaType.mimeType))
                .data(Base64.getEncoder().encodeToString(image.data))
                .build(),
        )

    private fun jsonFormat(schema: String): JsonOutputFormat {
        val fields: Map<*, *> =
            try {
                ObjectMapper().readValue(schema, Map::class.java)
            } catch (e: Exception) {
                throw IllegalArgumentException(e)
            }
        val builder = JsonOutputFormat.Schema.builder()
        fields.forEach { (name, value) -> builder.putAdditionalProperty(name.toString(), JsonValue.from(value)) }
        return JsonOutputFormat.builder().schema(builder.build()).build()
    }

    private fun toResult(
        message: Message,
        durationMillis: Long,
    ): AiResult {
        val text = message.content().mapNotNull { block -> block.text().orElse(null)?.text() }.joinToString("")
        val stopReason = message.stopReason().orElse(null)
        if (stopReason != StopReason.END_TURN || text.isBlank()) return AiResult.Failure(AiError.INVALID_RESPONSE)
        return AiResult.Success(
            AiResponse(
                text = text,
                model = message.model().asString(),
                effort = settings.effort,
                inputTokens = message.usage().inputTokens(),
                outputTokens = message.usage().outputTokens(),
                durationMillis = durationMillis,
            ),
        )
    }

    @Synchronized
    private fun clientFor(apiKey: String): AnthropicClientAsync {
        cached?.let { (key, client) -> if (key == apiKey) return client else client.close() }
        val builder =
            AnthropicOkHttpClientAsync
                .builder()
                .apiKey(apiKey)
                .timeout(settings.requestTimeout)
                .maxRetries(0)
        baseUrl?.let { builder.baseUrl(it) }
        return builder.build().also { cached = apiKey to it }
    }

    private fun Throwable.causes(): Sequence<Throwable> = generateSequence(this) { it.cause }

    private companion object {
        const val NANOS_PER_MILLI = 1_000_000L
    }
}
