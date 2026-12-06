package dev.smoothfps.diagnostics;

import dev.smoothfps.SmoothFPSClient;
import dev.smoothfps.config.SmoothFPSConfig;

/**
 * Samples intervals between HUD render callbacks as a lightweight frame-time
 * approximation. This is not a GPU timer and may include scheduling/vsync effects.
 */
public final class FrameTimeMonitor {
    private static final long[] LIMITS = {
            4_000_000L, 6_000_000L, 8_000_000L, 10_000_000L,
            12_000_000L, 16_000_000L, 20_000_000L, 33_000_000L,
            50_000_000L
    };

    private final SmoothFPSConfig config;
    private final long[] buckets = new long[LIMITS.length + 1];
    private long previousFrame;
    private long windowStarted = System.nanoTime();
    private long totalFrameNanos;
    private long maxFrameNanos;
    private long frames;

    public FrameTimeMonitor(SmoothFPSConfig config) {
        this.config = config;
    }

    public void onHudFrame() {
        if (!config.frameDiagnosticsEnabled) return;

        long now = System.nanoTime();
        if (previousFrame != 0L) {
            long delta = now - previousFrame;
            // Ignore implausible pauses (e.g. breakpoints or window dragging).
            if (delta > 0L && delta < 1_000_000_000L) {
                totalFrameNanos += delta;
                maxFrameNanos = Math.max(maxFrameNanos, delta);
                buckets[bucket(delta)]++;
                frames++;
            }
        }
        previousFrame = now;

        long interval = config.logIntervalSeconds * 1_000_000_000L;
        if (now - windowStarted >= interval && frames > 0) {
            report();
            reset(now);
        }
    }

    private int bucket(long value) {
        for (int i = 0; i < LIMITS.length; i++) {
            if (value <= LIMITS[i]) return i;
        }
        return LIMITS.length;
    }

    private void report() {
        double averageMs = totalFrameNanos / (double) frames / 1_000_000.0;
        double approximateFps = 1_000_000_000.0 * frames / totalFrameNanos;
        long target = (long) Math.ceil(frames * 0.95);
        long cumulative = 0L;
        String p95 = ">50";
        for (int i = 0; i < buckets.length; i++) {
            cumulative += buckets[i];
            if (cumulative >= target) {
                p95 = i < LIMITS.length
                        ? Long.toString(LIMITS[i] / 1_000_000L)
                        : ">50";
                break;
            }
        }

        SmoothFPSClient.LOGGER.info(
                "HUD frame interval estimate: avg={} ms, approx={} FPS, p95 bucket={} ms, peak={} ms, samples={}",
                String.format(java.util.Locale.ROOT, "%.2f", averageMs),
                String.format(java.util.Locale.ROOT, "%.1f", approximateFps),
                p95,
                String.format(java.util.Locale.ROOT, "%.2f", maxFrameNanos / 1_000_000.0),
                frames
        );
    }

    private void reset(long now) {
        windowStarted = now;
        totalFrameNanos = 0L;
        maxFrameNanos = 0L;
        frames = 0L;
        java.util.Arrays.fill(buckets, 0L);
    }
}
