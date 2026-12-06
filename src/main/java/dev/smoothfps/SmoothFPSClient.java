package dev.smoothfps;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entrypoint for SmoothFPS.
 *
 * The initial release intentionally does not alter game behavior. Performance
 * changes will be introduced only after profiling and compatibility testing.
 */
public final class SmoothFPSClient implements ClientModInitializer {
    public static final String MOD_ID = "smoothfps";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("SmoothFPS initialized for Minecraft 1.21.11.");
        LOGGER.info("Safe optimization mode: no gameplay behavior changes are enabled yet.");
    }
}
