package org.example.config;

import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ExecutionContextTest {

    private final ExecutionContextExample example = new ExecutionContextExample();

    private static final String SCHEMA = "{\n" +
            "  \"type\": \"object\",\n" +
            "  \"properties\": {\n" +
            "    \"name\": { \"type\": \"string\" },\n" +
            "    \"email\": { \"type\": \"string\", \"format\": \"email\" },\n" +
            "    \"age\": { \"type\": \"integer\", \"minimum\": 0 }\n" +
            "  },\n" +
            "  \"required\": [\"name\", \"email\", \"age\"]\n" +
            "}";

    private static final String VALID = "{\"name\": \"Alice\", \"email\": \"alice@example.com\", \"age\": 25}";
    private static final String INVALID = "{\"name\": 123, \"email\": \"bad\", \"age\": -5}";

    @Test
    void validateWithCustomizer_invalidInput_hasErrors() {
        Set<ValidationMessage> errors = example.validateWithCustomizer(SCHEMA, INVALID);
        assertFalse(errors.isEmpty());
        assertTrue(errors.size() >= 3, "Expected type, format, minimum errors");
    }

    @Test
    void validateWithConsumer_invalidInput_hasErrors() {
        Set<ValidationMessage> errors = example.validateWithConsumer(SCHEMA, INVALID);
        assertFalse(errors.isEmpty());
    }

    @Test
    void validateWithLocaleOverride_hasErrors() {
        Set<ValidationMessage> errors = example.validateWithLocaleOverride(SCHEMA, INVALID, java.util.Locale.FRENCH);
        assertFalse(errors.isEmpty());
    }

    @Test
    void validateWithCombinedExecutionConfig_hasErrors() {
        Set<ValidationMessage> errors = example.validateWithCombinedExecutionConfig(SCHEMA, INVALID);
        assertFalse(errors.isEmpty());
    }

    @Test
    void validateWithCustomizer_validInput_noErrors() {
        Set<ValidationMessage> errors = example.validateWithCustomizer(SCHEMA, VALID);
        assertTrue(errors.isEmpty());
    }
}
