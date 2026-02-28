package com.vivek.autodiag.di

import android.content.Context
import androidx.room.Room
import com.vivek.autodiag.core.common.DefaultDispatcherProvider
import com.vivek.autodiag.core.common.DispatcherProvider
import com.vivek.autodiag.core.config.AutoDiagConfig
import com.vivek.autodiag.core.config.BuildConfigAutoDiagConfig
import com.vivek.autodiag.core.database.AutoDiagDatabase
import com.vivek.autodiag.core.database.dao.TripDao
import com.vivek.autodiag.core.obd.ObdTransport
import com.vivek.autodiag.core.obd.SimulatedElm327Transport
import com.vivek.autodiag.core.utils.constants.ObdConstants
import com.vivek.autodiag.data.datasource.DiagnosticsRemoteDataSource
import com.vivek.autodiag.data.datasource.ObdDiagnosticsRemoteDataSource
import com.vivek.autodiag.data.datasource.RoomTelemetryLocalDataSource
import com.vivek.autodiag.data.datasource.TelemetryLocalDataSource
import com.vivek.autodiag.data.repository.DiagnosticsRepositoryImpl
import com.vivek.autodiag.data.repository.DtcLookupRepositoryImpl
import com.vivek.autodiag.data.repository.TelemetryRepositoryImpl
import com.vivek.autodiag.domain.repository.DiagnosticsRepository
import com.vivek.autodiag.domain.repository.DtcLookupRepository
import com.vivek.autodiag.domain.repository.TelemetryRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DiagBindingsModule {

    @Binds
    @Singleton
    abstract fun bindConfig(impl: BuildConfigAutoDiagConfig): AutoDiagConfig

    @Binds
    @Singleton
    abstract fun bindDispatchers(impl: DefaultDispatcherProvider): DispatcherProvider

    @Binds
    @Singleton
    abstract fun bindObdTransport(impl: SimulatedElm327Transport): ObdTransport

    @Binds
    @Singleton
    abstract fun bindTelemetryLocalDataSource(impl: RoomTelemetryLocalDataSource): TelemetryLocalDataSource

    @Binds
    @Singleton
    abstract fun bindDiagnosticsRemoteDataSource(impl: ObdDiagnosticsRemoteDataSource): DiagnosticsRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindTelemetryRepository(impl: TelemetryRepositoryImpl): TelemetryRepository

    @Binds
    @Singleton
    abstract fun bindDiagnosticsRepository(impl: DiagnosticsRepositoryImpl): DiagnosticsRepository

    @Binds
    @Singleton
    abstract fun bindDtcLookupRepository(impl: DtcLookupRepositoryImpl): DtcLookupRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DiagProvidersModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AutoDiagDatabase =
        Room.databaseBuilder(
            context,
            AutoDiagDatabase::class.java,
            ObdConstants.Database.NAME,
        ).build()

    @Provides
    fun provideTripDao(db: AutoDiagDatabase): TripDao = db.tripDao()
}
