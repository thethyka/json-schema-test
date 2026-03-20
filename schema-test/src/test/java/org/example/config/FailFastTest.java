package org.example.config;

import com.networknt.schema.FailFastAssertionException;
import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FailFastTest {

    private final FailFastExample example = new FailFastExample();

    private static final String SCHEMA = "{\n" +
            "  \"type\": \"object\",\n" +
            "  \"properties\": {\n" +
            "    \"a\": { \"type\": \"string\", \"minLength\": 5 },\n" +
            "    \"b\": { \"type\": \"integer\", \"minimum\": 10 }\n" +
            "  },\n" +
            "  \"required\": [\"a\", \"b\", \"c\", \"d\"]\n" +
            "}";

    private static final String MULTI_ERROR = "{\"a\": \"x\", \"b\": 1}";

    @Test
    void collectAll_returnsMultipleErrors() {
        Set<ValidationMessage> errors = example.validateCollectAll(SCHEMA, MULTI_ERROR);
        assertTrue(errors.size() >= 4, "Expected at least 4 errors (required c, required d, minLength a, minimum b)");
    }

    @Test
    void failFast_returnsFewerErrorsOrThrows() {
        try {
            Set<ValidationMessage> errors = example.validateFailFast(SCHEMA, MULTI_ERROR);
            assertTrue(errors.size() <= 1, "FailFast should return at most 1 error");
        } catch (FailFastAssertionException e) {
            // Also acceptable — failFast may throw instead of collecting
            assertNotNull(e.getMessage());
        }
    }

    @Test
    void collectAll_returnsMoreThanFailFast() {
        Set<ValidationMessage> allErrors = example.validateCollectAll(SCHEMA, MULTI_ERROR);
        try {
            Set<ValidationMessage> ffErrors = example.validateFailFast(SCHEMA, MULTI_ERROR);
            assertTrue(allErrors.size() > ffErrors.size());
        } catch (FailFastAssertionException e) {
            // FailFast threw — collectAll still has more than 0
            assertTrue(allErrors.size() > 0);
        }
    }
}
