package com.vivek.autodiag.domain.repository

import com.vivek.autodiag.core.config.DtcSpec
import com.vivek.autodiag.domain.model.DtcSeverity

interface DtcLookupRepository {
    fun find(code: String): DtcSpec?
    fun knownCodes(): Set<String>
    fun classify(code: String): DtcSeverity
}
