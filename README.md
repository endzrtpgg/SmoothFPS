# SmoothFPS

Client-side Fabric performance work and optional diagnostics for **Minecraft Java 1.21.11**.

## Version 0.4.1

This update removes SmoothFPS' continuous diagnostic callbacks from normal gameplay by default:

- Tick timing callbacks are no longer registered unless diagnostics are explicitly enabled.
- HUD frame sampling is no longer registered unless frame diagnostics are explicitly enabled.
- Existing version 0.4.0 config files are migrated once to the low-overhead defaults.
- Diagnostic samplers remain available as opt-in tools.
- No game simulation, entity ticks, redstone, block updates, FPS cap or monitor refresh settings are changed.

This avoids SmoothFPS measuring every tick/frame while you play. The expected gain is limited to the small overhead caused by SmoothFPS itself; it is **not** a replacement for chunk-renderer or occlusion-culling optimizations, and no fixed FPS increase is promised.

## Configuration

Diagnostics are off by default:

```json
{
  "configVersion": 2,
  "diagnosticsEnabled": false,
  "frameDiagnosticsEnabled": false,
  "logIntervalSeconds": 10
}
```

Set either diagnostics option to `true` and restart Minecraft to enable its measurements. The log interval is clamped to 2–60 seconds.

## Testing

Compare the same world, position, camera direction, graphics settings, render distance, resource packs and background apps before and after installing this build. Run each test for at least 60 seconds after the world has settled. Since diagnostics are disabled by default, enable them in the config only when collecting measurements; remember that sampling itself adds a little overhead.

HUD callback intervals are estimates, not GPU timings, and can include VSync and scheduling effects. Tick workload is not FPS, server TPS or network ping.

## Optimization status and safety

This is a conservative low-overhead update, not a major rendering rewrite. Chunk renderer and occlusion-culling changes still need version-specific render-pipeline validation. SmoothFPS does not remove entities, suppress entity/world ticks, alter redstone, change server-authoritative behavior, force an FPS cap, or promise unlimited FPS/render distance.

## Build

Requirements: Java 21, Gradle, Fabric Loader and Fabric API for Minecraft 1.21.11.

Run `gradle build`. The remapped JAR is produced in `build/libs/`.
