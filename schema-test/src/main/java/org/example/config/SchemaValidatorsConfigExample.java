package org.example.config;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.PathType;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Locale;
import java.util.Set;

/**
 * Demonstrates configuring validation behaviour using SchemaValidatorsConfig.
 *
 * In 2.x these configurations migrate to:
 * - SchemaValidatorsConfig -> SchemaRegistryConfig (most options)
 * - SchemaValidatorsConfig -> WalkConfig (walk listeners,
 * applyDefaultsStrategy)
 * - SchemaValidatorsConfig -> ExecutionConfig (readOnly, writeOnly)
 *
 * Key options demonstrated:
 * - formatAssertionsEnabled
 * - failFast
 * - pathType
 * - locale
 * - typeLoose / losslessNarrowing
 * - cacheRefs
 * - preloadJsonSchema
 */
public class SchemaValidatorsConfigExample {

    /**
     * Enable format assertions. By default, after Draft 2019-09, format is
     * annotation-only.
     * Uses: SchemaValidatorsConfig.builder().formatAssertionsEnabled(true)
     *
     * In 2.x: SchemaRegistryConfig.builder().formatAssertionsEnabled(true)
     */
    public Set<ValidationMessage> validateWithFormatAssertions(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .formatAssertionsEnabled(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Disable format assertions (default for Draft 2020-12).
     */
    public Set<ValidationMessage> validateWithoutFormatAssertions(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .formatAssertionsEnabled(false)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Use JSON Pointer path type in error messages.
     * Uses: SchemaValidatorsConfig.builder().pathType(PathType.JSON_POINTER)
     *
     * In 2.x: SchemaRegistryConfig.builder().pathType(PathType.JSON_POINTER)
     */
    public Set<ValidationMessage> validateWithJsonPointerPath(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .pathType(PathType.JSON_POINTER)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Use JSONPath path type in error messages.
     * Uses: PathType.JSON_PATH
     */
    public Set<ValidationMessage> validateWithJsonPath(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .pathType(PathType.JSON_PATH)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Use a custom locale for validation messages.
     * Uses: SchemaValidatorsConfig.builder().locale(Locale)
     *
     * In 2.x: SchemaRegistryConfig.builder().locale(Locale)
     */
    public Set<ValidationMessage> validateWithLocale(String schemaContent, String instanceContent, Locale locale) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .locale(locale)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Enable type-loose mode which allows strings to be coerced to numbers, etc.
     * Uses: SchemaValidatorsConfig.builder().typeLoose(true)
     *
     * In 2.x: SchemaRegistryConfig.builder().typeLoose(true)
     */
    public Set<ValidationMessage> validateWithTypeLoose(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .typeLoose(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Enable lossless narrowing for numeric types.
     * Uses: SchemaValidatorsConfig.builder().losslessNarrowing(true)
     *
     * In 2.x: SchemaRegistryConfig.builder().losslessNarrowing(true)
     * Note: javaSemantics is removed in 2.x as it did the same thing.
     */
    public Set<ValidationMessage> validateWithLosslessNarrowing(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .losslessNarrowing(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Enable caching of $ref resolved schemas.
     * Uses: SchemaValidatorsConfig.builder().cacheRefs(true)
     *
     * In 2.x: SchemaRegistryConfig.builder().cacheRefs(true)
     */
    public Set<ValidationMessage> validateWithCachedRefs(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .cacheRefs(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Preload the schema tree eagerly.
     * Uses: SchemaValidatorsConfig.builder().preloadJsonSchema(true)
     *
     * In 2.x: SchemaRegistryConfig.builder().preloadJsonSchema(true)
     */
    public Set<ValidationMessage> validateWithPreload(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .preloadJsonSchema(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Combines multiple configuration options together.
     */
    public Set<ValidationMessage> validateWithCombinedConfig(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .formatAssertionsEnabled(true)
                .pathType(PathType.JSON_POINTER)
                .locale(Locale.ENGLISH)
                .typeLoose(false)
                .losslessNarrowing(true)
                .cacheRefs(true)
                .preloadJsonSchema(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    public static void main(String[] args) {
        SchemaValidatorsConfigExample example = new SchemaValidatorsConfigExample();

        String schema = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"email\": { \"type\": \"string\", \"format\": \"email\" },\n" +
                "    \"count\": { \"type\": \"integer\" }\n" +
                "  },\n" +
                "  \"required\": [\"email\", \"count\"]\n" +
                "}";

        String validInstance = "{\"email\": \"test@example.com\", \"count\": 5}";
        String invalidFormat = "{\"email\": \"not-an-email\", \"count\": 5}";
        String typeCoercible = "{\"email\": \"test@example.com\", \"count\": \"5\"}";

        // Format assertions enabled - should catch bad email
        Set<ValidationMessage> formatErrors = example.validateWithFormatAssertions(schema, invalidFormat);
        System.out.println("Format assertions enabled: " + formatErrors);

        // Format assertions disabled - should NOT catch bad email
        Set<ValidationMessage> noFormatErrors = example.validateWithoutFormatAssertions(schema, invalidFormat);
        System.out.println("Format assertions disabled: " + noFormatErrors);

        // Type loose - string "5" should be accepted as integer
        Set<ValidationMessage> looseErrors = example.validateWithTypeLoose(schema, typeCoercible);
        System.out.println("Type loose with string number: " + looseErrors);

        // JSON Pointer path
        Set<ValidationMessage> pointerErrors = example.validateWithJsonPointerPath(schema, invalidFormat);
        System.out.println("JSON Pointer path: " + pointerErrors);
    }
}
