package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.core.config.AutoDiagConfig
import com.vivek.autodiag.domain.model.DtcFault
import com.vivek.autodiag.domain.model.DtcSeverity
import com.vivek.autodiag.domain.model.DtcStatus
import com.vivek.autodiag.domain.model.ObdTelemetry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EvaluateVehicleHealthUseCaseTest {

    private val config = object : AutoDiagConfig {
        override val elm327SppUuid = "00001101"
        override val telemetryPollIntervalMs = 250L
        override val telemetryBufferCapacity = 90
        override val stateSubscriptionTimeoutMs = 5_000L
        override val maxRecentTrips = 40
        override val batteryLowThresholdV = 11.8
        override val coolantHighThresholdC = 104
    }

    private val useCase = EvaluateVehicleHealthUseCase(config)

    @Test
    fun `flags battery coolant and critical fault warnings properly`() {
        val healthy = ObdTelemetry(1_500, 45, 88, 22.0, 13.8, 78.0, 1L, false)
        assertTrue(useCase(healthy, emptyList()).isNominal)

        val unhealthy = ObdTelemetry(2_500, 70, 108, 40.0, 11.4, 52.0, 2L, false)
        val faults = listOf(DtcFault("P0A80", "Battery", "HV Battery", DtcSeverity.CRITICAL, DtcStatus.CONFIRMED))
        val summary = useCase(unhealthy, faults)

        assertFalse(summary.isNominal)
        assertTrue(summary.lowBatteryWarning)
        assertTrue(summary.overheatingWarning)
    }
}
