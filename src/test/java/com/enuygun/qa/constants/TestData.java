package com.enuygun.qa.constants;

/**
 * Static test-data constants shared across all test classes.
 *
 * <p>Every literal value that appears in a test body — pet names, status strings,
 * IDs, error messages, raw JSON payloads, invalid path segments — is defined here.
 * This ensures that a single edit propagates everywhere and no string or number
 * is hardcoded inside a test method or helper.
 */
public final class TestData {

    private TestData() {}

    // ─── Pet Identity ─────────────────────────────────────────────────────────

    /**
     * Fixed integer ID used throughout the CRUD lifecycle test chain.
     * Kept within {@code int} range so REST Assured's Hamcrest matchers compare
     * it correctly to the integer the JSON parser returns.
     */
    public static final int    PET_ID           = 99887766;

    /** Display name of the pet when first created. */
    public static final String PET_NAME         = "EnuygunTestDog";

    /** Display name of the pet after the PUT update step. */
    public static final String PET_UPDATED_NAME = "EnuygunTestDogUpdated";

    // ─── Pet Status ───────────────────────────────────────────────────────────

    /** Valid Petstore status: the pet is listed and available for purchase. */
    public static final String STATUS_AVAILABLE = "available";

    /** Valid Petstore status: the pet is pending a transaction. */
    public static final String STATUS_PENDING   = "pending";

    /** Valid Petstore status: the pet has been sold. */
    public static final String STATUS_SOLD      = "sold";

    // ─── Category fixture ─────────────────────────────────────────────────────

    /** Numeric ID of the test pet's category. */
    public static final long   CATEGORY_ID      = 1L;

    /** Display name of the test pet's category. */
    public static final String CATEGORY_NAME    = "Dogs";

    // ─── Tag fixtures ─────────────────────────────────────────────────────────

    /** Numeric ID of the first test tag. */
    public static final long   TAG_1_ID         = 1L;

    /** Display name of the first test tag. */
    public static final String TAG_1_NAME       = "test";

    /** Numeric ID of the second test tag. */
    public static final long   TAG_2_ID         = 2L;

    /** Display name of the second test tag. */
    public static final String TAG_2_NAME       = "automation";

    // ─── Photo URL ────────────────────────────────────────────────────────────

    /** Placeholder photo URL included in every test pet payload. */
    public static final String PHOTO_URL        = "https://example.com/enuygun-dog.jpg";

    // ─── Expected error response fields ──────────────────────────────────────

    /**
     * Value of the {@code type} field in Petstore error responses
     * (e.g. 404 "Pet not found").
     */
    public static final String ERROR_TYPE             = "error";

    /** Value of the {@code message} field when a pet ID is not found. */
    public static final String PET_NOT_FOUND_MESSAGE  = "Pet not found";

    // ─── Negative test — IDs ─────────────────────────────────────────────────
    // Each test uses its own ID to prevent cross-test pollution.
    // The PUT /pet endpoint performs an upsert, so sharing one ID would
    // cause a subsequent DELETE test to find a pet it expected not to exist.

    /** Non-existent ID used exclusively in GET negative tests. */
    public static final long NEG_READ_ID   = 9988777661L;

    /** Non-existent ID used exclusively in PUT negative tests. */
    public static final long NEG_UPDATE_ID = 9988777662L;

    /** Non-existent ID used exclusively in DELETE negative tests. */
    public static final long NEG_DELETE_ID = 9988777663L;

    // ─── Negative test — invalid path segments ────────────────────────────────

    /** Non-numeric path segment appended to /pet for GET invalid-ID tests. */
    public static final String NEG_INVALID_PATH_ALPHA          = "/abc";

    /** Negative-number path segment appended to /pet for GET negative-ID tests. */
    public static final String NEG_INVALID_PATH_NEGATIVE       = "/-1";

    /** Non-numeric path segment appended to /pet for DELETE invalid-ID tests. */
    public static final String NEG_INVALID_PATH_ALPHA_DELETE   = "/xyz";

    /** Status value that is not part of the Petstore enum. */
    public static final String NEG_INVALID_STATUS              = "INVALIDSTATUS";

    // ─── Negative test — ghost pet ────────────────────────────────────────────

    /** Name used for the "ghost" pet in PUT non-existent ID tests. */
    public static final String NEG_GHOST_PET_NAME  = "GhostPet";

    /** Photo URL used for the ghost pet payload. */
    public static final String NEG_GHOST_PHOTO_URL = "https://example.com/ghost.jpg";

    // ─── Negative test — raw JSON bodies ─────────────────────────────────────

    /**
     * Minimal valid JSON body that intentionally omits the {@code name} field
     * to test how the API handles the missing required property on POST /pet.
     */
    public static final String BODY_MISSING_NAME =
            "{ \"photoUrls\": [\"https://example.com/x.jpg\"], \"status\": \"available\" }";

    /**
     * Minimal valid JSON body that intentionally omits the {@code name} field
     * to test how the API handles the missing required property on PUT /pet.
     */
    public static final String BODY_MISSING_NAME_PUT =
            "{ \"id\": 1, \"photoUrls\": [\"https://example.com/x.jpg\"] }";

    /**
     * String that is not valid JSON, used to verify the API returns
     * an appropriate error (400 / 415 / 500) for malformed request bodies.
     */
    public static final String BODY_MALFORMED_JSON = "{ this is not json }";

    // ─── Pet form-update / upload test data ───────────────────────────────────

    /**
     * Pet ID used exclusively in the form-update and uploadFile test chain.
     * Kept as {@code int} for correct Hamcrest integer comparison.
     */
    public static final int    PET_FORM_ID           = 99887760;

    /** Pet name for the form-update test pet. */
    public static final String PET_FORM_NAME         = "EnuygunFormDog";

    /** Pet name after form-update (POST /pet/{petId} with form params). */
    public static final String PET_FORM_UPDATED_NAME = "EnuygunFormDogUpdated";

    /** Tag name used in the findByTags query. */
    public static final String FIND_BY_TAGS_QUERY    = "test";

    // ─── Store test data ──────────────────────────────────────────────────────

    /**
     * Order ID used in the Store CRUD lifecycle chain.
     * Kept as {@code int} for correct Hamcrest integer comparison.
     */
    public static final int     ORDER_ID               = 99887758;

    /** Pet ID referenced in the test order. */
    public static final long    ORDER_PET_ID           = (long) PET_ID;

    /** Quantity of pets in the test order. */
    public static final int     ORDER_QUANTITY         = 3;

    /** ISO-8601 ship date used when placing a test order. */
    public static final String  ORDER_SHIP_DATE        = "2026-05-10T10:00:00.000Z";

    /** Petstore order status: order has been placed. */
    public static final String  ORDER_STATUS_PLACED    = "placed";

    /** Whether the order is marked complete in the payload. */
    public static final boolean ORDER_COMPLETE         = false;

    /** Non-existent order ID used exclusively in Store negative tests. */
    public static final long    NEG_ORDER_ID           = 9988776601L;

    /** Non-numeric path segment appended to /store/order for invalid-ID tests. */
    public static final String  NEG_INVALID_PATH_ALPHA_ORDER = "/abc";

    // ─── User test data ───────────────────────────────────────────────────────

    /** User ID assigned in the test user payload. */
    public static final long    USER_ID                = 10011002L;

    /** Username for the main User CRUD lifecycle chain. */
    public static final String  USERNAME               = "enuygunTestUser";

    /** First name of the test user. */
    public static final String  USER_FIRST_NAME        = "Enuygun";

    /** Last name of the test user. */
    public static final String  USER_LAST_NAME         = "TestUser";

    /** Email address of the test user. */
    public static final String  USER_EMAIL             = "enuyguntest@example.com";

    /** Password of the test user. */
    public static final String  USER_PASSWORD          = "Test@12345";

    /** Phone number of the test user. */
    public static final String  USER_PHONE             = "+905551234567";

    /** Petstore integer user status (0 = active). */
    public static final int     USER_STATUS            = 0;

    /** Updated first name used in the PUT /user/{username} test. */
    public static final String  USER_UPDATED_FIRST_NAME = "EnuygunUpdated";

    /** Updated email address used in the PUT /user/{username} test. */
    public static final String  USER_UPDATED_EMAIL     = "enuygunupdated@example.com";

    /** Value of the {@code message} field when a user is not found. */
    public static final String  USER_NOT_FOUND_MESSAGE = "User not found";

    /** Non-existent username used exclusively in User negative tests. */
    public static final String  NEG_USERNAME           = "nonExistentUserXYZ999";

    /** Username for the createWithArray bulk-create test. */
    public static final String  USERNAME_ARRAY_USER1   = "enuygunArrayUser1";

    /** Username for the createWithList bulk-create test. */
    public static final String  USERNAME_LIST_USER1    = "enuygunListUser1";
}
