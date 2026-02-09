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

@Tag("load")
@Tag("stress")
class LoadApiTest extends BaseApiTest {

    @Test
    @DisplayName("Load: sustained requests to root (total with limited concurrency)")
    void loadRootEndpoint() {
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
                "Load test success rate below threshold: " + result);
        assertTrue(result.getTotalCount() == total,
                "Expected " + total + " requests, got " + result.getTotalCount());
    }

    @Test
    @DisplayName("Load: mixed GET requests to multiple paths")
    void loadMixedEndpoints() {
        String[] paths = { "/", "/api/health", "/api/posts" };
        int perPath = StressTestConfig.getTotalRequests() / 3;
        int concurrent = StressTestConfig.getConcurrent();
        StressResult result = StressTestUtil.run(perPath * paths.length, concurrent, () -> {
            String path = paths[(int) (Thread.currentThread().getId() % paths.length)];
            long start = System.currentTimeMillis();
            givenDefault()
                    .when()
                    .get(path)
                    .then()
                    .statusCode(anyOf(is(200), is(301), is(302), is(401), is(404)));
            return System.currentTimeMillis() - start;
        });
        assertTrue(result.getSuccessRate() >= StressTestConfig.getMinSuccessRate(),
                "Mixed load success rate below threshold: " + result);
    }
}
