package com.hanar.qa.base;

import com.hanar.qa.util.AuthHelper;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import static io.restassured.RestAssured.given;

/**
 * Base for tests that need a logged-in user (post, comment, like).
 * Obtains token once per test and provides givenAuthenticated().
 */
@Execution(ExecutionMode.CONCURRENT)
public abstract class AuthenticatedApiTest extends BaseApiTest {

    protected static String accessToken;

    @BeforeEach
    void authSetup() {
        super.baseSetup();
        accessToken = AuthHelper.getAccessToken();
    }

    /** Request spec with Bearer token when available. */
    protected RequestSpecification givenAuthenticated() {
        RequestSpecification spec = givenDefault();
        if (accessToken != null && !accessToken.isBlank()) {
            spec = spec.header("Authorization", "Bearer " + accessToken);
        }
        return spec;
    }
}
