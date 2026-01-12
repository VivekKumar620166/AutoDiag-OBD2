package com.vivek.autodiag.core.obd

import com.vivek.autodiag.core.common.AppError
import com.vivek.autodiag.core.common.AppResult
import com.vivek.autodiag.core.common.DispatcherProvider
import com.vivek.autodiag.core.config.AutoDiagConfig
import com.vivek.autodiag.core.utils.constants.ObdConstants
import com.vivek.autodiag.domain.model.ObdTelemetry
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sin
import kotlin.random.Random

interface ObdTransport {
    fun streamTelemetry(): Flow<ObdTelemetry>
    suspend fun queryStoredDtcs(): AppResult<List<String>>
    suspend fun queryPendingDtcs(): AppResult<List<String>>
    suspend fun clearDtcs(): AppResult<Unit>
}

@Singleton
class SimulatedElm327Transport @Inject constructor(
    private val hexParser: Elm327HexParser,
    private val config: AutoDiagConfig,
    private val dispatchers: DispatcherProvider,
) : ObdTransport {

    private var cleared = false
    private val random = Random(ObdConstants.Service.POLL_SEED)

    override fun streamTelemetry(): Flow<ObdTelemetry> = flow {
        var step = 0
        while (currentCoroutineContext().isActive) {
            val wave = (sin(step * 0.14) + 1.0) * 0.5
            val rpmRaw = (900 + (wave * 4_200) + random.nextInt(-80, 80)).toInt().coerceIn(700, 7_500)
            val speedRaw = (18 + (wave * 112) + random.nextInt(-3, 4)).toInt().coerceIn(0, 210)
            val coolantRaw = (86 + (wave * 11)).toInt().coerceIn(60, 112)
            val throttleRaw = (12.0 + (wave * 64.0)).coerceIn(0.0, 100.0)
            val voltageMv = (13_800 + (wave * 450)).toInt()
            val socRaw = (84.0 - (step * 0.02)).coerceIn(15.0, 100.0)

            // Emit synthetic Mode 01 hex frames through the real Elm327HexParser
            val rpmHex = String.format("41 0C %02X %02X", (rpmRaw * 4) / 256, (rpmRaw * 4) % 256)
            val speedHex = String.format("41 0D %02X", speedRaw)
            val coolantHex = String.format("41 05 %02X", coolantRaw + 40)
            val throttleHex = String.format("41 11 %02X", ((throttleRaw * 255.0) / 100.0).toInt())
            val voltHex = String.format("41 42 %02X %02X", voltageMv / 256, voltageMv % 256)
            val socHex = String.format("41 5B %02X", ((socRaw * 255.0) / 100.0).toInt())

            val rpm = (hexParser.parseMode01Frame(rpmHex) as? ParsedPidValue.Rpm)?.value ?: rpmRaw
            val speed = (hexParser.parseMode01Frame(speedHex) as? ParsedPidValue.SpeedKmh)?.value ?: speedRaw
            val coolant = (hexParser.parseMode01Frame(coolantHex) as? ParsedPidValue.CoolantTempC)?.value ?: coolantRaw
            val throttle = (hexParser.parseMode01Frame(throttleHex) as? ParsedPidValue.ThrottlePercent)?.value ?: throttleRaw
            val voltage = (hexParser.parseMode01Frame(voltHex) as? ParsedPidValue.ControlVoltage)?.volts ?: 13.8
            val soc = (hexParser.parseMode01Frame(socHex) as? ParsedPidValue.HybridSocPercent)?.value ?: socRaw

            emit(
                ObdTelemetry(
                    rpm = rpm,
                    speedKmh = speed,
                    coolantTempC = coolant,
                    throttlePercent = throttle,
                    controlModuleVoltage = voltage,
                    hvBatterySocPercent = soc,
                    timestampMs = System.currentTimeMillis(),
                    isLiveBluetooth = false,
                ),
            )
            step++
            delay(config.telemetryPollIntervalMs)
        }
    }.flowOn(dispatchers.default)

    override suspend fun queryStoredDtcs(): AppResult<List<String>> {
        if (cleared) return AppResult.Success(emptyList())
        return AppResult.Success(hexParser.parseDtcResponse("43 0A 80 01 33"))
    }

    override suspend fun queryPendingDtcs(): AppResult<List<String>> {
        if (cleared) return AppResult.Success(emptyList())
        return AppResult.Success(hexParser.parseDtcResponse("47 05 62 40 35"))
    }

    override suspend fun clearDtcs(): AppResult<Unit> {
        cleared = true
        return AppResult.Success(Unit)
    }
}

@Suppress("unused")
class BluetoothSppElm327Transport @Inject constructor(
    private val hexParser: Elm327HexParser,
    private val config: AutoDiagConfig,
) : ObdTransport {

    override fun streamTelemetry(): Flow<ObdTelemetry> = flow {
        throw IllegalStateException("Bluetooth SPP adapter requires physical paired device (${config.elm327SppUuid})")
    }

    override suspend fun queryStoredDtcs(): AppResult<List<String>> =
        AppResult.Failure(AppError.BluetoothUnavailable("No paired ELM327 adapter connected"))

    override suspend fun queryPendingDtcs(): AppResult<List<String>> =
        AppResult.Failure(AppError.BluetoothUnavailable("No paired ELM327 adapter connected"))

    override suspend fun clearDtcs(): AppResult<Unit> =
        AppResult.Failure(AppError.BluetoothUnavailable("No paired ELM327 adapter connected"))
}
