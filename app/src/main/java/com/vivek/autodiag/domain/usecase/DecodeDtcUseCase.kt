package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.core.config.DtcCatalog
import com.vivek.autodiag.domain.model.DtcFault
import com.vivek.autodiag.domain.model.DtcSeverity
import com.vivek.autodiag.domain.model.DtcStatus
import javax.inject.Inject

class DecodeDtcUseCase @Inject constructor() {

    operator fun invoke(codes: List<String>, status: DtcStatus): List<DtcFault> =
        codes.asSequence()
            .map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }
            .distinct()
            .map { normalized ->
                val spec = DtcCatalog.dictionary[normalized]
                if (spec != null) {
                    DtcFault(
                        code = spec.code,
                        description = spec.title,
                        subsystem = spec.subsystem,
                        severity = spec.severity,
                        status = status,
                    )
                } else {
                    DtcFault(
                        code = normalized,
                        description = "Manufacturer / Generic OBD-II Code",
                        subsystem = resolveSubsystemPrefix(normalized),
                        severity = DtcSeverity.INFO,
                        status = status,
                    )
                }
            }.toList()

    private fun resolveSubsystemPrefix(code: String): String = when (code.firstOrNull()) {
        'P' -> "Powertrain / EV"
        'C' -> "Chassis / ABS"
        'B' -> "Body Electronics"
        'U' -> "CAN Network"
        else -> "Diagnostics"
    }
}
