package com.vivek.autodiag.data.datasource

import com.vivek.autodiag.core.database.dao.TripDao
import com.vivek.autodiag.core.database.entity.TripEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface TelemetryLocalDataSource {
    fun observeRecentTrips(limit: Int): Flow<List<TripEntity>>
    suspend fun insertTrip(trip: TripEntity)
}

@Singleton
class RoomTelemetryLocalDataSource @Inject constructor(
    private val tripDao: TripDao,
) : TelemetryLocalDataSource {
    override fun observeRecentTrips(limit: Int): Flow<List<TripEntity>> = tripDao.observeRecent(limit)

    override suspend fun insertTrip(trip: TripEntity) {
        tripDao.insert(trip)
    }
}
