# AutoDiag OBD2

**Domain 2: Automotive IoT, EV & Telematics** | Native Android Kotlin | Jetpack Compose + Feature-First Clean Architecture + MVVM + Event-Driven Telemetry Pipeline

## Architecture

- **Hardware Stream Strategy (`core/obd/`):** `ObdTransport` abstracts ELM327 serial hex communication (`SimulatedElm327Transport` default offline/demo simulator feeding real hex frames into `Elm327HexParser` + `BluetoothSppElm327Transport` for SPP adapters).
- **Real-Time Telemetry & Gauges:** `Flow.conflate()` + bounded `RingBuffer<ObdTelemetry>` (`O(k)` memory) drives animated Compose `Canvas` RPM and speed needle gauges at 60 FPS.
- **DTC Scanner & Health Rules:** SAE J2012 hex fault parser (`43`/`47` Mode frames) mapped in `O(1)` via `DtcCatalog`, covering Hybrid/EV HV battery (`P0A80`, `P0AA6`) and ICE/chassis faults.
- **Persistence:** Indexed Room DB stores recorded drive trips with peak RPM, peak speed, minimum 12V battery voltage, and fault counts.

## Verification

```bash
./gradlew testDebugUnitTest lintDebug
```
