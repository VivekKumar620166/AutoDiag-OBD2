package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.domain.model.TripRecord
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportTripsJsonUseCaseTest {

    private val trip = TripRecord(
        id = "t1",
        startedAtMs = 0L,
        endedAtMs = 90_000L,
        peakSpeedKmh = 120,
        peakRpm = 5_200,
        minVoltage = 11.8,
        faultCount = 2,
    )

    @Test
    fun `serializes a trip with the real eco score`() {
        val json = ExportTripsJsonUseCase(ComputeTripEfficiencyUseCase())(listOf(trip))
        assertEquals(
            "[{\"id\":\"t1\",\"duration_sec\":90,\"peak_speed_kmh\":120,\"peak_rpm\":5200,\"min_voltage\":11.8,\"faults\":2,\"eco_score\":32}]",
            json,
        )
    }

    @Test
    fun `uses the injected efficiency scorer`() {
        val scorer = mockk<ComputeTripEfficiencyUseCase>()
        every { scorer(trip) } returns 77

        val json = ExportTripsJsonUseCase(scorer)(listOf(trip))
        assertTrue(json.endsWith("\"eco_score\":77}]"))
    }

    @Test
    fun `encodes an empty list as an empty array`() {
        assertEquals("[]", ExportTripsJsonUseCase(ComputeTripEfficiencyUseCase())(emptyList()))
    }
}
