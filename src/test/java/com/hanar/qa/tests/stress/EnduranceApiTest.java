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
 * Soak / endurance: sustained load over a period to detect memory leaks or degradation.
 */
@Tag("endurance")
@Tag("stress")
class EnduranceApiTest extends BaseApiTest {

    @Test
    @DisplayName("Endurance: sustained load to root for configured duration")
    void enduranceRootEndpoint() {
        long durationSec = StressTestConfig.getEnduranceDurationSeconds();
        int concurrent = StressTestConfig.getConcurrent();
        StressResult result = StressTestUtil.runForDuration(
                durationSec * 1000L,
                concurrent,
                () -> {
                    long start = System.currentTimeMillis();
                    givenDefault()
                            .when()
                            .get("/")
                            .then()
                            .statusCode(anyOf(is(200), is(301), is(302)));
                    return System.currentTimeMillis() - start;
                });
        assertTrue(result.getSuccessRate() >= StressTestConfig.getMinSuccessRate(),
                "Endurance success rate below threshold: " + result);
        assertTrue(result.getTotalCount() > 0, "No requests completed in " + durationSec + "s");
    }

    @Test
    @DisplayName("Endurance: sustained load to /api/health")
    void enduranceHealthEndpoint() {
        long durationSec = Math.min(StressTestConfig.getEnduranceDurationSeconds(), 15);
        int concurrent = Math.min(StressTestConfig.getConcurrent(), 10);
        StressResult result = StressTestUtil.runForDuration(
                durationSec * 1000L,
                concurrent,
                () -> {
                    long start = System.currentTimeMillis();
                    givenDefault()
                            .when()
                            .get("/api/health")
                            .then()
                            .statusCode(anyOf(is(200), is(404)));
                    return System.currentTimeMillis() - start;
                });
        assertTrue(result.getSuccessRate() >= StressTestConfig.getMinSuccessRate(),
                "Endurance health success rate below threshold: " + result);
    }
}
