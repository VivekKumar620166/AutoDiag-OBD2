package com.vivek.autodiag.features.trips.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.vivek.autodiag.R
import com.vivek.autodiag.core.common.DispatcherProvider
import com.vivek.autodiag.core.config.AutoDiagConfig
import com.vivek.autodiag.core.utils.components.DiagBadge
import com.vivek.autodiag.core.utils.components.DiagCard
import com.vivek.autodiag.core.utils.components.DiagHeaderRow
import com.vivek.autodiag.core.utils.components.DiagPrimaryButton
import com.vivek.autodiag.core.utils.extensions.stateInUi
import com.vivek.autodiag.core.utils.theme.DiagTokens
import com.vivek.autodiag.domain.model.TripRecord
import com.vivek.autodiag.domain.repository.TelemetryRepository
import com.vivek.autodiag.domain.usecase.ComputeTripEfficiencyUseCase
import com.vivek.autodiag.domain.usecase.ExportTripsCsvUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

data class TripHistoryItem(
    val trip: TripRecord,
    val ecoScore: Int,
)

@Immutable
data class TripHistoryUiState(
    val items: ImmutableList<TripHistoryItem> = persistentListOf(),
    val latestCsvExport: String? = null,
)

@HiltViewModel
class TripHistoryViewModel @Inject constructor(
    telemetryRepository: TelemetryRepository,
    private val computeEfficiency: ComputeTripEfficiencyUseCase,
    private val exportCsv: ExportTripsCsvUseCase,
    config: AutoDiagConfig,
    dispatchers: DispatcherProvider,
) : ViewModel() {

    private val csvExport = MutableStateFlow<String?>(null)

    val state: StateFlow<TripHistoryUiState> = combine(
        telemetryRepository.observeSavedTrips(),
        csvExport,
    ) { trips, latestCsv ->
        val mapped = trips.map { TripHistoryItem(trip = it, ecoScore = computeEfficiency(it)) }
        TripHistoryUiState(
            items = mapped.toImmutableList(),
            latestCsvExport = latestCsv,
        )
    }
        .flowOn(dispatchers.default)
        .stateInUi(
            scope = viewModelScope,
            initialValue = TripHistoryUiState(),
            stopTimeoutMs = config.stateSubscriptionTimeoutMs,
        )

    fun generateCsvReport() {
        val rawTrips = state.value.items.map { it.trip }
        if (rawTrips.isEmpty()) return
        csvExport.value = exportCsv(rawTrips)
    }
}

@Composable
fun TripHistoryRoute(viewModel: TripHistoryViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TripHistoryScreen(
        state = state,
        onExportCsv = viewModel::generateCsvReport,
    )
}

@Composable
fun TripHistoryScreen(
    state: TripHistoryUiState,
    onExportCsv: () -> Unit = {},
) {
    val colors = DiagTokens.colors
    val dimens = DiagTokens.dimens

    if (state.items.isEmpty()) {
        Text(
            text = stringResource(R.string.trips_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            modifier = Modifier.padding(dimens.spaceLg),
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimens.spaceLg),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
    ) {
        DiagPrimaryButton(
            text = stringResource(R.string.cta_export_csv),
            onClick = onExportCsv,
        )

        state.latestCsvExport?.let { csv ->
            DiagCard {
                Text(
                    text = stringResource(R.string.csv_report_preview_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = csv,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
        ) {
            items(state.items, key = { it.trip.id }) { item ->
                val trip = item.trip
                DiagCard {
                    val durationSec = ((trip.endedAtMs - trip.startedAtMs).coerceAtLeast(0L) / 1_000L)
                    DiagHeaderRow(
                        title = stringResource(R.string.trip_duration_format, durationSec),
                        trailingBadge = {
                            DiagBadge(
                                text = stringResource(R.string.trip_dtc_badge_format, trip.faultCount, item.ecoScore),
                                containerColor = if (trip.faultCount > 0) colors.faultRedBg else colors.healthGreenBg,
                                contentColor = if (trip.faultCount > 0) colors.faultRed else colors.healthGreen,
                            )
                        },
                    )
                    Text(
                        text = stringResource(
                            R.string.trip_summary_format,
                            trip.peakSpeedKmh,
                            trip.peakRpm,
                            trip.minVoltage,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}
