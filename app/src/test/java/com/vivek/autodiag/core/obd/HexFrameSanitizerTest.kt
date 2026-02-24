package com.vivek.autodiag.core.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HexFrameSanitizerTest {

    @Test
    fun `drops adapter banners and echoes but keeps payload lines`() {
        val raw = "ATZ\r\rELM327 v1.5\rOK\r>41 0D 50\r>"
        assertEquals(listOf(0x41, 0x0D, 0x50), HexFrameSanitizer.toByteTokens(raw))
    }

    @Test
    fun `flags no data responses`() {
        assertTrue(HexFrameSanitizer.isNoData("NO DATA\r>"))
        assertTrue(HexFrameSanitizer.isNoData("UNABLE TO CONNECT"))
        assertFalse(HexFrameSanitizer.isNoData("41 05 7B"))
    }

    @Test
    fun `returns null on odd or non hex payloads`() {
        assertNull(HexFrameSanitizer.toByteTokens("41 0C ZZ"))
        assertNull(HexFrameSanitizer.toByteTokens("41 0C 1"))
        assertNull(HexFrameSanitizer.toByteTokens("SEARCHING..."))
    }
}
