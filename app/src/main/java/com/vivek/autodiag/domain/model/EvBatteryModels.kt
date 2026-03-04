package com.vivek.autodiag.domain.model

enum class DegradationLevel {
    HEALTHY,
    MODERATE,
    SIGNIFICANT,
}

data class EvTelemetrySample(
    val stateOfChargePercent: Double,
    val packVoltageV: Double,
    val chargeCycleCount: Int,
)

data class BatteryHealthReport(
    val stateOfChargePercent: Double,
    val stateOfHealthPercent: Double,
    val degradationLevel: DegradationLevel,
    val estimatedRangeKm: Int,
)

data class CellVoltageReport(
    val minCellVoltageV: Double,
    val maxCellVoltageV: Double,
    val deltaMilliVolts: Int,
    val weakestCellIndex: Int,
    val isImbalanced: Boolean,
)

data class ThermalThrottleAlert(
    val isThrottling: Boolean,
    val deratePercent: Int,
    val reason: String?,
)
