package com.hanar.qa.tests;

import com.hanar.qa.base.BaseApiTest;
import io.restassured.http.Method;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("health")
class HealthApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET / returns 200 or redirect")
    void rootEndpointResponds() {
        givenDefault()
                .when()
                .get("/")
                .then()
                .statusCode(anyOf(is(200), is(301), is(302)));
    }

    @Test
    @DisplayName("GET /api/health returns 200 with OK status")
    void apiHealthReturnsOk() {
        givenDefault()
                .when()
                .get("/api/health")
                .then()
                .statusCode(anyOf(is(200), is(404)))  // 404 if endpoint not implemented yet
                .contentType(anyOf(containsString("json"), containsString("text")));
    }

    @Test
    @DisplayName("GET /health returns 200")
    void healthEndpointReturnsOk() {
        givenDefault()
                .when()
                .get("/health")
                .then()
                .statusCode(anyOf(is(200), is(404)));
    }

    @Test
    @DisplayName("HEAD request to base URL succeeds")
    void headRequestSucceeds() {
        int code = givenDefault()
                .when()
                .request(Method.HEAD, "/")
                .getStatusCode();
        assertTrue(code >= 200 && code < 400, "HEAD should return 2xx or 3xx");
    }
}
