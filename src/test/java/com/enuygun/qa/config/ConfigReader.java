package com.enuygun.qa.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Thread-safe Singleton that reads configuration from {@code .env} and system environment.
 *
 * <p>System environment variables take precedence over {@code .env} values,
 * enabling seamless CI/CD overrides without modifying the file.
 */
public final class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);

    private static volatile ConfigReader instance;
    private final Dotenv dotenv;

    private ConfigReader() {
        dotenv = Dotenv.configure()
                .directory("./")
                .ignoreIfMissing()
                .load();
        log.info("Environment configuration loaded");
    }

    /** Returns the singleton instance using double-checked locking. */
    public static ConfigReader getInstance() {
        if (instance == null) {
            synchronized (ConfigReader.class) {
                if (instance == null) {
                    instance = new ConfigReader();
                }
            }
        }
        return instance;
    }

    /**
     * Returns the value for {@code key}, preferring system environment over {@code .env}.
     * Logs a warning and returns {@code ""} if the key is not found.
     */
    public String get(String key) {
        String sysEnv = System.getenv(key);
        if (sysEnv != null && !sysEnv.isBlank()) return sysEnv;
        String dotenvVal = dotenv.get(key);
        if (dotenvVal == null) {
            log.warn("Config key '{}' not found — returning empty string", key);
            return "";
        }
        return dotenvVal;
    }

    /** Same as {@link #get(String)} but returns {@code defaultValue} when the key is absent. */
    public String get(String key, String defaultValue) {
        String sysEnv = System.getenv(key);
        return (sysEnv != null && !sysEnv.isBlank()) ? sysEnv : dotenv.get(key, defaultValue);
    }
}
