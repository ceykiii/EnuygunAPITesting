package com.enuygun.qa.constants;

/**
 * HTTP status code constants used in API response assertions.
 *
 * <p>Avoids magic numbers in test classes and makes assertion intent explicit.
 * Use these constants wherever a specific status code is expected or accepted
 * so that changes (e.g. an API moving from 200 to 201) require only one edit.
 */
public final class HttpStatus {

    private HttpStatus() {}

    /** {@code 200 OK} — request succeeded. */
    public static final int SC_OK = 200;

    /** {@code 400 Bad Request} — malformed or invalid request. */
    public static final int SC_BAD_REQUEST = 400;

    /** {@code 401 Unauthorized} — missing or invalid credentials. */
    public static final int SC_UNAUTHORIZED = 401;

    /** {@code 404 Not Found} — resource does not exist. */
    public static final int SC_NOT_FOUND = 404;

    /** {@code 405 Method Not Allowed} — invalid input supplied. */
    public static final int SC_METHOD_NOT_ALLOWED = 405;

    /** {@code 415 Unsupported Media Type} — content type not accepted by the server. */
    public static final int SC_UNSUPPORTED_MEDIA_TYPE = 415;

    /** {@code 500 Internal Server Error} — unexpected server-side failure. */
    public static final int SC_INTERNAL_SERVER_ERROR = 500;
}
