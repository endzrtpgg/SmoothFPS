# SmoothFPS

Client-side Fabric performance preset and optional diagnostics for **Minecraft Java 1.21.11**.

## Version 0.5.0

This release applies a practical, conservative performance preset by default:

- Caps render distance at 8 chunks (only lowers it if the current value is higher).
- Caps entity render distance scaling at 75% (only lowers it if the current value is higher).
- Leaves simulation distance, game ticks, entity behavior, redstone, FPS limit, VSync and monitor refresh settings unchanged.
- Keeps diagnostic tick/frame callbacks disabled by default to avoid their own overhead.

Lower visual distances reduce the amount of world and entity rendering work. The trade-off is that distant chunks and entities become less visible. The preset does not guarantee a fixed FPS gain; the result depends on the PC, world, GPU/CPU bottleneck and other installed mods.

## Configuration

Edit `.minecraft/config/smoothfps.json` while Minecraft is closed:

```json
{
  "configVersion": 3,
  "diagnosticsEnabled": false,
  "frameDiagnosticsEnabled": false,
  "performanceModeEnabled": true,
  "targetRenderDistance": 8,
  "maxEntityDistance": 0.75,
  "logIntervalSeconds": 10
}
```

Set `performanceModeEnabled` to `false` to stop SmoothFPS from applying the preset on startup. You can also change the two target values. Minecraft's video settings remain editable in-game after startup.

## Safety and compatibility

SmoothFPS does not remove entities, suppress entity/world ticks, alter redstone, change server-authoritative behavior, change simulation distance, force an FPS cap, or promise unlimited FPS. Diagnostics remain opt-in.

## Build

Requirements: Java 21, Gradle, Fabric Loader and Fabric API for Minecraft 1.21.11.

Run `gradle build`. The remapped JAR is produced in `build/libs/`.
