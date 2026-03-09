package com.vivek.autodiag.core.obd

/**
 * Drives the adapter lifecycle:
 * Disconnected -> Connecting -> Initializing -> Streaming, and falls back to
 * Reconnecting (with backoff) until [ExponentialBackoff.maxAttempts] is spent.
 */
class BluetoothSessionStateMachine(
    private val initCommands: List<String> = AtInitSequence.default(),
    private val backoff: ExponentialBackoff = ExponentialBackoff(),
) {
    var state: BluetoothSessionState = BluetoothSessionState.Disconnected
        private set

    fun requestConnect(): BluetoothSessionState {
        state = BluetoothSessionState.Connecting(attempt = 1)
        return state
    }

    fun onSocketConnected(): BluetoothSessionState {
        state = BluetoothSessionState.Initializing(step = 0, command = initCommands.first())
        return state
    }

    fun onCommandAcknowledged(): BluetoothSessionState {
        val current = state as? BluetoothSessionState.Initializing ?: return state
        val next = current.step + 1
        state = if (next >= initCommands.size) {
            BluetoothSessionState.Streaming
        } else {
            BluetoothSessionState.Initializing(step = next, command = initCommands[next])
        }
        return state
    }

    fun onLinkLost(reason: String = ""): BluetoothSessionState {
        val attempt = when (val current = state) {
            is BluetoothSessionState.Reconnecting -> current.attempt + 1
            is BluetoothSessionState.Connecting -> current.attempt
            else -> 1
        }
        state = if (attempt > backoff.maxAttempts) {
            BluetoothSessionState.Failed(reason.ifBlank { "adapter unreachable after $attempt attempts" })
        } else {
            BluetoothSessionState.Reconnecting(attempt = attempt, backoffMs = backoff.delayFor(attempt))
        }
        return state
    }

    fun onBackoffElapsed(): BluetoothSessionState {
        val current = state as? BluetoothSessionState.Reconnecting ?: return state
        state = BluetoothSessionState.Connecting(attempt = current.attempt)
        return state
    }

    fun reset() {
        state = BluetoothSessionState.Disconnected
    }
}
