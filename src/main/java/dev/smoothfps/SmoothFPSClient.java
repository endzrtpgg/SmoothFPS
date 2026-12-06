package dev.smoothfps;

import dev.smoothfps.config.SmoothFPSConfig;
import dev.smoothfps.diagnostics.PerformanceMonitor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entrypoint for SmoothFPS.
 *
 * The initial engine measures client tick workload only. It deliberately does
 * not change rendering, world simulation, entities, or server behavior.
 */
public final class SmoothFPSClient implements ClientModInitializer {
    public static final String MOD_ID = "smoothfps";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        SmoothFPSConfig config = SmoothFPSConfig.load();
        PerformanceMonitor monitor = new PerformanceMonitor(config);

        ClientTickEvents.START_CLIENT_TICK.register(client -> monitor.beginTick());
        ClientTickEvents.END_CLIENT_TICK.register(client -> monitor.endTick());

        LOGGER.info("SmoothFPS performance engine initialized.");
        LOGGER.info("Diagnostics: {}", config.diagnosticsEnabled ? "enabled" : "disabled");
        LOGGER.info("Gameplay and server simulation are unchanged.");
    }
}
