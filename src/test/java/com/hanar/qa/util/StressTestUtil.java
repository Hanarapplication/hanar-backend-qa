package com.hanar.qa.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Runs many requests concurrently and collects response times and success/failure counts.
 * Used for stress, load, spike, and endurance tests.
 */
public final class StressTestUtil {

    private StressTestUtil() {}

    /**
     * Result of a stress/load run: counts and response time stats.
     */
    public static final class StressResult {
        private final int successCount;
        private final int failureCount;
        private final List<Long> responseTimesMs;
        private final long wallClockMs;

        StressResult(int successCount, int failureCount, List<Long> responseTimesMs, long wallClockMs) {
            this.successCount = successCount;
            this.failureCount = failureCount;
            this.responseTimesMs = responseTimesMs;
            this.wallClockMs = wallClockMs;
        }

        public int getSuccessCount() { return successCount; }
        public int getFailureCount() { return failureCount; }
        public int getTotalCount() { return successCount + failureCount; }
        public double getSuccessRate() {
            int total = getTotalCount();
            return total == 0 ? 0 : (double) successCount / total;
        }
        public List<Long> getResponseTimesMs() { return Collections.unmodifiableList(responseTimesMs); }
        public long getWallClockMs() { return wallClockMs; }

        public long getMinMs() { return responseTimesMs.isEmpty() ? 0 : Collections.min(responseTimesMs); }
        public long getMaxMs() { return responseTimesMs.isEmpty() ? 0 : Collections.max(responseTimesMs); }
        public double getAvgMs() {
            if (responseTimesMs.isEmpty()) return 0;
            long sum = 0;
            for (Long t : responseTimesMs) sum += t;
            return (double) sum / responseTimesMs.size();
        }
        /** Percentile (0–100). 95 = p95. */
        public long getPercentileMs(int percentile) {
            if (responseTimesMs.isEmpty()) return 0;
            List<Long> sorted = new ArrayList<>(responseTimesMs);
            Collections.sort(sorted);
            int index = (int) Math.ceil((percentile / 100.0) * sorted.size()) - 1;
            index = Math.max(0, index);
            return sorted.get(index);
        }

        public long getP50Ms() { return getPercentileMs(50); }
        public long getP95Ms() { return getPercentileMs(95); }
        public long getP99Ms() { return getPercentileMs(99); }

        @Override
        public String toString() {
            return String.format(
                    "StressResult{success=%d, fail=%d, rate=%.2f%%, wall=%dms, min=%dms, avg=%.0fms, p95=%dms, p99=%dms, max=%dms}",
                    successCount, failureCount, getSuccessRate() * 100, wallClockMs,
                    getMinMs(), getAvgMs(), getP95Ms(), getP99Ms(), getMaxMs());
        }
    }

    /**
     * Run totalRequests requests with up to concurrency at a time. Each call to requestSupplier
     * should return response time in ms; throw to count as failure.
     */
    public static StressResult run(int totalRequests, int concurrency, Supplier<Long> requestSupplier) {
        ExecutorService executor = Executors.newFixedThreadPool(concurrency);
        List<Long> times = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger failures = new AtomicInteger(0);
        long startWall = System.currentTimeMillis();
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < totalRequests; i++) {
                futures.add(executor.submit(() -> {
                    try {
                        long t = requestSupplier.get();
                        if (t >= 0) times.add(t);
                        return null;
                    } catch (Throwable e) {
                        failures.incrementAndGet();
                        return null;
                    }
                }));
            }
            for (Future<?> f : futures) {
                try { f.get(120, TimeUnit.SECONDS); } catch (Exception e) { failures.incrementAndGet(); }
            }
        } finally {
            executor.shutdown();
            try { executor.awaitTermination(30, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        long wallClockMs = System.currentTimeMillis() - startWall;
        int successCount = times.size();
        int failureCount = failures.get();
        return new StressResult(successCount, failureCount, new ArrayList<>(times), wallClockMs);
    }

    /**
     * Run for durationMs with targetConcurrency. Each of concurrent threads runs requests until deadline.
     * requestSupplier returns response time ms; throw = failure.
     */
    public static StressResult runForDuration(long durationMs, int targetConcurrency, Supplier<Long> requestSupplier) {
        List<Long> times = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger failures = new AtomicInteger(0);
        long deadline = System.currentTimeMillis() + durationMs;
        int threads = Math.max(1, targetConcurrency);
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                futures.add(executor.submit(() -> {
                    while (System.currentTimeMillis() < deadline) {
                        try {
                            long t = requestSupplier.get();
                            if (t >= 0) times.add(t);
                        } catch (Throwable e) {
                            failures.incrementAndGet();
                        }
                    }
                }));
            }
            for (Future<?> f : futures) {
                try { f.get(durationMs + 60000, TimeUnit.MILLISECONDS); } catch (Exception e) { /* ignore */ }
            }
        } finally {
            executor.shutdown();
            try { executor.awaitTermination(30, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        return new StressResult(times.size(), failures.get(), new ArrayList<>(times), durationMs);
    }

    /**
     * Spike: ramp up to burstSize concurrent requests at once (one wave).
     */
    public static StressResult runSpike(int burstSize, Supplier<Long> requestSupplier) {
        return run(burstSize, burstSize, requestSupplier);
    }
}
