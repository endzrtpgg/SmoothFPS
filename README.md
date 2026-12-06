# SmoothFPS

Client-side Fabric performance diagnostics and safe optimization foundation for **Minecraft Java 1.21.11**.

## Version 0.3.0

This build combines the current safe, verifiable foundations:

- Persistent config at `.minecraft/config/smoothfps.json`.
- Client tick workload average, peak and approximate p95 histogram bucket.
- JVM heap, garbage-collection, thread and processor diagnostics.
- HUD callback frame-interval sampling with approximate FPS, average, peak and p95 bucket.
- Configurable logging interval (2–60 seconds).
- Java 21 build via GitHub Actions.

### Configuration

```json
{
  "diagnosticsEnabled": true,
  "frameDiagnosticsEnabled": true,
  "logIntervalSeconds": 10
}
```

Restart Minecraft after editing the config.

### Interpreting measurements

Tick workload is time spent between Fabric client tick callbacks. Frame diagnostics measure intervals between HUD render callbacks. They are useful estimates, not GPU timings; they can include VSync, scheduling and other effects. Neither metric is server TPS or network ping. Approximate FPS is derived from the average HUD-frame interval.

## Seven development areas

| Area | Status in this build |
| --- | --- |
| FPS/frame-time diagnostics | Implemented as HUD callback interval estimates |
| Chunk rendering optimization | Not enabled; needs version-specific profiling and safe render pipeline hooks |
| Render-only entity culling | Not enabled; must be validated against visibility, outline, nameplate and mod compatibility |
| CPU/memory analysis | Tick and JVM diagnostics implemented; deeper profiling remains |
| Adaptive optimization | Not enabled; no automatic quality changes without measured evidence and user control |
| In-game settings screen | Not yet implemented; config file is currently the supported control |
| Compatibility/regression tests | CI compile/build check is enabled; in-game compatibility testing remains |

## Safety principles

SmoothFPS does not remove entities, suppress entity/world ticks, alter redstone, change server-authoritative behavior, force an FPS cap, or promise unlimited FPS/render distance. Rendering optimizations will only be enabled after correctness and compatibility testing.

## Build

Requirements: Java 21, Gradle, Fabric Loader and Fabric API for Minecraft 1.21.11.

Run `gradle build`. The remapped JAR is produced in `build/libs/`.
