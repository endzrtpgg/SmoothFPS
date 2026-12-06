package dev.smoothfps.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.smoothfps.SmoothFPSClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Small persistent configuration for the SmoothFPS client engine.
 */
public final class SmoothFPSConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("smoothfps.json");

    public boolean diagnosticsEnabled = true;
    public int logIntervalSeconds = 10;

    public static SmoothFPSConfig load() {
        SmoothFPSConfig config = new SmoothFPSConfig();

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            if (Files.exists(CONFIG_PATH)) {
                SmoothFPSConfig loaded = GSON.fromJson(
                        Files.readString(CONFIG_PATH, StandardCharsets.UTF_8),
                        SmoothFPSConfig.class
                );
                if (loaded != null) {
                    config = loaded;
                }
            }

            config.logIntervalSeconds = Math.max(2, Math.min(60, config.logIntervalSeconds));
            config.save();
        } catch (Exception exception) {
            SmoothFPSClient.LOGGER.error(
                    "Could not load SmoothFPS configuration; using safe defaults.",
                    exception
            );
        }

        return config;
    }

    private void save() throws IOException {
        Files.writeString(
                CONFIG_PATH,
                GSON.toJson(this) + System.lineSeparator(),
                StandardCharsets.UTF_8
        );
    }
}
