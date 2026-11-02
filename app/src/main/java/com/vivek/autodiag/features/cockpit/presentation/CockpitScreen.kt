package com.vivek.autodiag.features.cockpit.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vivek.autodiag.R
import com.vivek.autodiag.core.utils.components.DiagBadge
import com.vivek.autodiag.core.utils.components.DiagCard
import com.vivek.autodiag.core.utils.components.DiagHeaderRow
import com.vivek.autodiag.core.utils.components.DiagMetricCard
import com.vivek.autodiag.core.utils.components.DiagOutlinedButton
import com.vivek.autodiag.core.utils.components.DiagPrimaryButton
import com.vivek.autodiag.core.utils.constants.ObdConstants
import com.vivek.autodiag.core.utils.formatter.ObdFormatters
import com.vivek.autodiag.core.utils.theme.DiagTokens

@Composable
fun CockpitRoute(viewModel: CockpitViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CockpitScreen(
        state = state,
        onTogglePause = viewModel::togglePauseStream,
        onToggleTrip = viewModel::toggleTripRecording,
    )
}

@Composable
fun CockpitScreen(
    state: CockpitUiState,
    onTogglePause: () -> Unit,
    onToggleTrip: () -> Unit,
) {
    val colors = DiagTokens.colors
    val dimens = DiagTokens.dimens
    val telemetry = state.telemetry
    val health = state.health

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimens.spaceLg),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
    ) {
        DiagCard {
            val isNominal = health?.isNominal != false
            DiagHeaderRow(
                title = stringResource(if (isNominal) R.string.health_nominal else R.string.health_attention),
                trailingBadge = {
                    DiagBadge(
                        text = stringResource(
                            if (telemetry?.isLiveBluetooth == true) R.string.transport_bt_active else R.string.transport_sim_active,
                        ),
                        containerColor = if (isNominal) colors.healthGreenBg else colors.faultRedBg,
                        contentColor = if (isNominal) colors.healthGreen else colors.faultRed,
                    )
                },
            )
        }

        DiagCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                TelemetryGauge(
                    value = (telemetry?.rpm ?: 0).toFloat(),
                    maxValue = ObdConstants.Gauge.MAX_RPM,
                    unitLabel = stringResource(R.string.unit_rpm),
                    caption = stringResource(R.string.label_rpm),
                    accentColor = colors.rpmAmber,
                )
                TelemetryGauge(
                    value = (telemetry?.speedKmh ?: 0).toFloat(),
                    maxValue = ObdConstants.Gauge.MAX_SPEED_KMH,
                    unitLabel = stringResource(R.string.unit_kmh),
                    caption = stringResource(R.string.label_speed),
                    accentColor = colors.evCyan,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
        ) {
            DiagMetricCard(
                label = stringResource(R.string.metric_ev_soc),
                value = ObdFormatters.formatPercent(telemetry?.hvBatterySocPercent ?: 0.0),
                valueColor = colors.healthGreen,
                modifier = Modifier.weight(1f),
            )
            DiagMetricCard(
                label = stringResource(R.string.metric_voltage),
                value = ObdFormatters.formatVoltage(telemetry?.controlModuleVoltage ?: 0.0),
                valueColor = if (health?.lowBatteryWarning == true) colors.faultRed else colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
        ) {
            DiagMetricCard(
                label = stringResource(R.string.metric_coolant),
                value = ObdFormatters.formatTempC(telemetry?.coolantTempC ?: 0),
                valueColor = if (health?.overheatingWarning == true) colors.faultRed else colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            DiagMetricCard(
                label = stringResource(R.string.metric_throttle),
                value = ObdFormatters.formatPercent(telemetry?.throttlePercent ?: 0.0),
                modifier = Modifier.weight(1f),
            )
        }

        DiagPrimaryButton(
            text = stringResource(if (state.isRecordingTrip) R.string.cta_stop_trip else R.string.cta_start_trip),
            onClick = onToggleTrip,
            containerColor = if (state.isRecordingTrip) colors.faultRed else colors.evCyan,
        )

        DiagOutlinedButton(
            text = stringResource(if (state.isStreamPaused) R.string.cta_resume_stream else R.string.cta_pause_stream),
            onClick = onTogglePause,
        )
    }
}
