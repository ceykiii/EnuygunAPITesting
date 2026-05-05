package com.enuygun.qa.api;

import com.enuygun.qa.config.ConfigReader;
import com.enuygun.qa.constants.AppConstants;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;

/**
 * Abstract base class for all Petstore API objects.
 *
 * <p>Initialises a shared {@link RequestSpecification} exactly once at class-load
 * time using a static factory method. The specification is pre-configured with:
 * <ul>
 *   <li>Base URI read from the {@value AppConstants#ENV_BASE_URL} environment variable
 *       (falls back to {@value AppConstants#DEFAULT_BASE_URL} when absent).</li>
 *   <li>JSON content type for all requests.</li>
 *   <li>Full request and response logging written to
 *       {@value AppConstants#HTTP_LOG_FILE} (appended across test runs).</li>
 * </ul>
 *
 * <p>Concrete subclasses (e.g. {@link PetApi}) inherit {@link #requestSpec} and
 * pass it to every {@code given().spec(requestSpec)} call. Test classes never
 * interact with REST Assured directly; they call typed methods on subclasses.
 */
public abstract class BaseApi {

    private static final Logger log = LogManager.getLogger(BaseApi.class);

    /**
     * Shared, immutable {@link RequestSpecification} inherited by all API subclasses.
     * Initialised once when this class is first loaded by the JVM.
     */
    protected static final RequestSpecification requestSpec = buildRequestSpec();

    /**
     * Builds and returns the single shared {@link RequestSpecification}.
     *
     * <p>Creates the log directory if it does not already exist, opens the HTTP
     * log file in append mode, and assembles the spec via
     * {@link RequestSpecBuilder}.
     *
     * @return a fully configured, immutable {@link RequestSpecification}
     */
    private static RequestSpecification buildRequestSpec() {
        new File(AppConstants.LOG_DIR).mkdirs();

        PrintStream logStream;
        try {
            logStream = new PrintStream(
                    new FileOutputStream(AppConstants.HTTP_LOG_FILE, true));
        } catch (FileNotFoundException e) {
            log.warn("Could not open {} — falling back to stdout", AppConstants.HTTP_LOG_FILE);
            logStream = System.out;
        }

        String baseUrl = ConfigReader.getInstance()
                .get(AppConstants.ENV_BASE_URL, AppConstants.DEFAULT_BASE_URL);

        log.info("Building RequestSpecification — baseUrl={}", baseUrl);

        return new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setContentType(ContentType.JSON)
                .addFilter(new RequestLoggingFilter(LogDetail.ALL, logStream))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL, logStream))
                .build();
    }
}
