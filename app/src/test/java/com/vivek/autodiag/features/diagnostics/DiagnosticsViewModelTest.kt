package com.vivek.autodiag.features.diagnostics

import app.cash.turbine.test
import com.vivek.autodiag.core.common.AppResult
import com.vivek.autodiag.core.common.DispatcherProvider
import com.vivek.autodiag.core.config.AutoDiagConfig
import com.vivek.autodiag.domain.model.DtcFault
import com.vivek.autodiag.domain.model.DtcFilter
import com.vivek.autodiag.domain.model.DtcSeverity
import com.vivek.autodiag.domain.model.DtcStatus
import com.vivek.autodiag.domain.model.ObdTelemetry
import com.vivek.autodiag.domain.repository.DiagnosticsRepository
import com.vivek.autodiag.domain.repository.TelemetryRepository
import com.vivek.autodiag.domain.usecase.CaptureFreezeFrameUseCase
import com.vivek.autodiag.features.diagnostics.presentation.DiagnosticsViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiagnosticsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val dispatchers = object : DispatcherProvider {
        override val main: CoroutineDispatcher = testDispatcher
        override val io: CoroutineDispatcher = testDispatcher
        override val default: CoroutineDispatcher = testDispatcher
    }

    private val config = object : AutoDiagConfig {
        override val elm327SppUuid = "00001101-0000-1000-8000-00805F9B34FB"
        override val telemetryPollIntervalMs = 250L
        override val telemetryBufferCapacity = 120
        override val stateSubscriptionTimeoutMs = 5_000L
        override val maxRecentTrips = 20
        override val batteryLowThresholdV = 11.8
        override val coolantHighThresholdC = 105
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `filters by critical severity and search query while attaching freeze frame`() = runTest(testDispatcher) {
        val diagRepo = mockk<DiagnosticsRepository>()
        val telemetryRepo = mockk<TelemetryRepository>()
        val faults = listOf(
            DtcFault("C0035", "Left front wheel sensor", "Chassis", DtcSeverity.CRITICAL, DtcStatus.CONFIRMED),
            DtcFault("P0128", "Coolant below temp", "Powertrain", DtcSeverity.WARNING, DtcStatus.PENDING),
        )
        val sampleTelemetry = ObdTelemetry(2_400, 65, 90, 22.0, 14.0, 81.0, 100L, false)

        every { diagRepo.observeFaults() } returns flowOf(faults)
        every { telemetryRepo.observeTelemetry() } returns flowOf(sampleTelemetry)
        coEvery { diagRepo.scanEcuFaults() } returns AppResult.Success(faults)

        val vm = DiagnosticsViewModel(
            diagnosticsRepository = diagRepo,
            telemetryRepository = telemetryRepo,
            captureFreezeFrame = CaptureFreezeFrameUseCase(),
            config = config,
            dispatchers = dispatchers,
        )

        vm.state.test {
            skipItems(1)
            val initial = awaitItem()
            assertEquals(2, initial.faults.size)
            assertNotNull(initial.freezeFrame)
            assertEquals("C0035", initial.freezeFrame?.capturedForCode)

            vm.setFilter(DtcFilter.CRITICAL)
            val critical = awaitItem()
            assertEquals(1, critical.faults.size)
            assertEquals("C0035", critical.faults.first().code)

            vm.setFilter(DtcFilter.ALL)
            awaitItem()
            vm.updateSearchQuery("powertrain")
            val queryMatched = awaitItem()
            assertEquals(1, queryMatched.faults.size)
            assertEquals("P0128", queryMatched.faults.first().code)
        }
    }
}
