# SmoothFPS

A client-side Fabric performance mod for **Minecraft 1.21.11**.

SmoothFPS combines low-overhead diagnostics with carefully tested client optimizations. Its core rule is to improve efficiency without silently changing Minecraft gameplay or server-authoritative simulation.

## Current status

**Version 0.2.0 — expanded diagnostics foundation.**

Implemented:
- Fabric client initialization.
- Persistent configuration at `.minecraft/config/smoothfps.json`.
- Client tick-workload average and peak measurements.
- Approximate p95 tick-workload bucket.
- JVM garbage-collection count and time deltas per report interval.
- Configurable diagnostics logging interval.
- GitHub Actions build workflow.

The current release is instrumentation, not a claim of increased FPS. It does not yet change chunk loading, rendering, entity behavior, or world simulation.

## Configuration

On first launch, SmoothFPS creates `config/smoothfps.json`.

```json
{
  "diagnosticsEnabled": true,
  "logIntervalSeconds": 10
}
```

- `diagnosticsEnabled`: enable or disable periodic reports.
- `logIntervalSeconds`: report interval, clamped to 2–60 seconds.

Tick workload measures time around Fabric's client tick callbacks. The p95 value is an approximate upper bucket, not an exact percentile. GC values are JVM-wide totals observed during the report interval. These values are **not** FPS, frame time, server TPS, or network ping.

## Build

Requirements:
- Minecraft 1.21.11
- Java 21
- Fabric Loader and Fabric API compatible with 1.21.11
- Gradle

Run:

```bash
gradle build
```

The distributable remapped JAR is written to `build/libs/`.

## Roadmap

- [x] Fabric client foundation
- [x] Persistent configuration
- [x] Client tick-workload diagnostics
- [x] Approximate tick p95 and JVM GC diagnostics
- [ ] FPS and frame-time diagnostics
- [ ] Chunk task and rendering profiling
- [ ] Safe render-only entity culling analysis
- [ ] Profile-guided optimizations with reversible settings
- [ ] In-game configuration screen
- [ ] Compatibility and performance regression tests

## Safety and compatibility principles

1. Measure before optimizing.
2. Do not delete, freeze, or unload entities to fake performance gains.
3. Do not skip redstone, block entity, or world simulation ticks.
4. Keep server-authoritative behavior unchanged.
5. Make every visual trade-off optional and clearly described.
6. Never promise unlimited FPS or render distance; hardware and world complexity still set limits.

## License

All rights reserved for now. A reuse license can be selected by the repository owner later.
