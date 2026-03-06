package com.vivek.autodiag.domain.usecase

import com.vivek.autodiag.core.config.EvBatteryThresholds
import com.vivek.autodiag.domain.model.CellVoltageReport
import javax.inject.Inject
import kotlin.math.roundToInt

class DetectCellImbalanceUseCase @Inject constructor() {

    operator fun invoke(cellVoltagesV: List<Double>): CellVoltageReport? {
        if (cellVoltagesV.isEmpty()) return null
        val min = cellVoltagesV.min()
        val max = cellVoltagesV.max()
        val deltaMilliVolts = ((max - min) * 1_000.0).roundToInt()

        return CellVoltageReport(
            minCellVoltageV = min,
            maxCellVoltageV = max,
            deltaMilliVolts = deltaMilliVolts,
            weakestCellIndex = cellVoltagesV.indexOf(min),
            isImbalanced = deltaMilliVolts >= EvBatteryThresholds.CELL_IMBALANCE_MV,
        )
    }
}
