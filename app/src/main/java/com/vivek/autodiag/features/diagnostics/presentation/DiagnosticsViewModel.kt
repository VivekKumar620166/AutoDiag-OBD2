package com.vivek.autodiag.features.diagnostics.presentation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vivek.autodiag.core.common.DispatcherProvider
import com.vivek.autodiag.core.config.AutoDiagConfig
import com.vivek.autodiag.core.utils.extensions.stateInUi
import com.vivek.autodiag.domain.model.DtcFault
import com.vivek.autodiag.domain.model.DtcFilter
import com.vivek.autodiag.domain.model.DtcSeverity
import com.vivek.autodiag.domain.model.DtcStatus
import com.vivek.autodiag.domain.model.FreezeFrameSnapshot
import com.vivek.autodiag.domain.repository.DiagnosticsRepository
import com.vivek.autodiag.domain.repository.TelemetryRepository
import com.vivek.autodiag.domain.usecase.CaptureFreezeFrameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class DiagnosticsUiState(
    val activeFilter: DtcFilter = DtcFilter.ALL,
    val searchQuery: String = "",
    val faults: ImmutableList<DtcFault> = persistentListOf(),
    val freezeFrame: FreezeFrameSnapshot? = null,
    val isScanning: Boolean = false,
)

@HiltViewModel
class DiagnosticsViewModel @Inject constructor(
    private val diagnosticsRepository: DiagnosticsRepository,
    telemetryRepository: TelemetryRepository,
    private val captureFreezeFrame: CaptureFreezeFrameUseCase,
    config: AutoDiagConfig,
    dispatchers: DispatcherProvider,
) : ViewModel() {

    private val filter = MutableStateFlow(DtcFilter.ALL)
    private val searchQuery = MutableStateFlow("")
    private val scanning = MutableStateFlow(false)

    val state: StateFlow<DiagnosticsUiState> = combine(
        filter,
        searchQuery,
        diagnosticsRepository.observeFaults(),
        telemetryRepository.observeTelemetry(),
        scanning,
    ) { activeFilter, query, faults, telemetry, isScanning ->
        val byFilter = when (activeFilter) {
            DtcFilter.ALL -> faults
            DtcFilter.CRITICAL -> faults.filter { it.severity == DtcSeverity.CRITICAL }
            DtcFilter.CONFIRMED -> faults.filter { it.status == DtcStatus.CONFIRMED }
            DtcFilter.PENDING -> faults.filter { it.status == DtcStatus.PENDING }
        }
        val normalized = query.trim().lowercase()
        val visible = if (normalized.isEmpty()) {
            byFilter
        } else {
            byFilter.filter {
                it.code.lowercase().contains(normalized) ||
                    it.subsystem.lowercase().contains(normalized) ||
                    it.description.lowercase().contains(normalized)
            }
        }
        DiagnosticsUiState(
            activeFilter = activeFilter,
            searchQuery = query,
            faults = visible.toImmutableList(),
            freezeFrame = captureFreezeFrame(faults, telemetry),
            isScanning = isScanning,
        )
    }
        .flowOn(dispatchers.default)
        .stateInUi(
            scope = viewModelScope,
            initialValue = DiagnosticsUiState(),
            stopTimeoutMs = config.stateSubscriptionTimeoutMs,
        )

    fun setFilter(next: DtcFilter) {
        filter.value = next
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun scanFaults() {
        viewModelScope.launch {
            scanning.value = true
            try {
                diagnosticsRepository.scanEcuFaults()
            } finally {
                scanning.value = false
            }
        }
    }

    fun clearFaults() {
        viewModelScope.launch {
            diagnosticsRepository.clearStoredFaults()
        }
    }
}
