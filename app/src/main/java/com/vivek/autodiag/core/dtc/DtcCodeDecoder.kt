package com.vivek.autodiag.core.dtc

import com.vivek.autodiag.core.utils.constants.ObdConstants

enum class DtcSystem(val badge: Char) {
    POWERTRAIN('P'),
    CHASSIS('C'),
    BODY('B'),
    NETWORK('U'),
}

data class DecodedDtc(
    val code: String,
    val system: DtcSystem,
    val isGeneric: Boolean,
)

object DtcCodeDecoder {

    fun fromBytes(highByte: Int, lowByte: Int): DecodedDtc? {
        if (highByte !in 0..255 || lowByte !in 0..255) return null
        val system = when ((highByte shr 6) and 0x03) {
            0 -> DtcSystem.POWERTRAIN
            1 -> DtcSystem.CHASSIS
            2 -> DtcSystem.BODY
            else -> DtcSystem.NETWORK
        }
        val secondDigit = (highByte shr 4) and 0x03
        val thirdDigit = (highByte and 0x0F).toString(16).uppercase()
        val code = "${system.badge}$secondDigit$thirdDigit" + String.format("%02X", lowByte)
        // Digit positions 0 and 2 are generic (P0xxx); 1 and 3 are manufacturer specific.
        return DecodedDtc(code = code, system = system, isGeneric = secondDigit == 0 || secondDigit == 2)
    }

    fun fromResponse(bytes: List<Int>): List<DecodedDtc> {
        if (bytes.isEmpty()) return emptyList()
        val mode = bytes[0]
        if (mode != ObdConstants.Pid.MODE_DTC && mode != ObdConstants.Pid.MODE_PENDING_DTC) return emptyList()

        val decoded = ArrayList<DecodedDtc>()
        var index = 1
        while (index + 1 < bytes.size) {
            val high = bytes[index]
            val low = bytes[index + 1]
            if (high != 0 || low != 0) {
                fromBytes(high, low)?.let(decoded::add)
            }
            index += 2
        }
        return decoded
    }
}
