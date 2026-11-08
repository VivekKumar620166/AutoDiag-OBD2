package com.vivek.autodiag.data.datasource

import com.vivek.autodiag.core.common.AppResult
import com.vivek.autodiag.core.obd.ObdTransport
import javax.inject.Inject
import javax.inject.Singleton

interface DiagnosticsRemoteDataSource {
    suspend fun readStoredDtcs(): AppResult<List<String>>
    suspend fun readPendingDtcs(): AppResult<List<String>>
    suspend fun clearDtcs(): AppResult<Unit>
}

@Singleton
class ObdDiagnosticsRemoteDataSource @Inject constructor(
    private val transport: ObdTransport,
) : DiagnosticsRemoteDataSource {
    override suspend fun readStoredDtcs(): AppResult<List<String>> = transport.queryStoredDtcs()

    override suspend fun readPendingDtcs(): AppResult<List<String>> = transport.queryPendingDtcs()

    override suspend fun clearDtcs(): AppResult<Unit> = transport.clearDtcs()
}
