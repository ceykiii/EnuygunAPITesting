package com.enuygun.qa.base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

/**
 * Suite-level lifecycle hooks shared by all test classes via inheritance.
 *
 * <p>This class is intentionally thin: it owns only the suite boundary log
 * messages. All HTTP plumbing (base URL, content type, request/response logging)
 * is initialised once in {@link com.enuygun.qa.api.BaseApi} via a static
 * factory so that it is ready before any test method fires.
 *
 * <p>Extend this class in every test class to participate in the
 * {@code @BeforeSuite} / {@code @AfterSuite} lifecycle managed by TestNG.
 */
public class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);

    /**
     * Logs a suite-start banner before any test class is executed.
     *
     * <p>Invoked once by TestNG at the beginning of the suite, regardless of
     * how many test classes extend {@code BaseTest}.
     */
    @BeforeSuite
    public void suiteStart() {
        log.info("=================================================");
        log.info("  Petstore API Test Suite — STARTED");
        log.info("  HTTP logs : target/logs/api-requests.log");
        log.info("  App logs  : target/logs/test-execution.log");
        log.info("  Allure    : target/allure-results/");
        log.info("=================================================");
    }

    /**
     * Logs a suite-end banner after all test classes have finished.
     *
     * <p>Invoked once by TestNG after the last test in the suite completes,
     * regardless of pass/fail outcomes.
     */
    @AfterSuite
    public void suiteEnd() {
        log.info("=================================================");
        log.info("  Petstore API Test Suite — COMPLETED");
        log.info("  Run: mvn allure:serve  to view the report");
        log.info("=================================================");
    }
}
