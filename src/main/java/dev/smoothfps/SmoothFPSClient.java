package dev.smoothfps;

import dev.smoothfps.config.SmoothFPSConfig;
import dev.smoothfps.diagnostics.FrameTimeMonitor;
import dev.smoothfps.diagnostics.PerformanceMonitor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entrypoint. Optional diagnostics are disabled by default to keep
 * SmoothFPS' own per-tick and per-frame overhead out of normal gameplay.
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

        LOGGER.info("SmoothFPS 0.4.1 initialized. Tick diagnostics: {}, frame diagnostics: {}",
                config.diagnosticsEnabled ? "enabled" : "disabled",
                config.frameDiagnosticsEnabled ? "enabled" : "disabled");
        LOGGER.info("Diagnostics are opt-in to minimize SmoothFPS overhead; no gameplay simulation is modified.");
    }
}
