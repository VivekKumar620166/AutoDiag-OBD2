# AutoDiag-OBD2 — Automotive EV & OBD-II BLE Diagnostics (Kotlin / Compose)

An Android automotive diagnostics & EV telemetry application built with **Kotlin, Jetpack Compose, Hilt, Coroutines/Flow, and Clean Architecture**. Implements a full BLE OBD-II acquisition stack — ELM327 hex parsing, ISO-TP frame reassembly, DTC decoding, freeze-frame capture, EV battery health analytics, and trip CSV/JSON export.

## Engineering Highlights
- **OBD-II Protocol Layer:** `Elm327HexParser` + `HexFrameSanitizer` normalize adapter responses, `IsoTpReassembler` performs multi-frame reassembly, and `BluetoothSessionStateMachine` drives connect/init/stream transitions with capped exponential backoff.
- **DTC Fault Decoding:** `DtcCodeDecoder` + `DtcSeverityClassifier` resolve raw fault codes, and `FreezeFrameCodec` captures the engine/battery snapshot at fault time via `CaptureFreezeFrameUseCase`.
- **EV Battery Analytics:** `EstimateBatterySohUseCase`, `DetectCellImbalanceUseCase`, `EvaluateThermalThrottlingUseCase` and `EvaluateVehicleHealthUseCase` grade pack health.
- **Trip Analytics & Export:** `ComputeTripEfficiencyUseCase`, `ExportTripsCsvUseCase` (RFC-4180) and `ExportTripsJsonUseCase` produce shareable trip logs.
- **Clean UI Standardization:** 100% externalized strings in `strings.xml` and shared `core/utils/components/`.

## Architecture

```mermaid
flowchart TD
    subgraph UI["Jetpack Compose UI"]
        Cockpit["CockpitScreen"]
        Diag["DiagnosticsScreen"]
        Trips["TripHistoryScreen"]
    end

    Cockpit --> CockpitVM["CockpitViewModel"]
    Diag --> DiagVM["DiagnosticsViewModel"]
    Trips --> TripUC["ComputeTripEfficiency / ExportTripsCsv / ExportTripsJson"]

    CockpitVM --> EvUC["EstimateBatterySoh · DetectCellImbalance<br/>EvaluateThermalThrottling · EvaluateVehicleHealth"]
    DiagVM --> DtcUC["CaptureFreezeFrame · DecodeDtc"]

    EvUC --> TelemetryRepo["TelemetryRepository"]
    DtcUC --> DiagRepo["DiagnosticsRepository"]
    TripUC --> DiagRepo
    TelemetryRepo --> LocalDS["TelemetryLocalDataSource (Room)"]
    DiagRepo --> RemoteDS["DiagnosticsRemoteDataSource"]

    RemoteDS --> Pipeline["OBD-II Frame Pipeline<br/>Elm327HexParser → HexFrameSanitizer → IsoTpReassembler<br/>→ DtcCodeDecoder → DtcSeverityClassifier · FreezeFrameCodec"]
    Pipeline --> Transport["ObdTransport (BLE) + BluetoothSessionStateMachine"]
```

## Verification & CI
```bash
./gradlew testDebugUnitTest lintDebug
```
- **Test Suite:** `36` unit tests across `16` spec classes (`0` failures, `0` skipped) + `0` Android Lint errors.
