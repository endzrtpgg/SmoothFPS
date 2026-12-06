# SmoothFPS

A client-side Fabric performance mod for Minecraft **1.21.11**.

SmoothFPS is being developed around one rule: optimize work without silently changing gameplay. It will prioritize measurable improvements, safe fallbacks, and clear configuration.

## Goals
- Improve chunk preparation and rendering throughput.
- Reduce avoidable client-side work while preserving visible and gameplay-relevant behavior.
- Profile entity and block-entity costs before applying targeted optimizations.
- Provide adaptive performance controls with conservative defaults.
- Never promise unlimited render distance or unlimited FPS: hardware, memory, world complexity, and server limits still matter.

## Development status
**Early development — starter project.** The current code is only the Fabric client entrypoint. No gameplay or rendering behavior is modified yet.

## Requirements
- Minecraft 1.21.11
- Fabric Loader 0.18.1 or newer compatible release
- Java 21
- Fabric API 0.141.7+1.21.11
- Gradle 9.2.1 (or use a Gradle wrapper)

## Build
```bash
gradle build
```
The remapped mod JAR will be in `build/libs/`.

## Design principles
1. Measure first; optimize only after profiling.
2. Keep server-authoritative simulation and game rules intact.
3. Do not unload, delete, or freeze entities to manufacture performance.
4. Keep options reversible and document visual or gameplay trade-offs.
5. Test single-player and multiplayer separately.

## Planned modules
- [ ] Baseline diagnostics and profiling
- [ ] Chunk task scheduling analysis
- [ ] Render pipeline optimization
- [ ] Entity visibility/culling analysis (render-only; no simulation changes)
- [ ] Configuration and adaptive quality controls
- [ ] Automated build and compatibility tests

## License
No license has been selected yet. All rights reserved by default until a license is added.
