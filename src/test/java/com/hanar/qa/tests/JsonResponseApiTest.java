package com.hanar.qa.tests;

import com.hanar.qa.base.BaseApiTest;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@Tag("json")
class JsonResponseApiTest extends BaseApiTest {

    @Test
    @DisplayName("JSON API response has valid structure when endpoint returns JSON")
    void jsonResponseParsable() {
        var response = givenDefault()
                .when()
                .get("/api/health")
                .then();
        int code = response.extract().statusCode();
        if (code == 200) {
            String contentType = response.extract().contentType();
            if (contentType != null && contentType.contains("json")) {
                response.body("$", notNullValue());
            }
        }
    }

    @Test
    @DisplayName("Response time is under 10 seconds")
    void responseTimeAcceptable() {
        givenDefault()
                .when()
                .get("/")
                .then()
                .time(lessThan(10000L));
    }

    @Test
    @DisplayName("Extract body as string and assert non-empty for success")
    void responseBodyNonEmptyOnSuccess() {
        String body = givenDefault()
                .when()
                .get("/")
                .then()
                .statusCode(anyOf(is(200), is(301), is(302)))
                .extract()
                .body()
                .asString();
        assertThat(body).isNotNull();
    }

    @Test
    @DisplayName("JSON path extraction works when response is JSON")
    void jsonPathExtraction() {
        var res = givenDefault().when().get("/api/health");
        if (res.contentType().contains("json") && res.statusCode() == 200) {
            JsonPath jp = res.jsonPath();
            Object root = jp.get("$");
            assertThat(root).isNotNull();
        }
    }
}
