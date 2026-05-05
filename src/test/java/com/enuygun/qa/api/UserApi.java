package com.enuygun.qa.api;

import com.enuygun.qa.constants.Endpoints;
import com.enuygun.qa.models.User;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

import static io.restassured.RestAssured.given;

/**
 * API object for all Petstore {@code /user} endpoint operations.
 *
 * <p>Covers all eight user endpoints defined in the Petstore specification:
 * <ul>
 *   <li>{@code POST /user}                    — create a single user</li>
 *   <li>{@code POST /user/createWithArray}     — bulk-create users from an array</li>
 *   <li>{@code POST /user/createWithList}      — bulk-create users from a list</li>
 *   <li>{@code GET  /user/login}               — log into the system</li>
 *   <li>{@code GET  /user/logout}              — log out of the current session</li>
 *   <li>{@code GET  /user/{username}}          — get user by username</li>
 *   <li>{@code PUT  /user/{username}}          — update user by username</li>
 *   <li>{@code DELETE /user/{username}}        — delete user by username</li>
 * </ul>
 *
 * <p>All methods follow the API Object Pattern: test classes call typed methods
 * here instead of constructing raw REST Assured requests. Each method is annotated
 * with {@link Step} for human-readable Allure step names.
 */
public class UserApi extends BaseApi {

    private static final Logger log = LogManager.getLogger(UserApi.class);

    // ─────────────────────────────────────────────────────────────────────────
    // Standard operations
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Creates a new user account via {@code POST /user}.
     *
     * <p>The Petstore implementation does not validate credentials at creation
     * time; it returns 200 with a generic {@code ApiResponse} body on success.
     *
     * @param user the {@link User} payload to create
     * @return the raw REST-Assured {@link Response}; status 200 on success
     */
    @Step("POST /user — Create user: {user.username}")
    public Response createUser(User user) {
        log.info("→ POST {} | username={}", Endpoints.USERS, user.getUsername());
        Response response = given()
                .spec(requestSpec)
                .body(user)
                .when()
                .post(Endpoints.USERS)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {}", response.getStatusCode());
        return response;
    }

    /**
     * Bulk-creates users from a JSON array via {@code POST /user/createWithArray}.
     *
     * @param users the list of {@link User} objects to create
     * @return the raw REST-Assured {@link Response}; status 200 on success
     */
    @Step("POST /user/createWithArray — Bulk create users")
    public Response createUsersWithArray(List<User> users) {
        log.info("→ POST {} | count={}", Endpoints.USER_CREATE_WITH_ARRAY, users.size());
        Response response = given()
                .spec(requestSpec)
                .body(users)
                .when()
                .post(Endpoints.USER_CREATE_WITH_ARRAY)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {}", response.getStatusCode());
        return response;
    }

    /**
     * Bulk-creates users from a JSON list via {@code POST /user/createWithList}.
     *
     * @param users the list of {@link User} objects to create
     * @return the raw REST-Assured {@link Response}; status 200 on success
     */
    @Step("POST /user/createWithList — Bulk create users")
    public Response createUsersWithList(List<User> users) {
        log.info("→ POST {} | count={}", Endpoints.USER_CREATE_WITH_LIST, users.size());
        Response response = given()
                .spec(requestSpec)
                .body(users)
                .when()
                .post(Endpoints.USER_CREATE_WITH_LIST)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {}", response.getStatusCode());
        return response;
    }

    /**
     * Logs a user into the system via
     * {@code GET /user/login?username={username}&password={password}}.
     *
     * <p>On success the Petstore returns status 200 with a plain-text session
     * token in the body and rate-limit metadata in response headers.
     *
     * @param username the account username
     * @param password the account password
     * @return the raw REST-Assured {@link Response}
     */
    @Step("GET /user/login — Login as {username}")
    public Response loginUser(String username, String password) {
        log.info("→ GET {} | username={}", Endpoints.USER_LOGIN, username);
        Response response = given()
                .spec(requestSpec)
                .queryParam("username", username)
                .queryParam("password", password)
                .when()
                .get(Endpoints.USER_LOGIN)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {}", response.getStatusCode());
        return response;
    }

    /**
     * Logs the current user out of the active session via
     * {@code GET /user/logout}.
     *
     * @return the raw REST-Assured {@link Response}; status 200 on success
     */
    @Step("GET /user/logout — Log out current session")
    public Response logoutUser() {
        log.info("→ GET {}", Endpoints.USER_LOGOUT);
        Response response = given()
                .spec(requestSpec)
                .when()
                .get(Endpoints.USER_LOGOUT)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {}", response.getStatusCode());
        return response;
    }

    /**
     * Retrieves a user by their username via {@code GET /user/{username}}.
     *
     * @param username the unique username to look up
     * @return the raw REST-Assured {@link Response}; status 200 when found,
     *         404 when no such user exists
     */
    @Step("GET /user/{username} — Get user by username: {username}")
    public Response getUserByUsername(String username) {
        log.info("→ GET {} | username={}", Endpoints.USER_BY_USERNAME, username);
        Response response = given()
                .spec(requestSpec)
                .pathParam("username", username)
                .when()
                .get(Endpoints.USER_BY_USERNAME)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {} | email={}", response.getStatusCode(), response.jsonPath().getString("email"));
        return response;
    }

    /**
     * Performs a full replacement of an existing user via
     * {@code PUT /user/{username}}.
     *
     * @param username the username of the account to update
     * @param user     the updated {@link User} payload
     * @return the raw REST-Assured {@link Response}; status 200 on success,
     *         404 when the username does not exist
     */
    @Step("PUT /user/{username} — Update user: {username}")
    public Response updateUser(String username, User user) {
        log.info("→ PUT {} | username={}", Endpoints.USER_BY_USERNAME, username);
        Response response = given()
                .spec(requestSpec)
                .pathParam("username", username)
                .body(user)
                .when()
                .put(Endpoints.USER_BY_USERNAME)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {}", response.getStatusCode());
        return response;
    }

    /**
     * Permanently deletes a user account via {@code DELETE /user/{username}}.
     *
     * @param username the unique username of the account to delete
     * @return the raw REST-Assured {@link Response}; status 200 when successful,
     *         404 when the username does not exist
     */
    @Step("DELETE /user/{username} — Delete user: {username}")
    public Response deleteUser(String username) {
        log.info("→ DELETE {} | username={}", Endpoints.USER_BY_USERNAME, username);
        Response response = given()
                .spec(requestSpec)
                .pathParam("username", username)
                .when()
                .delete(Endpoints.USER_BY_USERNAME)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {}", response.getStatusCode());
        return response;
    }
}
