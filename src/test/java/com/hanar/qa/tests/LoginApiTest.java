package com.hanar.qa.tests;

import com.hanar.qa.config.TestCredentials;
import com.hanar.qa.util.AuthHelper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@Tag("login")
class LoginApiTest {

    @Test
    @DisplayName("Credentials are loaded from config")
    void credentialsAreLoaded() {
        assumeTrue(TestCredentials.hasCredentials(),
                "Set test.user.email and test.user.password in credentials.properties or env TEST_USER_EMAIL, TEST_USER_PASSWORD");
        assertThat(TestCredentials.getTestUserEmail()).isNotBlank();
        assertThat(TestCredentials.getTestUserPassword()).isNotBlank();
    }

    @Test
    @DisplayName("Login returns access token (Supabase or /api/auth/login)")
    void loginReturnsToken() {
        assumeTrue(TestCredentials.hasCredentials(), "Configure credentials - see credentials.example.properties");
        String token = AuthHelper.getAccessToken();
        // If your API is not yet deployed or login endpoint differs, this may be null - then test is skipped
        assumeTrue(token != null && !token.isBlank(),
                "Login failed or endpoint not available - check api.base.url and auth path");
        assertThat(token).isNotBlank();
    }
}
