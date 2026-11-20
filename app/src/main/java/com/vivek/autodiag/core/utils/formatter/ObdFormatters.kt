package com.vivek.autodiag.core.utils.formatter

import java.util.Locale

object ObdFormatters {
    fun formatVoltage(volts: Double): String = String.format(Locale.US, "%.1f V", volts)
    fun formatPercent(pct: Double): String = String.format(Locale.US, "%.0f%%", pct)
    fun formatTempC(celsius: Int): String = "$celsius°C"
}
