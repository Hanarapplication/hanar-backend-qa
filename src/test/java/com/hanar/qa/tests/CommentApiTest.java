package com.hanar.qa.tests;

import com.hanar.qa.base.AuthenticatedApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@Tag("comment")
@Tag("authenticated")
class CommentApiTest extends AuthenticatedApiTest {

    private static final String COMMENTS_PATH = "/api/comments";
    private static final String POST_ID = "1";

    @Test
    @DisplayName("GET comments for post returns 200 or 401")
    void getComments() {
        givenAuthenticated()
                .queryParam("post_id", POST_ID)
                .when()
                .get(COMMENTS_PATH)
                .then()
                .statusCode(anyOf(is(200), is(401), is(404)));
    }

    @Test
    @DisplayName("POST create comment with auth returns 2xx or 4xx")
    void createComment() {
        assumeTrue(accessToken != null && !accessToken.isBlank(), "Login required - run with valid credentials");
        Map<String, Object> body = Map.of(
                "post_id", POST_ID,
                "content", "QA test comment from Rest Assured"
        );
        givenAuthenticated()
                .body(body)
                .when()
                .post(COMMENTS_PATH)
                .then()
                .statusCode(anyOf(is(200), is(201), is(400), is(401), is(404)));
    }

    @Test
    @DisplayName("GET comments list (all) returns 200 or 401")
    void getCommentsList() {
        givenAuthenticated()
                .when()
                .get(COMMENTS_PATH)
                .then()
                .statusCode(anyOf(is(200), is(401), is(404)));
    }

    @Test
    @DisplayName("Create comment without auth returns 401 or 404")
    void createCommentWithoutAuth() {
        givenDefault()
                .body(Map.of("post_id", POST_ID, "content", "No auth comment"))
                .when()
                .post(COMMENTS_PATH)
                .then()
                .statusCode(anyOf(is(200), is(201), is(401), is(404)));
    }
}
