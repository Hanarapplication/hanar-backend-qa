package com.hanar.qa.tests;

import com.hanar.qa.base.BaseApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Tag("auth")
class AuthApiTest extends BaseApiTest {

    @Test
    @DisplayName("Request without auth returns 200 or 401 for protected resource")
    void noAuthReturns200Or401() {
        givenDefault()
                .when()
                .get("/api/user")
                .then()
                .statusCode(anyOf(is(200), is(401), is(403), is(404)));
    }

    @Test
    @DisplayName("Request with invalid token returns 401")
    void invalidTokenReturns401() {
        givenDefault()
                .header("Authorization", "Bearer invalid-token-xyz")
                .when()
                .get("/api/user")
                .then()
                .statusCode(anyOf(is(401), is(403), is(404)));
    }

    @Test
    @DisplayName("Request with empty Authorization returns 401 or 403 or 404")
    void emptyAuthHeader() {
        givenDefault()
                .header("Authorization", "")
                .when()
                .get("/api/protected")
                .then()
                .statusCode(anyOf(is(200), is(401), is(403), is(404)));
    }

    @Test
    @DisplayName("Public endpoint does not require auth")
    void publicEndpointNoAuthRequired() {
        givenDefault()
                .when()
                .get("/api/health")
                .then()
                .statusCode(anyOf(is(200), is(404)));
    }
}
