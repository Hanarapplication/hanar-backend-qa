package com.hanar.qa.config;

import java.io.InputStream;
import java.util.Properties;

/**
 * Loads test user credentials from credentials.properties (gitignored) or environment.
 * Copy credentials.example.properties to credentials.properties and set test.user.email / test.user.password.
 */
public final class TestCredentials {

    private static final String PROP_FILE = "credentials.properties";
    private static final String EMAIL_KEY = "test.user.email";
    private static final String PASSWORD_KEY = "test.user.password";
    private static final String SUPABASE_URL_KEY = "supabase.url";
    private static final String SUPABASE_ANON_KEY = "supabase.anon.key";

    private static final String ENV_EMAIL = "TEST_USER_EMAIL";
    private static final String ENV_PASSWORD = "TEST_USER_PASSWORD";
    private static final String ENV_SUPABASE_URL = "SUPABASE_URL";
    private static final String ENV_SUPABASE_ANON_KEY = "SUPABASE_ANON_KEY";

    private static volatile Properties props;

    private TestCredentials() {}

    private static Properties load() {
        if (props != null) return props;
        synchronized (TestCredentials.class) {
            if (props != null) return props;
            props = new Properties();
            try (InputStream is = TestCredentials.class.getClassLoader().getResourceAsStream(PROP_FILE)) {
                if (is != null) props.load(is);
            } catch (Exception ignored) {}
        }
        return props;
    }

    public static String getTestUserEmail() {
        String v = System.getenv(ENV_EMAIL);
        if (v != null && !v.isBlank()) return v;
        return load().getProperty(EMAIL_KEY, "").trim();
    }

    public static String getTestUserPassword() {
        String v = System.getenv(ENV_PASSWORD);
        if (v != null && !v.isBlank()) return v;
        return load().getProperty(PASSWORD_KEY, "").trim();
    }

    public static String getSupabaseUrl() {
        String v = System.getenv(ENV_SUPABASE_URL);
        if (v != null && !v.isBlank()) return v.replaceAll("/$", "");
        return load().getProperty(SUPABASE_URL_KEY, "").trim();
    }

    public static String getSupabaseAnonKey() {
        String v = System.getenv(ENV_SUPABASE_ANON_KEY);
        if (v != null && !v.isBlank()) return v;
        return load().getProperty(SUPABASE_ANON_KEY, "").trim();
    }

    public static boolean hasCredentials() {
        String email = getTestUserEmail();
        String password = getTestUserPassword();
        return email != null && !email.isBlank() && password != null && !password.isBlank();
    }

    public static boolean useSupabaseAuth() {
        String url = getSupabaseUrl();
        String key = getSupabaseAnonKey();
        return url != null && !url.isBlank() && key != null && !key.isBlank();
    }
}
