# SmoothFPS

Client-side Fabric mod for **Minecraft Java 1.21.11** with optional low-overhead diagnostics.

## Version 0.5.1

**SmoothFPS does not automatically change any Minecraft settings.** It does not modify render distance, entity distance, simulation distance, graphics, FPS limit, VSync, or monitor refresh rate. Legacy preset fields in old config files are ignored and disabled during migration.

Diagnostic tick and frame callbacks remain disabled by default to avoid adding measurement overhead. This release removes the automatic settings preset; it does not claim a rendering-engine FPS boost.

## Configuration

File: `.minecraft/config/smoothfps.json`

Diagnostics can be enabled manually. Existing settings are preserved; legacy preset values are not applied.

## Build

Requirements: Java 21, Gradle, Fabric Loader and Fabric API for Minecraft 1.21.11.

Run `gradle build`. The remapped JAR is produced in `build/libs/`.
