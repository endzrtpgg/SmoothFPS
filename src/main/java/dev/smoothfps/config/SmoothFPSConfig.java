package dev.smoothfps.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.smoothfps.SmoothFPSClient;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent, backwards-compatible configuration for SmoothFPS. */
public final class SmoothFPSConfig {
    private static final int CURRENT_CONFIG_VERSION = 2;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("smoothfps.json");

    public int configVersion = CURRENT_CONFIG_VERSION;
    public boolean diagnosticsEnabled = false;
    public boolean frameDiagnosticsEnabled = false;
    public int logIntervalSeconds = 10;

    public static SmoothFPSConfig load() {
        SmoothFPSConfig config = new SmoothFPSConfig();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            if (Files.exists(CONFIG_PATH)) {
                SmoothFPSConfig loaded = GSON.fromJson(
                        Files.readString(CONFIG_PATH, StandardCharsets.UTF_8),
                        SmoothFPSConfig.class);
                if (loaded != null) config = loaded;
            }

            // Version 1 enabled both samplers by default. Turn those defaults
            // off once during migration; users can still opt back in manually.
            if (config.configVersion < CURRENT_CONFIG_VERSION) {
                config.diagnosticsEnabled = false;
                config.frameDiagnosticsEnabled = false;
                config.configVersion = CURRENT_CONFIG_VERSION;
            }

            config.logIntervalSeconds = Math.max(2, Math.min(60, config.logIntervalSeconds));
            Files.writeString(CONFIG_PATH, GSON.toJson(config) + System.lineSeparator(),
                    StandardCharsets.UTF_8);
        } catch (Exception exception) {
            SmoothFPSClient.LOGGER.error("Could not load SmoothFPS configuration; using safe defaults.", exception);
        }
        return config;
    }
}
