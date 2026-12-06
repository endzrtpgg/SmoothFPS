package dev.smoothfps.diagnostics;

import dev.smoothfps.SmoothFPSClient;
import dev.smoothfps.config.SmoothFPSConfig;

import java.util.Arrays;
import java.util.Locale;

/**
 * Samples intervals between HUD render callbacks as a lightweight frame-time
 * approximation. This is not a GPU timer and may include scheduling/VSync effects.
 */
public final class FrameTimeMonitor {
    private static final long[] LIMITS = {
            4_000_000L, 6_000_000L, 8_000_000L, 10_000_000L,
            12_000_000L, 16_000_000L, 20_000_000L, 33_000_000L,
            50_000_000L, 100_000_000L, 250_000_000L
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

    private long percentileUpperBound(double percentile) {
        long target = Math.max(1L, (long) Math.ceil(frames * percentile));
        long cumulative = 0L;
        for (int i = 0; i < buckets.length; i++) {
            cumulative += buckets[i];
            if (cumulative >= target) {
                return i < LIMITS.length ? LIMITS[i] : -1L;
            }
        }
        return -1L;
    }

    private String formatBucket(long nanos) {
        return nanos < 0L ? ">250" : Long.toString(nanos / 1_000_000L);
    }

    private double lowFps(long percentileFrameNanos) {
        return percentileFrameNanos > 0L ? 1_000_000_000.0 / percentileFrameNanos : 0.0;
    }

    private void report() {
        double averageMs = totalFrameNanos / (double) frames / 1_000_000.0;
        double approximateFps = 1_000_000_000.0 * frames / totalFrameNanos;
        long p95Nanos = percentileUpperBound(0.95);
        long p99Nanos = percentileUpperBound(0.99);
        double onePercentLow = lowFps(p99Nanos);

        SmoothFPSClient.LOGGER.info(
                "HUD frame estimate: avg={} FPS, 1% low~{} FPS, avg frame={} ms, "
                        + "p95 bucket={} ms, p99 bucket={} ms, peak={} ms, samples={}",
                format(approximateFps),
                format(onePercentLow),
                format(averageMs),
                formatBucket(p95Nanos),
                formatBucket(p99Nanos),
                format(maxFrameNanos / 1_000_000.0),
                frames
        );
    }

    private String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private void reset(long now) {
        windowStarted = now;
        totalFrameNanos = 0L;
        maxFrameNanos = 0L;
        frames = 0L;
        Arrays.fill(buckets, 0L);
    }
}
