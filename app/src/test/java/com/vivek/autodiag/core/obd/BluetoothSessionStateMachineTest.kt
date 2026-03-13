package com.vivek.autodiag.core.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BluetoothSessionStateMachineTest {

    private fun machineAtStreaming(): BluetoothSessionStateMachine =
        BluetoothSessionStateMachine().apply {
            requestConnect()
            onSocketConnected()
            repeat(4) { onCommandAcknowledged() }
        }

    @Test
    fun `walks from connect to streaming through the at handshake`() {
        val machine = BluetoothSessionStateMachine()

        assertTrue(machine.requestConnect() is BluetoothSessionState.Connecting)
        val first = machine.onSocketConnected() as BluetoothSessionState.Initializing
        assertEquals("ATE0", first.command)

        repeat(3) { machine.onCommandAcknowledged() }
        assertTrue(machine.state is BluetoothSessionState.Initializing)

        machine.onCommandAcknowledged()
        assertTrue(machine.state is BluetoothSessionState.Streaming)
    }

    @Test
    fun `reconnects with capped backoff then gives up`() {
        val machine = machineAtStreaming()

        val first = machine.onLinkLost() as BluetoothSessionState.Reconnecting
        assertEquals(1, first.attempt)
        assertEquals(500L, first.backoffMs)

        var last = first
        repeat(4) { last = machine.onLinkLost() as BluetoothSessionState.Reconnecting }
        assertEquals(5, last.attempt)
        assertEquals(8_000L, last.backoffMs)

        assertTrue(machine.onLinkLost() is BluetoothSessionState.Failed)
    }

    @Test
    fun `backoff elapsed drops back to connecting`() {
        val machine = machineAtStreaming()
        machine.onLinkLost()

        val next = machine.onBackoffElapsed() as BluetoothSessionState.Connecting
        assertEquals(1, next.attempt)
    }

    @Test
    fun `backoff delay doubles and then caps`() {
        val backoff = ExponentialBackoff()
        assertEquals(500L, backoff.delayFor(1))
        assertEquals(2_000L, backoff.delayFor(3))
        assertEquals(15_000L, backoff.delayFor(10))
    }
}
