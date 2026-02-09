package com.hanar.qa.config;

/**
 * Central API configuration for Hanar backend tests.
 * Override base URL via system property: -Dapi.base.url=https://api.hanar.com
 * or environment variable API_BASE_URL.
 */
public final class ApiConfig {

    private static final String DEFAULT_BASE_URL = "https://www.hanar.com";
    private static final String ENV_BASE_URL = "API_BASE_URL";
    private static final String SYS_PROP_BASE_URL = "api.base.url";

    private ApiConfig() {}

    public static String getBaseUrl() {
        String url = System.getProperty(SYS_PROP_BASE_URL);
        if (url != null && !url.isBlank()) {
            return url.replaceAll("/$", "");
        }
        url = System.getenv(ENV_BASE_URL);
        if (url != null && !url.isBlank()) {
            return url.replaceAll("/$", "");
        }
        return DEFAULT_BASE_URL;
    }

    public static String getApiPath(String path) {
        String p = path == null ? "" : path;
        if (!p.startsWith("/")) {
            p = "/" + p;
        }
        return getBaseUrl() + p;
    }
}
