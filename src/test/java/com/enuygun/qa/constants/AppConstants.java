package com.enuygun.qa.constants;

/**
 * Infrastructure-level constants shared across the API layer.
 *
 * <p>Centralises every string that configures the test harness (environment
 * variable keys, default fallback values, and file-system paths) so that a
 * single edit propagates everywhere and nothing is hardcoded in class bodies.
 *
 * <p>Environment variables take precedence over the defaults defined here
 * (see {@link com.enuygun.qa.config.ConfigReader}).
 */
public final class AppConstants {

    private AppConstants() {}

    // ─── Environment variable keys ────────────────────────────────────────────

    /** Key read from {@code .env} or the system environment for the Petstore base URL. */
    public static final String ENV_BASE_URL = "PETSTORE_BASE_URL";

    /** Key read from {@code .env} or the system environment for the API key header value. */
    public static final String ENV_API_KEY  = "PETSTORE_API_KEY";

    // ─── Default / fallback values ────────────────────────────────────────────

    /** Fallback base URL used when {@link #ENV_BASE_URL} is absent in the environment. */
    public static final String DEFAULT_BASE_URL = "https://petstore.swagger.io/v2";

    /** Fallback API key used when {@link #ENV_API_KEY} is absent in the environment. */
    public static final String DEFAULT_API_KEY  = "special-key";

    // ─── Log file paths ───────────────────────────────────────────────────────

    /** Directory created at test-run time for all log output. */
    public static final String LOG_DIR       = "target/logs";

    /** Full path to the HTTP request/response log written by REST Assured filters. */
    public static final String HTTP_LOG_FILE = "target/logs/api-requests.log";
}
