package org.example.basic;

import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SchemaFromStringTest {

    private final SchemaFromString example = new SchemaFromString();

    @Test
    void validInstance_noErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateUsingStringSchema(
                "{\"id\":1,\"name\":\"Test\",\"active\":true}");
        assertTrue(errors.isEmpty());
    }

    @Test
    void invalidType_hasErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateUsingStringSchema(
                "{\"id\":\"not-a-number\",\"name\":\"Test\"}");
        assertFalse(errors.isEmpty());
    }

    @Test
    void jsonNodeSchema_validInput_noErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateUsingJsonNodeSchema(
                "{\"temperature\":25.5,\"unit\":\"celsius\"}");
        assertTrue(errors.isEmpty());
    }

    @Test
    void complexInlineSchema_validOrder_noErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateComplexInlineSchema(
                "{\"orderId\":\"ORD-001\",\"items\":[{\"sku\":\"A\",\"quantity\":1,\"price\":10.0}]," +
                        "\"status\":\"pending\"}");
        assertTrue(errors.isEmpty());
    }

    @Test
    void noAdditionalProperties_extraProperty_hasErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateNoAdditionalProperties(
                "{\"x\":1,\"y\":2,\"z\":3}");
        assertFalse(errors.isEmpty());
    }
}
