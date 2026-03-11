package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.domain.model.DegradationLevel
import com.vivek.autodiag.domain.model.EvTelemetrySample
import org.junit.Assert.assertEquals
import org.junit.Test

class EstimateBatterySohUseCaseTest {

    private val useCase = EstimateBatterySohUseCase()

    @Test
    fun `estimates soc from pack voltage endpoints`() {
        assertEquals(0.0, useCase.estimateSoc(300.0), 0.01)
        assertEquals(50.0, useCase.estimateSoc(350.0), 0.01)
        assertEquals(100.0, useCase.estimateSoc(410.0), 0.01)
    }

    @Test
    fun `derives soh and range from cycle count`() {
        val fresh = useCase(EvTelemetrySample(stateOfChargePercent = 80.0, packVoltageV = 392.0, chargeCycleCount = 0))
        assertEquals(100.0, fresh.stateOfHealthPercent, 0.01)
        assertEquals(DegradationLevel.HEALTHY, fresh.degradationLevel)
        assertEquals(336, fresh.estimatedRangeKm)

        val worn = useCase(EvTelemetrySample(stateOfChargePercent = 80.0, packVoltageV = 392.0, chargeCycleCount = 15_000))
        assertEquals(70.0, worn.stateOfHealthPercent, 0.01)
        assertEquals(DegradationLevel.SIGNIFICANT, worn.degradationLevel)
    }
}
