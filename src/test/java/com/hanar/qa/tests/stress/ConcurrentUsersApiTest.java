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
 * Simulates many concurrent "users" each performing several requests (realistic user flow).
 */
@Tag("concurrent")
@Tag("stress")
class ConcurrentUsersApiTest extends BaseApiTest {

    private static final int REQUESTS_PER_USER = 5;

    @Test
    @DisplayName("Concurrent users: each user hits root then health then posts")
    void concurrentUsersFlow() {
        int users = StressTestConfig.getConcurrent();
        int total = users * REQUESTS_PER_USER;
        StressResult result = StressTestUtil.run(total, users, () -> {
            long start = System.currentTimeMillis();
            int step = (int) (Thread.currentThread().getId() % 3);
            if (step == 0) {
                givenDefault().when().get("/").then().statusCode(anyOf(is(200), is(301), is(302)));
            } else if (step == 1) {
                givenDefault().when().get("/api/health").then().statusCode(anyOf(is(200), is(404)));
            } else {
                givenDefault().when().get("/api/posts").then().statusCode(anyOf(is(200), is(401), is(404)));
            }
            return System.currentTimeMillis() - start;
        });
        assertTrue(result.getSuccessRate() >= StressTestConfig.getMinSuccessRate(),
                "Concurrent users success rate below threshold: " + result);
    }

    @Test
    @DisplayName("Concurrent users: all hitting same endpoint")
    void concurrentUsersSameEndpoint() {
        int users = StressTestConfig.getConcurrent();
        int total = users * REQUESTS_PER_USER;
        StressResult result = StressTestUtil.run(total, users, () -> {
            long start = System.currentTimeMillis();
            givenDefault()
                    .when()
                    .get("/")
                    .then()
                    .statusCode(anyOf(is(200), is(301), is(302)));
            return System.currentTimeMillis() - start;
        });
        assertTrue(result.getSuccessRate() >= StressTestConfig.getMinSuccessRate(),
                "Concurrent same-endpoint success rate below threshold: " + result);
    }
}
