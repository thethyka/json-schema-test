package org.example.formats;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

/**
 * Demonstrates the format keyword and format assertions in
 * json-schema-validator 1.5.x.
 *
 * Key classes:
 * - Format: Interface for implementing custom format validators
 * - FormatKeyword: The keyword handler for "format"
 * - Formats: Utility class with standard format implementations
 * - SchemaValidatorsConfig.builder().formatAssertionsEnabled(true/false)
 *
 * In 2.x:
 * - SchemaValidatorsConfig -> SchemaRegistryConfig for formatAssertionsEnabled
 * - Format, FormatKeyword, Formats stay similar
 *
 * After Draft 2019-09, format is annotation-only by default. To make it an
 * assertion
 * (i.e., actually validate values against format), you must explicitly enable
 * format assertions.
 */
public class FormatValidationExample {

    /**
     * Validates with format assertions ENABLED — bad formats cause errors.
     * Uses: SchemaValidatorsConfig.builder().formatAssertionsEnabled(true)
     *
     * In 2.x: SchemaRegistryConfig.builder().formatAssertionsEnabled(true)
     */
    public Set<ValidationMessage> validateWithFormatAssertionsEnabled(String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .formatAssertionsEnabled(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(
                SchemaLocation.of("classpath:schemas/format/format-assertions.json"), config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Validates with format assertions DISABLED — bad formats do NOT cause errors.
     * This is the default for Draft 2020-12.
     */
    public Set<ValidationMessage> validateWithFormatAssertionsDisabled(String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .formatAssertionsEnabled(false)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(
                SchemaLocation.of("classpath:schemas/format/format-assertions.json"), config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Draft 7 has format assertions enabled by default.
     * Uses: SpecVersion.VersionFlag.V7
     */
    public Set<ValidationMessage> validateDraft7FormatDefault(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"$schema\": \"http://json-schema.org/draft-07/schema#\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"email\": { \"type\": \"string\", \"format\": \"email\" },\n" +
                "    \"uri\": { \"type\": \"string\", \"format\": \"uri\" }\n" +
                "  }\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Test various standard format types with assertions enabled.
     * Tests: email, uri, ipv4, ipv6, date, date-time, uuid, hostname
     */
    public void testAllFormats() {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .formatAssertionsEnabled(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(
                SchemaLocation.of("classpath:schemas/format/format-assertions.json"), config);

        // Valid instance with all formats correct
        String validInstance = "{\n" +
                "  \"email\": \"user@example.com\",\n" +
                "  \"website\": \"https://example.com\",\n" +
                "  \"ipAddress\": \"192.168.1.1\",\n" +
                "  \"ipv6Address\": \"::1\",\n" +
                "  \"createdDate\": \"2024-01-15\",\n" +
                "  \"updatedTime\": \"2024-01-15T10:30:00Z\",\n" +
                "  \"uuid\": \"550e8400-e29b-41d4-a716-446655440000\",\n" +
                "  \"hostName\": \"example.com\"\n" +
                "}";

        Set<ValidationMessage> validErrors = schema.validate(validInstance, InputFormat.JSON);
        System.out.println("All valid formats (" + validErrors.size() + " errors): " + validErrors);

        // Invalid instance with all formats wrong
        String invalidInstance = "{\n" +
                "  \"email\": \"not-an-email\",\n" +
                "  \"website\": \"not a uri\",\n" +
                "  \"ipAddress\": \"999.999.999.999\",\n" +
                "  \"ipv6Address\": \"not-ipv6\",\n" +
                "  \"createdDate\": \"not-a-date\",\n" +
                "  \"updatedTime\": \"not-a-datetime\",\n" +
                "  \"uuid\": \"not-a-uuid\",\n" +
                "  \"hostName\": \"invalid hostname!\"\n" +
                "}";

        Set<ValidationMessage> invalidErrors = schema.validate(invalidInstance, InputFormat.JSON);
        System.out.println("All invalid formats (" + invalidErrors.size() + " errors):");
        invalidErrors.forEach(e -> System.out.println("  " + e.getMessage()));
    }

    /**
     * Demonstrates inline schema with format keyword for a single format type.
     */
    public Set<ValidationMessage> validateEmailFormat(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"email\": { \"type\": \"string\", \"format\": \"email\" }\n" +
                "  },\n" +
                "  \"required\": [\"email\"]\n" +
                "}";

        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .formatAssertionsEnabled(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Demonstrates inline date-time format validation.
     */
    public Set<ValidationMessage> validateDateTimeFormat(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"timestamp\": { \"type\": \"string\", \"format\": \"date-time\" },\n" +
                "    \"date\": { \"type\": \"string\", \"format\": \"date\" }\n" +
                "  },\n" +
                "  \"required\": [\"timestamp\", \"date\"]\n" +
                "}";

        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .formatAssertionsEnabled(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    public static void main(String[] args) {
        FormatValidationExample example = new FormatValidationExample();

        String instanceBadFormats = "{\n" +
                "  \"email\": \"bad-email\",\n" +
                "  \"website\": \"not-a-uri\"\n" +
                "}";

        // Format assertions enabled - should catch bad formats
        Set<ValidationMessage> withAssertions = example.validateWithFormatAssertionsEnabled(instanceBadFormats);
        System.out.println("Format assertions ENABLED: " + withAssertions);

        // Format assertions disabled - should NOT catch bad formats
        Set<ValidationMessage> withoutAssertions = example.validateWithFormatAssertionsDisabled(instanceBadFormats);
        System.out.println("Format assertions DISABLED: " + withoutAssertions);

        // Draft 7 format (enabled by default)
        Set<ValidationMessage> draft7Errors = example.validateDraft7FormatDefault(instanceBadFormats);
        System.out.println("Draft 7 format: " + draft7Errors);

        // Test all formats
        System.out.println("\n=== All Format Types ===");
        example.testAllFormats();

        // Email format
        System.out.println("\n=== Email Format ===");
        System.out.println("Valid email: " + example.validateEmailFormat("{\"email\": \"user@example.com\"}"));
        System.out.println("Invalid email: " + example.validateEmailFormat("{\"email\": \"not-email\"}"));
    }
}
