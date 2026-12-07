package com.vivek.autodiag.core.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IsoTpReassemblerTest {

    @Test
    fun `single frame returns payload directly`() {
        val payload = IsoTpReassembler.reassemble(listOf(listOf(0x03, 0x41, 0x0D, 0x50)))
        assertEquals(listOf(0x41, 0x0D, 0x50), payload)
    }

    @Test
    fun `reassembles first and consecutive frames up to declared length`() {
        val first = listOf(0x10, 0x0A, 0x49, 0x02, 0x01, 0x00, 0x00, 0x00)
        val second = listOf(0x21, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00)

        val payload = IsoTpReassembler.reassemble(listOf(first, second))

        assertEquals(10, requireNotNull(payload).size)
        assertEquals(listOf(0x49, 0x02, 0x01, 0x00, 0x00, 0x00), payload.take(6))
    }

    @Test
    fun `rejects out of order and truncated sequences`() {
        val first = listOf(0x10, 0x0A, 0x49, 0x02, 0x01)
        val wrongSequence = listOf(0x23, 0x00)

        assertNull(IsoTpReassembler.reassemble(listOf(first, wrongSequence)))
        assertNull(IsoTpReassembler.reassemble(listOf(listOf(0x10, 0x0A, 0x49))))
        assertNull(IsoTpReassembler.reassemble(emptyList()))
    }

    @Test
    fun `classifies frame types by pci nibble`() {
        assertTrue(IsoTpReassembler.classify(listOf(0x02, 0x41, 0x0C)) is IsoTpFrame.Single)
        assertTrue(IsoTpReassembler.classify(listOf(0x10, 0x20, 0x49)) is IsoTpFrame.First)
        assertTrue(IsoTpReassembler.classify(listOf(0x21, 0x00)) is IsoTpFrame.Consecutive)
        assertNull(IsoTpReassembler.classify(emptyList()))
    }
}
