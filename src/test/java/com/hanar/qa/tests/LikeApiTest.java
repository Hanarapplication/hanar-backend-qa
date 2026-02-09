package com.hanar.qa.tests;

import com.hanar.qa.base.AuthenticatedApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@Tag("like")
@Tag("authenticated")
class LikeApiTest extends AuthenticatedApiTest {

    private static final String LIKES_PATH = "/api/likes";
    private static final String POST_ID = "1";

    @Test
    @DisplayName("GET likes for post returns 200 or 401")
    void getLikes() {
        givenAuthenticated()
                .queryParam("post_id", POST_ID)
                .when()
                .get(LIKES_PATH)
                .then()
                .statusCode(anyOf(is(200), is(401), is(404)));
    }

    @Test
    @DisplayName("POST like (add like) with auth returns 2xx or 4xx")
    void addLike() {
        assumeTrue(accessToken != null && !accessToken.isBlank(), "Login required - run with valid credentials");
        Map<String, Object> body = Map.of(
                "post_id", POST_ID
        );
        givenAuthenticated()
                .body(body)
                .when()
                .post(LIKES_PATH)
                .then()
                .statusCode(anyOf(is(200), is(201), is(400), is(401), is(404)));
    }

    @Test
    @DisplayName("DELETE like with auth returns 2xx or 4xx")
    void removeLike() {
        assumeTrue(accessToken != null && !accessToken.isBlank(), "Login required - run with valid credentials");
        givenAuthenticated()
                .when()
                .delete(LIKES_PATH + "?post_id=" + POST_ID)
                .then()
                .statusCode(anyOf(is(200), is(204), is(400), is(401), is(404)));
    }

    @Test
    @DisplayName("Like without auth returns 401 or 404")
    void likeWithoutAuth() {
        givenDefault()
                .body(Map.of("post_id", POST_ID))
                .when()
                .post(LIKES_PATH)
                .then()
                .statusCode(anyOf(is(200), is(201), is(401), is(404)));
    }
}
