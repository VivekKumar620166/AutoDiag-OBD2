package com.vivek.autodiag.core.dtc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DtcCodeDecoderTest {

    @Test
    fun `decodes powertrain chassis and network codes`() {
        val powertrain = DtcCodeDecoder.fromBytes(0x0A, 0x80)!!
        assertEquals("P0A80", powertrain.code)
        assertEquals(DtcSystem.POWERTRAIN, powertrain.system)
        assertTrue(powertrain.isGeneric)

        val chassis = DtcCodeDecoder.fromBytes(0x40, 0x35)!!
        assertEquals("C0035", chassis.code)
        assertEquals(DtcSystem.CHASSIS, chassis.system)

        val network = DtcCodeDecoder.fromBytes(0xC1, 0x00)!!
        assertEquals("U0100", network.code)
        assertEquals(DtcSystem.NETWORK, network.system)
    }

    @Test
    fun `parses full mode 43 response and skips padding pairs`() {
        val codes = DtcCodeDecoder.fromResponse(listOf(0x43, 0x0A, 0x80, 0x01, 0x33, 0x00, 0x00))
        assertEquals(listOf("P0A80", "P0133"), codes.map { it.code })
    }

    @Test
    fun `rejects out of range bytes and foreign modes`() {
        assertNull(DtcCodeDecoder.fromBytes(300, 0))
        assertTrue(DtcCodeDecoder.fromResponse(listOf(0x41, 0x0C, 0x1A)).isEmpty())
        assertTrue(DtcCodeDecoder.fromResponse(emptyList()).isEmpty())
    }
}
