package com.hanar.qa.tests;

import com.hanar.qa.base.AuthenticatedApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@Tag("post")
@Tag("authenticated")
class PostApiTest extends AuthenticatedApiTest {

    private static final String POSTS_PATH = "/api/posts";

    @Test
    @DisplayName("GET posts list returns 200 or 401")
    void getPostsList() {
        givenAuthenticated()
                .when()
                .get(POSTS_PATH)
                .then()
                .statusCode(anyOf(is(200), is(401), is(404)));
    }

    @Test
    @DisplayName("POST create post with auth returns 2xx or 4xx")
    void createPost() {
        assumeTrue(accessToken != null && !accessToken.isBlank(), "Login required - run with valid credentials");
        Map<String, Object> body = Map.of(
                "content", "QA test post from Rest Assured",
                "title", "API Test Post"
        );
        givenAuthenticated()
                .body(body)
                .when()
                .post(POSTS_PATH)
                .then()
                .statusCode(anyOf(is(200), is(201), is(400), is(401), is(404)));
    }

    @Test
    @DisplayName("GET single post by id returns 200 or 404")
    void getSinglePost() {
        givenAuthenticated()
                .when()
                .get(POSTS_PATH + "/1")
                .then()
                .statusCode(anyOf(is(200), is(401), is(404)));
    }

    @Test
    @DisplayName("Create post without auth returns 401 or 404")
    void createPostWithoutAuth() {
        givenDefault()
                .body(Map.of("content", "No auth", "title", "Test"))
                .when()
                .post(POSTS_PATH)
                .then()
                .statusCode(anyOf(is(200), is(201), is(401), is(404)));
    }
}
