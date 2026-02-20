package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.domain.model.DtcFault
import com.vivek.autodiag.domain.model.DtcSeverity
import com.vivek.autodiag.domain.model.FreezeFrameSnapshot
import com.vivek.autodiag.domain.model.ObdTelemetry
import javax.inject.Inject

class CaptureFreezeFrameUseCase @Inject constructor() {

    operator fun invoke(
        faults: List<DtcFault>,
        telemetry: ObdTelemetry?,
    ): FreezeFrameSnapshot? {
        if (faults.isEmpty() || telemetry == null) return null
        val triggerFault = faults.firstOrNull { it.severity == DtcSeverity.CRITICAL } ?: faults.first()
        return FreezeFrameSnapshot(
            capturedForCode = triggerFault.code,
            rpm = telemetry.rpm,
            speedKmh = telemetry.speedKmh,
            coolantTempC = telemetry.coolantTempC,
            controlModuleVoltage = telemetry.controlModuleVoltage,
            hvBatterySocPercent = telemetry.hvBatterySocPercent,
            capturedAtMs = telemetry.timestampMs,
        )
    }
}
