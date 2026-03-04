package com.vivek.autodiag.core.config

object EvBatteryThresholds {
    const val PACK_EMPTY_V = 300.0
    const val PACK_FULL_V = 400.0
    const val CELL_IMBALANCE_MV = 50
    const val THERMAL_WARN_C = 45.0
    const val THERMAL_CRITICAL_C = 55.0
    const val CYCLE_FADE_PER_CYCLE = 0.00002
    const val NOMINAL_RANGE_KM = 420
}
