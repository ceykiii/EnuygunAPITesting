package com.enuygun.qa.tests;

import com.enuygun.qa.api.StoreApi;
import com.enuygun.qa.base.BaseTest;
import com.enuygun.qa.constants.HttpStatus;
import com.enuygun.qa.constants.SchemaFiles;
import com.enuygun.qa.constants.TestData;
import com.enuygun.qa.models.Order;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Positive test scenarios for the Petstore Store endpoints.
 *
 * <p>Tests execute in a dependency chain enforced by TestNG's
 * {@code dependsOnMethods}: if an earlier step fails the remaining steps
 * are skipped rather than failing with misleading errors.
 *
 * <p>Lifecycle order:
 * <ol>
 *   <li>{@link #getInventory_returns200WithCountMap}   — GET  /store/inventory</li>
 *   <li>{@link #placeOrder_withValidData_returns200}   — POST /store/order</li>
 *   <li>{@link #getOrderById_withExistingId_returns200} — GET  /store/order/{orderId}</li>
 *   <li>{@link #deleteOrder_withExistingId_returns200}  — DELETE /store/order/{orderId}</li>
 *   <li>{@link #getOrderById_afterDeletion_returns404}  — GET  /store/order/{orderId} (confirm removal)</li>
 * </ol>
 *
 * <p>The placed order's server-assigned ID is captured in {@link #placedOrderId}
 * and shared across the chain, because the Petstore may not honour the {@code id}
 * field in the POST body.
 */
@Epic("Petstore API")
@Feature("Store CRUD — Positive Scenarios")
public class StorePositiveTests extends BaseTest {

    private static final Logger log = LogManager.getLogger(StorePositiveTests.class);

    private final StoreApi storeApi = new StoreApi();

    /** Server-assigned order ID captured after {@code POST /store/order}. */
    private long placedOrderId;

    // ─────────────────────────────────────────────────────────────────────────
    // INVENTORY
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /store/inventory} returns HTTP 200 and a
     * non-empty JSON object that conforms to the inventory schema, with every
     * value being an integer count.
     */
    @Test(
        description = "GET /store/inventory — Returns 200 with valid inventory map",
        priority = 1
    )
    @Story("Store Inventory")
    @Description("Retrieves the pet inventory. Validates 200, schema, and that at least one status key is present.")
    public void getInventory_returns200WithCountMap() {
        log.info("TEST [STORE-INV-1] GET /store/inventory");

        Response response = storeApi.getInventory();

        assertThat(response.getStatusCode())
                .as("GET /store/inventory should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.INVENTORY))
                .body("$", not(anEmptyMap()));

        log.info("PASS [STORE-INV-1] Inventory returned valid map");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CREATE ORDER
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code POST /store/order} with a valid payload returns
     * HTTP 200 and echoes back the core order fields.
     *
     * <p>The server-assigned {@code id} is stored in {@link #placedOrderId}
     * for use by subsequent tests in the chain.
     */
    @Test(
        description = "POST /store/order — Place a valid order returns 200 with order body",
        priority = 2
    )
    @Story("Place Order")
    @Description("Places a valid order. Validates 200, schema, and that key order fields are returned.")
    public void placeOrder_withValidData_returns200() {
        log.info("TEST [STORE-ORDER-1] POST /store/order — petId={}", TestData.ORDER_PET_ID);

        Order order = new Order();
        order.setId((long) TestData.ORDER_ID);
        order.setPetId(TestData.ORDER_PET_ID);
        order.setQuantity(TestData.ORDER_QUANTITY);
        order.setShipDate(TestData.ORDER_SHIP_DATE);
        order.setStatus(TestData.ORDER_STATUS_PLACED);
        order.setComplete(TestData.ORDER_COMPLETE);

        Response response = storeApi.placeOrder(order);

        assertThat(response.getStatusCode())
                .as("Place order should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.ORDER))
                .body("petId",    equalTo((int) TestData.ORDER_PET_ID))
                .body("quantity", equalTo(TestData.ORDER_QUANTITY))
                .body("status",   equalTo(TestData.ORDER_STATUS_PLACED));

        placedOrderId = response.jsonPath().getLong("id");
        log.info("PASS [STORE-ORDER-1] Order placed — orderId={}", placedOrderId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ ORDER
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /store/order/{orderId}} for the previously placed
     * order returns HTTP 200 with the correct fields.
     */
    @Test(
        description = "GET /store/order/{orderId} — Retrieve existing order returns 200 with correct data",
        priority = 3,
        dependsOnMethods = "placeOrder_withValidData_returns200"
    )
    @Story("Read Order")
    @Description("Retrieves the placed order by its server-assigned ID. Validates 200, schema, and fields.")
    public void getOrderById_withExistingId_returns200() {
        log.info("TEST [STORE-ORDER-2] GET /store/order/{}", placedOrderId);

        Response response = storeApi.getOrderById(placedOrderId);

        assertThat(response.getStatusCode())
                .as("GET order should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.ORDER))
                .body("id",     equalTo((int) placedOrderId))
                .body("status", equalTo(TestData.ORDER_STATUS_PLACED));

        log.info("PASS [STORE-ORDER-2] Order retrieved — orderId={}", placedOrderId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE ORDER
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code DELETE /store/order/{orderId}} for an existing order
     * returns HTTP 200.
     */
    @Test(
        description = "DELETE /store/order/{orderId} — Delete existing order returns 200",
        priority = 4,
        dependsOnMethods = "getOrderById_withExistingId_returns200"
    )
    @Story("Delete Order")
    @Description("Deletes the placed order. Validates 200.")
    public void deleteOrder_withExistingId_returns200() {
        log.info("TEST [STORE-ORDER-3] DELETE /store/order/{}", placedOrderId);

        Response response = storeApi.deleteOrder(placedOrderId);

        assertThat(response.getStatusCode())
                .as("Delete order should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        log.info("PASS [STORE-ORDER-3] Order deleted — orderId={}", placedOrderId);
    }

    /**
     * Verifies that after a successful deletion a subsequent
     * {@code GET /store/order/{orderId}} returns HTTP 404, confirming the
     * resource has been permanently removed.
     */
    @Test(
        description = "GET /store/order/{orderId} — After deletion, order no longer exists (404)",
        priority = 5,
        dependsOnMethods = "deleteOrder_withExistingId_returns200"
    )
    @Story("Delete Order")
    @Description("Reads the order after deletion to confirm the server returns 404 Not Found.")
    public void getOrderById_afterDeletion_returns404() {
        log.info("TEST [STORE-ORDER-4] GET /store/order/{} — expect 404", placedOrderId);

        Response response = storeApi.getOrderById(placedOrderId);

        assertThat(response.getStatusCode())
                .as("Order should be gone after deletion")
                .isEqualTo(HttpStatus.SC_NOT_FOUND);

        log.info("PASS [STORE-ORDER-4] Order confirmed deleted (404)");
    }
}
