package org.example.errors;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaException;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InvalidSchemaException;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

/**
 * Demonstrates exception handling in json-schema-validator 1.5.x.
 *
 * In 2.x:
 * - JsonSchemaException -> SchemaException
 * - InvalidSchemaException stays or renamed
 * - FailFastAssertionException stays
 */
public class ExceptionHandling {

    /**
     * Catch JsonSchemaException when the schema itself is invalid.
     * Uses: JsonSchemaException
     *
     * In 2.x: JsonSchemaException -> SchemaException
     */
    public void handleJsonSchemaException() {
        try {
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
            // Invalid schema JSON
            JsonSchema schema = factory.getSchema("{ not valid json }}}");
            schema.validate("{}", InputFormat.JSON);
        } catch (JsonSchemaException e) {
            System.out.println("JsonSchemaException caught!");
            System.out.println("  Message: " + e.getMessage());
            System.out.println("  Class: " + e.getClass().getName());
        } catch (Exception e) {
            System.out.println("Other exception: " + e.getClass().getName() + " - " + e.getMessage());
        }
    }

    /**
     * Catch InvalidSchemaException for schemas that fail meta-schema validation.
     * Uses: InvalidSchemaException
     */
    public void handleInvalidSchemaException() {
        try {
            // Schema with invalid type keyword value
            String invalidSchema = "{\n" +
                    "  \"type\": \"not-a-valid-type\"\n" +
                    "}";

            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
            JsonSchema schema = factory.getSchema(invalidSchema);
            Set<ValidationMessage> errors = schema.validate("{\"test\": 123}", InputFormat.JSON);
            System.out.println("Validation result (may not throw): " + errors);
        } catch (InvalidSchemaException e) {
            System.out.println("InvalidSchemaException caught!");
            System.out.println("  Message: " + e.getMessage());
        } catch (JsonSchemaException e) {
            System.out.println("JsonSchemaException caught!");
            System.out.println("  Message: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Other exception: " + e.getClass().getName() + " - " + e.getMessage());
        }
    }

    /**
     * Demonstrates catching FailFastAssertionException.
     * Uses: com.networknt.schema.FailFastAssertionException
     */
    public void handleFailFastException() {
        try {
            String schema = "{\n" +
                    "  \"type\": \"object\",\n" +
                    "  \"properties\": {\n" +
                    "    \"a\": { \"type\": \"string\" },\n" +
                    "    \"b\": { \"type\": \"integer\" }\n" +
                    "  },\n" +
                    "  \"required\": [\"a\", \"b\"]\n" +
                    "}";

            com.networknt.schema.SchemaValidatorsConfig config = com.networknt.schema.SchemaValidatorsConfig.builder()
                    .failFast(true)
                    .build();

            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
            JsonSchema jsonSchema = factory.getSchema(schema, config);

            // Instance with multiple errors
            Set<ValidationMessage> errors = jsonSchema.validate("{\"a\": 123, \"b\": \"not-int\"}", InputFormat.JSON);
            System.out.println("FailFast returned errors: " + errors);
        } catch (com.networknt.schema.FailFastAssertionException e) {
            System.out.println("FailFastAssertionException caught!");
            System.out.println("  Message: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Other exception: " + e.getClass().getName() + " - " + e.getMessage());
        }
    }

    /**
     * Demonstrates wrapping validation in try/catch for robust error handling.
     */
    public boolean safeValidate(String schemaContent, String instanceContent) {
        try {
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
            JsonSchema schema = factory.getSchema(schemaContent);
            Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON);
            return errors.isEmpty();
        } catch (JsonSchemaException e) {
            System.err.println("Schema error: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {
        ExceptionHandling example = new ExceptionHandling();

        System.out.println("=== JsonSchemaException ===");
        example.handleJsonSchemaException();

        System.out.println("\n=== InvalidSchemaException ===");
        example.handleInvalidSchemaException();

        System.out.println("\n=== FailFastAssertionException ===");
        example.handleFailFastException();

        System.out.println("\n=== Safe validate ===");
        boolean valid = example.safeValidate(
                "{\"type\": \"object\", \"properties\": {\"x\": {\"type\": \"integer\"}}}",
                "{\"x\": 42}");
        System.out.println("Safe validate result: " + valid);
    }
}
