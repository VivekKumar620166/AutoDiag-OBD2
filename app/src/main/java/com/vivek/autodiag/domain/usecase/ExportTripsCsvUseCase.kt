package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.domain.model.TripRecord
import javax.inject.Inject

class ExportTripsCsvUseCase @Inject constructor(
    private val computeEfficiency: ComputeTripEfficiencyUseCase,
) {
    operator fun invoke(trips: List<TripRecord>): String {
        val sb = StringBuilder("id,duration_sec,peak_speed_kmh,peak_rpm,min_voltage,faults,eco_score\n")
        for (trip in trips) {
            val sec = ((trip.endedAtMs - trip.startedAtMs).coerceAtLeast(0L) / 1_000L)
            val eco = computeEfficiency(trip)
            sb.append("${trip.id},$sec,${trip.peakSpeedKmh},${trip.peakRpm},${trip.minVoltage},${trip.faultCount},$eco\n")
        }
        return sb.toString().trimEnd()
    }
}
