package com.enuygun.qa.api;

import com.enuygun.qa.constants.Endpoints;
import com.enuygun.qa.models.Order;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

/**
 * API object for all Petstore {@code /store} endpoint operations.
 *
 * <p>Covers the four store endpoints defined in the Petstore specification:
 * <ul>
 *   <li>{@code GET  /store/inventory}        — returns pet counts by status</li>
 *   <li>{@code POST /store/order}             — places a new order</li>
 *   <li>{@code GET  /store/order/{orderId}}   — retrieves an order by ID</li>
 *   <li>{@code DELETE /store/order/{orderId}} — deletes an order by ID</li>
 * </ul>
 *
 * <p>All methods follow the API Object Pattern: test classes call typed methods
 * here instead of constructing raw REST Assured requests. Each method is annotated
 * with {@link Step} for human-readable Allure step names.
 */
public class StoreApi extends BaseApi {

    private static final Logger log = LogManager.getLogger(StoreApi.class);

    // ─────────────────────────────────────────────────────────────────────────
    // Standard operations
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Retrieves the current pet inventory grouped by status via
     * {@code GET /store/inventory}.
     *
     * <p>The response body is a plain JSON object whose keys are status labels
     * (e.g. {@code "available"}, {@code "pending"}) and whose values are counts.
     *
     * @return the raw REST-Assured {@link Response}; status 200 on success
     */
    @Step("GET /store/inventory — Retrieve pet inventory counts")
    public Response getInventory() {
        log.info("→ GET {}", Endpoints.STORE_INVENTORY);
        Response response = given()
                .spec(requestSpec)
                .when()
                .get(Endpoints.STORE_INVENTORY)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {} | keys={}", response.getStatusCode(), response.jsonPath().getMap("$").keySet());
        return response;
    }

    /**
     * Places a new order for a pet via {@code POST /store/order}.
     *
     * @param order the {@link Order} payload; must include at minimum {@code petId}
     *              and {@code quantity}
     * @return the raw REST-Assured {@link Response}; status 200 with the persisted
     *         {@link Order} (including server-assigned ID) when successful
     */
    @Step("POST /store/order — Place order for petId={order.petId}")
    public Response placeOrder(Order order) {
        log.info("→ POST {} | petId={}, quantity={}", Endpoints.STORE_ORDER, order.getPetId(), order.getQuantity());
        Response response = given()
                .spec(requestSpec)
                .body(order)
                .when()
                .post(Endpoints.STORE_ORDER)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {} | orderId={}", response.getStatusCode(), response.jsonPath().getLong("id"));
        return response;
    }

    /**
     * Retrieves an order by its numeric ID via {@code GET /store/order/{orderId}}.
     *
     * @param orderId the unique identifier of the order to retrieve
     * @return the raw REST-Assured {@link Response}; status 200 when found,
     *         404 when the ID does not exist, 400 for an invalid ID format
     */
    @Step("GET /store/order/{orderId} — Get order by ID: {orderId}")
    public Response getOrderById(long orderId) {
        log.info("→ GET {} | orderId={}", Endpoints.STORE_ORDER_BY_ID, orderId);
        Response response = given()
                .spec(requestSpec)
                .pathParam("orderId", orderId)
                .when()
                .get(Endpoints.STORE_ORDER_BY_ID)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {} | status={}", response.getStatusCode(), response.jsonPath().getString("status"));
        return response;
    }

    /**
     * Permanently deletes an order via {@code DELETE /store/order/{orderId}}.
     *
     * @param orderId the unique identifier of the order to delete
     * @return the raw REST-Assured {@link Response}; status 200 when successful,
     *         400 for an invalid ID, 404 when not found
     */
    @Step("DELETE /store/order/{orderId} — Delete order: {orderId}")
    public Response deleteOrder(long orderId) {
        log.info("→ DELETE {} | orderId={}", Endpoints.STORE_ORDER_BY_ID, orderId);
        Response response = given()
                .spec(requestSpec)
                .pathParam("orderId", orderId)
                .when()
                .delete(Endpoints.STORE_ORDER_BY_ID)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {}", response.getStatusCode());
        return response;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Raw / escape-hatch methods for negative test scenarios
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sends {@code POST /store/order} with a pre-serialised string body.
     *
     * <p>Used by negative tests that need to submit malformed JSON or payloads
     * with missing required fields that cannot be expressed via the typed
     * {@link Order} model.
     *
     * @param rawBody the raw request body string (may be invalid JSON)
     * @return the raw REST-Assured {@link Response}
     */
    @Step("POST /store/order (raw body)")
    public Response placeOrderRaw(String rawBody) {
        log.info("→ POST {} (raw body)", Endpoints.STORE_ORDER);
        return given().spec(requestSpec)
                .body(rawBody)
                .when()
                .post(Endpoints.STORE_ORDER)
                .then().log().ifValidationFails().extract().response();
    }

    /**
     * Sends {@code GET /store/order{rawPath}} with the path segment appended verbatim.
     *
     * <p>Used by negative tests that need to send non-numeric or otherwise invalid
     * order identifiers (e.g. {@code /abc}) that cannot be expressed as a typed
     * {@code long} parameter.
     *
     * @param rawPath the suffix appended directly to {@code /store/order}
     *                (must start with {@code /})
     * @return the raw REST-Assured {@link Response}
     */
    @Step("GET /store/order{rawPath} (raw path)")
    public Response getOrderByRawPath(String rawPath) {
        log.info("→ GET /store/order{} (raw)", rawPath);
        return given().spec(requestSpec)
                .when()
                .get(Endpoints.STORE_ORDER + rawPath)
                .then().log().ifValidationFails().extract().response();
    }
}
