package com.vivek.autodiag.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EvaluateThermalThrottlingUseCaseTest {

    private val useCase = EvaluateThermalThrottlingUseCase()

    @Test
    fun `applies staged derate as the pack heats up`() {
        val nominal = useCase(30.0)
        assertFalse(nominal.isThrottling)
        assertEquals(0, nominal.deratePercent)

        assertEquals(25, useCase(47.0).deratePercent)

        val critical = useCase(60.0)
        assertTrue(critical.isThrottling)
        assertEquals(60, critical.deratePercent)
    }
}
