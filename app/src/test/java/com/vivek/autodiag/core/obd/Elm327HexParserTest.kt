package com.vivek.autodiag.core.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Elm327HexParserTest {

    private val parser = Elm327HexParser()

    @Test
    fun `parses Mode 01 RPM Speed Coolant Voltage and HV SoC hex frames`() {
        // RPM: ((0x1A * 256) + 0xF8) / 4 = 1726
        val rpm = parser.parseMode01Frame("41 0C 1A F8>") as ParsedPidValue.Rpm
        assertEquals(1726, rpm.value)

        val speed = parser.parseMode01Frame("41 0D 50") as ParsedPidValue.SpeedKmh
        assertEquals(80, speed.value)

        // Coolant: 0x7B (123) - 40 = 83C
        val coolant = parser.parseMode01Frame("41 05 7B") as ParsedPidValue.CoolantTempC
        assertEquals(83, coolant.value)

        // Control Voltage: ((0x36 * 256) + 0xB0) / 1000 = 14.0V
        val voltage = parser.parseMode01Frame("41 42 36 B0") as ParsedPidValue.ControlVoltage
        assertEquals(14.0, voltage.volts, 0.001)

        val soc = parser.parseMode01Frame("41 5B CC") as ParsedPidValue.HybridSocPercent
        assertEquals(80.0, soc.value, 0.5)
    }

    @Test
    fun `decodes Mode 03 and Mode 07 DTC fault frames accurately`() {
        val stored = parser.parseDtcResponse("43 0A 80 01 33 00 00")
        assertEquals(listOf("P0A80", "P0133"), stored)

        val pending = parser.parseDtcResponse("47 05 62 40 35 C1 00")
        assertEquals(listOf("P0562", "C0035", "U0100"), pending)
    }

    @Test
    fun `returns null or empty safely on NO DATA and malformed frames`() {
        assertNull(parser.parseMode01Frame("NO DATA"))
        assertNull(parser.parseMode01Frame("41 0C ZZ"))
        assertEquals(emptyList<String>(), parser.parseDtcResponse("NO DATA"))
    }
}
