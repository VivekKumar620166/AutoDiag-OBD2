package com.vivek.autodiag.core.dtc

import com.vivek.autodiag.domain.model.FreezeFrameSnapshot

/**
 * Compact pipe field so a freeze-frame snapshot can ride along the trip export
 * without pulling a JSON/DB dependency into the domain layer.
 */
object FreezeFrameCodec {

    private const val FIELDS = 7
    private const val SEPARATOR = '|'

    fun encode(snapshot: FreezeFrameSnapshot): String = buildString {
        append(snapshot.capturedForCode).append(SEPARATOR)
        append(snapshot.rpm).append(SEPARATOR)
        append(snapshot.speedKmh).append(SEPARATOR)
        append(snapshot.coolantTempC).append(SEPARATOR)
        append(snapshot.controlModuleVoltage).append(SEPARATOR)
        append(snapshot.hvBatterySocPercent).append(SEPARATOR)
        append(snapshot.capturedAtMs)
    }

    fun decode(field: String): FreezeFrameSnapshot? {
        val parts = field.split(SEPARATOR)
        if (parts.size != FIELDS) return null
        return try {
            FreezeFrameSnapshot(
                capturedForCode = parts[0],
                rpm = parts[1].toInt(),
                speedKmh = parts[2].toInt(),
                coolantTempC = parts[3].toInt(),
                controlModuleVoltage = parts[4].toDouble(),
                hvBatterySocPercent = parts[5].toDouble(),
                capturedAtMs = parts[6].toLong(),
            )
        } catch (e: NumberFormatException) {
            null
        }
    }
}
