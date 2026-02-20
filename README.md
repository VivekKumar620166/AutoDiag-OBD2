# AutoDiag-OBD2 — Automotive EV & OBD-II BLE Diagnostics (Kotlin / Compose)

An Android automotive diagnostics & EV telemetry application built with **Kotlin, Jetpack Compose, Hilt, Coroutines/Flow, and Clean Architecture**. Simulates BLE OBD-II PID streaming, DTC fault code inspection, freeze-frame snapshot capture, and trip efficiency CSV export.

## Engineering Highlights
- **Live Telemetry & Freeze-Frame:** Captures engine/battery state (`FreezeFrameSnapshot`) at fault detection time via `CaptureFreezeFrameUseCase`.
- **DTC Fault Filtering:** Filter active fault codes by severity (`ALL`, `CRITICAL`, `WARNING`) with `DiagSearchField` live search.
- **Trip Analytics & Export:** `ComputeTripEfficiencyUseCase` and `ExportTripsCsvUseCase` generate RFC-4180 CSV trip logs.
- **Clean UI Standardization:** 100% externalized strings in `strings.xml` and shared `core/utils/components/`.

## Architecture

```mermaid
flowchart LR
    UI["Diagnostics & Trips Compose UI"] --> VM["DiagnosticsViewModel"]
    VM --> UC["CaptureFreezeFrame / ComputeTripEfficiency / ExportTripsCsv"]
    UC --> Repo["DiagnosticsRepository"]
    Repo --> Local["TelemetryLocalDataSource"]
    Repo --> Remote["DiagnosticsRemoteDataSource (OBD-II BLE)"]
```

## Verification & CI
```bash
./gradlew testDebugUnitTest lintDebug
```
- **Test Suite:** `9` unit tests (`0` failures, `0` skipped) + `0` Android Lint errors.
