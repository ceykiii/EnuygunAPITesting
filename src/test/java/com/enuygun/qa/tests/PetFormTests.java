package com.enuygun.qa.tests;

import com.enuygun.qa.api.PetApi;
import com.enuygun.qa.base.BaseTest;
import com.enuygun.qa.constants.HttpStatus;
import com.enuygun.qa.constants.SchemaFiles;
import com.enuygun.qa.constants.TestData;
import com.enuygun.qa.models.Pet;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests covering the three remaining Pet endpoints not exercised by
 * {@link PetPositiveTests} or {@link PetNegativeTests}:
 *
 * <ul>
 *   <li>{@code GET /pet/findByTags}          — find pets by tag name (deprecated)</li>
 *   <li>{@code POST /pet/{petId}}            — form-data update of name/status</li>
 *   <li>{@code POST /pet/{petId}/uploadFile} — multipart image upload</li>
 * </ul>
 *
 * <p>{@link #setUpFormTestPet()} creates a dedicated pet ({@link TestData#PET_FORM_ID})
 * before any test method runs. {@link #tearDownFormTestPet()} deletes it after all
 * tests complete, so the lifecycle is fully self-contained and does not affect
 * the main CRUD chain in {@link PetPositiveTests}.
 */
@Epic("Petstore API")
@Feature("Pet — Form Update, File Upload, findByTags")
public class PetFormTests extends BaseTest {

    private static final Logger log = LogManager.getLogger(PetFormTests.class);

    private final PetApi petApi = new PetApi();

    // ─────────────────────────────────────────────────────────────────────────
    // Suite-scoped fixture lifecycle
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Creates a pet with {@link TestData#PET_FORM_ID} before any test in this
     * class runs, ensuring the form-update and upload tests have a target pet.
     */
    @BeforeClass
    public void setUpFormTestPet() {
        log.info("SETUP [PetFormTests] Creating fixture pet id={}", TestData.PET_FORM_ID);
        Pet pet = new Pet();
        pet.setId((long) TestData.PET_FORM_ID);
        pet.setName(TestData.PET_FORM_NAME);
        pet.setPhotoUrls(Collections.singletonList(TestData.PHOTO_URL));
        pet.setStatus(TestData.STATUS_AVAILABLE);
        petApi.createPet(pet);
        log.info("SETUP [PetFormTests] Fixture pet created");
    }

    /**
     * Deletes the fixture pet after all tests in this class have finished to
     * avoid leaving test data on the shared Petstore server.
     */
    @AfterClass(alwaysRun = true)
    public void tearDownFormTestPet() {
        log.info("TEARDOWN [PetFormTests] Deleting fixture pet id={}", TestData.PET_FORM_ID);
        petApi.deletePet(TestData.PET_FORM_ID);
        log.info("TEARDOWN [PetFormTests] Done");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // findByTags
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /pet/findByTags?tags=test} returns HTTP 200 and a
     * response body that matches the pet-list JSON Schema.
     *
     * <p>The Petstore shares data with other users, so the list may contain pets
     * created by external clients — asserting non-empty is omitted to avoid flakiness.
     * The schema assertion is sufficient to confirm the endpoint is operational.
     */
    @Test(
        description = "GET /pet/findByTags?tags=test — Returns 200 and valid pet-list schema",
        priority = 1
    )
    @Story("Find Pets by Tag")
    @Description("Queries findByTags with the 'test' tag. Validates 200 and response schema.")
    public void findPetsByTags_withValidTag_returns200() {
        log.info("TEST [FIND-TAGS-1] GET /pet/findByTags?tags={}", TestData.FIND_BY_TAGS_QUERY);

        Response response = petApi.findPetsByTags(Collections.singletonList(TestData.FIND_BY_TAGS_QUERY));

        assertThat(response.getStatusCode())
                .as("findByTags should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.PET_LIST));

        log.info("PASS [FIND-TAGS-1] findByTags=test returned valid list");
    }

    /**
     * Verifies that {@code GET /pet/findByTags} with multiple tags returns
     * HTTP 200 and a valid schema-conforming array.
     */
    @Test(
        description = "GET /pet/findByTags — Multiple tags returns 200 and valid schema",
        priority = 1
    )
    @Story("Find Pets by Tag")
    @Description("Queries findByTags with multiple tag names. Validates 200 and schema.")
    public void findPetsByTags_withMultipleTags_returns200() {
        log.info("TEST [FIND-TAGS-2] GET /pet/findByTags?tags=test,automation");

        Response response = petApi.findPetsByTags(
                Arrays.asList(TestData.TAG_1_NAME, TestData.TAG_2_NAME));

        assertThat(response.getStatusCode())
                .as("findByTags with multiple tags should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.PET_LIST));

        log.info("PASS [FIND-TAGS-2] findByTags with multiple tags returned valid list");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Form-data update — POST /pet/{petId}
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code POST /pet/{petId}} with form parameters updates the
     * pet's name and status, returning HTTP 200 and an {@code ApiResponse}
     * body whose {@code message} echoes the pet's ID.
     */
    @Test(
        description = "POST /pet/{petId} (form) — Update name and status returns 200 with ApiResponse",
        priority = 2
    )
    @Story("Update Pet — Form Data")
    @Description("Updates an existing pet via form-encoded params. Validates 200 and ApiResponse body.")
    public void updatePetWithForm_withExistingPet_returns200() {
        log.info("TEST [FORM-UPDATE-1] POST (form) /pet/{}", TestData.PET_FORM_ID);

        Response response = petApi.updatePetWithForm(
                TestData.PET_FORM_ID,
                TestData.PET_FORM_UPDATED_NAME,
                TestData.STATUS_PENDING);

        assertThat(response.getStatusCode())
                .as("Form update of existing pet should return 200")
                .isEqualTo(HttpStatus.SC_OK);

        response.then()
                .body(matchesJsonSchemaInClasspath(SchemaFiles.API_RESPONSE))
                .body("code",    equalTo(HttpStatus.SC_OK))
                .body("message", equalTo(String.valueOf(TestData.PET_FORM_ID)));

        log.info("PASS [FORM-UPDATE-1] Form update returned ApiResponse for id={}", TestData.PET_FORM_ID);
    }

    /**
     * Verifies that a subsequent {@code GET /pet/{petId}} after a form-data
     * POST reflects the new name and status, confirming server-side persistence.
     */
    @Test(
        description = "GET /pet/{petId} — After form update, persisted name and status match form params",
        priority = 3,
        dependsOnMethods = "updatePetWithForm_withExistingPet_returns200"
    )
    @Story("Update Pet — Form Data")
    @Description("Reads the pet after a form-data update to confirm server-side persistence.")
    public void getPetById_afterFormUpdate_returnsUpdatedData() {
        log.info("TEST [FORM-UPDATE-2] GET /pet/{} — verify form update persisted", TestData.PET_FORM_ID);

        Response response = petApi.getPetById(TestData.PET_FORM_ID);

        assertThat(response.getStatusCode())
                .as("GET after form update should return 200")
                .isEqualTo(HttpStatus.SC_OK);
        assertThat(response.jsonPath().getString("name"))
                .as("Name should reflect form update")
                .isEqualTo(TestData.PET_FORM_UPDATED_NAME);
        assertThat(response.jsonPath().getString("status"))
                .as("Status should reflect form update")
                .isEqualTo(TestData.STATUS_PENDING);

        log.info("PASS [FORM-UPDATE-2] Form-updated values confirmed via GET");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // File upload — POST /pet/{petId}/uploadFile
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code POST /pet/{petId}/uploadFile} is reachable and returns
     * a non-5xx status code.
     *
     * <p>A minimal 1×1 transparent PNG (67 bytes) is used as the test file so
     * no external resource is required.
     *
     * <p><strong>Known behavior:</strong> the public Petstore server occasionally
     * returns 404 for this endpoint even when the target pet exists. Both 200
     * (successful upload) and 404 are accepted here to avoid false failures on
     * the shared server while still verifying the endpoint is callable and does
     * not throw an unhandled server exception.
     */
    @Test(
        description = "POST /pet/{petId}/uploadFile — Upload image endpoint is reachable (200 or 404)",
        priority = 4
    )
    @Story("Upload Pet Image")
    @Description("Uploads a minimal PNG test image. Validates non-5xx response and schema when 200 is returned.")
    public void uploadPetImage_withExistingPet_reachable() {
        log.info("TEST [UPLOAD-1] POST /pet/{}/uploadFile", TestData.PET_FORM_ID);

        // Minimal valid 1×1 transparent PNG (67 bytes, no external file needed)
        byte[] minimalPng = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
            0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01,
            0x08, 0x06, 0x00, 0x00, 0x00, 0x1F, 0x15, (byte) 0xC4,
            (byte) 0x89, 0x00, 0x00, 0x00, 0x0B, 0x49, 0x44, 0x41,
            0x54, 0x08, (byte) 0xD7, 0x63, 0x60, 0x00, 0x00, 0x00,
            0x02, 0x00, 0x01, (byte) 0xE2, 0x21, (byte) 0xBC, 0x33,
            0x00, 0x00, 0x00, 0x00, 0x49, 0x45, 0x4E, 0x44,
            (byte) 0xAE, 0x42, 0x60, (byte) 0x82
        };

        Response response = petApi.uploadPetImage(TestData.PET_FORM_ID, minimalPng, "enuygun-test");

        // Petstore public server returns 200 on success or 404 for some pet IDs —
        // both confirm the endpoint is reachable and not throwing an unhandled error
        assertThat(response.getStatusCode())
                .as("Upload endpoint should return 200 (success) or 404 (Petstore server behaviour)")
                .isIn(HttpStatus.SC_OK, HttpStatus.SC_NOT_FOUND);

        if (response.getStatusCode() == HttpStatus.SC_OK) {
            response.then().body(matchesJsonSchemaInClasspath(SchemaFiles.API_RESPONSE));
        }

        log.info("PASS [UPLOAD-1] uploadFile endpoint reachable — status={}", response.getStatusCode());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Negative — findByTags
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that {@code GET /pet/findByTags} with no query parameter is
     * handled gracefully — the API returns 400 or a permissive 200.
     */
    @Test(
        description = "GET /pet/findByTags — No tags param handled gracefully (400 or 200)",
        priority = 1
    )
    @Story("Find Pets by Tag — Error Cases")
    @Description("Calls findByTags with no query parameter. Verifies the API responds gracefully.")
    public void findPetsByTags_withNoParam_handledGracefully() {
        log.info("TEST [FIND-TAGS-NEG-1] GET /pet/findByTags — no tags param");

        Response response = petApi.findPetsByTagsRaw();

        assertThat(response.getStatusCode())
                .as("Missing tags param should return 400 or 200")
                .isIn(HttpStatus.SC_OK, HttpStatus.SC_BAD_REQUEST);

        log.info("PASS [FIND-TAGS-NEG-1] Missing tags param handled — status={}", response.getStatusCode());
    }

    /**
     * Verifies that {@code POST /pet/{petId}} (form update) for a non-existent pet ID
     * is handled without throwing an unhandled server exception.
     *
     * <p>The Petstore spec says 405 (Invalid input) but the live server performs an
     * upsert — creating the pet and returning 200 — just like {@code PUT /pet}.
     * Both behaviours are accepted.
     */
    @Test(
        description = "POST /pet/{petId} (form) — Non-existent ID: upsert returns 200 or spec-compliant 4xx",
        priority = 1
    )
    @Story("Update Pet — Form Data Error Cases")
    @Description("Sends a form update for a pet ID that was never created. Petstore may upsert (200) or return 4xx. Both are accepted.")
    public void updatePetWithForm_withNonExistentId_upsertOrError() {
        log.info("TEST [FORM-NEG-1] POST (form) /pet/{} — non-existent", TestData.NEG_UPDATE_ID);

        Response response = petApi.updatePetWithForm(
                TestData.NEG_UPDATE_ID,
                TestData.NEG_GHOST_PET_NAME,
                TestData.STATUS_AVAILABLE);

        // POST /pet/{petId} performs an upsert (same as PUT /pet) — returning 200 is valid
        assertThat(response.getStatusCode())
                .as("Form update of non-existent pet should return 200 (upsert) or 4xx")
                .isIn(HttpStatus.SC_OK,
                      HttpStatus.SC_BAD_REQUEST,
                      HttpStatus.SC_NOT_FOUND,
                      HttpStatus.SC_METHOD_NOT_ALLOWED);

        log.info("PASS [FORM-NEG-1] Non-existent form update handled — status={}", response.getStatusCode());
    }
}
