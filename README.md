# SmoothFPS

Client-side Fabric performance diagnostics and a safe optimization foundation for **Minecraft Java 1.21.11**.

## Version 0.4.0

This build focuses on making performance changes measurable:

- Persistent config at `.minecraft/config/smoothfps.json`.
- Client tick workload average, peak and approximate p95 histogram bucket.
- JVM heap, garbage-collection, thread and processor diagnostics.
- HUD callback frame-interval sampling with estimated average FPS and frame time.
- Approximate 1% low FPS derived from the p99 frame-interval histogram bucket.
- p95/p99 frame-interval buckets and peak frame interval.
- Configurable logging interval (2–60 seconds).
- Java 21 build via GitHub Actions.

## Fair before/after FPS test

A build cannot measure a performance difference on your computer by itself. Use the same world, position, camera direction, graphics settings, render distance, resource packs and background apps for both runs.

1. With the previous version installed, stand at the test location for at least 60 seconds. Copy several `HUD frame estimate` lines from `.minecraft/logs/latest.log`.
2. Install this build, restart Minecraft, return to the same location and repeat for at least 60 seconds.
3. Compare the **avg FPS**, **1% low~FPS**, **avg frame**, **p95/p99 bucket** and **peak** values. Use the average of several intervals, not a single line.

The 1% low is an estimate based on a histogram bucket, not an exact percentile. HUD callback intervals are not GPU timer measurements and can include VSync, scheduling and other effects. Tick workload is not frame time, server TPS or network ping.

## Configuration

```json
{
  "diagnosticsEnabled": true,
  "frameDiagnosticsEnabled": true,
  "logIntervalSeconds": 10
}
```

Restart Minecraft after editing the config.

## Optimization status and safety

This version improves measurement and does not claim an FPS gain before a controlled test. It does not remove entities, suppress entity/world ticks, alter redstone, change server-authoritative behavior, force an FPS cap, or promise unlimited FPS/render distance. Chunk renderer and entity-culling changes are not enabled because they require version-specific render-pipeline validation; enabling unverified hooks could cause rendering bugs or mod conflicts.

## Build

Requirements: Java 21, Gradle, Fabric Loader and Fabric API for Minecraft 1.21.11.

Run `gradle build`. The remapped JAR is produced in `build/libs/`.
