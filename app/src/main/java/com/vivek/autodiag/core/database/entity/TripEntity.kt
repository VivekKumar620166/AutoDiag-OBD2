package com.vivek.autodiag.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "trips",
    indices = [Index(value = ["endedAtMs"])],
)
data class TripEntity(
    @PrimaryKey val id: String,
    val startedAtMs: Long,
    val endedAtMs: Long,
    val peakSpeedKmh: Int,
    val peakRpm: Int,
    val minVoltage: Double,
    val faultCount: Int,
)
