package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.core.config.EvBatteryThresholds
import com.vivek.autodiag.domain.model.ThermalThrottleAlert
import javax.inject.Inject

class EvaluateThermalThrottlingUseCase @Inject constructor() {

    operator fun invoke(batteryTempC: Double): ThermalThrottleAlert = when {
        batteryTempC >= EvBatteryThresholds.THERMAL_CRITICAL_C ->
            ThermalThrottleAlert(isThrottling = true, deratePercent = 60, reason = "pack over-temperature")
        batteryTempC >= EvBatteryThresholds.THERMAL_WARN_C ->
            ThermalThrottleAlert(isThrottling = true, deratePercent = 25, reason = "battery heat soak")
        else -> ThermalThrottleAlert(isThrottling = false, deratePercent = 0, reason = null)
    }
}
