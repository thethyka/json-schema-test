package org.example.basic;

import com.networknt.schema.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BasicValidationTest {

    private final BasicValidation example = new BasicValidation();

    private static final String SCHEMA = "{\n" +
            "  \"type\": \"object\",\n" +
            "  \"properties\": {\n" +
            "    \"name\": { \"type\": \"string\" },\n" +
            "    \"age\": { \"type\": \"integer\", \"minimum\": 0 }\n" +
            "  },\n" +
            "  \"required\": [\"name\", \"age\"]\n" +
            "}";

    @Test
    void validInstance_returnsNoErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateWithJsonNode(SCHEMA,
                "{\"name\": \"Alice\", \"age\": 30}");
        assertTrue(errors.isEmpty());
    }

    @Test
    void missingRequiredField_returnsErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateWithJsonNode(SCHEMA,
                "{\"name\": \"Bob\"}");
        assertFalse(errors.isEmpty());
    }

    @Test
    void validateWithInputFormat_sameResultAsJsonNode() throws Exception {
        String invalid = "{\"name\": \"Bob\"}";
        Set<ValidationMessage> jsonNodeErrors = example.validateWithJsonNode(SCHEMA, invalid);
        Set<ValidationMessage> inputFormatErrors = example.validateWithInputFormat(SCHEMA, invalid);
        assertEquals(jsonNodeErrors.size(), inputFormatErrors.size());
    }

    @Test
    void validateYamlInput_validYaml_noErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateYamlInput(SCHEMA,
                "name: Alice\nage: 30");
        assertTrue(errors.isEmpty());
    }

    @Test
    void isValid_validInstance_returnsTrue() throws Exception {
        assertTrue(example.isValid(SCHEMA, "{\"name\": \"Alice\", \"age\": 30}"));
    }

    @Test
    void isValid_invalidInstance_returnsFalse() throws Exception {
        assertFalse(example.isValid(SCHEMA, "{\"name\": \"Bob\"}"));
    }

    @Test
    void validateWithConfig_validInstance_noErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateWithConfig(SCHEMA,
                "{\"name\": \"Alice\", \"age\": 30}");
        assertTrue(errors.isEmpty());
    }
}
