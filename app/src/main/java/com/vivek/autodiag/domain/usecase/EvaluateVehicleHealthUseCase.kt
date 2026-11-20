package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.core.config.AutoDiagConfig
import com.vivek.autodiag.domain.model.DtcFault
import com.vivek.autodiag.domain.model.DtcSeverity
import com.vivek.autodiag.domain.model.ObdTelemetry
import com.vivek.autodiag.domain.model.VehicleHealthSummary
import javax.inject.Inject

class EvaluateVehicleHealthUseCase @Inject constructor(
    private val config: AutoDiagConfig,
) {
    operator fun invoke(
        telemetry: ObdTelemetry,
        faults: List<DtcFault>,
    ): VehicleHealthSummary {
        val lowBattery = telemetry.controlModuleVoltage < config.batteryLowThresholdV
        val overheating = telemetry.coolantTempC >= config.coolantHighThresholdC
        val criticalFaults = faults.count { it.severity == DtcSeverity.CRITICAL }

        return VehicleHealthSummary(
            isNominal = !lowBattery && !overheating && criticalFaults == 0,
            lowBatteryWarning = lowBattery,
            overheatingWarning = overheating,
            criticalFaultCount = criticalFaults,
        )
    }
}
