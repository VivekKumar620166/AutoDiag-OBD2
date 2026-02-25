package com.vivek.autodiag.core.dtc

import com.vivek.autodiag.core.config.DtcCatalog
import com.vivek.autodiag.domain.model.DtcSeverity

/**
 * Catalog hits win; anything unknown is graded by system so a bare code still
 * gets a sensible priority in the diagnostics list.
 */
object DtcSeverityClassifier {

    private const val MISFIRE_RANGE_START = 0x0300
    private const val MISFIRE_RANGE_END = 0x039F

    fun classify(code: String): DtcSeverity {
        val normalized = code.trim().uppercase()
        DtcCatalog.dictionary[normalized]?.let { return it.severity }

        val numeric = normalized.drop(2).toIntOrNull(16)
        return when (normalized.firstOrNull()) {
            'U' -> DtcSeverity.CRITICAL
            'P' -> when {
                numeric != null && numeric in MISFIRE_RANGE_START..MISFIRE_RANGE_END -> DtcSeverity.CRITICAL
                else -> DtcSeverity.WARNING
            }
            'C' -> DtcSeverity.WARNING
            else -> DtcSeverity.INFO
        }
    }
}
