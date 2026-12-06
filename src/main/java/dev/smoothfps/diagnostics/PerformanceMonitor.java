package dev.smoothfps.diagnostics;

import dev.smoothfps.SmoothFPSClient;
import dev.smoothfps.config.SmoothFPSConfig;

/**
 * Measures the CPU time spent inside the client's tick callbacks.
 *
 * This is a diagnostic signal, not FPS, server TPS, or network latency.
 */
public final class PerformanceMonitor {
    private final SmoothFPSConfig config;

    private long tickStartedAt;
    private long reportStartedAt = System.nanoTime();
    private long totalTickNanos;
    private long maxTickNanos;
    private long measuredTicks;

    public PerformanceMonitor(SmoothFPSConfig config) {
        this.config = config;
    }

    public void beginTick() {
        if (config.diagnosticsEnabled) {
            tickStartedAt = System.nanoTime();
        }
    }

    public void endTick() {
        if (!config.diagnosticsEnabled || tickStartedAt == 0L) {
            return;
        }

        long elapsed = Math.max(0L, System.nanoTime() - tickStartedAt);
        tickStartedAt = 0L;

        totalTickNanos += elapsed;
        maxTickNanos = Math.max(maxTickNanos, elapsed);
        measuredTicks++;

        long now = System.nanoTime();
        long intervalNanos = config.logIntervalSeconds * 1_000_000_000L;
        if (now - reportStartedAt >= intervalNanos && measuredTicks > 0) {
            logReport();
            reportStartedAt = now;
            totalTickNanos = 0L;
            maxTickNanos = 0L;
            measuredTicks = 0L;
        }
    }

    private void logReport() {
        double averageMs = totalTickNanos / (double) measuredTicks / 1_000_000.0;
        double peakMs = maxTickNanos / 1_000_000.0;

        SmoothFPSClient.LOGGER.info(
                "Client tick workload: avg={} ms, peak={} ms, samples={}",
                String.format(java.util.Locale.ROOT, "%.3f", averageMs),
                String.format(java.util.Locale.ROOT, "%.3f", peakMs),
                measuredTicks
        );
    }
}
