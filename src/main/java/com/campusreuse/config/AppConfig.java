package com.campusreuse.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Environment-driven application configuration.
 * Never hardcodes database passwords, API keys, or secrets in source code.
 * Resolution order:
 *   1. Environment variables (e.g. CAMPUS_REUSE_DB_PASSWORD)
 *   2. JVM System properties (e.g. -Dcampusreuse.db.password=...)
 *   3. External properties file pointed to by CAMPUS_REUSE_CONFIG env var or -Dcampusreuse.config
 */
public final class AppConfig {
    private static final Logger LOG = LoggerFactory.getLogger(AppConfig.class);
    private static final Properties FILE_PROPS = new Properties();

    static {
        loadExternalProperties();
    }

    private AppConfig() {}

    public static synchronized void reload() {
        FILE_PROPS.clear();
        loadExternalProperties();
    }

    private static void loadExternalProperties() {
        String configPath = System.getProperty("campusreuse.config");
        if (configPath == null || configPath.isBlank()) {
            configPath = System.getenv("CAMPUS_REUSE_CONFIG");
        }
        if (configPath != null && !configPath.isBlank()) {
            Path path = Paths.get(configPath);
            if (Files.exists(path) && Files.isRegularFile(path)) {
                try (var reader = Files.newBufferedReader(path, java.nio.charset.StandardCharsets.UTF_8)) {
                    reader.mark(1);
                    if (reader.read() != '\uFEFF') {
                        reader.reset();
                    }
                    FILE_PROPS.load(reader);
                    LOG.info("Loaded external configuration from {}", path.toAbsolutePath());
                } catch (IOException e) {
                    LOG.error("Failed to load configuration file: {}", configPath, e);
                }
            } else {
                LOG.warn("Configured external file not found: {}", configPath);
            }
        }
    }

    public static String get(String propKey, String envKey, String defaultValue) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String sysVal = System.getProperty("campusreuse." + propKey);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String fileVal = FILE_PROPS.getProperty(propKey);
        if (fileVal != null && !fileVal.isBlank()) {
            return fileVal.trim();
        }
        return defaultValue;
    }

    public static int getInt(String propKey, String envKey, int defaultValue) {
        String raw = get(propKey, envKey, null);
        if (raw == null) return defaultValue;
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean getBool(String propKey, String envKey, boolean defaultValue) {
        String raw = get(propKey, envKey, null);
        if (raw == null) return defaultValue;
        return "true".equalsIgnoreCase(raw) || "1".equals(raw);
    }

    public static String getDbUrl() {
        return get("db.url", "CAMPUS_REUSE_DB_URL",
                "jdbc:mysql://localhost:3306/campus_reuse?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8");
    }

    public static String getDbUsername() {
        return get("db.username", "CAMPUS_REUSE_DB_USER", "");
    }

    public static String getDbPassword() {
        return get("db.password", "CAMPUS_REUSE_DB_PASSWORD", "");
    }

    public static int getDbPoolMax() {
        return getInt("db.pool.max", "CAMPUS_REUSE_DB_POOL_MAX", 20);
    }

    public static int getDbPoolMin() {
        return getInt("db.pool.min", "CAMPUS_REUSE_DB_POOL_MIN", 4);
    }

    public static Path getPublicUploadsDir() {
        String configured = get("storage.public.uploads.dir", "CAMPUS_REUSE_PUBLIC_UPLOADS_DIR",
                Paths.get(System.getProperty("user.home"), "campus-reuse-data", "public-uploads").toString());
        return Paths.get(configured).toAbsolutePath().normalize();
    }

    public static Path getPrivateVerificationsDir() {
        String configured = get("storage.private.verifications.dir", "CAMPUS_REUSE_PRIVATE_VERIFICATIONS_DIR",
                Paths.get(System.getProperty("user.home"), "campus-reuse-data", "private-verifications").toString());
        return Paths.get(configured).toAbsolutePath().normalize();
    }

    public static int getReservationTimeoutHours() {
        return getInt("security.reservation.timeout.hours", "CAMPUS_REUSE_RESERVATION_TIMEOUT_HOURS", 24);
    }

    public static int getIdRetentionDays() {
        return getInt("security.id.retention.days", "CAMPUS_REUSE_ID_RETENTION_DAYS", 90);
    }

    public static int getMaxLoginAttempts() {
        return getInt("security.login.max.attempts", "CAMPUS_REUSE_LOGIN_MAX_ATTEMPTS", 5);
    }

    public static int getLoginLockoutMinutes() {
        return getInt("security.login.lockout.minutes", "CAMPUS_REUSE_LOGIN_LOCKOUT_MINUTES", 15);
    }

    public static boolean isCookieSecure() {
        return getBool("security.cookie.secure", "CAMPUS_REUSE_COOKIE_SECURE", false);
    }

    public static String getBaseUrl() {
        return get("app.base.url", "CAMPUS_REUSE_BASE_URL", "http://localhost:8080/campus-reuse");
    }

    public static String getGoogleClientId() {
        return get("google.client.id", "CAMPUS_REUSE_GOOGLE_CLIENT_ID", "");
    }

    public static String getGoogleClientSecret() {
        return get("google.client.secret", "CAMPUS_REUSE_GOOGLE_CLIENT_SECRET", "");
    }

    public static boolean isGoogleOAuthConfigured() {
        return !getGoogleClientId().isBlank() && !getGoogleClientSecret().isBlank();
    }
}
