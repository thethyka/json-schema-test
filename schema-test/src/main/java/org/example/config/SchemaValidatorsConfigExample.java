package org.example.config;

import com.networknt.schema.ApplyDefaultsStrategy;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.JsonSchemaIdValidator;
import com.networknt.schema.InputFormat;
import com.networknt.schema.PathType;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.i18n.DefaultMessageSource;
import com.networknt.schema.i18n.MessageSource;
import com.networknt.schema.regex.JDKRegularExpressionFactory;
import com.networknt.schema.regex.RegularExpressionFactory;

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

    // =====================================================================
    // Missing config properties that migrate or are removed in 2.x
    // =====================================================================

    /**
     * Apply defaults strategy for walk operations.
     * Uses: SchemaValidatorsConfig.builder().applyDefaultsStrategy(...)
     *
     * In 2.x: Migrates to com.networknt.schema.walk.WalkConfig
     */
    public Set<ValidationMessage> validateWithApplyDefaultsStrategy(String schemaContent, String instanceContent) {
        ApplyDefaultsStrategy strategy = new ApplyDefaultsStrategy(true, true, true);
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .applyDefaultsStrategy(strategy)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Enable javaSemantics for type coercion.
     * Uses: SchemaValidatorsConfig.builder().javaSemantics(true)
     *
     * In 2.x: Removed (same as losslessNarrowing).
     */
    public Set<ValidationMessage> validateWithJavaSemantics(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .javaSemantics(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Enable discriminator keyword support (OpenAPI).
     * Uses: SchemaValidatorsConfig.builder().discriminatorKeywordEnabled(true)
     *
     * In 2.x: Removed. Dialect must contain a discriminator keyword.
     */
    public Set<ValidationMessage> validateWithDiscriminatorKeyword(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .discriminatorKeywordEnabled(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Enable nullable keyword support (OpenAPI).
     * Uses: SchemaValidatorsConfig.builder().nullableKeywordEnabled(true)
     *
     * In 2.x: Removed. Dialect must contain a nullable keyword.
     */
    public Set<ValidationMessage> validateWithNullableKeyword(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .nullableKeywordEnabled(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Set preloadJsonSchemaRefMaxNestingDepth for ref preloading.
     * Uses:
     * SchemaValidatorsConfig.builder().preloadJsonSchemaRefMaxNestingDepth(int)
     *
     * In 2.x: Removed. No longer needed.
     */
    public Set<ValidationMessage> validateWithPreloadRefMaxDepth(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .preloadJsonSchema(true)
                .preloadJsonSchemaRefMaxNestingDepth(10)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Set errorMessageKeyword for custom error messages in schemas.
     * Uses: SchemaValidatorsConfig.builder().errorMessageKeyword(String)
     *
     * In 2.x: Migrates to com.networknt.schema.SchemaRegistryConfig
     */
    public Set<ValidationMessage> validateWithErrorMessageKeyword(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .errorMessageKeyword("errorMessage")
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Set custom MessageSource for localized validation messages.
     * Uses: SchemaValidatorsConfig.builder().messageSource(MessageSource)
     *
     * In 2.x: Migrates to com.networknt.schema.SchemaRegistryConfig
     */
    public Set<ValidationMessage> validateWithMessageSource(String schemaContent, String instanceContent) {
        MessageSource messageSource = DefaultMessageSource.getInstance();
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .messageSource(messageSource)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Set custom RegularExpressionFactory.
     * Uses: SchemaValidatorsConfig.builder().regularExpressionFactory(...)
     *
     * In 2.x: Migrates to com.networknt.schema.SchemaRegistryConfig
     */
    public Set<ValidationMessage> validateWithRegularExpressionFactory(String schemaContent, String instanceContent) {
        RegularExpressionFactory regexFactory = JDKRegularExpressionFactory.getInstance();
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .regularExpressionFactory(regexFactory)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Set custom JsonSchemaIdValidator.
     * Uses: SchemaValidatorsConfig.builder().schemaIdValidator(...)
     *
     * In 2.x: Migrates to com.networknt.schema.SchemaRegistryConfig
     */
    public Set<ValidationMessage> validateWithSchemaIdValidator(String schemaContent, String instanceContent) {
        JsonSchemaIdValidator idValidator = JsonSchemaIdValidator.DEFAULT;
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .schemaIdValidator(idValidator)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Set strict mode for specific keywords.
     * Uses: SchemaValidatorsConfig.builder().strict(String, boolean)
     *
     * In 2.x: Migrates to com.networknt.schema.SchemaRegistryConfig
     */
    public Set<ValidationMessage> validateWithStrict(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .strict("type", true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Set readOnly flag on config (applies to all validations).
     * Uses: SchemaValidatorsConfig.builder().readOnly(Boolean)
     *
     * In 2.x: Migrates to com.networknt.schema.ExecutionConfig
     */
    public Set<ValidationMessage> validateWithReadOnly(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .readOnly(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Set writeOnly flag on config (applies to all validations).
     * Uses: SchemaValidatorsConfig.builder().writeOnly(Boolean)
     *
     * In 2.x: Migrates to com.networknt.schema.ExecutionConfig
     */
    public Set<ValidationMessage> validateWithWriteOnly(String schemaContent, String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .writeOnly(true)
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

        // Apply defaults strategy
        Set<ValidationMessage> defaultsErrors = example.validateWithApplyDefaultsStrategy(schema, validInstance);
        System.out.println("ApplyDefaultsStrategy: " + defaultsErrors.size() + " errors");

        // javaSemantics (removed in 2.x)
        Set<ValidationMessage> javaSemErrors = example.validateWithJavaSemantics(schema, validInstance);
        System.out.println("javaSemantics: " + javaSemErrors.size() + " errors");

        // discriminatorKeywordEnabled (removed in 2.x)
        Set<ValidationMessage> discErrors = example.validateWithDiscriminatorKeyword(schema, validInstance);
        System.out.println("discriminatorKeywordEnabled: " + discErrors.size() + " errors");

        // nullableKeywordEnabled (removed in 2.x)
        Set<ValidationMessage> nullableErrors = example.validateWithNullableKeyword(schema, validInstance);
        System.out.println("nullableKeywordEnabled: " + nullableErrors.size() + " errors");

        // preloadJsonSchemaRefMaxNestingDepth (removed in 2.x)
        Set<ValidationMessage> preloadRefErrors = example.validateWithPreloadRefMaxDepth(schema, validInstance);
        System.out.println("preloadJsonSchemaRefMaxNestingDepth: " + preloadRefErrors.size() + " errors");

        // errorMessageKeyword
        Set<ValidationMessage> errMsgErrors = example.validateWithErrorMessageKeyword(schema, validInstance);
        System.out.println("errorMessageKeyword: " + errMsgErrors.size() + " errors");

        // messageSource
        Set<ValidationMessage> msgSrcErrors = example.validateWithMessageSource(schema, validInstance);
        System.out.println("messageSource: " + msgSrcErrors.size() + " errors");

        // regularExpressionFactory
        Set<ValidationMessage> regexErrors = example.validateWithRegularExpressionFactory(schema, validInstance);
        System.out.println("regularExpressionFactory: " + regexErrors.size() + " errors");

        // schemaIdValidator
        Set<ValidationMessage> idValErrors = example.validateWithSchemaIdValidator(schema, validInstance);
        System.out.println("schemaIdValidator: " + idValErrors.size() + " errors");

        // strict
        Set<ValidationMessage> strictErrors = example.validateWithStrict(schema, validInstance);
        System.out.println("strict: " + strictErrors.size() + " errors");

        // readOnly (migrates to ExecutionConfig in 2.x)
        Set<ValidationMessage> readOnlyErrors = example.validateWithReadOnly(schema, validInstance);
        System.out.println("readOnly: " + readOnlyErrors.size() + " errors");

        // writeOnly (migrates to ExecutionConfig in 2.x)
        Set<ValidationMessage> writeOnlyErrors = example.validateWithWriteOnly(schema, validInstance);
        System.out.println("writeOnly: " + writeOnlyErrors.size() + " errors");
    }
}
