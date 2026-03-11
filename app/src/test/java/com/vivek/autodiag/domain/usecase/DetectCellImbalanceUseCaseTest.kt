package com.vivek.autodiag.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectCellImbalanceUseCaseTest {

    private val useCase = DetectCellImbalanceUseCase()

    @Test
    fun `flags imbalance only past the millivolt threshold`() {
        val balanced = useCase(listOf(3.70, 3.72, 3.71))!!
        assertFalse(balanced.isImbalanced)
        assertEquals(20, balanced.deltaMilliVolts)

        val imbalanced = useCase(listOf(3.70, 3.78, 3.71))!!
        assertTrue(imbalanced.isImbalanced)
        assertEquals(0, imbalanced.weakestCellIndex)
    }

    @Test
    fun `returns null with no cells`() {
        assertNull(useCase(emptyList()))
    }
}
