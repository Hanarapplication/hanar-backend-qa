package com.hanar.qa.tests.stress;

import com.hanar.qa.base.BaseApiTest;
import com.hanar.qa.config.StressTestConfig;
import com.hanar.qa.util.StressTestUtil;
import com.hanar.qa.util.StressTestUtil.StressResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Measures throughput (requests per second) under load.
 */
@Tag("throughput")
@Tag("stress")
class ThroughputApiTest extends BaseApiTest {

    @Test
    @DisplayName("Throughput: requests per second to root")
    void throughputRoot() {
        int total = StressTestConfig.getTotalRequests();
        int concurrent = StressTestConfig.getConcurrent();
        StressResult result = StressTestUtil.run(total, concurrent, () -> {
            long start = System.currentTimeMillis();
            givenDefault()
                    .when()
                    .get("/")
                    .then()
                    .statusCode(anyOf(is(200), is(301), is(302)));
            return System.currentTimeMillis() - start;
        });
        double durationSec = result.getWallClockMs() / 1000.0;
        double rps = durationSec > 0 ? result.getSuccessCount() / durationSec : 0;
        assertTrue(result.getSuccessRate() >= StressTestConfig.getMinSuccessRate(),
                "Throughput test success rate below threshold: " + result);
        assertTrue(durationSec > 0 && result.getTotalCount() > 0,
                "Throughput: " + String.format("%.1f", rps) + " req/s over " + String.format("%.1f", durationSec) + "s");
    }
}
