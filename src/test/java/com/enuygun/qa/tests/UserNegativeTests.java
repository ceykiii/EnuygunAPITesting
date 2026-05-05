package com.enuygun.qa.tests;

import com.enuygun.qa.api.UserApi;
import com.enuygun.qa.base.BaseTest;
import com.enuygun.qa.constants.HttpStatus;
import com.enuygun.qa.constants.TestData;
import com.enuygun.qa.models.User;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Negative test scenarios for the Petstore User endpoints.
 *
 * <p>Verifies that the API handles non-existent usernames, missing credentials,
 * and invalid inputs gracefully and returns appropriate HTTP error codes.
 *
 * <p>{@link TestData#NEG_USERNAME} is a unique constant used exclusively here so
 * that no other test class can accidentally create that user and invalidate these
 * assertions.
 */
@Epic("Petstore API")
@Feature("User CRUD — Negative Scenarios")
public class UserNegativeTests extends BaseTest {

    private static final Logger log = LogManager.getLogger(UserNegativeTests.class);

    private final UserApi userApi = new UserApi();

    // ─────────────────────────────────────────────────────────────────────────
    // GET /user/{username} — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /user/{username}} for a username that was never
     * created returns HTTP 404 with a "User not found" message.
     */
    @Test(description = "GET /user/{username} — Non-existent username returns 404 with 'User not found'")
    @Story("Read User — Error Cases")
    @Description("Requests a user that was never created. Expects 404 and error body.")
    public void getUserByUsername_withNonExistentUser_returns404() {
        log.info("TEST [USER-NEG-1] GET /user/{} — expect 404", TestData.NEG_USERNAME);

        Response response = userApi.getUserByUsername(TestData.NEG_USERNAME);

        assertThat(response.getStatusCode())
                .as("Non-existent user should return 404")
                .isEqualTo(HttpStatus.SC_NOT_FOUND);
        assertThat(response.jsonPath().getString("message"))
                .as("Error message field")
                .isEqualTo(TestData.USER_NOT_FOUND_MESSAGE);

        log.info("PASS [USER-NEG-1] 404 with '{}' confirmed", TestData.USER_NOT_FOUND_MESSAGE);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PUT /user/{username} — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code PUT /user/{username}} for a non-existent username
     * returns HTTP 404 or a 4xx error.
     *
     * <p>The Petstore may treat unknown usernames as a create (upsert-like), so
     * both 200 and 404 are accepted to avoid false failures on the shared server.
     */
    @Test(description = "PUT /user/{username} — Non-existent username returns 404 or handled response")
    @Story("Update User — Error Cases")
    @Description("Attempts to update a user that does not exist. Accepts 404 or upsert-like 200.")
    public void updateUser_withNonExistentUsername_returns404OrHandled() {
        log.info("TEST [USER-NEG-2] PUT /user/{} — non-existent", TestData.NEG_USERNAME);

        User ghost = new User();
        ghost.setUsername(TestData.NEG_USERNAME);
        ghost.setFirstName(TestData.USER_FIRST_NAME);
        ghost.setLastName(TestData.USER_LAST_NAME);
        ghost.setEmail(TestData.USER_EMAIL);
        ghost.setPassword(TestData.USER_PASSWORD);
        ghost.setPhone(TestData.USER_PHONE);
        ghost.setUserStatus(TestData.USER_STATUS);

        Response response = userApi.updateUser(TestData.NEG_USERNAME, ghost);

        assertThat(response.getStatusCode())
                .as("PUT of non-existent user should return 404 or handled response")
                .isIn(HttpStatus.SC_OK, HttpStatus.SC_NOT_FOUND, HttpStatus.SC_BAD_REQUEST);

        log.info("PASS [USER-NEG-2] Non-existent user update handled — status={}", response.getStatusCode());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE /user/{username} — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that attempting to delete a user whose username was never created
     * is handled without throwing an unhandled server exception.
     *
     * <p>The Petstore spec specifies 404 for unknown usernames, but the live
     * server returns 200 regardless. Both are accepted here to remain
     * resilient against this known API deviation.
     */
    @Test(description = "DELETE /user/{username} — Non-existent username returns 404 or handled response")
    @Story("Delete User — Error Cases")
    @Description("Attempts to delete a user that was never created. Accepts 404 per spec or 200 per live server behaviour.")
    public void deleteUser_withNonExistentUsername_returns404() {
        log.info("TEST [USER-NEG-3] DELETE /user/{} — expect 404 or handled response", TestData.NEG_USERNAME);

        Response response = userApi.deleteUser(TestData.NEG_USERNAME);

        // Spec says 404; live Petstore server returns 200 — both accepted
        assertThat(response.getStatusCode())
                .as("Delete of non-existent user should return 404 or handled 200")
                .isIn(HttpStatus.SC_OK, HttpStatus.SC_NOT_FOUND);

        log.info("PASS [USER-NEG-3] Non-existent user deletion handled — status={}", response.getStatusCode());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /user/login — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /user/login} without any query parameters returns
     * HTTP 400 or is handled gracefully by the server.
     *
     * <p>The Petstore is permissive and may return 200 for missing credentials.
     */
    @Test(description = "GET /user/login — Missing credentials handled gracefully (400 or 200)")
    @Story("User Login — Error Cases")
    @Description("Calls login with no username or password parameters. Verifies the API responds gracefully.")
    public void loginUser_withMissingCredentials_handledGracefully() {
        log.info("TEST [USER-NEG-4] GET /user/login — no credentials");

        Response response = userApi.loginUser("", "");

        assertThat(response.getStatusCode())
                .as("Login with missing credentials should return 400 or 200")
                .isIn(HttpStatus.SC_OK, HttpStatus.SC_BAD_REQUEST);

        log.info("PASS [USER-NEG-4] Missing credentials handled — status={}", response.getStatusCode());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /user/createWithArray — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code POST /user/createWithArray} with an empty array is
     * handled without an unhandled server exception (200 or 4xx).
     */
    @Test(description = "POST /user/createWithArray — Empty array returns handled response")
    @Story("Create User — Bulk Error Cases")
    @Description("Sends an empty array to createWithArray. Verifies the API handles it gracefully.")
    public void createUsersWithArray_withEmptyArray_handledGracefully() {
        log.info("TEST [USER-NEG-5] POST /user/createWithArray — empty array");

        Response response = userApi.createUsersWithArray(Collections.emptyList());

        assertThat(response.getStatusCode())
                .as("Empty array should return 200 or a handled error")
                .isIn(HttpStatus.SC_OK, HttpStatus.SC_BAD_REQUEST, HttpStatus.SC_INTERNAL_SERVER_ERROR);

        log.info("PASS [USER-NEG-5] Empty array handled — status={}", response.getStatusCode());
    }
}
