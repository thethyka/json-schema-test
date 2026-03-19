package org.example.config;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

/**
 * Demonstrates the failFast configuration which stops validation at the first
 * error.
 *
 * In 1.5.x: SchemaValidatorsConfig.builder().failFast(true)
 * In 2.x: SchemaRegistryConfig.builder().failFast(true)
 *
 * When failFast is enabled, a FailFastAssertionException may be thrown
 * instead of collecting all errors.
 */
public class FailFastExample {

    /**
     * Validate without failFast — collects ALL errors.
     */
    public Set<ValidationMessage> validateCollectAll(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .failFast(false)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Validate with failFast — stops at first error.
     * Uses: SchemaValidatorsConfig.builder().failFast(true)
     * May throw FailFastAssertionException
     */
    public Set<ValidationMessage> validateFailFast(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .failFast(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    public static void main(String[] args) {
        FailFastExample example = new FailFastExample();

        // Schema with multiple constraints
        String schema = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"a\": { \"type\": \"string\", \"minLength\": 3 },\n" +
                "    \"b\": { \"type\": \"integer\", \"minimum\": 10 },\n" +
                "    \"c\": { \"type\": \"boolean\" },\n" +
                "    \"d\": { \"type\": \"array\", \"minItems\": 2 }\n" +
                "  },\n" +
                "  \"required\": [\"a\", \"b\", \"c\", \"d\"]\n" +
                "}";

        // Instance with MANY errors: missing required, wrong types
        String badInstance = "{\"a\": \"x\", \"b\": 1}";

        // Collect all
        Set<ValidationMessage> allErrors = example.validateCollectAll(schema, badInstance);
        System.out.println("All errors (" + allErrors.size() + "): " + allErrors);

        // FailFast
        try {
            Set<ValidationMessage> failFastErrors = example.validateFailFast(schema, badInstance);
            System.out.println("FailFast errors (" + failFastErrors.size() + "): " + failFastErrors);
        } catch (Exception e) {
            System.out.println("FailFast exception: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
}
