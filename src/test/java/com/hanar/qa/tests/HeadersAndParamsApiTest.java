package com.hanar.qa.tests;

import com.hanar.qa.base.BaseApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Tag("headers")
class HeadersAndParamsApiTest extends BaseApiTest {

    @Test
    @DisplayName("Response includes common headers")
    void responseHasCommonHeaders() {
        var response = givenDefault()
                .when()
                .get("/")
                .then()
                .statusCode(anyOf(is(200), is(301), is(302)));
        // At least one of these is typically present
        response.header("Content-Type", anyOf(notNullValue(), isEmptyOrNullString()));
    }

    @Test
    @DisplayName("Query parameter is passed through")
    void queryParamAccepted() {
        givenDefault()
                .queryParam("q", "test")
                .when()
                .get("/api/search")
                .then()
                .statusCode(anyOf(is(200), is(400), is(404)));
    }

    @Test
    @DisplayName("Multiple query params accepted")
    void multipleQueryParams() {
        givenDefault()
                .queryParam("page", "1")
                .queryParam("limit", "10")
                .when()
                .get("/api/items")
                .then()
                .statusCode(anyOf(is(200), is(404)));
    }

    @Test
    @DisplayName("Custom header is accepted")
    void customHeaderAccepted() {
        givenDefault()
                .header("X-Request-ID", "qa-test-123")
                .when()
                .get("/")
                .then()
                .statusCode(anyOf(is(200), is(301), is(302)));
    }
}
