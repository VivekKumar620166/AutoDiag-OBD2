package com.vivek.autodiag.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vivek.autodiag.core.database.dao.TripDao
import com.vivek.autodiag.core.database.entity.TripEntity

@Database(
    entities = [TripEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AutoDiagDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
}
