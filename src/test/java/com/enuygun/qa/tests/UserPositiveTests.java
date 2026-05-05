package com.enuygun.qa.tests;

import com.enuygun.qa.api.UserApi;
import com.enuygun.qa.base.BaseTest;
import com.enuygun.qa.constants.HttpStatus;
import com.enuygun.qa.constants.SchemaFiles;
import com.enuygun.qa.constants.TestData;
import com.enuygun.qa.models.User;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Positive test scenarios for the Petstore User endpoints.
 *
 * <p>Tests execute in a dependency chain enforced by TestNG's
 * {@code dependsOnMethods}: if an earlier step fails the remaining steps
 * are skipped rather than failing with misleading errors.
 *
 * <p>Main CRUD lifecycle order:
 * <ol>
 *   <li>{@link #createUser_withValidData_returns200}       — POST /user</li>
 *   <li>{@link #getUserByUsername_withExistingUser_returns200} — GET  /user/{username}</li>
 *   <li>{@link #updateUser_withValidData_returns200}        — PUT  /user/{username}</li>
 *   <li>{@link #getUserByUsername_afterUpdate_returnsUpdatedData} — GET  /user/{username} (verify)</li>
 *   <li>{@link #loginUser_withValidCredentials_returns200}  — GET  /user/login</li>
 *   <li>{@link #logoutUser_returns200}                     — GET  /user/logout</li>
 *   <li>{@link #deleteUser_withExistingUser_returns200}     — DELETE /user/{username}</li>
 *   <li>{@link #getUserByUsername_afterDeletion_returns404} — GET  /user/{username} (confirm removal)</li>
 * </ol>
 *
 * <p>Bulk-create tests run independently at {@code priority = 1} and do not
 * depend on the main CRUD chain.
 */
@Epic("Petstore API")
@Feature("User CRUD — Positive Scenarios")
public class UserPositiveTests extends BaseTest {

    private static final Logger log = LogManager.getLogger(UserPositiveTests.class);

    private final UserApi userApi = new UserApi();

    // ─────────────────────────────────────────────────────────────────────────
    // Test data builder
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds a fully-populated {@link User} fixture sourced entirely from
     * {@link TestData} — no string or numeric literal in the method body.
     *
     * @param username  the account username to assign
     * @param firstName the first name to assign
     * @param email     the email address to assign
     * @return a pre-populated {@link User} ready for use in a request body
     */
    private User buildTestUser(String username, String firstName, String email) {
        User user = new User();
        user.setId(TestData.USER_ID);
        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLastName(TestData.USER_LAST_NAME);
        user.setEmail(email);
        user.setPassword(TestData.USER_PASSWORD);
        user.setPhone(TestData.USER_PHONE);
        user.setUserStatus(TestData.USER_STATUS);
        return user;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code POST /user} with a fully-populated body returns
     * HTTP 200.
     */
    @Test(
        description = "POST /user — Create a new user with valid data returns 200",
        priority = 2
    )
    @Story("Create User")
    @Description("Sends a fully-populated User payload. Verifies 200.")
    public void createUser_withValidData_returns200() {
        log.info("TEST [USER-CREATE] POST /user — username={}", TestData.USERNAME);

        Response response = userApi.createUser(
                buildTestUser(TestData.USERNAME, TestData.USER_FIRST_NAME, TestData.USER_EMAIL));

        assertThat(response.getStatusCode())
                .as("Create user should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        log.info("PASS [USER-CREATE] User created — username={}", TestData.USERNAME);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /user/{username}} for the newly created user
     * returns HTTP 200 and a body that matches the user schema and the values
     * set during creation.
     */
    @Test(
        description = "GET /user/{username} — Retrieve existing user returns 200 with correct data",
        priority = 3,
        dependsOnMethods = "createUser_withValidData_returns200"
    )
    @Story("Read User")
    @Description("Retrieves the created user by username. Validates 200, schema, and field values.")
    public void getUserByUsername_withExistingUser_returns200() {
        log.info("TEST [USER-READ] GET /user/{}", TestData.USERNAME);

        Response response = userApi.getUserByUsername(TestData.USERNAME);

        assertThat(response.getStatusCode())
                .as("GET user should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.USER))
                .body("username",  equalTo(TestData.USERNAME))
                .body("firstName", equalTo(TestData.USER_FIRST_NAME))
                .body("email",     equalTo(TestData.USER_EMAIL));

        log.info("PASS [USER-READ] User retrieved — username={}", TestData.USERNAME);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code PUT /user/{username}} with changed first name and
     * email returns HTTP 200.
     */
    @Test(
        description = "PUT /user/{username} — Update user first name and email returns 200",
        priority = 4,
        dependsOnMethods = "getUserByUsername_withExistingUser_returns200"
    )
    @Story("Update User")
    @Description("Updates the user's first name and email. Verifies 200.")
    public void updateUser_withValidData_returns200() {
        log.info("TEST [USER-UPDATE] PUT /user/{}", TestData.USERNAME);

        Response response = userApi.updateUser(
                TestData.USERNAME,
                buildTestUser(TestData.USERNAME, TestData.USER_UPDATED_FIRST_NAME, TestData.USER_UPDATED_EMAIL));

        assertThat(response.getStatusCode())
                .as("Update user should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        log.info("PASS [USER-UPDATE] User updated — username={}", TestData.USERNAME);
    }

    /**
     * Verifies that a subsequent {@code GET /user/{username}} after a PUT reflects
     * the new first name and email, confirming server-side persistence.
     */
    @Test(
        description = "GET /user/{username} — After update, persisted values match the PUT request body",
        priority = 5,
        dependsOnMethods = "updateUser_withValidData_returns200"
    )
    @Story("Update User")
    @Description("Reads the user after the update to confirm server-side persistence of the new values.")
    public void getUserByUsername_afterUpdate_returnsUpdatedData() {
        log.info("TEST [USER-READ-AFTER-UPDATE] GET /user/{}", TestData.USERNAME);

        Response response = userApi.getUserByUsername(TestData.USERNAME);

        assertThat(response.getStatusCode())
                .as("GET after update should return 200")
                .isEqualTo(HttpStatus.SC_OK);
        assertThat(response.jsonPath().getString("firstName"))
                .as("First name should reflect the PUT update")
                .isEqualTo(TestData.USER_UPDATED_FIRST_NAME);
        assertThat(response.jsonPath().getString("email"))
                .as("Email should reflect the PUT update")
                .isEqualTo(TestData.USER_UPDATED_EMAIL);

        log.info("PASS [USER-READ-AFTER-UPDATE] Updated values confirmed");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // LOGIN / LOGOUT (independent of CRUD chain)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /user/login?username=...&password=...} returns
     * HTTP 200 with a non-blank response body (session token string) and the
     * standard rate-limit headers.
     */
    @Test(
        description = "GET /user/login — Valid credentials return 200 with session token",
        priority = 1
    )
    @Story("User Login")
    @Description("Logs in with valid credentials. Validates 200, non-blank body, and X-Rate-Limit header.")
    public void loginUser_withValidCredentials_returns200() {
        log.info("TEST [USER-LOGIN] GET /user/login — username={}", TestData.USERNAME);

        Response response = userApi.loginUser(TestData.USERNAME, TestData.USER_PASSWORD);

        assertThat(response.getStatusCode())
                .as("Login should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        assertThat(response.getBody().asString())
                .as("Login body should contain a session token")
                .isNotBlank();

        response.then()
                .header("X-Rate-Limit", notNullValue());

        log.info("PASS [USER-LOGIN] Login returned session token");
    }

    /**
     * Verifies that {@code GET /user/logout} returns HTTP 200.
     */
    @Test(
        description = "GET /user/logout — Logout returns 200",
        priority = 1
    )
    @Story("User Logout")
    @Description("Logs out from the current session. Validates 200.")
    public void logoutUser_returns200() {
        log.info("TEST [USER-LOGOUT] GET /user/logout");

        Response response = userApi.logoutUser();

        assertThat(response.getStatusCode())
                .as("Logout should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        log.info("PASS [USER-LOGOUT] Logout returned 200");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // BULK CREATE (independent of main CRUD chain)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code POST /user/createWithArray} with a list of users
     * returns HTTP 200.
     */
    @Test(
        description = "POST /user/createWithArray — Bulk-create users from array returns 200",
        priority = 1
    )
    @Story("Create User — Bulk")
    @Description("Bulk-creates users from a JSON array. Validates 200.")
    public void createUsersWithArray_returns200() {
        log.info("TEST [USER-BULK-ARRAY] POST /user/createWithArray");

        User bulkUser = buildTestUser(
                TestData.USERNAME_ARRAY_USER1, TestData.USER_FIRST_NAME, TestData.USER_EMAIL);

        Response response = userApi.createUsersWithArray(Collections.singletonList(bulkUser));

        assertThat(response.getStatusCode())
                .as("createWithArray should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        log.info("PASS [USER-BULK-ARRAY] Bulk array create returned 200");
    }

    /**
     * Verifies that {@code POST /user/createWithList} with a list of users
     * returns HTTP 200.
     */
    @Test(
        description = "POST /user/createWithList — Bulk-create users from list returns 200",
        priority = 1
    )
    @Story("Create User — Bulk")
    @Description("Bulk-creates users from a JSON list. Validates 200.")
    public void createUsersWithList_returns200() {
        log.info("TEST [USER-BULK-LIST] POST /user/createWithList");

        User bulkUser = buildTestUser(
                TestData.USERNAME_LIST_USER1, TestData.USER_FIRST_NAME, TestData.USER_EMAIL);

        Response response = userApi.createUsersWithList(Arrays.asList(bulkUser));

        assertThat(response.getStatusCode())
                .as("createWithList should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        log.info("PASS [USER-BULK-LIST] Bulk list create returned 200");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code DELETE /user/{username}} for an existing user returns
     * HTTP 200.
     */
    @Test(
        description = "DELETE /user/{username} — Delete existing user returns 200",
        priority = 6,
        dependsOnMethods = "getUserByUsername_afterUpdate_returnsUpdatedData"
    )
    @Story("Delete User")
    @Description("Deletes the user created in the lifecycle chain. Verifies 200.")
    public void deleteUser_withExistingUser_returns200() {
        log.info("TEST [USER-DELETE] DELETE /user/{}", TestData.USERNAME);

        Response response = userApi.deleteUser(TestData.USERNAME);

        assertThat(response.getStatusCode())
                .as("Delete user should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        log.info("PASS [USER-DELETE] User deleted — username={}", TestData.USERNAME);
    }

    /**
     * Verifies that after a successful deletion a subsequent
     * {@code GET /user/{username}} returns HTTP 404, confirming the account
     * has been permanently removed.
     */
    @Test(
        description = "GET /user/{username} — After deletion, user no longer exists (404)",
        priority = 7,
        dependsOnMethods = "deleteUser_withExistingUser_returns200"
    )
    @Story("Delete User")
    @Description("Reads the user after deletion to confirm the server returns 404 Not Found.")
    public void getUserByUsername_afterDeletion_returns404() {
        log.info("TEST [USER-DELETE-VERIFY] GET /user/{} — expect 404", TestData.USERNAME);

        Response response = userApi.getUserByUsername(TestData.USERNAME);

        assertThat(response.getStatusCode())
                .as("User should be gone after deletion")
                .isEqualTo(HttpStatus.SC_NOT_FOUND);

        log.info("PASS [USER-DELETE-VERIFY] User confirmed deleted (404)");
    }
}
