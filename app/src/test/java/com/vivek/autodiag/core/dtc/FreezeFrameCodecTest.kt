package com.vivek.autodiag.core.dtc

import com.vivek.autodiag.domain.model.FreezeFrameSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FreezeFrameCodecTest {

    @Test
    fun `round trips a freeze frame snapshot`() {
        val snapshot = FreezeFrameSnapshot(
            capturedForCode = "P0A80",
            rpm = 1726,
            speedKmh = 80,
            coolantTempC = 83,
            controlModuleVoltage = 14.0,
            hvBatterySocPercent = 78.0,
            capturedAtMs = 1_700_000_000_000L,
        )

        assertEquals(snapshot, FreezeFrameCodec.decode(FreezeFrameCodec.encode(snapshot)))
    }

    @Test
    fun `returns null for malformed fields`() {
        assertNull(FreezeFrameCodec.decode("P0A80|1|2"))
        assertNull(FreezeFrameCodec.decode("P0A80|x|2|3|4.0|5.0|6"))
    }
}
