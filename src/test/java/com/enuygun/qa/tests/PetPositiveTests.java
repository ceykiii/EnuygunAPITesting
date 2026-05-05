package com.enuygun.qa.tests;

import com.enuygun.qa.api.PetApi;
import com.enuygun.qa.base.BaseTest;
import com.enuygun.qa.constants.HttpStatus;
import com.enuygun.qa.constants.SchemaFiles;
import com.enuygun.qa.constants.TestData;
import com.enuygun.qa.models.Category;
import com.enuygun.qa.models.Pet;
import com.enuygun.qa.models.Tag;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Positive test scenarios for the Petstore Pet CRUD lifecycle.
 *
 * <p>Tests execute in a dependency chain enforced by TestNG's
 * {@code dependsOnMethods}: if an earlier step fails the remaining steps
 * are skipped rather than failing with misleading errors.
 *
 * <p>Lifecycle order:
 * <ol>
 *   <li>{@link #createPet_withValidData_returns200}  — POST /pet</li>
 *   <li>{@link #getPetById_withExistingId_returns200} — GET  /pet/{id}</li>
 *   <li>{@link #updatePet_withValidData_returns200}   — PUT  /pet</li>
 *   <li>{@link #getPetById_afterUpdate_returnsUpdatedData} — GET  /pet/{id} (verify persistence)</li>
 *   <li>{@link #deletePet_withExistingId_returns200}  — DELETE /pet/{id}</li>
 *   <li>{@link #getPetById_afterDeletion_returns404}  — GET  /pet/{id} (confirm removal)</li>
 * </ol>
 *
 * <p>The {@code findByStatus} tests run independently at {@code priority = 1}
 * and do not depend on the CRUD chain.
 */
@Epic("Petstore API")
@Feature("Pet CRUD — Positive Scenarios")
public class PetPositiveTests extends BaseTest {

    private static final Logger log = LogManager.getLogger(PetPositiveTests.class);

    /** API object used by every test method in this class. */
    private final PetApi petApi = new PetApi();

    // ─────────────────────────────────────────────────────────────────────────
    // Test data builder
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds a fully-populated {@link Pet} fixture for the CRUD lifecycle chain.
     *
     * <p>Uses constants from {@link TestData} exclusively — no string or numeric
     * literal appears in this method body.
     *
     * @param name   the display name to assign to the pet
     * @param status one of {@link TestData#STATUS_AVAILABLE},
     *               {@link TestData#STATUS_PENDING}, or {@link TestData#STATUS_SOLD}
     * @return a {@link Pet} pre-loaded with {@link TestData#PET_ID},
     *         {@link TestData#CATEGORY_NAME}, two tags, and one photo URL
     */
    private Pet buildTestPet(String name, String status) {
        Pet pet = new Pet();
        pet.setId((long) TestData.PET_ID);
        pet.setName(name);
        pet.setStatus(status);
        pet.setCategory(new Category(TestData.CATEGORY_ID, TestData.CATEGORY_NAME));
        pet.setTags(Arrays.asList(
                new Tag(TestData.TAG_1_ID, TestData.TAG_1_NAME),
                new Tag(TestData.TAG_2_ID, TestData.TAG_2_NAME)));
        pet.setPhotoUrls(Collections.singletonList(TestData.PHOTO_URL));
        return pet;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code POST /pet} with a fully-populated body returns
     * HTTP 200 and echoes all submitted fields in the response.
     *
     * <p>Also validates the response body against {@link SchemaFiles#PET}.
     */
    @Test(
        description = "POST /pet — Create a new pet with valid data returns 200",
        priority = 1
    )
    @Story("Create Pet")
    @Description("Sends a fully-populated Pet payload. Verifies 200, schema validity, and all returned fields.")
    public void createPet_withValidData_returns200() {
        log.info("TEST [CREATE] POST /pet — id={}, name={}", TestData.PET_ID, TestData.PET_NAME);

        Response response = petApi.createPet(
                buildTestPet(TestData.PET_NAME, TestData.STATUS_AVAILABLE));

        assertThat(response.getStatusCode())
                .as("Create pet should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.PET))
                .body("id",            equalTo(TestData.PET_ID))
                .body("name",          equalTo(TestData.PET_NAME))
                .body("status",        equalTo(TestData.STATUS_AVAILABLE))
                .body("category.name", equalTo(TestData.CATEGORY_NAME))
                .body("photoUrls",     hasSize(1))
                .body("tags",          hasSize(2));

        log.info("PASS [CREATE] Pet created — id={}", TestData.PET_ID);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /pet/{petId}} for an existing ID returns
     * HTTP 200 and a body that matches the schema and the values set during creation.
     */
    @Test(
        description = "GET /pet/{petId} — Retrieve existing pet returns 200 with correct data",
        priority = 2,
        dependsOnMethods = "createPet_withValidData_returns200"
    )
    @Story("Read Pet")
    @Description("Retrieves the previously created pet by its ID. Verifies 200, schema, and field values.")
    public void getPetById_withExistingId_returns200() {
        log.info("TEST [READ] GET /pet/{}", TestData.PET_ID);

        Response response = petApi.getPetById(TestData.PET_ID);

        assertThat(response.getStatusCode())
                .as("Get pet should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.PET))
                .body("id",     equalTo(TestData.PET_ID))
                .body("name",   equalTo(TestData.PET_NAME))
                .body("status", equalTo(TestData.STATUS_AVAILABLE));

        log.info("PASS [READ] Pet retrieved — id={}", TestData.PET_ID);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code PUT /pet} with changed name and status returns
     * HTTP 200 and reflects the new values in the response body.
     */
    @Test(
        description = "PUT /pet — Update pet name and status returns 200 with updated values",
        priority = 3,
        dependsOnMethods = "getPetById_withExistingId_returns200"
    )
    @Story("Update Pet")
    @Description("Updates the pet's name and status. Verifies 200, schema, and that new values are returned.")
    public void updatePet_withValidData_returns200() {
        log.info("TEST [UPDATE] PUT /pet — id={}, newName={}", TestData.PET_ID, TestData.PET_UPDATED_NAME);

        Response response = petApi.updatePet(
                buildTestPet(TestData.PET_UPDATED_NAME, TestData.STATUS_SOLD));

        assertThat(response.getStatusCode())
                .as("Update pet should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.PET))
                .body("id",     equalTo(TestData.PET_ID))
                .body("name",   equalTo(TestData.PET_UPDATED_NAME))
                .body("status", equalTo(TestData.STATUS_SOLD));

        log.info("PASS [UPDATE] Pet updated — id={}", TestData.PET_ID);
    }

    /**
     * Verifies that a subsequent {@code GET /pet/{petId}} after a PUT reflects
     * the new name and status, confirming server-side persistence.
     */
    @Test(
        description = "GET /pet/{petId} — After update, persisted values match the PUT request body",
        priority = 4,
        dependsOnMethods = "updatePet_withValidData_returns200"
    )
    @Story("Update Pet")
    @Description("Reads the pet after the update to confirm server-side persistence of the new name and status.")
    public void getPetById_afterUpdate_returnsUpdatedData() {
        log.info("TEST [READ AFTER UPDATE] GET /pet/{}", TestData.PET_ID);

        Response response = petApi.getPetById(TestData.PET_ID);

        assertThat(response.getStatusCode())
                .as("Get after update should return 200")
                .isEqualTo(HttpStatus.SC_OK);
        assertThat(response.jsonPath().getString("name"))
                .as("Name should reflect the PUT update")
                .isEqualTo(TestData.PET_UPDATED_NAME);
        assertThat(response.jsonPath().getString("status"))
                .as("Status should reflect the PUT update")
                .isEqualTo(TestData.STATUS_SOLD);

        log.info("PASS [READ AFTER UPDATE] Updated values confirmed");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FIND BY STATUS  (independent of CRUD chain)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /pet/findByStatus?status=available} returns a
     * non-empty array where every element has {@code status = "available"}.
     *
     * <p>Also validates the response body against {@link SchemaFiles#PET_LIST}.
     */
    @Test(
        description = "GET /pet/findByStatus?status=available — Returns non-empty list, all items available",
        priority = 1
    )
    @Story("Find Pets by Status")
    @Description("Queries findByStatus with 'available'. Validates schema and that every item has status=available.")
    public void findPetsByStatus_available_returnsNonEmptyList() {
        log.info("TEST [FIND] GET /pet/findByStatus?status={}", TestData.STATUS_AVAILABLE);

        Response response = petApi.findPetsByStatus(TestData.STATUS_AVAILABLE);

        assertThat(response.getStatusCode())
                .as("findByStatus should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.PET_LIST))
                .body("$",      not(empty()))
                .body("status", everyItem(equalTo(TestData.STATUS_AVAILABLE)));

        log.info("PASS [FIND] findByStatus=available returned valid list");
    }

    /**
     * Verifies that {@code GET /pet/findByStatus?status=pending} returns
     * an array where every element has {@code status = "pending"}.
     */
    @Test(
        description = "GET /pet/findByStatus?status=pending — Returns list where all items are pending",
        priority = 1
    )
    @Story("Find Pets by Status")
    @Description("Queries findByStatus with 'pending'. Validates schema and that every item has status=pending.")
    public void findPetsByStatus_pending_returnsCorrectList() {
        log.info("TEST [FIND] GET /pet/findByStatus?status={}", TestData.STATUS_PENDING);

        Response response = petApi.findPetsByStatus(TestData.STATUS_PENDING);

        assertThat(response.getStatusCode())
                .as("findByStatus=pending should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.PET_LIST))
                .body("status", everyItem(equalTo(TestData.STATUS_PENDING)));

        log.info("PASS [FIND] findByStatus=pending returned valid list");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code DELETE /pet/{petId}} for an existing pet returns
     * HTTP 200 and a valid {@code ApiResponse} body whose {@code message}
     * echoes the deleted pet's ID.
     */
    @Test(
        description = "DELETE /pet/{petId} — Delete existing pet returns 200",
        priority = 5,
        dependsOnMethods = "getPetById_afterUpdate_returnsUpdatedData"
    )
    @Story("Delete Pet")
    @Description("Deletes the pet created in the lifecycle chain. Verifies 200 and api-response schema.")
    public void deletePet_withExistingId_returns200() {
        log.info("TEST [DELETE] DELETE /pet/{}", TestData.PET_ID);

        Response response = petApi.deletePet(TestData.PET_ID);

        assertThat(response.getStatusCode())
                .as("Delete pet should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.API_RESPONSE))
                .body("code",    equalTo(HttpStatus.SC_OK))
                .body("message", equalTo(String.valueOf(TestData.PET_ID)));

        log.info("PASS [DELETE] Pet deleted — id={}", TestData.PET_ID);
    }

    /**
     * Verifies that after a successful deletion a subsequent
     * {@code GET /pet/{petId}} returns HTTP 404, confirming the resource
     * has been permanently removed from the server.
     */
    @Test(
        description = "GET /pet/{petId} — After deletion, pet no longer exists (404)",
        priority = 6,
        dependsOnMethods = "deletePet_withExistingId_returns200"
    )
    @Story("Delete Pet")
    @Description("Reads the pet after deletion to confirm the server returns 404 Not Found.")
    public void getPetById_afterDeletion_returns404() {
        log.info("TEST [DELETE VERIFY] GET /pet/{} — expect 404", TestData.PET_ID);

        Response response = petApi.getPetById(TestData.PET_ID);

        assertThat(response.getStatusCode())
                .as("Pet should be gone after deletion")
                .isEqualTo(HttpStatus.SC_NOT_FOUND);

        log.info("PASS [DELETE VERIFY] Pet confirmed deleted (404)");
    }
}
