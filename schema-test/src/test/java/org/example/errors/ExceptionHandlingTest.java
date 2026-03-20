package org.example.errors;

import com.networknt.schema.JsonSchemaException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionHandlingTest {

    private final ExceptionHandling example = new ExceptionHandling();

    @Test
    void invalidJson_handledInternally() {
        // handleJsonSchemaException catches internally, so no exception propagates
        assertDoesNotThrow(example::handleJsonSchemaException);
        // safeValidate returns false for bad schema
        assertFalse(example.safeValidate("{ not valid json }}}", "{\"x\": 1}"));
    }

    @Test
    void safeValidate_validInput_returnsTrue() {
        assertTrue(example.safeValidate(
                "{\"type\": \"object\", \"properties\": {\"x\": {\"type\": \"integer\"}}}",
                "{\"x\": 42}"));
    }

    @Test
    void safeValidate_invalidInput_returnsFalse() {
        assertFalse(example.safeValidate(
                "{\"type\": \"object\", \"properties\": {\"x\": {\"type\": \"integer\"}}, \"required\": [\"x\"]}",
                "{}"));
    }
}
