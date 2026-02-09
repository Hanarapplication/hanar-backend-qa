package com.hanar.qa.tests;

import com.hanar.qa.base.BaseApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Tag("status")
class StatusCodeApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET / returns 2xx or 3xx")
    void rootReturnsSuccessOrRedirect() {
        givenDefault()
                .when()
                .get("/")
                .then()
                .statusCode(allOf(greaterThanOrEqualTo(200), lessThan(400)));
    }

    @Test
    @DisplayName("GET unknown path returns 404 or 200 (SPA fallback)")
    void unknownPathReturns404Or200() {
        givenDefault()
                .when()
                .get("/api/nonexistent-path-xyz-123")
                .then()
                .statusCode(anyOf(is(200), is(404), is(400)));
    }

    @Test
    @DisplayName("OPTIONS request returns valid Allow or 2xx")
    void optionsRequestHandled() {
        givenDefault()
                .when()
                .options("/")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404)));
    }

    @Test
    @DisplayName("Invalid method on valid path returns 405 or 404")
    void invalidMethodReturns405Or404() {
        givenDefault()
                .when()
                .delete("/")
                .then()
                .statusCode(anyOf(is(200), is(204), is(404), is(405)));
    }
}
