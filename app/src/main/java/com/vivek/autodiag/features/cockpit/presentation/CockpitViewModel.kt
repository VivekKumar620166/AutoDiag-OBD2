package com.vivek.autodiag.features.cockpit.presentation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vivek.autodiag.core.common.DispatcherProvider
import com.vivek.autodiag.core.config.AutoDiagConfig
import com.vivek.autodiag.core.utils.extensions.stateInUi
import com.vivek.autodiag.domain.model.ObdTelemetry
import com.vivek.autodiag.domain.model.VehicleHealthSummary
import com.vivek.autodiag.domain.repository.DiagnosticsRepository
import com.vivek.autodiag.domain.repository.TelemetryRepository
import com.vivek.autodiag.domain.usecase.EvaluateVehicleHealthUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class CockpitUiState(
    val telemetry: ObdTelemetry? = null,
    val health: VehicleHealthSummary? = null,
    val isStreamPaused: Boolean = false,
    val isRecordingTrip: Boolean = false,
    val faultCount: Int = 0,
)

@HiltViewModel
class CockpitViewModel @Inject constructor(
    private val telemetryRepository: TelemetryRepository,
    diagnosticsRepository: DiagnosticsRepository,
    private val evaluateVehicleHealth: EvaluateVehicleHealthUseCase,
    config: AutoDiagConfig,
    dispatchers: DispatcherProvider,
) : ViewModel() {

    val state: StateFlow<CockpitUiState> = combine(
        telemetryRepository.observeTelemetry(),
        diagnosticsRepository.observeFaults(),
        telemetryRepository.observeIsStreamPaused(),
        telemetryRepository.observeIsRecordingTrip(),
    ) { telemetry, faults, paused, recording ->
        CockpitUiState(
            telemetry = telemetry,
            health = evaluateVehicleHealth(telemetry, faults),
            isStreamPaused = paused,
            isRecordingTrip = recording,
            faultCount = faults.size,
        )
    }
        .flowOn(dispatchers.default)
        .stateInUi(
            scope = viewModelScope,
            initialValue = CockpitUiState(),
            stopTimeoutMs = config.stateSubscriptionTimeoutMs,
        )

    fun togglePauseStream() {
        telemetryRepository.setStreamPaused(!state.value.isStreamPaused)
    }

    fun toggleTripRecording() {
        viewModelScope.launch {
            telemetryRepository.toggleTripRecording(state.value.faultCount)
        }
    }
}
