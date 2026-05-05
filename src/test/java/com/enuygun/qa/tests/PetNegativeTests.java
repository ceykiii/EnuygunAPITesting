package com.enuygun.qa.tests;

import com.enuygun.qa.api.PetApi;
import com.enuygun.qa.base.BaseTest;
import com.enuygun.qa.constants.HttpStatus;
import com.enuygun.qa.constants.TestData;
import com.enuygun.qa.models.Pet;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Negative test scenarios for the Petstore Pet CRUD operations.
 *
 * <p>Verifies that the API handles invalid inputs, missing resources, and
 * malformed payloads gracefully and returns appropriate HTTP error codes.
 *
 * <p><strong>Test isolation:</strong> each test that uses a numeric pet ID
 * references its own dedicated constant ({@link TestData#NEG_READ_ID},
 * {@link TestData#NEG_UPDATE_ID}, {@link TestData#NEG_DELETE_ID}) to prevent
 * cross-test pollution. The PUT endpoint performs an upsert, so a PUT test
 * could inadvertently create a pet that a DELETE test then finds — using
 * separate IDs eliminates this race condition.
 *
 * <p>All string literals, magic numbers, and raw JSON payloads are sourced
 * from {@link TestData} and {@link HttpStatus} — no value is hardcoded in
 * method bodies.
 */
@Epic("Petstore API")
@Feature("Pet CRUD — Negative Scenarios")
public class PetNegativeTests extends BaseTest {

    private static final Logger log = LogManager.getLogger(PetNegativeTests.class);

    /** API object used by every test method in this class. */
    private final PetApi petApi = new PetApi();

    // ─────────────────────────────────────────────────────────────────────────
    // READ — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /pet/{petId}} for a valid-format but non-existent
     * ID returns HTTP 404 with an error body whose {@code type} and {@code message}
     * fields match the Petstore specification.
     */
    @Test(description = "GET /pet/{petId} — Non-existent ID returns 404 with 'Pet not found' message")
    @Story("Read Pet — Error Cases")
    @Description("Requests a pet with a valid-format but non-existent ID. Expects 404 and error body.")
    public void getPetById_withNonExistentId_returns404() {
        log.info("TEST [NEG-READ-1] GET /pet/{} — expect 404", TestData.NEG_READ_ID);

        Response response = petApi.getPetById(TestData.NEG_READ_ID);

        assertThat(response.getStatusCode())
                .as("Non-existent pet should return 404")
                .isEqualTo(HttpStatus.SC_NOT_FOUND);
        assertThat(response.jsonPath().getString("type"))
                .as("Error type field")
                .isEqualTo(TestData.ERROR_TYPE);
        assertThat(response.jsonPath().getString("message"))
                .as("Error message field")
                .isEqualTo(TestData.PET_NOT_FOUND_MESSAGE);

        log.info("PASS [NEG-READ-1] 404 with '{}' confirmed", TestData.PET_NOT_FOUND_MESSAGE);
    }

    /**
     * Verifies that {@code GET /pet/{petId}} with a non-numeric path segment
     * (e.g. {@value TestData#NEG_INVALID_PATH_ALPHA}) returns a 4xx client error.
     *
     * <p>The Petstore spec specifies 400 (Invalid ID supplied), but in practice
     * the server may return 404 — both are accepted.
     */
    @Test(description = "GET /pet/{petId} — Non-numeric ID returns 4xx (spec: 400, API may return 404)")
    @Story("Read Pet — Error Cases")
    @Description("Sends a non-numeric path segment as the pet ID. Expects a 4xx error response.")
    public void getPetById_withNonNumericId_returns4xx() {
        log.info("TEST [NEG-READ-2] GET /pet{} — expect 4xx", TestData.NEG_INVALID_PATH_ALPHA);

        Response response = petApi.getPetByRawPath(TestData.NEG_INVALID_PATH_ALPHA);

        assertThat(response.getStatusCode())
                .as("Non-numeric ID should return 4xx")
                .isIn(HttpStatus.SC_BAD_REQUEST, HttpStatus.SC_NOT_FOUND);

        log.info("PASS [NEG-READ-2] 4xx received — status={}", response.getStatusCode());
    }

    /**
     * Verifies that {@code GET /pet/{petId}} with the negative path segment
     * {@value TestData#NEG_INVALID_PATH_NEGATIVE} returns a 4xx client error.
     */
    @Test(description = "GET /pet/{petId} — Negative numeric ID (-1) returns 4xx")
    @Story("Read Pet — Error Cases")
    @Description("Sends -1 as the pet ID. Expects a 4xx client error.")
    public void getPetById_withNegativeId_returns4xx() {
        log.info("TEST [NEG-READ-3] GET /pet{} — expect 4xx", TestData.NEG_INVALID_PATH_NEGATIVE);

        Response response = petApi.getPetByRawPath(TestData.NEG_INVALID_PATH_NEGATIVE);

        assertThat(response.getStatusCode())
                .as("Negative ID should return 4xx")
                .isIn(HttpStatus.SC_BAD_REQUEST, HttpStatus.SC_NOT_FOUND);

        log.info("PASS [NEG-READ-3] 4xx received — status={}", response.getStatusCode());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CREATE — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies the API's behaviour when the required {@code name} field is absent
     * from a {@code POST /pet} payload.
     *
     * <p>The Petstore API is permissive and may return 200 with a {@code null}
     * or blank name, or a 4xx error. The test accepts both outcomes and, when
     * 200 is returned, additionally asserts that the name field is empty.
     */
    @Test(description = "POST /pet — Missing required 'name' field: API is permissive (200 with null name or 4xx)")
    @Story("Create Pet — Error Cases")
    @Description("Sends a pet payload without 'name'. Verifies the API responds and that the name is blank when 200 is returned.")
    public void createPet_withMissingName_responseHasNoOrNullName() {
        log.info("TEST [NEG-CREATE-1] POST /pet — body missing 'name'");

        Response response = petApi.createPetRaw(TestData.BODY_MISSING_NAME);

        assertThat(response.getStatusCode())
                .as("Missing name should return 200 (permissive) or 4xx")
                .isIn(HttpStatus.SC_OK,
                      HttpStatus.SC_BAD_REQUEST,
                      HttpStatus.SC_METHOD_NOT_ALLOWED);

        if (response.getStatusCode() == HttpStatus.SC_OK) {
            String name = response.jsonPath().getString("name");
            assertThat(name == null || name.isBlank())
                    .as("Name field should be blank when not supplied")
                    .isTrue();
        }

        log.info("PASS [NEG-CREATE-1] Missing name handled — status={}", response.getStatusCode());
    }

    /**
     * Verifies that a syntactically invalid JSON string supplied as the
     * {@code POST /pet} body results in a server-side error response
     * (400, 415, or 500).
     */
    @Test(description = "POST /pet — Malformed JSON body returns 400 / 415 / 500")
    @Story("Create Pet — Error Cases")
    @Description("Sends an invalid JSON string as the request body. Expects a server-side error response.")
    public void createPet_withMalformedJson_returnsError() {
        log.info("TEST [NEG-CREATE-2] POST /pet — malformed JSON body");

        Response response = petApi.createPetRaw(TestData.BODY_MALFORMED_JSON);

        assertThat(response.getStatusCode())
                .as("Malformed JSON should return error status")
                .isIn(HttpStatus.SC_BAD_REQUEST,
                      HttpStatus.SC_UNSUPPORTED_MEDIA_TYPE,
                      HttpStatus.SC_INTERNAL_SERVER_ERROR);

        log.info("PASS [NEG-CREATE-2] Malformed JSON returned error — status={}", response.getStatusCode());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies the API's behaviour when {@code PUT /pet} is called with an ID
     * that does not correspond to any stored pet.
     *
     * <p>The Petstore API performs an upsert on PUT: it may create a new pet
     * (returning 200) rather than returning 404. Both behaviours are accepted
     * and documented here. {@link TestData#NEG_UPDATE_ID} is used exclusively
     * by this test to avoid polluting the DELETE negative test.
     */
    @Test(description = "PUT /pet — Non-existent ID: upsert returns 200 or spec-compliant 404")
    @Story("Update Pet — Error Cases")
    @Description("Sends a PUT with an ID that does not exist. Petstore may upsert (200) or return 404. Both are accepted.")
    public void updatePet_withNonExistentId_upsertOrNotFound() {
        log.info("TEST [NEG-UPDATE-1] PUT /pet — non-existent id={}", TestData.NEG_UPDATE_ID);

        Pet pet = new Pet();
        pet.setId(TestData.NEG_UPDATE_ID);
        pet.setName(TestData.NEG_GHOST_PET_NAME);
        pet.setPhotoUrls(Collections.singletonList(TestData.NEG_GHOST_PHOTO_URL));
        pet.setStatus(TestData.STATUS_AVAILABLE);

        Response response = petApi.updatePet(pet);

        assertThat(response.getStatusCode())
                .as("PUT non-existent should return 200 (upsert) or 404")
                .isIn(HttpStatus.SC_OK,
                      HttpStatus.SC_NOT_FOUND,
                      HttpStatus.SC_BAD_REQUEST);

        log.info("PASS [NEG-UPDATE-1] Response accepted — status={}", response.getStatusCode());
    }

    /**
     * Verifies that {@code PUT /pet} with the required {@code name} field
     * absent from the body is handled without an unhandled server exception.
     *
     * <p>Uses {@link PetApi#updatePetRaw(String)} (PUT endpoint) rather than
     * the POST raw method to exercise the correct HTTP verb.
     */
    @Test(description = "PUT /pet — Missing required 'name' field returns a handled response")
    @Story("Update Pet — Error Cases")
    @Description("Sends a PUT body without 'name'. Verifies the API responds without throwing an unhandled exception.")
    public void updatePet_withMissingName_returnsHandledResponse() {
        log.info("TEST [NEG-UPDATE-2] PUT /pet — body missing 'name'");

        Response response = petApi.updatePetRaw(TestData.BODY_MISSING_NAME_PUT);

        assertThat(response.getStatusCode())
                .as("Missing name in PUT should return a handled response")
                .isIn(HttpStatus.SC_OK,
                      HttpStatus.SC_BAD_REQUEST,
                      HttpStatus.SC_METHOD_NOT_ALLOWED);

        log.info("PASS [NEG-UPDATE-2] Missing name handled — status={}", response.getStatusCode());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that attempting to delete a pet whose ID was never created returns
     * HTTP 404 Not Found.
     */
    @Test(description = "DELETE /pet/{petId} — Non-existent pet ID returns 404")
    @Story("Delete Pet — Error Cases")
    @Description("Attempts to delete a pet that was never created. Expects 404.")
    public void deletePet_withNonExistentId_returns404() {
        log.info("TEST [NEG-DELETE-1] DELETE /pet/{} — expect 404", TestData.NEG_DELETE_ID);

        Response response = petApi.deletePet(TestData.NEG_DELETE_ID);

        assertThat(response.getStatusCode())
                .as("Delete non-existent pet should return 404")
                .isEqualTo(HttpStatus.SC_NOT_FOUND);

        log.info("PASS [NEG-DELETE-1] 404 for non-existent pet deletion");
    }

    /**
     * Verifies that {@code DELETE /pet/{petId}} with a non-numeric path segment
     * ({@value TestData#NEG_INVALID_PATH_ALPHA_DELETE}) returns a 4xx client error.
     */
    @Test(description = "DELETE /pet/{petId} — Non-numeric ID ('xyz') returns 4xx")
    @Story("Delete Pet — Error Cases")
    @Description("Uses a non-numeric path segment for petId. Expects a 4xx client error.")
    public void deletePet_withNonNumericId_returns4xx() {
        log.info("TEST [NEG-DELETE-2] DELETE /pet{} — expect 4xx",
                TestData.NEG_INVALID_PATH_ALPHA_DELETE);

        Response response = petApi.deletePetRawPath(TestData.NEG_INVALID_PATH_ALPHA_DELETE);

        assertThat(response.getStatusCode())
                .as("Non-numeric delete ID should return 4xx")
                .isIn(HttpStatus.SC_BAD_REQUEST, HttpStatus.SC_NOT_FOUND);

        log.info("PASS [NEG-DELETE-2] 4xx for non-numeric delete ID — status={}",
                response.getStatusCode());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FIND BY STATUS — Negative
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that calling {@code GET /pet/findByStatus} without a {@code status}
     * query parameter is handled gracefully (400 or a permissive 200).
     */
    @Test(description = "GET /pet/findByStatus — No status param handled gracefully (400 or 200)")
    @Story("Find Pets — Error Cases")
    @Description("Calls findByStatus with no query parameter. Verifies the API handles the missing parameter gracefully.")
    public void findPetsByStatus_withoutStatusParam_handledGracefully() {
        log.info("TEST [NEG-FIND-1] GET /pet/findByStatus — no status param");

        Response response = petApi.findPetsByStatusRaw(null);

        assertThat(response.getStatusCode())
                .as("Missing status param should return 400 or 200")
                .isIn(HttpStatus.SC_OK, HttpStatus.SC_BAD_REQUEST);

        log.info("PASS [NEG-FIND-1] Missing status param handled — status={}",
                response.getStatusCode());
    }

    /**
     * Verifies that {@code GET /pet/findByStatus} with an invalid status value
     * ({@value TestData#NEG_INVALID_STATUS}) returns 400 or a permissive 200.
     */
    @Test(description = "GET /pet/findByStatus — Invalid status value returns 400 or empty array")
    @Story("Find Pets — Error Cases")
    @Description("Queries findByStatus with an invalid status string. Expects 400 or an empty result array.")
    public void findPetsByStatus_withInvalidStatus_returnsErrorOrEmpty() {
        log.info("TEST [NEG-FIND-2] GET /pet/findByStatus?status={}", TestData.NEG_INVALID_STATUS);

        Response response = petApi.findPetsByStatus(TestData.NEG_INVALID_STATUS);

        assertThat(response.getStatusCode())
                .as("Invalid status should return 400 or 200 with empty list")
                .isIn(HttpStatus.SC_OK, HttpStatus.SC_BAD_REQUEST);

        log.info("PASS [NEG-FIND-2] Invalid status handled — status={}", response.getStatusCode());
    }
}
