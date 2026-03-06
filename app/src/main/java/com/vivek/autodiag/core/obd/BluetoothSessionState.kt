package com.vivek.autodiag.core.obd

sealed interface BluetoothSessionState {
    data object Disconnected : BluetoothSessionState

    data class Connecting(val attempt: Int) : BluetoothSessionState

    data class Initializing(val step: Int, val command: String) : BluetoothSessionState

    data object Streaming : BluetoothSessionState

    data class Reconnecting(val attempt: Int, val backoffMs: Long) : BluetoothSessionState

    data class Failed(val reason: String) : BluetoothSessionState
}

/**
 * Capped exponential backoff for adapter reconnects.
 * delay = base * 2^(attempt-1), never above [maxDelayMs].
 */
class ExponentialBackoff(
    private val baseDelayMs: Long = 500L,
    private val maxDelayMs: Long = 15_000L,
    val maxAttempts: Int = 5,
) {
    init {
        require(baseDelayMs > 0) { "baseDelayMs must be positive" }
        require(maxDelayMs >= baseDelayMs) { "maxDelayMs must be >= baseDelayMs" }
    }

    fun delayFor(attempt: Int): Long {
        if (attempt <= 0) return 0L
        var delay = baseDelayMs
        repeat(attempt - 1) {
            delay = (delay * 2).coerceAtMost(maxDelayMs)
        }
        return delay
    }
}
