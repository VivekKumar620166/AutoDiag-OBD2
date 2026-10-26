package com.vivek.autodiag.domain.model

enum class DtcSeverity {
    INFO,
    WARNING,
    CRITICAL,
}

enum class DtcStatus {
    CONFIRMED,
    PENDING,
}

enum class DtcFilter {
    ALL,
    CRITICAL,
    CONFIRMED,
    PENDING,
}

data class ObdTelemetry(
    val rpm: Int,
    val speedKmh: Int,
    val coolantTempC: Int,
    val throttlePercent: Double,
    val controlModuleVoltage: Double,
    val hvBatterySocPercent: Double,
    val timestampMs: Long,
    val isLiveBluetooth: Boolean,
)

data class FreezeFrameSnapshot(
    val capturedForCode: String,
    val rpm: Int,
    val speedKmh: Int,
    val coolantTempC: Int,
    val controlModuleVoltage: Double,
    val hvBatterySocPercent: Double,
    val capturedAtMs: Long,
)

data class DtcFault(
    val code: String,
    val description: String,
    val subsystem: String,
    val severity: DtcSeverity,
    val status: DtcStatus,
)

data class TripRecord(
    val id: String,
    val startedAtMs: Long,
    val endedAtMs: Long,
    val peakSpeedKmh: Int,
    val peakRpm: Int,
    val minVoltage: Double,
    val faultCount: Int,
)

data class VehicleHealthSummary(
    val isNominal: Boolean,
    val lowBatteryWarning: Boolean,
    val overheatingWarning: Boolean,
    val criticalFaultCount: Int,
)
