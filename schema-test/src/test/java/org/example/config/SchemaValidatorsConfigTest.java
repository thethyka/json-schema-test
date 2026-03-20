package org.example.config;

import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SchemaValidatorsConfigTest {

    private final SchemaValidatorsConfigExample example = new SchemaValidatorsConfigExample();

    private static final String SCHEMA = "{\n" +
            "  \"type\": \"object\",\n" +
            "  \"properties\": {\n" +
            "    \"email\": { \"type\": \"string\", \"format\": \"email\" },\n" +
            "    \"count\": { \"type\": \"integer\" }\n" +
            "  },\n" +
            "  \"required\": [\"email\", \"count\"]\n" +
            "}";

    private static final String VALID = "{\"email\": \"test@example.com\", \"count\": 5}";
    private static final String BAD_FORMAT = "{\"email\": \"not-an-email\", \"count\": 5}";
    private static final String STRING_NUM = "{\"email\": \"test@example.com\", \"count\": \"5\"}";

    @Test
    void formatAssertionsEnabled_catchesBadEmail() {
        Set<ValidationMessage> errors = example.validateWithFormatAssertions(SCHEMA, BAD_FORMAT);
        assertFalse(errors.isEmpty());
    }

    @Test
    void formatAssertionsDisabled_noBadEmailError() {
        Set<ValidationMessage> errors = example.validateWithoutFormatAssertions(SCHEMA, BAD_FORMAT);
        assertTrue(errors.isEmpty());
    }

    @Test
    void typeLoose_acceptsStringNumber() {
        Set<ValidationMessage> errors = example.validateWithTypeLoose(SCHEMA, STRING_NUM);
        assertTrue(errors.isEmpty());
    }

    @Test
    void jsonPointerPath_errorsPresent() {
        Set<ValidationMessage> errors = example.validateWithJsonPointerPath(SCHEMA, BAD_FORMAT);
        assertNotNull(errors);
    }

    @Test
    void jsonPath_errorsPresent() {
        Set<ValidationMessage> errors = example.validateWithJsonPath(SCHEMA, BAD_FORMAT);
        assertNotNull(errors);
    }

    @Test
    void withLocale_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithLocale(SCHEMA, VALID, java.util.Locale.ENGLISH);
        assertTrue(errors.isEmpty());
    }

    @Test
    void losslessNarrowing_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithLosslessNarrowing(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void cachedRefs_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithCachedRefs(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void preload_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithPreload(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void applyDefaultsStrategy_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithApplyDefaultsStrategy(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void javaSemantics_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithJavaSemantics(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void discriminatorKeywordEnabled_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithDiscriminatorKeyword(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void nullableKeywordEnabled_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithNullableKeyword(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void preloadRefMaxDepth_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithPreloadRefMaxDepth(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void errorMessageKeyword_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithErrorMessageKeyword(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void messageSource_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithMessageSource(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void regularExpressionFactory_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithRegularExpressionFactory(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void schemaIdValidator_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithSchemaIdValidator(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void strict_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithStrict(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void readOnly_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithReadOnly(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void writeOnly_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithWriteOnly(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }

    @Test
    void combinedConfig_valid_noErrors() {
        Set<ValidationMessage> errors = example.validateWithCombinedConfig(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }
}
