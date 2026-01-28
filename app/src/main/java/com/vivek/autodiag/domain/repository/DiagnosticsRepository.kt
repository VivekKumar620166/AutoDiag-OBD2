package com.vivek.autodiag.domain.repository

import com.vivek.autodiag.core.common.AppResult
import com.vivek.autodiag.domain.model.DtcFault
import kotlinx.coroutines.flow.Flow

interface DiagnosticsRepository {
    fun observeFaults(): Flow<List<DtcFault>>
    suspend fun scanEcuFaults(): AppResult<List<DtcFault>>
    suspend fun clearStoredFaults(): AppResult<Unit>
}
