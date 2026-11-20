package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.domain.model.DtcFault
import com.vivek.autodiag.domain.model.DtcSeverity
import com.vivek.autodiag.domain.model.DtcStatus
import com.vivek.autodiag.domain.model.ObdTelemetry
import com.vivek.autodiag.domain.model.TripRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FreezeFrameAndTripExportTest {

    private val captureFreezeFrame = CaptureFreezeFrameUseCase()
    private val computeEfficiency = ComputeTripEfficiencyUseCase()
    private val exportCsv = ExportTripsCsvUseCase(computeEfficiency)

    @Test
    fun `captures critical dtc priority freeze frame and ignores empty fault lists`() {
        val telemetry = ObdTelemetry(
            rpm = 3_200,
            speedKmh = 72,
            coolantTempC = 94,
            throttlePercent = 36.5,
            controlModuleVoltage = 13.8,
            hvBatterySocPercent = 78.0,
            timestampMs = 5_000L,
            isLiveBluetooth = true,
        )
        assertNull(captureFreezeFrame(emptyList(), telemetry))

        val snapshot = captureFreezeFrame(
            faults = listOf(
                DtcFault("P0128", "Thermostat", "Powertrain", DtcSeverity.WARNING, DtcStatus.PENDING),
                DtcFault("C0035", "ABS Wheel", "Chassis", DtcSeverity.CRITICAL, DtcStatus.CONFIRMED),
            ),
            telemetry = telemetry,
        )
        assertNotNull(snapshot)
        assertEquals("C0035", snapshot?.capturedForCode)
        assertEquals(3_200, snapshot?.rpm)
    }

    @Test
    fun `scores eco efficiency and formats csv header plus trip rows`() {
        val trips = listOf(
            TripRecord("trp-1", 1_000L, 61_000L, peakSpeedKmh = 84, peakRpm = 2_900, minVoltage = 13.4, faultCount = 0),
            TripRecord("trp-2", 2_000L, 32_000L, peakSpeedKmh = 120, peakRpm = 5_100, minVoltage = 11.4, faultCount = 2),
        )
        assertEquals(100, computeEfficiency(trips[0]))
        assertEquals(32, computeEfficiency(trips[1]))

        val csv = exportCsv(trips)
        assertTrue(csv.startsWith("id,duration_sec,peak_speed_kmh,peak_rpm,min_voltage,faults,eco_score"))
        assertTrue(csv.contains("trp-1,60,84,2900,13.4,0,100"))
        assertTrue(csv.contains("trp-2,30,120,5100,11.4,2,32"))
    }
}
