package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.domain.model.TripRecord
import javax.inject.Inject

class ComputeTripEfficiencyUseCase @Inject constructor() {

    operator fun invoke(trip: TripRecord): Int {
        var score = 100
        if (trip.peakRpm > 4_800) score -= 20
        else if (trip.peakRpm > 3_800) score -= 8
        if (trip.minVoltage < 11.9) score -= 18
        if (trip.faultCount > 0) score -= minOf(40, trip.faultCount * 15)
        return score.coerceIn(0, 100)
    }
}
