package de.dtonal.sprachgarten.core.ai

/**
 * Whether the device has a network connection right now, so a request on demand can be offered or
 * disabled with a reason (doc-12 I9). The background work waits for the network on its own.
 */
fun interface NetworkStatus {
    fun isOnline(): Boolean
}
