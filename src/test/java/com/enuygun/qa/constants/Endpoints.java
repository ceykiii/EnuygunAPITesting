package com.enuygun.qa.constants;

/**
 * Petstore REST API endpoint path templates.
 *
 * <p>Use these constants in API layer classes instead of hardcoded strings
 * so that path changes require a single edit.
 *
 * <p>Constants are grouped by Petstore tag: Pet, Store, User.
 */
public final class Endpoints {

    private Endpoints() {}

    // ─── Pet ──────────────────────────────────────────────────────────────────

    /** {@code POST /pet} — create a new pet. */
    public static final String PETS = "/pet";

    /** {@code GET|PUT|DELETE /pet/{petId}} — access, update, or delete a pet by ID. */
    public static final String PET_BY_ID = "/pet/{petId}";

    /** {@code GET /pet/findByStatus} — find pets by lifecycle status. */
    public static final String PETS_BY_STATUS = "/pet/findByStatus";

    /** {@code GET /pet/findByTags} — find pets by tag names (deprecated in spec). */
    public static final String PETS_BY_TAGS = "/pet/findByTags";

    /** {@code POST /pet/{petId}/uploadFile} — upload a photo for a pet. */
    public static final String PET_UPLOAD_IMAGE = "/pet/{petId}/uploadFile";

    // ─── Store ────────────────────────────────────────────────────────────────

    /** {@code GET /store/inventory} — returns pet counts by status. */
    public static final String STORE_INVENTORY = "/store/inventory";

    /** {@code POST /store/order} — place an order for a pet. */
    public static final String STORE_ORDER = "/store/order";

    /** {@code GET|DELETE /store/order/{orderId}} — access or delete an order by ID. */
    public static final String STORE_ORDER_BY_ID = "/store/order/{orderId}";

    // ─── User ─────────────────────────────────────────────────────────────────

    /** {@code POST /user} — create a single user. */
    public static final String USERS = "/user";

    /** {@code POST /user/createWithArray} — create users from an array. */
    public static final String USER_CREATE_WITH_ARRAY = "/user/createWithArray";

    /** {@code POST /user/createWithList} — create users from a list. */
    public static final String USER_CREATE_WITH_LIST = "/user/createWithList";

    /** {@code GET /user/login} — log into the system. */
    public static final String USER_LOGIN = "/user/login";

    /** {@code GET /user/logout} — log out of the current session. */
    public static final String USER_LOGOUT = "/user/logout";

    /** {@code GET|PUT|DELETE /user/{username}} — access, update, or delete a user. */
    public static final String USER_BY_USERNAME = "/user/{username}";
}
