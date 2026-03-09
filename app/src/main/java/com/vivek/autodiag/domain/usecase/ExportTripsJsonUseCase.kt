package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.domain.model.TripRecord
import javax.inject.Inject

class ExportTripsJsonUseCase @Inject constructor(
    private val computeEfficiency: ComputeTripEfficiencyUseCase,
) {
    operator fun invoke(trips: List<TripRecord>): String {
        val json = StringBuilder("[")
        trips.forEachIndexed { index, trip ->
            if (index > 0) json.append(',')
            val durationSec = ((trip.endedAtMs - trip.startedAtMs).coerceAtLeast(0L) / 1_000L)
            json.append('{')
            json.append("\"id\":\"").append(escape(trip.id)).append("\",")
            json.append("\"duration_sec\":").append(durationSec).append(',')
            json.append("\"peak_speed_kmh\":").append(trip.peakSpeedKmh).append(',')
            json.append("\"peak_rpm\":").append(trip.peakRpm).append(',')
            json.append("\"min_voltage\":").append(number(trip.minVoltage)).append(',')
            json.append("\"faults\":").append(trip.faultCount).append(',')
            json.append("\"eco_score\":").append(computeEfficiency(trip))
            json.append('}')
        }
        return json.append(']').toString()
    }

    private fun escape(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"")

    private fun number(value: Double): String =
        if (value == value.toLong().toDouble()) value.toLong().toString() else value.toString()
}
