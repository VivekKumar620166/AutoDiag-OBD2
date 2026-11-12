package com.vivek.autodiag.features.diagnostics.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vivek.autodiag.R
import com.vivek.autodiag.core.utils.components.DiagBadge
import com.vivek.autodiag.core.utils.components.DiagCard
import com.vivek.autodiag.core.utils.components.DiagChipStrip
import com.vivek.autodiag.core.utils.components.DiagHeaderRow
import com.vivek.autodiag.core.utils.components.DiagOutlinedButton
import com.vivek.autodiag.core.utils.components.DiagPrimaryButton
import com.vivek.autodiag.core.utils.components.DiagSearchField
import com.vivek.autodiag.core.utils.theme.DiagTokens
import com.vivek.autodiag.domain.model.DtcFault
import com.vivek.autodiag.domain.model.DtcFilter
import com.vivek.autodiag.domain.model.DtcSeverity
import com.vivek.autodiag.domain.model.FreezeFrameSnapshot

@Composable
fun DiagnosticsRoute(viewModel: DiagnosticsViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DiagnosticsScreen(
        state = state,
        onSearchChange = viewModel::updateSearchQuery,
        onSelectFilter = viewModel::setFilter,
        onScan = viewModel::scanFaults,
        onClear = viewModel::clearFaults,
    )
}

@Composable
fun DiagnosticsScreen(
    state: DiagnosticsUiState,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (DtcFilter) -> Unit,
    onScan: () -> Unit,
    onClear: () -> Unit,
) {
    val colors = DiagTokens.colors
    val dimens = DiagTokens.dimens

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimens.spaceLg),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
    ) {
        DiagSearchField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            placeholderText = stringResource(R.string.search_dtc_hint),
        )

        DiagChipStrip(
            items = DtcFilter.entries,
            selectedItem = state.activeFilter,
            itemKey = { it.name },
            itemLabel = { filter ->
                stringResource(
                    when (filter) {
                        DtcFilter.ALL -> R.string.filter_dtc_all
                        DtcFilter.CRITICAL -> R.string.filter_dtc_critical
                        DtcFilter.CONFIRMED -> R.string.filter_dtc_active
                        DtcFilter.PENDING -> R.string.filter_dtc_pending
                    },
                )
            },
            onSelect = onSelectFilter,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
        ) {
            DiagPrimaryButton(
                text = stringResource(R.string.cta_scan_dtc),
                onClick = onScan,
                modifier = Modifier.weight(1f),
            )
            DiagOutlinedButton(
                text = stringResource(R.string.cta_clear_dtc),
                onClick = onClear,
                modifier = Modifier.weight(1f),
            )
        }

        state.freezeFrame?.let { snapshot ->
            FreezeFrameCard(snapshot = snapshot)
        }

        if (state.faults.isEmpty()) {
            Text(
                text = stringResource(R.string.dtc_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(state.faults, key = { "${it.code}_${it.status.name}" }) { fault ->
                    DtcRowCard(fault = fault)
                }
            }
        }
    }
}

@Composable
private fun FreezeFrameCard(snapshot: FreezeFrameSnapshot) {
    val colors = DiagTokens.colors
    DiagCard(borderColor = colors.rpmAmber) {
        Text(
            text = stringResource(R.string.freeze_frame_title_format, snapshot.capturedForCode),
            style = MaterialTheme.typography.titleSmall,
            color = colors.rpmAmber,
        )
        Text(
            text = stringResource(
                R.string.freeze_frame_metrics_format,
                snapshot.rpm,
                snapshot.speedKmh,
                snapshot.coolantTempC,
                snapshot.controlModuleVoltage,
                snapshot.hvBatterySocPercent,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun DtcRowCard(fault: DtcFault) {
    val colors = DiagTokens.colors
    val badgeBg = if (fault.severity == DtcSeverity.CRITICAL) colors.faultRedBg else colors.evCyanBg
    val badgeFg = if (fault.severity == DtcSeverity.CRITICAL) colors.faultRed else colors.evCyan

    DiagCard {
        DiagHeaderRow(
            title = "${fault.code} (${fault.subsystem})",
            trailingBadge = {
                DiagBadge(
                    text = fault.status.name,
                    containerColor = badgeBg,
                    contentColor = badgeFg,
                )
            },
        )
        Text(text = fault.description, style = MaterialTheme.typography.bodyMedium)
    }
}
