package com.vivek.autodiag.data.repository

import com.vivek.autodiag.core.common.AppResult
import com.vivek.autodiag.core.common.DispatcherProvider
import com.vivek.autodiag.data.datasource.DiagnosticsRemoteDataSource
import com.vivek.autodiag.domain.model.DtcFault
import com.vivek.autodiag.domain.model.DtcStatus
import com.vivek.autodiag.domain.repository.DiagnosticsRepository
import com.vivek.autodiag.domain.usecase.DecodeDtcUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiagnosticsRepositoryImpl @Inject constructor(
    private val remoteDataSource: DiagnosticsRemoteDataSource,
    private val decodeDtc: DecodeDtcUseCase,
    private val dispatchers: DispatcherProvider,
) : DiagnosticsRepository {

    private val _faults = MutableStateFlow<List<DtcFault>>(emptyList())

    init {
        CoroutineScope(SupervisorJob() + dispatchers.io).launch {
            scanEcuFaults()
        }
    }

    override fun observeFaults(): Flow<List<DtcFault>> = _faults.asStateFlow()

    override suspend fun scanEcuFaults(): AppResult<List<DtcFault>> = withContext(dispatchers.io) {
        val storedRes = remoteDataSource.readStoredDtcs()
        if (storedRes is AppResult.Failure) return@withContext storedRes
        val pendingRes = remoteDataSource.readPendingDtcs()
        if (pendingRes is AppResult.Failure) return@withContext pendingRes

        val confirmed = decodeDtc((storedRes as AppResult.Success).data, DtcStatus.CONFIRMED)
        val pending = decodeDtc((pendingRes as AppResult.Success).data, DtcStatus.PENDING)
        val combined = confirmed + pending
        _faults.value = combined
        AppResult.Success(combined)
    }

    override suspend fun clearStoredFaults(): AppResult<Unit> = withContext(dispatchers.io) {
        val res = remoteDataSource.clearDtcs()
        if (res is AppResult.Success) {
            _faults.value = emptyList()
        }
        res
    }
}
