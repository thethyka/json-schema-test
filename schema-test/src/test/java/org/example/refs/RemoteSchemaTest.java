package org.example.refs;

import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RemoteSchemaTest {

    private final RemoteSchemaExample example = new RemoteSchemaExample();

    @Test
    void mappedSchema_validAddress_noErrors() {
        String valid = "{\n" +
                "  \"address\": {\n" +
                "    \"streetAddress\": \"123 Main St\",\n" +
                "    \"city\": \"Springfield\",\n" +
                "    \"state\": \"IL\",\n" +
                "    \"postalCode\": \"62704\",\n" +
                "    \"country\": \"US\"\n" +
                "  }\n" +
                "}";
        Set<ValidationMessage> errors = example.validateWithMappedSchemas(valid);
        assertTrue(errors.isEmpty());
    }

    @Test
    void mappedSchema_invalidAddress_hasErrors() {
        String invalid = "{\n" +
                "  \"address\": {\n" +
                "    \"streetAddress\": \"123 Main St\"\n" +
                "  }\n" +
                "}";
        Set<ValidationMessage> errors = example.validateWithMappedSchemas(invalid);
        assertFalse(errors.isEmpty());
    }

    @Test
    void mappersAndConfig_validPerson_noErrors() {
        String valid = "{\n" +
                "  \"person\": {\n" +
                "    \"firstName\": \"Alice\",\n" +
                "    \"lastName\": \"Smith\",\n" +
                "    \"age\": 30\n" +
                "  }\n" +
                "}";
        Set<ValidationMessage> errors = example.validateWithMappersAndConfig(valid);
        assertTrue(errors.isEmpty());
    }
}
