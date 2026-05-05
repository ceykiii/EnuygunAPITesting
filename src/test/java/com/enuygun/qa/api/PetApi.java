package com.enuygun.qa.api;

import com.enuygun.qa.config.ConfigReader;
import com.enuygun.qa.constants.AppConstants;
import com.enuygun.qa.constants.Endpoints;
import com.enuygun.qa.models.Pet;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

import static io.restassured.RestAssured.given;

/**
 * API object for all Petstore {@code /pet} endpoint operations.
 *
 * <p>Wraps every pet-related HTTP call following the <em>API Object Pattern</em>:
 * test classes call methods on this class instead of constructing raw
 * REST Assured requests. Benefits:
 * <ul>
 *   <li>Endpoint changes require only one edit (here, not in every test).</li>
 *   <li>Each method is annotated with {@link Step} so Allure reports show
 *       human-readable step names.</li>
 *   <li>Log4j2 statements record the direction ({@code →} request,
 *       {@code ←} response) and key identifiers for traceability.</li>
 * </ul>
 *
 * <p>For negative test scenarios that require intentionally malformed payloads or
 * non-standard path segments, the <em>raw / escape-hatch</em> methods at the
 * bottom of this class bypass typed parameters and accept pre-serialised strings.
 */
public class PetApi extends BaseApi {

    private static final Logger log = LogManager.getLogger(PetApi.class);

    // ─────────────────────────────────────────────────────────────────────────
    // Standard CRUD operations
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Creates a new pet via {@code POST /pet}.
     *
     * @param pet the fully-populated {@link Pet} to create; must contain at minimum
     *            {@code name} and {@code photoUrls} (required by the Petstore spec)
     * @return the raw REST-Assured {@link Response} for assertion in the calling test
     */
    @Step("POST /pet — Create pet: {pet.name}")
    public Response createPet(Pet pet) {
        log.info("→ POST {} | name={}, status={}", Endpoints.PETS, pet.getName(), pet.getStatus());
        Response response = given()
                .spec(requestSpec)
                .body(pet)
                .when()
                .post(Endpoints.PETS)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {} | id={}", response.getStatusCode(), response.jsonPath().getLong("id"));
        return response;
    }

    /**
     * Retrieves a pet by its numeric ID via {@code GET /pet/{petId}}.
     *
     * @param petId the unique identifier of the pet to retrieve
     * @return the raw REST-Assured {@link Response}; status 200 when found,
     *         404 when the ID does not exist, 400 for an invalid ID format
     */
    @Step("GET /pet/{petId} — Get pet by ID: {petId}")
    public Response getPetById(long petId) {
        log.info("→ GET {} | petId={}", Endpoints.PET_BY_ID, petId);
        Response response = given()
                .spec(requestSpec)
                .pathParam("petId", petId)
                .when()
                .get(Endpoints.PET_BY_ID)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {} | name={}", response.getStatusCode(), response.jsonPath().getString("name"));
        return response;
    }

    /**
     * Performs a full replacement of an existing pet via {@code PUT /pet}.
     *
     * <p><strong>Note:</strong> The Petstore API performs an <em>upsert</em>: if
     * the supplied {@link Pet#getId()} does not match any stored record, the server
     * may create a new entry instead of returning 404.
     *
     * @param pet the updated {@link Pet}; must include a valid {@code id} value
     * @return the raw REST-Assured {@link Response}
     */
    @Step("PUT /pet — Update pet: {pet.name} (id={pet.id})")
    public Response updatePet(Pet pet) {
        log.info("→ PUT {} | id={}, newName={}, newStatus={}",
                Endpoints.PETS, pet.getId(), pet.getName(), pet.getStatus());
        Response response = given()
                .spec(requestSpec)
                .body(pet)
                .when()
                .put(Endpoints.PETS)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {} | name={}", response.getStatusCode(), response.jsonPath().getString("name"));
        return response;
    }

    /**
     * Finds pets filtered by their lifecycle status via
     * {@code GET /pet/findByStatus?status={status}}.
     *
     * @param status one of {@code available}, {@code pending}, or {@code sold}
     * @return the raw REST-Assured {@link Response} whose body is a JSON array
     *         of matching {@link Pet} objects
     */
    @Step("GET /pet/findByStatus?status={status}")
    public Response findPetsByStatus(String status) {
        log.info("→ GET {} | status={}", Endpoints.PETS_BY_STATUS, status);
        Response response = given()
                .spec(requestSpec)
                .queryParam("status", status)
                .when()
                .get(Endpoints.PETS_BY_STATUS)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {} | count={}", response.getStatusCode(), response.jsonPath().getList("$").size());
        return response;
    }

    /**
     * Permanently deletes a pet via {@code DELETE /pet/{petId}}.
     *
     * <p>Includes the {@code api_key} header read from
     * {@value AppConstants#ENV_API_KEY} (defaults to {@value AppConstants#DEFAULT_API_KEY}).
     *
     * @param petId the unique identifier of the pet to delete
     * @return the raw REST-Assured {@link Response}; status 200 with an
     *         {@code ApiResponse} body when successful, 404 when not found
     */
    @Step("DELETE /pet/{petId} — Delete pet: {petId}")
    public Response deletePet(long petId) {
        String apiKey = ConfigReader.getInstance()
                .get(AppConstants.ENV_API_KEY, AppConstants.DEFAULT_API_KEY);
        log.info("→ DELETE {} | petId={}", Endpoints.PET_BY_ID, petId);
        Response response = given()
                .spec(requestSpec)
                .pathParam("petId", petId)
                .header("api_key", apiKey)
                .when()
                .delete(Endpoints.PET_BY_ID)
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
     * Sends {@code GET /pet{rawPath}} with the path segment appended verbatim.
     *
     * <p>Used by negative tests that need to send non-numeric or otherwise invalid
     * pet identifiers (e.g. {@code /abc}, {@code /-1}) that cannot be expressed
     * as a typed {@code long} parameter.
     *
     * @param rawPath the suffix appended directly to {@code /pet} (must start with {@code /})
     * @return the raw REST-Assured {@link Response}
     */
    @Step("GET /pet{rawPath} (raw path)")
    public Response getPetByRawPath(String rawPath) {
        log.info("→ GET /pet{} (raw)", rawPath);
        return given().spec(requestSpec)
                .when()
                .get(Endpoints.PETS + rawPath)
                .then().log().ifValidationFails().extract().response();
    }

    /**
     * Sends {@code DELETE /pet{rawPath}} with the path segment appended verbatim.
     *
     * <p>Used by negative tests that need to send non-numeric delete identifiers.
     *
     * @param rawPath the suffix appended directly to {@code /pet} (must start with {@code /})
     * @return the raw REST-Assured {@link Response}
     */
    @Step("DELETE /pet{rawPath} (raw path)")
    public Response deletePetRawPath(String rawPath) {
        String apiKey = ConfigReader.getInstance()
                .get(AppConstants.ENV_API_KEY, AppConstants.DEFAULT_API_KEY);
        log.info("→ DELETE /pet{} (raw)", rawPath);
        return given().spec(requestSpec)
                .header("api_key", apiKey)
                .when()
                .delete(Endpoints.PETS + rawPath)
                .then().log().ifValidationFails().extract().response();
    }

    /**
     * Sends {@code POST /pet} with a pre-serialised string body.
     *
     * <p>Used by negative tests that need to submit intentionally malformed JSON
     * or payloads with missing required fields that cannot be expressed via
     * the typed {@link Pet} model.
     *
     * @param rawBody the raw request body string (may be invalid JSON)
     * @return the raw REST-Assured {@link Response}
     */
    @Step("POST /pet (raw body)")
    public Response createPetRaw(String rawBody) {
        log.info("→ POST {} (raw body)", Endpoints.PETS);
        return given().spec(requestSpec)
                .body(rawBody)
                .when()
                .post(Endpoints.PETS)
                .then().log().ifValidationFails().extract().response();
    }

    /**
     * Sends {@code PUT /pet} with a pre-serialised string body.
     *
     * <p>Used by negative tests that need to submit intentionally incomplete PUT
     * payloads (e.g. missing required fields) that cannot be expressed via the
     * typed {@link Pet} model.
     *
     * @param rawBody the raw request body string
     * @return the raw REST-Assured {@link Response}
     */
    @Step("PUT /pet (raw body)")
    public Response updatePetRaw(String rawBody) {
        log.info("→ PUT {} (raw body)", Endpoints.PETS);
        return given().spec(requestSpec)
                .body(rawBody)
                .when()
                .put(Endpoints.PETS)
                .then().log().ifValidationFails().extract().response();
    }

    /**
     * Finds pets that have at least one of the supplied tags via
     * {@code GET /pet/findByTags?tags={tag1}&tags={tag2}...}.
     *
     * <p>This endpoint is marked as deprecated in the Petstore spec but is still
     * functional on the live server.
     *
     * @param tags one or more tag names to filter by
     * @return the raw REST-Assured {@link Response} whose body is a JSON array
     *         of matching {@link Pet} objects
     */
    @Step("GET /pet/findByTags?tags={tags}")
    public Response findPetsByTags(List<String> tags) {
        log.info("→ GET {} | tags={}", Endpoints.PETS_BY_TAGS, tags);
        Response response = given()
                .spec(requestSpec)
                .queryParam("tags", tags)
                .when()
                .get(Endpoints.PETS_BY_TAGS)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {} | count={}", response.getStatusCode(), response.jsonPath().getList("$").size());
        return response;
    }

    /**
     * Updates an existing pet's name and status via
     * {@code POST /pet/{petId}} using {@code application/x-www-form-urlencoded}.
     *
     * <p>The {@code application/x-www-form-urlencoded} content type overrides
     * the JSON content type set in the shared {@link #requestSpec}.
     *
     * @param petId  the ID of the pet to update
     * @param name   the new display name
     * @param status the new lifecycle status
     * @return the raw REST-Assured {@link Response}; status 200 with an
     *         {@code ApiResponse} body when successful, 405 for invalid input
     */
    @Step("POST /pet/{petId} — Form update: name={name}, status={status}")
    public Response updatePetWithForm(long petId, String name, String status) {
        log.info("→ POST (form) {} | petId={}, name={}, status={}", Endpoints.PET_BY_ID, petId, name, status);
        Response response = given()
                .spec(requestSpec)
                .contentType(ContentType.URLENC)
                .pathParam("petId", petId)
                .formParam("name", name)
                .formParam("status", status)
                .when()
                .post(Endpoints.PET_BY_ID)
                .then()
                .log().ifValidationFails()
                .extract().response();
        log.debug("← {}", response.getStatusCode());
        return response;
    }

    /**
     * Uploads a photo for an existing pet via
     * {@code POST /pet/{petId}/uploadFile} using {@code multipart/form-data}.
     *
     * @param petId            the ID of the pet to attach the image to
     * @param fileContent      raw bytes of the image to upload
     * @param additionalMeta   optional metadata string (may be {@code null})
     * @return the raw REST-Assured {@link Response}; status 200 with an
     *         {@code ApiResponse} body confirming the upload
     */
    @Step("POST /pet/{petId}/uploadFile")
    public Response uploadPetImage(long petId, byte[] fileContent, String additionalMeta) {
        log.info("→ POST {} | petId={}, bytes={}", Endpoints.PET_UPLOAD_IMAGE, petId, fileContent.length);
        RequestSpecification req = given()
                .spec(requestSpec)
                .contentType("multipart/form-data")
                .pathParam("petId", petId)
                .multiPart("file", "test-image.png", fileContent, "image/png");
        if (additionalMeta != null) {
            req = req.multiPart("additionalMetadata", additionalMeta);
        }
        Response response = req.when()
                .post(Endpoints.PET_UPLOAD_IMAGE)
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
     * Sends {@code GET /pet/findByTags} with no query parameters.
     *
     * <p>Used by negative tests that verify the API handles a missing required
     * parameter gracefully.
     *
     * @return the raw REST-Assured {@link Response}
     */
    @Step("GET /pet/findByTags (no params)")
    public Response findPetsByTagsRaw() {
        log.info("→ GET {} (no params)", Endpoints.PETS_BY_TAGS);
        return given().spec(requestSpec)
                .when()
                .get(Endpoints.PETS_BY_TAGS)
                .then().log().ifValidationFails().extract().response();
    }

    /**
     * Sends {@code GET /pet/findByStatus} with an optional status query parameter.
     *
     * <p>Passing {@code null} for {@code status} omits the query parameter entirely,
     * allowing tests to verify the API's behaviour when the mandatory parameter
     * is missing from the request.
     *
     * @param status the status filter value, or {@code null} to omit the parameter
     * @return the raw REST-Assured {@link Response}
     */
    @Step("GET /pet/findByStatus (status={status})")
    public Response findPetsByStatusRaw(String status) {
        log.info("→ GET {} | status={}", Endpoints.PETS_BY_STATUS, status);
        RequestSpecification req = given().spec(requestSpec);
        if (status != null) {
            req = req.queryParam("status", status);
        }
        return req.when()
                .get(Endpoints.PETS_BY_STATUS)
                .then().log().ifValidationFails().extract().response();
    }
}
