package com.vivek.autodiag.core.config

import com.vivek.autodiag.domain.model.DtcSeverity

data class DtcSpec(
    val code: String,
    val title: String,
    val subsystem: String,
    val severity: DtcSeverity,
)

object DtcCatalog {
    val dictionary: Map<String, DtcSpec> = listOf(
        DtcSpec("P0A80", "Replace Hybrid/EV Battery Pack", "HV Battery", DtcSeverity.CRITICAL),
        DtcSpec("P0A7F", "Hybrid Battery Pack Deterioration", "HV Battery", DtcSeverity.WARNING),
        DtcSpec("P0AA6", "HV System Isolation Fault", "HV Isolation", DtcSeverity.CRITICAL),
        DtcSpec("P0133", "O2 Sensor Circuit Slow Response", "Emissions", DtcSeverity.WARNING),
        DtcSpec("P0300", "Random/Multiple Cylinder Misfire", "Powertrain", DtcSeverity.CRITICAL),
        DtcSpec("P0420", "Catalyst System Efficiency Below Threshold", "Exhaust", DtcSeverity.WARNING),
        DtcSpec("P0562", "System Voltage Low", "12V Charging", DtcSeverity.WARNING),
        DtcSpec("U0100", "Lost Communication With ECM/PCM", "CAN Bus", DtcSeverity.CRITICAL),
        DtcSpec("C0035", "Left Front Wheel Speed Sensor Circuit", "ABS / Chassis", DtcSeverity.WARNING),
    ).associateBy { it.code }
}
