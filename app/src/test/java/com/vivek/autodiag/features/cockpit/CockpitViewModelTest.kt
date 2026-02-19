package com.vivek.autodiag.features.cockpit

import app.cash.turbine.test
import com.vivek.autodiag.core.common.DispatcherProvider
import com.vivek.autodiag.core.config.AutoDiagConfig
import com.vivek.autodiag.domain.model.ObdTelemetry
import com.vivek.autodiag.domain.repository.DiagnosticsRepository
import com.vivek.autodiag.domain.repository.TelemetryRepository
import com.vivek.autodiag.domain.usecase.EvaluateVehicleHealthUseCase
import com.vivek.autodiag.features.cockpit.presentation.CockpitViewModel
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CockpitViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val dispatchers = object : DispatcherProvider {
        override val main: CoroutineDispatcher = testDispatcher
        override val io: CoroutineDispatcher = testDispatcher
        override val default: CoroutineDispatcher = testDispatcher
    }

    private val config = object : AutoDiagConfig {
        override val elm327SppUuid = "00001101"
        override val telemetryPollIntervalMs = 250L
        override val telemetryBufferCapacity = 90
        override val stateSubscriptionTimeoutMs = 5_000L
        override val maxRecentTrips = 40
        override val batteryLowThresholdV = 11.8
        override val coolantHighThresholdC = 104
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
    fun `emits cockpit telemetry state and forwards pause and recording controls`() = runTest(testDispatcher) {
        val telemetryRepo = mockk<TelemetryRepository>()
        val diagRepo = mockk<DiagnosticsRepository>()

        every { telemetryRepo.observeTelemetry() } returns flowOf(
            ObdTelemetry(2_100, 64, 89, 28.0, 14.1, 80.0, 1L, false),
        )
        every { telemetryRepo.observeIsStreamPaused() } returns flowOf(false)
        every { telemetryRepo.observeIsRecordingTrip() } returns flowOf(false)
        every { telemetryRepo.setStreamPaused(any()) } just runs
        coVerifyDelegate(telemetryRepo)
        every { diagRepo.observeFaults() } returns flowOf(emptyList())

        val vm = CockpitViewModel(
            telemetryRepository = telemetryRepo,
            diagnosticsRepository = diagRepo,
            evaluateVehicleHealth = EvaluateVehicleHealthUseCase(config),
            config = config,
            dispatchers = dispatchers,
        )

        vm.state.test {
            skipItems(1)
            val state = awaitItem()
            assertEquals(2_100, state.telemetry?.rpm)
            assertEquals(true, state.health?.isNominal)
        }

        vm.togglePauseStream()
        verify(exactly = 1) { telemetryRepo.setStreamPaused(true) }

        vm.toggleTripRecording()
        advanceUntilIdle()
        coVerify(exactly = 1) { telemetryRepo.toggleTripRecording(0) }
    }

    private fun coVerifyDelegate(repo: TelemetryRepository) {
        io.mockk.coEvery { repo.toggleTripRecording(any()) } just runs
    }
}
