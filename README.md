# SmoothFPS

Client-side Fabric performance setup for **Minecraft Java 1.21.11**.

## Version 0.6.0 — Sodium rendering backend

SmoothFPS now declares **Sodium 0.8.14 for Fabric 1.21.11** as a required rendering dependency. Sodium replaces Minecraft's rendering engine with an optimized renderer and provides the actual rendering/FPS improvements. SmoothFPS does not pretend that its previous diagnostics code was an FPS engine.

**Important:** Sodium is a separate mod and is not bundled into this JAR. Install the matching Sodium Fabric build alongside SmoothFPS. The build downloads Sodium only as a compile/runtime dependency; it is not redistributed inside this project.

## Settings are not changed automatically

SmoothFPS does not change render distance, entity distance, simulation distance, graphics quality, FPS limit, VSync, or monitor refresh rate. It does not skip entity, block-entity, redstone, or world ticks.

## Configuration

File: `.minecraft/config/smoothfps.json`

Diagnostics remain disabled by default.

## Build

Requirements: Java 21, Gradle, Fabric Loader and Fabric API for Minecraft 1.21.11.

Run `gradle build`. The remapped JAR is produced in `build/libs/`.
