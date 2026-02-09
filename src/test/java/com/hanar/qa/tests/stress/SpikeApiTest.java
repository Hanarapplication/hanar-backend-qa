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

@Tag("spike")
@Tag("stress")
class SpikeApiTest extends BaseApiTest {

    @Test
    @DisplayName("Spike: sudden burst of concurrent requests to /")
    void spikeRootEndpoint() {
        int burst = StressTestConfig.getSpikeBurstSize();
        StressResult result = StressTestUtil.runSpike(burst, () -> {
            long start = System.currentTimeMillis();
            givenDefault()
                    .when()
                    .get("/")
                    .then()
                    .statusCode(anyOf(is(200), is(301), is(302)));
            return System.currentTimeMillis() - start;
        });
        assertTrue(result.getSuccessRate() >= StressTestConfig.getMinSuccessRate(),
                "Spike success rate below threshold: " + result);
    }

    @Test
    @DisplayName("Spike: burst to /api/health")
    void spikeHealthEndpoint() {
        int burst = Math.min(StressTestConfig.getSpikeBurstSize(), 30);
        StressResult result = StressTestUtil.runSpike(burst, () -> {
            long start = System.currentTimeMillis();
            givenDefault()
                    .when()
                    .get("/api/health")
                    .then()
                    .statusCode(anyOf(is(200), is(404)));
            return System.currentTimeMillis() - start;
        });
        assertTrue(result.getSuccessRate() >= StressTestConfig.getMinSuccessRate(),
                "Spike health success rate below threshold: " + result);
    }
}
