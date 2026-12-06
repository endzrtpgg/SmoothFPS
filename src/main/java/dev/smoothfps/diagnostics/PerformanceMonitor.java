package dev.smoothfps.diagnostics;

import dev.smoothfps.SmoothFPSClient;
import dev.smoothfps.config.SmoothFPSConfig;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.Locale;

/**
 * Low-overhead diagnostics for client tick workload and JVM garbage collection.
 *
 * Tick workload is not frame time, FPS, server TPS, or network latency.
 */
public final class PerformanceMonitor {
    private static final long[] BUCKET_LIMITS_NANOS = {
            1_000_000L, 2_000_000L, 4_000_000L, 8_000_000L,
            16_000_000L, 33_000_000L, 50_000_000L
    };

    private final SmoothFPSConfig config;
    private final List<GarbageCollectorMXBean> garbageCollectors =
            ManagementFactory.getGarbageCollectorMXBeans();

    private long tickStartedAt;
    private long reportStartedAt = System.nanoTime();
    private long totalTickNanos;
    private long maxTickNanos;
    private long measuredTicks;
    private final long[] tickBuckets = new long[BUCKET_LIMITS_NANOS.length + 1];

    private long lastGcCollections = readGcCollections();
    private long lastGcMillis = readGcMillis();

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
        tickBuckets[bucketFor(elapsed)]++;

        long now = System.nanoTime();
        long intervalNanos = config.logIntervalSeconds * 1_000_000_000L;
        if (now - reportStartedAt >= intervalNanos && measuredTicks > 0) {
            logReport();
            resetWindow(now);
        }
    }

    private int bucketFor(long elapsed) {
        for (int i = 0; i < BUCKET_LIMITS_NANOS.length; i++) {
            if (elapsed <= BUCKET_LIMITS_NANOS[i]) {
                return i;
            }
        }
        return BUCKET_LIMITS_NANOS.length;
    }

    private void logReport() {
        double averageMs = totalTickNanos / (double) measuredTicks / 1_000_000.0;
        double peakMs = maxTickNanos / 1_000_000.0;
        long p95UpperBoundMs = percentile95UpperBoundMs();

        long gcCollections = readGcCollections();
        long gcMillis = readGcMillis();
        long gcCollectionDelta = delta(lastGcCollections, gcCollections);
        long gcTimeDelta = delta(lastGcMillis, gcMillis);

        SmoothFPSClient.LOGGER.info(
                "Client tick workload: avg={} ms, p95<= {} ms, peak={} ms, samples={}; "
                        + "GC during interval: collections={}, time={} ms",
                formatMs(averageMs),
                p95UpperBoundMs,
                formatMs(peakMs),
                measuredTicks,
                gcCollectionDelta,
                gcTimeDelta
        );

        lastGcCollections = gcCollections;
        lastGcMillis = gcMillis;
    }

    private long percentile95UpperBoundMs() {
        long target = (long) Math.ceil(measuredTicks * 0.95);
        long cumulative = 0L;

        for (int i = 0; i < tickBuckets.length; i++) {
            cumulative += tickBuckets[i];
            if (cumulative >= target) {
                return i < BUCKET_LIMITS_NANOS.length
                        ? BUCKET_LIMITS_NANOS[i] / 1_000_000L
                        :  Long.MAX_VALUE;
            }
        }
        return Long.MAX_VALUE;
    }

    private long readGcCollections() {
        long total = 0L;
        for (GarbageCollectorMXBean bean : garbageCollectors) {
            if (bean.getCollectionCount() > 0L) {
                total += bean.getCollectionCount();
            }
        }
        return total;
    }

    private long readGcMillis() {
        long total = 0L;
        for (GarbageCollectorMXBean bean : garbageCollectors) {
            if (bean.getCollectionTime() > 0L) {
                total += bean.getCollectionTime();
            }
        }
        return total;
    }

    private long delta(long before, long after) {
        return Math.max(0L, after - before);
    }

    private String formatMs(double value) {
        return String.format(Locale.ROOT, "%.3f", value);
    }

    private void resetWindow(long now) {
        reportStartedAt = now;
        totalTickNanos = 0L;
        maxTickNanos = 0L;
        measuredTicks = 0L;
        for (int i = 0; i < tickBuckets.length; i++) {
            tickBuckets[i] = 0L;
        }
    }
}
