package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.domain.model.DtcSeverity
import com.vivek.autodiag.domain.model.DtcStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class DecodeDtcUseCaseTest {

    private val useCase = DecodeDtcUseCase()

    @Test
    fun `maps known EV faults and unknown codes by subsystem prefix`() {
        val result = useCase(listOf("p0a80", "P0A80", "U1999"), DtcStatus.CONFIRMED)

        assertEquals(2, result.size)
        assertEquals("P0A80", result[0].code)
        assertEquals(DtcSeverity.CRITICAL, result[0].severity)
        assertEquals("HV Battery", result[0].subsystem)

        assertEquals("U1999", result[1].code)
        assertEquals("CAN Network", result[1].subsystem)
        assertEquals(DtcSeverity.INFO, result[1].severity)
    }
}
