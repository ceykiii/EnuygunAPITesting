package com.enuygun.qa.tests;

import com.enuygun.qa.api.StoreApi;
import com.enuygun.qa.base.BaseTest;
import com.enuygun.qa.constants.HttpStatus;
import com.enuygun.qa.constants.TestData;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Negative test scenarios for the Petstore Store endpoints.
 *
 * <p>Verifies that the API handles non-existent IDs, invalid path segments, and
 * malformed payloads gracefully and returns appropriate HTTP error codes.
 *
 * <p>{@link TestData#NEG_ORDER_ID} is a unique constant used exclusively here to
 * avoid cross-test pollution with the Store positive test chain.
 */
@Epic("Petstore API")
@Feature("Store CRUD — Negative Scenarios")
public class StoreNegativeTests extends BaseTest {

    private static final Logger log = LogManager.getLogger(StoreNegativeTests.class);

    private final StoreApi storeApi = new StoreApi();

    // ─────────────────────────────────────────────────────────────────────────
    // GET /store/order/{orderId} — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /store/order/{orderId}} for a valid-format but
     * non-existent ID returns HTTP 404.
     */
    @Test(description = "GET /store/order/{orderId} — Non-existent ID returns 404")
    @Story("Read Order — Error Cases")
    @Description("Requests an order with a valid-format but non-existent ID. Expects 404.")
    public void getOrderById_withNonExistentId_returns404() {
        log.info("TEST [STORE-NEG-1] GET /store/order/{} — expect 404", TestData.NEG_ORDER_ID);

        Response response = storeApi.getOrderById(TestData.NEG_ORDER_ID);

        assertThat(response.getStatusCode())
                .as("Non-existent order should return 404")
                .isEqualTo(HttpStatus.SC_NOT_FOUND);

        log.info("PASS [STORE-NEG-1] 404 confirmed for non-existent orderId={}", TestData.NEG_ORDER_ID);
    }

    /**
     * Verifies that {@code GET /store/order/{orderId}} with a non-numeric path
     * segment returns a 4xx client error.
     *
     * <p>The spec specifies 400, but the live server may return 404.
     */
    @Test(description = "GET /store/order/{orderId} — Non-numeric ID returns 4xx (spec: 400, API may return 404)")
    @Story("Read Order — Error Cases")
    @Description("Sends a non-numeric path segment as the order ID. Expects a 4xx error response.")
    public void getOrderById_withNonNumericId_returns4xx() {
        log.info("TEST [STORE-NEG-2] GET /store/order{} — expect 4xx", TestData.NEG_INVALID_PATH_ALPHA_ORDER);

        Response response = storeApi.getOrderByRawPath(TestData.NEG_INVALID_PATH_ALPHA_ORDER);

        assertThat(response.getStatusCode())
                .as("Non-numeric order ID should return 4xx")
                .isIn(HttpStatus.SC_BAD_REQUEST, HttpStatus.SC_NOT_FOUND);

        log.info("PASS [STORE-NEG-2] 4xx received — status={}", response.getStatusCode());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE /store/order/{orderId} — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that attempting to delete an order whose ID was never created
     * returns HTTP 404 Not Found.
     */
    @Test(description = "DELETE /store/order/{orderId} — Non-existent order ID returns 404")
    @Story("Delete Order — Error Cases")
    @Description("Attempts to delete an order that was never placed. Expects 404.")
    public void deleteOrder_withNonExistentId_returns404() {
        log.info("TEST [STORE-NEG-3] DELETE /store/order/{} — expect 404", TestData.NEG_ORDER_ID);

        Response response = storeApi.deleteOrder(TestData.NEG_ORDER_ID);

        assertThat(response.getStatusCode())
                .as("Delete of non-existent order should return 404")
                .isEqualTo(HttpStatus.SC_NOT_FOUND);

        log.info("PASS [STORE-NEG-3] 404 for non-existent order deletion");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /store/order — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that a syntactically invalid JSON string supplied as the
     * {@code POST /store/order} body results in a server-side error (400, 415, or 500).
     */
    @Test(description = "POST /store/order — Malformed JSON body returns 400 / 415 / 500")
    @Story("Place Order — Error Cases")
    @Description("Sends an invalid JSON string as the request body. Expects a server-side error response.")
    public void placeOrder_withMalformedJson_returnsError() {
        log.info("TEST [STORE-NEG-4] POST /store/order — malformed JSON");

        Response response = storeApi.placeOrderRaw(TestData.BODY_MALFORMED_JSON);

        assertThat(response.getStatusCode())
                .as("Malformed JSON for order should return error status")
                .isIn(HttpStatus.SC_BAD_REQUEST,
                      HttpStatus.SC_UNSUPPORTED_MEDIA_TYPE,
                      HttpStatus.SC_INTERNAL_SERVER_ERROR);

        log.info("PASS [STORE-NEG-4] Malformed order JSON returned error — status={}", response.getStatusCode());
    }
}
