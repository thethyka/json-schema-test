package org.example.errors;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.JsonNodePath;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

/**
 * Demonstrates working with ValidationMessage objects and their properties.
 *
 * In 2.x:
 * - ValidationMessage -> Error
 * - getMessage() no longer has instanceLocation prepended
 * - toString() returns message with instanceLocation prepended if it exists
 * - Error codes are removed entirely
 *
 * Key 1.5.x methods on ValidationMessage:
 * - getInstanceLocation(): JsonNodePath
 * - getSchemaLocation(): SchemaLocation
 * - getEvaluationPath(): JsonNodePath
 * - getMessage(): String (has instanceLocation prepended in 1.5.x)
 * - getType(): String (the keyword type, e.g. "required", "type", "minimum")
 * - getProperty(): String
 * - getArguments(): Object[]
 * - getMessageKey(): String
 */
public class ValidationMessageHandling {

    /**
     * Get validation errors and inspect each ValidationMessage in detail.
     * Uses: ValidationMessage.getInstanceLocation(), getSchemaLocation(),
     * getType(), getMessage()
     */
    public void inspectValidationMessages(String schemaContent, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON);

        for (ValidationMessage error : errors) {
            System.out.println("=== Validation Error ===");
            System.out.println("  Message:           " + error.getMessage());
            System.out.println("  Type (keyword):    " + error.getType());
            System.out.println("  Instance Location: " + error.getInstanceLocation());
            System.out.println("  Schema Location:   " + error.getSchemaLocation());
            System.out.println("  Evaluation Path:   " + error.getEvaluationPath());
            System.out.println("  Property:          " + error.getProperty());
            System.out.println("  Arguments:         " + java.util.Arrays.toString(error.getArguments()));
            System.out.println("  Message Key:       " + error.getMessageKey());
            System.out.println("  toString():        " + error.toString());
            System.out.println();
        }
    }

    /**
     * Demonstrates accessing instance location as a JsonNodePath.
     * Uses: ValidationMessage.getInstanceLocation() -> JsonNodePath
     *
     * In 2.x: JsonNodePath -> NodePath
     */
    public void inspectInstanceLocations(String schemaContent, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON);

        for (ValidationMessage error : errors) {
            JsonNodePath instanceLocation = error.getInstanceLocation();
            System.out.println("Instance path: " + instanceLocation);
            System.out.println("  Name count: " + instanceLocation.getNameCount());
            if (instanceLocation.getNameCount() > 0) {
                System.out.println("  Element(0): " + instanceLocation.getElement(0));
            }
            System.out.println("  Parent: " + instanceLocation.getParent());
        }
    }

    /**
     * Demonstrates accessing schema location from ValidationMessage.
     * Uses: ValidationMessage.getSchemaLocation() -> SchemaLocation
     */
    public void inspectSchemaLocations(String schemaContent, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON);

        for (ValidationMessage error : errors) {
            SchemaLocation schemaLocation = error.getSchemaLocation();
            System.out.println("Schema location: " + schemaLocation);
            System.out.println("  Absolute IRI: " + schemaLocation.getAbsoluteIri());
            System.out.println("  Fragment: " + schemaLocation.getFragment());
        }
    }

    /**
     * Demonstrates filtering errors by type/keyword.
     */
    public Set<ValidationMessage> filterByType(String schemaContent, String instanceContent, String type) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON);
        // Copy to a mutable set since validate() may return an unmodifiable set
        java.util.LinkedHashSet<ValidationMessage> mutableErrors = new java.util.LinkedHashSet<>(errors);
        mutableErrors.removeIf(error -> !error.getType().equals(type));
        return mutableErrors;
    }

    public static void main(String[] args) {
        ValidationMessageHandling example = new ValidationMessageHandling();

        String schema = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\", \"minLength\": 2 },\n" +
                "    \"age\": { \"type\": \"integer\", \"minimum\": 0, \"maximum\": 150 },\n" +
                "    \"email\": { \"type\": \"string\", \"format\": \"email\" },\n" +
                "    \"tags\": { \"type\": \"array\", \"items\": { \"type\": \"string\" }, \"minItems\": 1 }\n" +
                "  },\n" +
                "  \"required\": [\"name\", \"age\", \"email\"]\n" +
                "}";

        // Instance with multiple error types
        String instance = "{\n" +
                "  \"name\": \"A\",\n" +
                "  \"age\": -5,\n" +
                "  \"tags\": [123, true]\n" +
                "}";

        System.out.println("=== Full Message Inspection ===");
        example.inspectValidationMessages(schema, instance);

        System.out.println("\n=== Instance Locations ===");
        example.inspectInstanceLocations(schema, instance);

        System.out.println("\n=== Schema Locations ===");
        example.inspectSchemaLocations(schema, instance);

        // Filter just "required" errors
        System.out.println("\n=== Only 'required' errors ===");
        Set<ValidationMessage> requiredErrors = example.filterByType(schema, instance, "required");
        requiredErrors.forEach(e -> System.out.println("  " + e.getMessage()));
    }
}
