package de.dtonal.sprachgarten.core.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/** Key store in memory, for tests of [AiService] and the settings. */
internal class InMemoryApiKeyStore(
    key: String? = null,
) : ApiKeyStore {
    var key: String? = key?.let(ApiKeyStore::normalize)
        private set

    private val mutableState = MutableStateFlow(if (key == null) ApiKeyState.MISSING else ApiKeyState.SET)
    override val state: StateFlow<ApiKeyState> = mutableState

    override suspend fun read(): String? = key

    override suspend fun save(key: String) {
        if (failSave) throw ApiKeyStore.KeyStorageException(IllegalStateException("Keystore broken"))
        this.key = ApiKeyStore.normalize(key)
        mutableState.value = ApiKeyState.SET
    }

    override suspend fun clear() {
        key = null
        mutableState.value = ApiKeyState.MISSING
    }

    /** Makes [save] fail like a broken Keystore. */
    var failSave = false

    override suspend fun markRejected(key: String) {
        if (this.key == ApiKeyStore.normalize(key)) mutableState.value = ApiKeyState.REJECTED
    }
}

internal class InMemoryQuotaStore : AiQuotaStore {
    var record: AiQuotaRecord? = null

    override fun load(): AiQuotaRecord? = record

    override fun save(record: AiQuotaRecord) {
        this.record = record
    }
}

/** Clock that tests move forward. */
internal class MutableClock(
    var now: Instant,
    private val zone: ZoneId = ZoneId.of("Europe/Berlin"),
) : Clock() {
    override fun getZone(): ZoneId = zone

    override fun withZone(zone: ZoneId): Clock = MutableClock(now, zone)

    override fun instant(): Instant = now
}

internal const val DAY_START_HOUR = 4

/** 10:00 local time on 22.12.2026. */
internal val MORNING: Instant = Instant.parse("2026-12-22T09:00:00Z")

internal fun quota(
    store: AiQuotaStore = InMemoryQuotaStore(),
    clock: Clock = MutableClock(MORNING),
    limit: Int = 20,
) = AiRequestQuota(store, clock, DAY_START_HOUR, AiLimits(dailyRequestLimit = limit))

internal fun service(
    client: AiClient,
    keys: ApiKeyStore,
    quota: AiRequestQuota = quota(),
) = AiService(client, keys, quota, Dispatchers.Unconfined)

internal fun request(kind: AiRequestKind = AiRequestKind.STORY) =
    AiRequest(kind = kind, instructions = "Schreibe.", input = "Wörter: casa")

/** Bytes standing in for a prepared photo; the clients do not decode them. */
internal val TEST_IMAGE_BYTES = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 1, 2, 3, 0xFF.toByte(), 0xD9.toByte())

internal fun photoRequest() =
    AiRequest(
        kind = AiRequestKind.PHOTO_LESSON,
        instructions = "Werte das Foto aus.",
        input = "Einheiten: es.satz.aussage",
        image = AiImage(TEST_IMAGE_BYTES),
    )

/** A reading text from a photo ([image]) or from pasted text (doc-15 T2.1). */
internal fun readingRequest(image: Boolean = true) =
    AiRequest(
        kind = AiRequestKind.TEXT_READING,
        instructions = "Lies den Text.",
        input = if (image) "{\"source\":\"image\"}" else "{\"source\":\"text\",\"text\":\"Hola.\"}",
        image = if (image) AiImage(TEST_IMAGE_BYTES) else null,
    )
