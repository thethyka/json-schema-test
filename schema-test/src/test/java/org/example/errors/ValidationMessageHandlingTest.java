package org.example.errors;

import com.networknt.schema.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ValidationMessageHandlingTest {

    private final ValidationMessageHandling example = new ValidationMessageHandling();

    private static final String SCHEMA = "{\n" +
            "  \"type\": \"object\",\n" +
            "  \"properties\": {\n" +
            "    \"name\": { \"type\": \"string\", \"minLength\": 2 },\n" +
            "    \"email\": { \"type\": \"string\", \"format\": \"email\" },\n" +
            "    \"age\": { \"type\": \"integer\", \"minimum\": 0 },\n" +
            "    \"tags\": { \"type\": \"array\", \"items\": { \"type\": \"string\" } }\n" +
            "  },\n" +
            "  \"required\": [\"name\", \"email\", \"age\"]\n" +
            "}";

    @Test
    void inspectValidationMessages_multipleErrors() {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .formatAssertionsEnabled(true)
                .build();
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SCHEMA, config);

        Set<ValidationMessage> errors = schema.validate(
                "{\"name\":\"A\",\"age\":-5,\"tags\":[123,true]}", InputFormat.JSON);
        assertTrue(errors.size() >= 3, "Expected errors for minLength, minimum, required(email), type(tags items)");

        for (ValidationMessage error : errors) {
            assertNotNull(error.getInstanceLocation());
            assertNotNull(error.getSchemaLocation());
            assertNotNull(error.getType());
            assertNotNull(error.getMessage());
            assertFalse(error.getMessage().isEmpty());
            assertNotNull(error.getEvaluationPath());
        }
    }

    @Test
    void filterByType_required() {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .formatAssertionsEnabled(true)
                .build();
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SCHEMA, config);

        Set<ValidationMessage> errors = schema.validate(
                "{\"name\":\"A\",\"age\":-5,\"tags\":[123]}", InputFormat.JSON);
        long requiredCount = errors.stream()
                .filter(msg -> "required".equals(msg.getType()))
                .count();
        assertTrue(requiredCount > 0, "Should have at least one required error");
    }
}
