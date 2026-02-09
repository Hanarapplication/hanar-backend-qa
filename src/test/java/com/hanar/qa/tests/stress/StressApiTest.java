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
import static org.junit.jupiter.api.Assertions.*;

@Tag("stress")
class StressApiTest extends BaseApiTest {

    @Test
    @DisplayName("Stress: many concurrent GET / requests")
    void stressRootEndpoint() {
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
        assertTrue(result.getSuccessRate() >= StressTestConfig.getMinSuccessRate(),
                "Success rate " + result.getSuccessRate() + " below " + StressTestConfig.getMinSuccessRate() + ": " + result);
        if (StressTestConfig.getMaxP95Ms() > 0 && !result.getResponseTimesMs().isEmpty())
            assertTrue(result.getP95Ms() <= StressTestConfig.getMaxP95Ms(),
                    "P95 " + result.getP95Ms() + "ms exceeds " + StressTestConfig.getMaxP95Ms() + "ms: " + result);
    }

    @Test
    @DisplayName("Stress: many concurrent GET /api/health requests")
    void stressHealthEndpoint() {
        int total = StressTestConfig.getTotalRequests();
        int concurrent = StressTestConfig.getConcurrent();
        StressResult result = StressTestUtil.run(total, concurrent, () -> {
            long start = System.currentTimeMillis();
            givenDefault()
                    .when()
                    .get("/api/health")
                    .then()
                    .statusCode(anyOf(is(200), is(404)));
            return System.currentTimeMillis() - start;
        });
        assertTrue(result.getSuccessRate() >= StressTestConfig.getMinSuccessRate(),
                "Success rate below threshold: " + result);
    }

    @Test
    @DisplayName("Stress: concurrent GET /api/posts")
    void stressPostsEndpoint() {
        int total = Math.min(StressTestConfig.getTotalRequests(), 50);
        int concurrent = Math.min(StressTestConfig.getConcurrent(), 15);
        StressResult result = StressTestUtil.run(total, concurrent, () -> {
            long start = System.currentTimeMillis();
            givenDefault()
                    .when()
                    .get("/api/posts")
                    .then()
                    .statusCode(anyOf(is(200), is(401), is(404)));
            return System.currentTimeMillis() - start;
        });
        assertTrue(result.getSuccessRate() >= StressTestConfig.getMinSuccessRate(),
                "Success rate below threshold: " + result);
    }
}
