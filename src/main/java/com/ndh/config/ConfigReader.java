package com.ndh.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader — reads config values with this priority order:
 *
 *   1. Environment variable  (used in CI/CD pipelines — GitHub Actions, Jenkins)
 *   2. config.properties file (used on your local machine)
 *
 * WHY environment variables first:
 *   On your local machine you have config.properties with real credentials.
 *   On GitHub Actions (CI) there is no config.properties file — credentials
 *   are stored as GitHub Secrets and injected as environment variables at runtime.
 *   This class supports both without changing any test code.
 *
 * ENVIRONMENT VARIABLE NAMES:
 *   NDH_ADMIN_USERNAME   →  admin.username
 *   NDH_ADMIN_PASSWORD   →  admin.password
 *   NDH_BASE_URL         →  base.url
 *   NDH_ADMIN_URL        →  admin.url
 *   NDH_BROWSER          →  browser
 */
public class ConfigReader {

    private static Properties properties;

    static {
        properties = new Properties();
        try {
            FileInputStream file = new FileInputStream(
                "src/test/resources/config.properties"
            );
            properties.load(file);
        } catch (IOException e) {
            // config.properties not found — that is fine if env vars are set (CI environment)
            System.out.println("config.properties not found — relying on environment variables.");
        }
    }

    /**
     * Resolves a config value.
     * Checks environment variable first, falls back to config.properties.
     */
    public static String get(String key) {
        // Step 1: check environment variable (e.g. "admin.username" → "NDH_ADMIN_USERNAME")
        String envKey = "NDH_" + key.replace(".", "_").toUpperCase();
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isEmpty()) {
            return envValue.trim();
        }

        // Step 2: fall back to config.properties
        String propValue = properties.getProperty(key);
        if (propValue != null && !propValue.isEmpty()) {
            return propValue.trim();
        }

        throw new RuntimeException(
            "Config value not found for key: '" + key + "'\n" +
            "Set it in config.properties OR as environment variable: " + envKey
        );
    }

    // ─── Convenience methods ───────────────────────────────────────────────

    public static String getAdminUrl()      { return get("admin.url"); }
    public static String getBaseUrl()       { return get("base.url"); }
    public static String getAdminUsername() { return get("admin.username"); }
    public static String getAdminPassword() { return get("admin.password"); }
    public static String getBrowser()       { return get("browser"); }
    public static int    getImplicitWait()  { return Integer.parseInt(get("implicit.wait")); }
    public static int    getExplicitWait()  { return Integer.parseInt(get("explicit.wait")); }
}
