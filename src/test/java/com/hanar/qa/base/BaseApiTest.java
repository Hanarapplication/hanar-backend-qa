package com.hanar.qa.base;

import com.hanar.qa.config.ApiConfig;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import static io.restassured.RestAssured.given;

/**
 * Base class for all Hanar API tests. Sets base URI and default request spec.
 */
@Execution(ExecutionMode.CONCURRENT)
public abstract class BaseApiTest {

    protected static RequestSpecification defaultSpec;

    @BeforeEach
    void baseSetup() {
        RestAssured.baseURI = ApiConfig.getBaseUrl();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails(LogDetail.ALL);

        defaultSpec = new RequestSpecBuilder()
                .setBaseUri(ApiConfig.getBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    protected RequestSpecification givenDefault() {
        return given().spec(defaultSpec);
    }
}
