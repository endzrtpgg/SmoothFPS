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
 * Client entrypoint. Diagnostics are observational and do not alter gameplay.
 */
public final class SmoothFPSClient implements ClientModInitializer {
    public static final String MOD_ID = "smoothfps";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        SmoothFPSConfig config = SmoothFPSConfig.load();
        PerformanceMonitor tickMonitor = new PerformanceMonitor(config);
        FrameTimeMonitor frameMonitor = new FrameTimeMonitor(config);

        ClientTickEvents.START_CLIENT_TICK.register(client -> tickMonitor.beginTick());
        ClientTickEvents.END_CLIENT_TICK.register(client -> tickMonitor.endTick());
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> frameMonitor.onHudFrame());

        LOGGER.info("SmoothFPS 0.3.0 initialized. Tick diagnostics: {}, frame diagnostics: {}",
                config.diagnosticsEnabled ? "enabled" : "disabled",
                config.frameDiagnosticsEnabled ? "enabled" : "disabled");
        LOGGER.info("All current features are observational; world simulation and rendering decisions are unchanged.");
    }
}
