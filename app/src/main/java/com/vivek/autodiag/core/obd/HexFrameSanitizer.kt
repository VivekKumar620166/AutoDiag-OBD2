package com.vivek.autodiag.core.obd

/**
 * ELM327 adapters mix command echoes, adapter banners and status lines into the
 * hex payload. Everything here strips that noise so callers only see data bytes.
 */
object HexFrameSanitizer {

    fun isNoData(rawFrame: String): Boolean {
        val upper = rawFrame.uppercase()
        return upper.contains("NO DATA") || upper.contains("UNABLE TO CONNECT")
    }

    fun toByteTokens(rawFrame: String): List<Int>? {
        val bytes = ArrayList<Int>()
        for (line in hexLines(rawFrame)) {
            val compact = line.replace(" ", "")
            if (compact.isEmpty() || compact.length % 2 != 0) return null
            var index = 0
            while (index < compact.length) {
                val byte = compact.substring(index, index + 2).toIntOrNull(16) ?: return null
                bytes.add(byte)
                index += 2
            }
        }
        return bytes.ifEmpty { null }
    }

    fun hexLines(rawFrame: String): List<String> =
        rawFrame.replace('>', '\n')
            .split('\r', '\n')
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !isBanner(it) }
            .toList()

    private fun isBanner(line: String): Boolean {
        val upper = line.uppercase()
        if (upper.contains("NO DATA") || upper.contains("SEARCHING") || upper.contains("UNABLE")) return true
        val head = upper.substringBefore(' ')
        return head == "OK" || head.startsWith("AT") || head.startsWith("ELM")
    }
}
