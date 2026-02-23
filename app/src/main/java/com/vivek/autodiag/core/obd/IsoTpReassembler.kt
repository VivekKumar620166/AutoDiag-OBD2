package com.vivek.autodiag.core.obd

sealed interface IsoTpFrame {
    val bytes: List<Int>

    data class Single(override val bytes: List<Int>) : IsoTpFrame

    data class First(override val bytes: List<Int>, val declaredLength: Int) : IsoTpFrame

    data class Consecutive(override val bytes: List<Int>, val sequence: Int) : IsoTpFrame
}

/**
 * Reassembles ISO 15765-2 (ISO-TP) frames. The ELM327 prints the PCI byte when a
 * response spills over the 7-byte single frame window, so long answers arrive as
 * one First Frame followed by one or more Consecutive Frames.
 */
object IsoTpReassembler {

    private const val MAX_PAYLOAD = 4095

    fun classify(frame: List<Int>): IsoTpFrame? {
        if (frame.isEmpty()) return null
        return when (frame[0] shr 4) {
            0x0 -> {
                val length = frame[0] and 0x0F
                if (length == 0 || frame.size < 1 + length) null
                else IsoTpFrame.Single(frame.subList(1, 1 + length))
            }
            0x1 -> {
                if (frame.size < 2) return null
                val declared = ((frame[0] and 0x0F) shl 8) or frame[1]
                if (declared !in 1..MAX_PAYLOAD) null else IsoTpFrame.First(frame.drop(2), declared)
            }
            0x2 -> IsoTpFrame.Consecutive(frame.drop(1), frame[0] and 0x0F)
            else -> null
        }
    }

    fun reassemble(frames: List<List<Int>>): List<Int>? {
        if (frames.isEmpty()) return null
        val payload = ArrayList<Int>()
        var declaredLength = -1
        var expectedSequence = 1

        frames.forEachIndexed { index, raw ->
            when (val frame = classify(raw)) {
                is IsoTpFrame.Single -> {
                    if (index != 0) return null
                    return frame.bytes
                }
                is IsoTpFrame.First -> {
                    if (index != 0) return null
                    declaredLength = frame.declaredLength
                    payload.addAll(frame.bytes)
                    expectedSequence = 1
                }
                is IsoTpFrame.Consecutive -> {
                    if (declaredLength < 0 || frame.sequence != expectedSequence) return null
                    payload.addAll(frame.bytes)
                    expectedSequence = (expectedSequence + 1) and 0x0F
                }
                null -> return null
            }
        }

        if (declaredLength < 0) return null
        if (payload.size < declaredLength) return null
        return payload.subList(0, declaredLength).toList()
    }
}
