package com.vivek.autodiag.data.mapper

import com.vivek.autodiag.core.database.entity.TripEntity
import com.vivek.autodiag.domain.model.TripRecord

fun TripEntity.toDomain(): TripRecord = TripRecord(
    id = id,
    startedAtMs = startedAtMs,
    endedAtMs = endedAtMs,
    peakSpeedKmh = peakSpeedKmh,
    peakRpm = peakRpm,
    minVoltage = minVoltage,
    faultCount = faultCount,
)
