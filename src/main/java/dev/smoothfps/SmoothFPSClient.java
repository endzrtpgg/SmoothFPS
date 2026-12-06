package dev.smoothfps;

import dev.smoothfps.config.SmoothFPSConfig;
import dev.smoothfps.diagnostics.FrameTimeMonitor;
import dev.smoothfps.diagnostics.PerformanceMonitor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entrypoint. The default performance preset reduces expensive visual
 * distances without changing simulation, FPS caps, or server-side behavior.
 */
public final class SmoothFPSClient implements ClientModInitializer {
    public static final String MOD_ID = "smoothfps";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        SmoothFPSConfig config = SmoothFPSConfig.load();

        if (config.diagnosticsEnabled) {
            PerformanceMonitor tickMonitor = new PerformanceMonitor(config);
            ClientTickEvents.START_CLIENT_TICK.register(client -> tickMonitor.beginTick());
            ClientTickEvents.END_CLIENT_TICK.register(client -> tickMonitor.endTick());
        }

        if (config.frameDiagnosticsEnabled) {
            FrameTimeMonitor frameMonitor = new FrameTimeMonitor(config);
            HudRenderCallback.EVENT.register((drawContext, tickCounter) -> frameMonitor.onHudFrame());
        }

        if (config.performanceModeEnabled) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> applyPerformancePreset(client, config));
        }

        LOGGER.info("SmoothFPS 0.5.0 initialized. Performance preset: {}, tick diagnostics: {}, frame diagnostics: {}",
                config.performanceModeEnabled ? "enabled" : "disabled",
                config.diagnosticsEnabled ? "enabled" : "disabled",
                config.frameDiagnosticsEnabled ? "enabled" : "disabled");
    }

    private static void applyPerformancePreset(Minecraft client, SmoothFPSConfig config) {
        int oldRenderDistance = client.options.renderDistance().get();
        double oldEntityDistance = client.options.entityDistanceScaling().get();

        int targetRenderDistance = Math.max(2, Math.min(32, config.targetRenderDistance));
        double targetEntityDistance = Math.max(0.25, Math.min(1.0, config.maxEntityDistance));

        // Only lower expensive visual settings. Never raise a user's existing
        // settings, change simulation distance, or touch the FPS/VSync limit.
        if (oldRenderDistance > targetRenderDistance) {
            client.options.renderDistance().set(targetRenderDistance);
        }
        if (oldEntityDistance > targetEntityDistance) {
            client.options.entityDistanceScaling().set(targetEntityDistance);
        }
        client.options.save();

        LOGGER.info("SmoothFPS performance preset applied: render distance {} -> {}, entity distance {} -> {}",
                oldRenderDistance, client.options.renderDistance().get(),
                oldEntityDistance, client.options.entityDistanceScaling().get());
    }
}
