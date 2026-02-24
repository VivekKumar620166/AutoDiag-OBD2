package com.vivek.autodiag.core.utils.constants

object ObdConstants {
    object Pid {
        const val MODE_CURRENT = 0x41
        const val MODE_DTC = 0x43
        const val MODE_PENDING_DTC = 0x47
        const val PID_COOLANT_TEMP = 0x05
        const val PID_INTAKE_TEMP = 0x0F
        const val PID_ENGINE_RPM = 0x0C
        const val PID_VEHICLE_SPEED = 0x0D
        const val PID_THROTTLE_POS = 0x11
        const val PID_CONTROL_MODULE_VOLTAGE = 0x42
        const val PID_HYBRID_BATTERY_SOC = 0x5B
    }

    object AtCommand {
        const val RESET = "ATZ"
        const val ECHO_OFF = "ATE0"
        const val LINEFEEDS_OFF = "ATL0"
        const val SPACES_ON = "ATS1"
        const val AUTO_PROTOCOL = "ATSP0"
        const val QUERY_RPM = "010C"
        const val QUERY_SPEED = "010D"
        const val QUERY_COOLANT = "0105"
        const val QUERY_INTAKE = "010F"
        const val QUERY_THROTTLE = "0111"
        const val QUERY_VOLTAGE = "0142"
        const val QUERY_HV_SOC = "015B"
        const val QUERY_STORED_DTC = "03"
        const val QUERY_PENDING_DTC = "07"
        const val CLEAR_DTC = "04"
    }

    object Database {
        const val NAME = "autodiag_trips.db"
    }

    object Gauge {
        const val START_ANGLE_DEG = 140f
        const val SWEEP_ANGLE_DEG = 260f
        const val MAX_RPM = 8_000f
        const val MAX_SPEED_KMH = 220f
        const val NEEDLE_RADIUS_FACTOR = 0.72f
    }

    object Service {
        const val CHANNEL_ID = "obd_telemetry_channel"
        const val NOTIFICATION_ID = 2042
        const val POLL_SEED = 17
    }
}
