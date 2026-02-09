package com.hanar.qa.config;

/**
 * Configurable thresholds and sizes for stress/load tests.
 * Override via system properties, e.g. -Dstress.concurrent=50 -Dstress.minSuccessRate=0.95
 */
public final class StressTestConfig {

    private static final String PREFIX = "stress.";

    private StressTestConfig() {}

    private static int prop(String key, int defaultValue) {
        String v = System.getProperty(PREFIX + key);
        if (v != null && !v.isBlank()) {
            try { return Integer.parseInt(v.trim()); } catch (NumberFormatException ignored) {}
        }
        return defaultValue;
    }

    private static long propLong(String key, long defaultValue) {
        String v = System.getProperty(PREFIX + key);
        if (v != null && !v.isBlank()) {
            try { return Long.parseLong(v.trim()); } catch (NumberFormatException ignored) {}
        }
        return defaultValue;
    }

    private static double propDouble(String key, double defaultValue) {
        String v = System.getProperty(PREFIX + key);
        if (v != null && !v.isBlank()) {
            try { return Double.parseDouble(v.trim()); } catch (NumberFormatException ignored) {}
        }
        return defaultValue;
    }

    /** Number of concurrent threads/users. Default 20. */
    public static int getConcurrent() { return prop("concurrent", 20); }

    /** Total requests in load test. Default 100. */
    public static int getTotalRequests() { return prop("totalRequests", 100); }

    /** Burst size for spike test. Default 50. */
    public static int getSpikeBurstSize() { return prop("spikeBurstSize", 50); }

    /** Endurance test duration in seconds. Default 30. */
    public static long getEnduranceDurationSeconds() { return propLong("enduranceDurationSeconds", 30); }

    /** Minimum success rate (0–1) to pass. Default 0.95. */
    public static double getMinSuccessRate() { return propDouble("minSuccessRate", 0.95); }

    /** Max acceptable p95 response time (ms). 0 = do not assert. Default 10000. */
    public static long getMaxP95Ms() { return propLong("maxP95Ms", 10_000); }

    /** Max acceptable p99 response time (ms). 0 = do not assert. Default 15000. */
    public static long getMaxP99Ms() { return propLong("maxP99Ms", 15_000); }
}
