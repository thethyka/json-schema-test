package org.example.formats;

import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FormatValidationTest {

    private final FormatValidationExample example = new FormatValidationExample();

    @Test
    void formatAssertionsEnabled_badEmail_hasErrors() {
        Set<ValidationMessage> errors = example.validateWithFormatAssertionsEnabled(
                "{\"email\": \"not-email\", \"uri\": \":::bad\", \"date\": \"2024-01-01\"}");
        assertFalse(errors.isEmpty());
    }

    @Test
    void formatAssertionsDisabled_badEmail_noErrors() {
        Set<ValidationMessage> errors = example.validateWithFormatAssertionsDisabled(
                "{\"email\": \"not-email\", \"uri\": \":::bad\", \"date\": \"2024-01-01\"}");
        assertTrue(errors.isEmpty());
    }

    @Test
    void validEmail_noErrors() {
        Set<ValidationMessage> errors = example.validateEmailFormat(
                "{\"email\": \"user@example.com\"}");
        assertTrue(errors.isEmpty());
    }

    @Test
    void invalidEmail_hasErrors() {
        Set<ValidationMessage> errors = example.validateEmailFormat(
                "{\"email\": \"not-email\"}");
        assertFalse(errors.isEmpty());
    }

    @Test
    void validDateTime_noErrors() {
        Set<ValidationMessage> errors = example.validateDateTimeFormat(
                "{\"timestamp\": \"2024-01-15T10:30:00Z\", \"date\": \"2024-01-15\"}");
        assertTrue(errors.isEmpty());
    }
}
