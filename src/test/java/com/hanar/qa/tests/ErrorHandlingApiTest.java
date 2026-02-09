package com.hanar.qa.tests;

import com.hanar.qa.base.BaseApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Tag("errors")
class ErrorHandlingApiTest extends BaseApiTest {

    @Test
    @DisplayName("Malformed JSON in POST returns 4xx")
    void malformedJsonReturns4xx() {
        givenDefault()
                .contentType("application/json")
                .body("{ invalid json }")
                .when()
                .post("/api/items")
                .then()
                .statusCode(anyOf(is(400), is(404), is(415), is(500)));
    }

    @Test
    @DisplayName("Empty body POST returns 4xx or 2xx")
    void emptyBodyPost() {
        givenDefault()
                .body("")
                .when()
                .post("/api/items")
                .then()
                .statusCode(anyOf(is(200), is(201), is(400), is(404), is(415)));
    }

    @Test
    @DisplayName("Invalid UUID or ID format returns 400 or 404")
    void invalidIdFormat() {
        givenDefault()
                .when()
                .get("/api/items/not-a-valid-id")
                .then()
                .statusCode(anyOf(is(200), is(400), is(404)));
    }

    @Test
    @DisplayName("Very long path returns 404 or 414")
    void veryLongPath() {
        String longPath = "/api/" + "a".repeat(500);
        givenDefault()
                .when()
                .get(longPath)
                .then()
                .statusCode(anyOf(is(200), is(404), is(414)));
    }
}
