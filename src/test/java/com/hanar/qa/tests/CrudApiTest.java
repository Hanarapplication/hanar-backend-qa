package com.hanar.qa.tests;

import com.hanar.qa.base.BaseApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * CRUD-style API tests. Update paths and payloads to match Hanar API.
 * Example paths: /api/items, /api/users - replace with your real resources.
 */
@Tag("crud")
class CrudApiTest extends BaseApiTest {

    private static final String LIST_PATH = "/api/items";
    private static final String SINGLE_PATH = "/api/items/1";

    @Test
    @DisplayName("GET list returns 200 or 404")
    void getList() {
        givenDefault()
                .when()
                .get(LIST_PATH)
                .then()
                .statusCode(anyOf(is(200), is(404)));
    }

    @Test
    @DisplayName("GET single resource returns 200 or 404")
    void getSingle() {
        givenDefault()
                .when()
                .get(SINGLE_PATH)
                .then()
                .statusCode(anyOf(is(200), is(404)));
    }

    @Test
    @DisplayName("POST with JSON body returns 2xx or 4xx")
    void postWithBody() {
        Map<String, Object> body = Map.of(
                "name", "QA Test Item",
                "description", "Created by Rest Assured"
        );
        givenDefault()
                .body(body)
                .when()
                .post(LIST_PATH)
                .then()
                .statusCode(anyOf(is(200), is(201), is(400), is(401), is(404)));
    }

    @Test
    @DisplayName("PUT returns 2xx or 4xx")
    void putResource() {
        Map<String, Object> body = Map.of("name", "Updated", "description", "Updated by test");
        givenDefault()
                .body(body)
                .when()
                .put(SINGLE_PATH)
                .then()
                .statusCode(anyOf(is(200), is(204), is(400), is(401), is(404)));
    }

    @Test
    @DisplayName("PATCH returns 2xx or 4xx")
    void patchResource() {
        Map<String, String> body = Map.of("description", "Patched");
        givenDefault()
                .body(body)
                .when()
                .patch(SINGLE_PATH)
                .then()
                .statusCode(anyOf(is(200), is(204), is(400), is(401), is(404)));
    }

    @Test
    @DisplayName("DELETE returns 2xx or 4xx")
    void deleteResource() {
        givenDefault()
                .when()
                .delete(SINGLE_PATH)
                .then()
                .statusCode(anyOf(is(200), is(204), is(400), is(401), is(404)));
    }
}
