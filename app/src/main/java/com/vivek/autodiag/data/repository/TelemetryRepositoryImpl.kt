package com.vivek.autodiag.data.repository

import com.vivek.autodiag.core.common.DispatcherProvider
import com.vivek.autodiag.core.common.RingBuffer
import com.vivek.autodiag.core.config.AutoDiagConfig
import com.vivek.autodiag.core.database.entity.TripEntity
import com.vivek.autodiag.core.obd.ObdTransport
import com.vivek.autodiag.data.datasource.TelemetryLocalDataSource
import com.vivek.autodiag.data.mapper.toDomain
import com.vivek.autodiag.domain.model.ObdTelemetry
import com.vivek.autodiag.domain.model.TripRecord
import com.vivek.autodiag.domain.repository.TelemetryRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TelemetryRepositoryImpl @Inject constructor(
    transport: ObdTransport,
    private val localDataSource: TelemetryLocalDataSource,
    private val config: AutoDiagConfig,
    private val dispatchers: DispatcherProvider,
) : TelemetryRepository {

    private val scope = CoroutineScope(SupervisorJob() + dispatchers.default)
    private val ringBuffer = RingBuffer<ObdTelemetry>(config.telemetryBufferCapacity)

    private val _isPaused = MutableStateFlow(false)
    private val _isRecording = MutableStateFlow(false)

    private val _telemetry = MutableStateFlow(
        ObdTelemetry(
            rpm = 850,
            speedKmh = 0,
            coolantTempC = 82,
            throttlePercent = 8.0,
            controlModuleVoltage = 13.9,
            hvBatterySocPercent = 84.0,
            timestampMs = System.currentTimeMillis(),
            isLiveBluetooth = false,
        ),
    )
    private val _history = MutableStateFlow<List<ObdTelemetry>>(emptyList())

    private var activeTripStartMs = 0L
    private var activePeakSpeed = 0
    private var activePeakRpm = 0
    private var activeMinVoltage = Double.MAX_VALUE

    init {
        transport.streamTelemetry()
            .conflate()
            .filter { !_isPaused.value }
            .onEach { sample ->
                _telemetry.value = sample
                ringBuffer.add(sample)
                _history.value = ringBuffer.snapshot()
                if (_isRecording.value) {
                    activePeakSpeed = maxOf(activePeakSpeed, sample.speedKmh)
                    activePeakRpm = maxOf(activePeakRpm, sample.rpm)
                    activeMinVoltage = minOf(activeMinVoltage, sample.controlModuleVoltage)
                }
            }
            .flowOn(dispatchers.default)
            .launchIn(scope)
    }

    override fun observeTelemetry(): Flow<ObdTelemetry> = _telemetry.asStateFlow()

    override fun observeTelemetryHistory(): Flow<List<ObdTelemetry>> = _history.asStateFlow()

    override fun observeIsStreamPaused(): Flow<Boolean> = _isPaused.asStateFlow()

    override fun observeIsRecordingTrip(): Flow<Boolean> = _isRecording.asStateFlow()

    override fun observeSavedTrips(): Flow<List<TripRecord>> =
        localDataSource.observeRecentTrips(config.maxRecentTrips)
            .map { rows -> rows.map { it.toDomain() } }
            .flowOn(dispatchers.io)

    override fun setStreamPaused(paused: Boolean) {
        _isPaused.value = paused
    }

    override suspend fun toggleTripRecording(currentFaultCount: Int) {
        if (!_isRecording.value) {
            val latest = _telemetry.value
            activeTripStartMs = System.currentTimeMillis()
            activePeakSpeed = latest.speedKmh
            activePeakRpm = latest.rpm
            activeMinVoltage = latest.controlModuleVoltage
            _isRecording.value = true
        } else {
            _isRecording.value = false
            val entity = TripEntity(
                id = UUID.randomUUID().toString(),
                startedAtMs = activeTripStartMs,
                endedAtMs = System.currentTimeMillis(),
                peakSpeedKmh = activePeakSpeed,
                peakRpm = activePeakRpm,
                minVoltage = if (activeMinVoltage == Double.MAX_VALUE) 0.0 else activeMinVoltage,
                faultCount = currentFaultCount,
            )
            withContext(dispatchers.io) {
                localDataSource.insertTrip(entity)
            }
        }
    }
}
