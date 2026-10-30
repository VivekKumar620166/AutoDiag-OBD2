package com.vivek.autodiag.features.cockpit.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.vivek.autodiag.core.utils.constants.ObdConstants
import com.vivek.autodiag.core.utils.theme.DiagTokens
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TelemetryGauge(
    value: Float,
    maxValue: Float,
    unitLabel: String,
    caption: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = DiagTokens.colors
    val dimens = DiagTokens.dimens
    val ratio by animateFloatAsState(
        targetValue = (value / maxValue).coerceIn(0f, 1f),
        label = "gauge_sweep",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(dimens.gaugeSize),
        ) {
            Canvas(modifier = Modifier.size(dimens.gaugeSize)) {
                val strokePx = dimens.gaugeStroke.toPx()
                drawArc(
                    color = colors.border,
                    startAngle = ObdConstants.Gauge.START_ANGLE_DEG,
                    sweepAngle = ObdConstants.Gauge.SWEEP_ANGLE_DEG,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
                drawArc(
                    color = accentColor,
                    startAngle = ObdConstants.Gauge.START_ANGLE_DEG,
                    sweepAngle = ObdConstants.Gauge.SWEEP_ANGLE_DEG * ratio,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )

                val angleRad = Math.toRadians(
                    (ObdConstants.Gauge.START_ANGLE_DEG + ObdConstants.Gauge.SWEEP_ANGLE_DEG * ratio).toDouble(),
                )
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = (size.minDimension / 2f) * ObdConstants.Gauge.NEEDLE_RADIUS_FACTOR
                val tip = Offset(
                    x = center.x + (radius * cos(angleRad)).toFloat(),
                    y = center.y + (radius * sin(angleRad)).toFloat(),
                )
                drawLine(
                    color = colors.textPrimary,
                    start = center,
                    end = tip,
                    strokeWidth = dimens.needleStroke.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = accentColor,
                    radius = dimens.needleStroke.toPx() * 2f,
                    center = center,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = value.toInt().toString(),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(text = unitLabel, style = MaterialTheme.typography.labelSmall)
            }
        }
        Text(text = caption, style = MaterialTheme.typography.labelMedium)
    }
}
