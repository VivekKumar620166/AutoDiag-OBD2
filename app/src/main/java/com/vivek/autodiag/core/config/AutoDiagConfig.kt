package com.vivek.autodiag.core.config

import com.vivek.autodiag.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

interface AutoDiagConfig {
    val elm327SppUuid: String
    val telemetryPollIntervalMs: Long
    val telemetryBufferCapacity: Int
    val stateSubscriptionTimeoutMs: Long
    val maxRecentTrips: Int
    val batteryLowThresholdV: Double
    val coolantHighThresholdC: Int
}

@Singleton
class BuildConfigAutoDiagConfig @Inject constructor() : AutoDiagConfig {
    override val elm327SppUuid: String get() = BuildConfig.ELM327_SPP_UUID
    override val telemetryPollIntervalMs: Long get() = BuildConfig.TELEMETRY_POLL_INTERVAL_MS
    override val telemetryBufferCapacity: Int get() = BuildConfig.TELEMETRY_BUFFER_CAPACITY
    override val stateSubscriptionTimeoutMs: Long get() = BuildConfig.STATE_SUBSCRIPTION_TIMEOUT_MS
    override val maxRecentTrips: Int get() = BuildConfig.MAX_RECENT_TRIPS
    override val batteryLowThresholdV: Double get() = BuildConfig.BATTERY_LOW_THRESHOLD_V
    override val coolantHighThresholdC: Int get() = BuildConfig.COOLANT_HIGH_THRESHOLD_C
}
