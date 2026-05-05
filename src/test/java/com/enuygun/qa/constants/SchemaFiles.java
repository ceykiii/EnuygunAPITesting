package com.enuygun.qa.constants;

/**
 * Classpath-relative paths to JSON Schema files used for response validation.
 *
 * <p>All schema files live under {@code src/test/resources/schemas/} and are
 * validated with REST Assured's {@code matchesJsonSchemaInClasspath()} matcher.
 * Defining the paths here means a schema rename requires only one edit.
 */
public final class SchemaFiles {

    private SchemaFiles() {}

    /** JSON Schema for a single {@code Pet} object. */
    public static final String PET          = "schemas/pet-schema.json";

    /** JSON Schema for an array of {@code Pet} objects (e.g. findByStatus response). */
    public static final String PET_LIST     = "schemas/pet-list-schema.json";

    /** JSON Schema for the generic Petstore {@code ApiResponse} envelope. */
    public static final String API_RESPONSE = "schemas/api-response-schema.json";

    /** JSON Schema for a single {@code Order} object returned by the Store endpoints. */
    public static final String ORDER        = "schemas/order-schema.json";

    /**
     * JSON Schema for the {@code GET /store/inventory} response.
     * The inventory is a plain JSON object whose values are integers.
     */
    public static final String INVENTORY    = "schemas/inventory-schema.json";

    /** JSON Schema for a single {@code User} object returned by the User endpoints. */
    public static final String USER         = "schemas/user-schema.json";
}
