package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.core.config.EvBatteryThresholds
import com.vivek.autodiag.domain.model.BatteryHealthReport
import com.vivek.autodiag.domain.model.DegradationLevel
import com.vivek.autodiag.domain.model.EvTelemetrySample
import javax.inject.Inject

class EstimateBatterySohUseCase @Inject constructor() {

    /**
     * Open-circuit-voltage style mapping. Real packs need a cell curve, but a
     * linear spread between empty and full is close enough for a live gauge.
     */
    fun estimateSoc(packVoltageV: Double): Double {
        val span = EvBatteryThresholds.PACK_FULL_V - EvBatteryThresholds.PACK_EMPTY_V
        val ratio = (packVoltageV - EvBatteryThresholds.PACK_EMPTY_V) / span
        return (ratio * 100.0).coerceIn(0.0, 100.0)
    }

    operator fun invoke(sample: EvTelemetrySample): BatteryHealthReport {
        val cycleHealth = (1.0 - sample.chargeCycleCount * EvBatteryThresholds.CYCLE_FADE_PER_CYCLE)
            .coerceIn(0.0, 1.0)
        val soh = cycleHealth * 100.0
        val range = (soh / 100.0) * (sample.stateOfChargePercent / 100.0) * EvBatteryThresholds.NOMINAL_RANGE_KM

        return BatteryHealthReport(
            stateOfChargePercent = sample.stateOfChargePercent,
            stateOfHealthPercent = soh,
            degradationLevel = levelFor(soh),
            estimatedRangeKm = range.toInt(),
        )
    }

    private fun levelFor(sohPercent: Double): DegradationLevel = when {
        sohPercent >= 90.0 -> DegradationLevel.HEALTHY
        sohPercent >= 75.0 -> DegradationLevel.MODERATE
        else -> DegradationLevel.SIGNIFICANT
    }
}
