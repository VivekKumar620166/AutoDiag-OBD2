package com.vivek.autodiag.domain.repository

import com.vivek.autodiag.domain.model.ObdTelemetry
import com.vivek.autodiag.domain.model.TripRecord
import kotlinx.coroutines.flow.Flow

interface TelemetryRepository {
    fun observeTelemetry(): Flow<ObdTelemetry>
    fun observeTelemetryHistory(): Flow<List<ObdTelemetry>>
    fun observeIsStreamPaused(): Flow<Boolean>
    fun observeIsRecordingTrip(): Flow<Boolean>
    fun observeSavedTrips(): Flow<List<TripRecord>>

    fun setStreamPaused(paused: Boolean)
    suspend fun toggleTripRecording(currentFaultCount: Int)
}
