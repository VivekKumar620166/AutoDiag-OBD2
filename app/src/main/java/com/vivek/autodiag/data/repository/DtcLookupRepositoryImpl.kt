package com.vivek.autodiag.data.repository

import com.vivek.autodiag.core.config.DtcCatalog
import com.vivek.autodiag.core.config.DtcSpec
import com.vivek.autodiag.core.dtc.DtcSeverityClassifier
import com.vivek.autodiag.domain.model.DtcSeverity
import com.vivek.autodiag.domain.repository.DtcLookupRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DtcLookupRepositoryImpl @Inject constructor() : DtcLookupRepository {

    override fun find(code: String): DtcSpec? = DtcCatalog.dictionary[code.trim().uppercase()]

    override fun knownCodes(): Set<String> = DtcCatalog.dictionary.keys

    override fun classify(code: String): DtcSeverity = DtcSeverityClassifier.classify(code)
}
