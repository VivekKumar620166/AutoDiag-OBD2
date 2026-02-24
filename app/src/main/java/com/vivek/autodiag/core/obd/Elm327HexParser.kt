package com.vivek.autodiag.core.obd

import com.vivek.autodiag.core.utils.constants.ObdConstants
import javax.inject.Inject
import javax.inject.Singleton

sealed interface ParsedPidValue {
    data class Rpm(val value: Int) : ParsedPidValue
    data class SpeedKmh(val value: Int) : ParsedPidValue
    data class CoolantTempC(val value: Int) : ParsedPidValue
    data class IntakeTempC(val value: Int) : ParsedPidValue
    data class ThrottlePercent(val value: Double) : ParsedPidValue
    data class ControlVoltage(val volts: Double) : ParsedPidValue
    data class HybridSocPercent(val value: Double) : ParsedPidValue
}

@Singleton
class Elm327HexParser @Inject constructor() {

    fun parseMode01Frame(rawFrame: String): ParsedPidValue? {
        val bytes = tokenizeHexBytes(rawFrame) ?: return null
        if (bytes.size < 3 || bytes[0] != ObdConstants.Pid.MODE_CURRENT) return null

        val pid = bytes[1]
        val a = bytes[2]
        val b = bytes.getOrNull(3)

        return when (pid) {
            ObdConstants.Pid.PID_ENGINE_RPM -> {
                if (b == null) return null
                ParsedPidValue.Rpm(((a * 256) + b) / 4)
            }
            ObdConstants.Pid.PID_VEHICLE_SPEED -> ParsedPidValue.SpeedKmh(a)
            ObdConstants.Pid.PID_COOLANT_TEMP -> ParsedPidValue.CoolantTempC(a - 40)
            ObdConstants.Pid.PID_INTAKE_TEMP -> ParsedPidValue.IntakeTempC(a - 40)
            ObdConstants.Pid.PID_THROTTLE_POS -> ParsedPidValue.ThrottlePercent((a * 100.0) / 255.0)
            ObdConstants.Pid.PID_CONTROL_MODULE_VOLTAGE -> {
                if (b == null) return null
                ParsedPidValue.ControlVoltage(((a * 256) + b) / 1_000.0)
            }
            ObdConstants.Pid.PID_HYBRID_BATTERY_SOC -> ParsedPidValue.HybridSocPercent((a * 100.0) / 255.0)
            else -> null
        }
    }

    fun parseDtcResponse(rawFrame: String): List<String> {
        val bytes = tokenizeHexBytes(rawFrame) ?: return emptyList()
        if (bytes.isEmpty()) return emptyList()
        if (bytes[0] != ObdConstants.Pid.MODE_DTC && bytes[0] != ObdConstants.Pid.MODE_PENDING_DTC) {
            return emptyList()
        }

        // Skip mode response byte; DTC pairs start at index 1 in standard ELM327 43/47 frames
        val codes = mutableListOf<String>()
        var idx = 1
        while (idx + 1 < bytes.size) {
            val high = bytes[idx]
            val low = bytes[idx + 1]
            if (high != 0 || low != 0) {
                codes.add(decodeDtcPair(high, low))
            }
            idx += 2
        }
        return codes
    }

    private fun decodeDtcPair(highByte: Int, lowByte: Int): String {
        val systemChar = when ((highByte shr 6) and 0x03) {
            0 -> 'P'
            1 -> 'C'
            2 -> 'B'
            else -> 'U'
        }
        val secondDigit = (highByte shr 4) and 0x03
        val thirdChar = Integer.toHexString(highByte and 0x0F).uppercase()
        val lowHex = String.format("%02X", lowByte)
        return "$systemChar$secondDigit$thirdChar$lowHex"
    }

    private fun tokenizeHexBytes(rawFrame: String): List<Int>? {
        val cleaned = rawFrame
            .replace(">", "")
            .replace("\r", " ")
            .replace("\n", " ")
            .trim()
        if (cleaned.isEmpty() || cleaned.contains("NO DATA", ignoreCase = true)) return null

        val parts = cleaned.split(WHITESPACE_REGEX)
        val out = ArrayList<Int>(parts.size)
        for (token in parts) {
            val parsed = token.toIntOrNull(16) ?: return null
            if (parsed !in 0..255) return null
            out.add(parsed)
        }
        return out
    }

    private companion object {
        val WHITESPACE_REGEX = Regex("\\s+")
    }
}
