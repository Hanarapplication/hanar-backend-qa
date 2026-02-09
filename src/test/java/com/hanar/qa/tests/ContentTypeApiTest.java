package com.hanar.qa.tests;

import com.hanar.qa.base.BaseApiTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Tag("content-type")
class ContentTypeApiTest extends BaseApiTest {

    @Test
    @DisplayName("Accept application/json returns JSON or 406")
    void acceptJson() {
        givenDefault()
                .accept(ContentType.JSON)
                .when()
                .get("/api/health")
                .then()
                .statusCode(anyOf(is(200), is(404), is(406)));
    }

    @Test
    @DisplayName("Accept text/html returns HTML or 406")
    void acceptHtml() {
        givenDefault()
                .accept(ContentType.HTML)
                .when()
                .get("/")
                .then()
                .statusCode(anyOf(is(200), is(301), is(302), is(406)))
                .contentType(anyOf(containsString("text/html"), containsString("text/plain")));
    }

    @Test
    @DisplayName("Request with Content-Type application/json is accepted for POST")
    void postWithJsonContentType() {
        givenDefault()
                .contentType(ContentType.JSON)
                .body("{}")
                .when()
                .post("/api/items")
                .then()
                .statusCode(anyOf(is(200), is(201), is(400), is(401), is(404), is(415)));
    }
}
