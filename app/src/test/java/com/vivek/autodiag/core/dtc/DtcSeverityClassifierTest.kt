package com.vivek.autodiag.core.dtc

import com.vivek.autodiag.domain.model.DtcSeverity
import org.junit.Assert.assertEquals
import org.junit.Test

class DtcSeverityClassifierTest {

    @Test
    fun `prefers catalog severity when the code is known`() {
        assertEquals(DtcSeverity.CRITICAL, DtcSeverityClassifier.classify("p0a80"))
        assertEquals(DtcSeverity.WARNING, DtcSeverityClassifier.classify("p0420"))
    }

    @Test
    fun `grades misfire and network codes critical`() {
        assertEquals(DtcSeverity.CRITICAL, DtcSeverityClassifier.classify("P0301"))
        assertEquals(DtcSeverity.CRITICAL, DtcSeverityClassifier.classify("U1999"))
    }

    @Test
    fun `grades chassis and body codes lower`() {
        assertEquals(DtcSeverity.WARNING, DtcSeverityClassifier.classify("C1234"))
        assertEquals(DtcSeverity.INFO, DtcSeverityClassifier.classify("B1234"))
        assertEquals(DtcSeverity.INFO, DtcSeverityClassifier.classify("XYZ"))
    }
}
