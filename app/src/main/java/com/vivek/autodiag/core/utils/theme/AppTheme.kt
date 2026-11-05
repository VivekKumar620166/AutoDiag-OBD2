package com.vivek.autodiag.core.utils.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.vivek.autodiag.R

@Immutable
data class AutoDiagPalette(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val evCyan: Color,
    val evCyanBg: Color,
    val rpmAmber: Color,
    val healthGreen: Color,
    val healthGreenBg: Color,
    val faultRed: Color,
    val faultRedBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textOnAccent: Color,
)

@Immutable
data class AutoDiagDimens(
    val spaceXs: Dp,
    val spaceSm: Dp,
    val spaceMd: Dp,
    val spaceLg: Dp,
    val radiusChip: Dp,
    val radiusCard: Dp,
    val borderStroke: Dp,
    val gaugeSize: Dp,
    val gaugeStroke: Dp,
    val needleStroke: Dp,
    val iconSm: Dp,
)

private val LocalPalette = staticCompositionLocalOf<AutoDiagPalette> { error("AutoDiagPalette missing") }
private val LocalDimens = staticCompositionLocalOf<AutoDiagDimens> { error("AutoDiagDimens missing") }

object DiagTokens {
    val colors: AutoDiagPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalPalette.current

    val dimens: AutoDiagDimens
        @Composable
        @ReadOnlyComposable
        get() = LocalDimens.current
}

@Composable
fun AutoDiagTheme(content: @Composable () -> Unit) {
    val palette = AutoDiagPalette(
        background = colorResource(R.color.bg_cockpit),
        surface = colorResource(R.color.surface_panel),
        surfaceElevated = colorResource(R.color.surface_elevated),
        border = colorResource(R.color.border_panel),
        evCyan = colorResource(R.color.ev_cyan),
        evCyanBg = colorResource(R.color.ev_cyan_bg),
        rpmAmber = colorResource(R.color.rpm_amber),
        healthGreen = colorResource(R.color.health_green),
        healthGreenBg = colorResource(R.color.health_green_bg),
        faultRed = colorResource(R.color.fault_red),
        faultRedBg = colorResource(R.color.fault_red_bg),
        textPrimary = colorResource(R.color.text_primary),
        textSecondary = colorResource(R.color.text_secondary),
        textOnAccent = colorResource(R.color.text_on_accent),
    )

    val dimens = AutoDiagDimens(
        spaceXs = dimensionResource(R.dimen.space_xs),
        spaceSm = dimensionResource(R.dimen.space_sm),
        spaceMd = dimensionResource(R.dimen.space_md),
        spaceLg = dimensionResource(R.dimen.space_lg),
        radiusChip = dimensionResource(R.dimen.radius_chip),
        radiusCard = dimensionResource(R.dimen.radius_card),
        borderStroke = dimensionResource(R.dimen.border_stroke),
        gaugeSize = dimensionResource(R.dimen.gauge_size),
        gaugeStroke = dimensionResource(R.dimen.gauge_stroke),
        needleStroke = dimensionResource(R.dimen.needle_stroke),
        iconSm = dimensionResource(R.dimen.icon_sm),
    )

    val scheme = darkColorScheme(
        primary = palette.evCyan,
        secondary = palette.healthGreen,
        tertiary = palette.rpmAmber,
        background = palette.background,
        surface = palette.surface,
        surfaceVariant = palette.surfaceElevated,
        onPrimary = palette.textOnAccent,
        onBackground = palette.textPrimary,
        onSurface = palette.textPrimary,
        onSurfaceVariant = palette.textSecondary,
        error = palette.faultRed,
        outline = palette.border,
    )

    val typography = Typography(
        titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary),
        titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary),
        bodyMedium = TextStyle(fontSize = 14.sp, color = palette.textPrimary),
        labelMedium = TextStyle(fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = palette.textSecondary),
        labelSmall = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = palette.textSecondary),
    )

    CompositionLocalProvider(LocalPalette provides palette, LocalDimens provides dimens) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}
