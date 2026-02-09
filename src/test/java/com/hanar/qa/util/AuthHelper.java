package com.hanar.qa.util;

import com.hanar.qa.config.ApiConfig;
import com.hanar.qa.config.TestCredentials;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Obtains access token for authenticated API tests (login, post, comment, like).
 * Supports Supabase Auth and generic /api/auth/login.
 */
public final class AuthHelper {

    private AuthHelper() {}

    /**
     * Performs login and returns Bearer access token, or null if login failed or credentials missing.
     */
    public static String getAccessToken() {
        String email = TestCredentials.getTestUserEmail();
        String password = TestCredentials.getTestUserPassword();
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        if (TestCredentials.useSupabaseAuth()) {
            return loginViaSupabase(email, password);
        }
        return loginViaGenericApi(email, password);
    }

    private static String loginViaSupabase(String email, String password) {
        String base = TestCredentials.getSupabaseUrl();
        String anonKey = TestCredentials.getSupabaseAnonKey();
        String url = base + "/auth/v1/token?grant_type=password";
        Response response = given()
                .baseUri(base)
                .contentType(ContentType.JSON)
                .header("apikey", anonKey)
                .body(Map.of(
                        "grant_type", "password",
                        "email", email,
                        "password", password
                ))
                .when()
                .post("/auth/v1/token?grant_type=password");
        if (response.getStatusCode() != 200) return null;
        String token = response.jsonPath().getString("access_token");
        return token != null && !token.isBlank() ? token : null;
    }

    private static String loginViaGenericApi(String email, String password) {
        String base = ApiConfig.getBaseUrl();
        for (String path : new String[]{"/api/auth/login", "/api/login", "/auth/login"}) {
            Response response = given()
                    .baseUri(base)
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                    .body(Map.of("email", email, "password", password))
                    .when()
                    .post(path);
            if (response.getStatusCode() >= 200 && response.getStatusCode() < 300) {
                String token = response.jsonPath().getString("access_token");
                if (token == null || token.isBlank()) token = response.jsonPath().getString("token");
                if (token != null && !token.isBlank()) return token;
            }
        }
        return null;
    }
}
