package org.example.result;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.*;
import com.networknt.schema.output.OutputUnit;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ResultTest {

    private static final ObjectMapper mapper = new ObjectMapper();
    private static JsonSchema schema;

    @BeforeAll
    static void setup() {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        schema = factory.getSchema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\", \"minLength\": 2 },\n" +
                "    \"age\": { \"type\": \"integer\", \"minimum\": 0 }\n" +
                "  },\n" +
                "  \"required\": [\"name\"]\n" +
                "}");
    }

    @Test
    void walk_validData_noMessages() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"Alice\",\"age\":30}");
        ValidationResult result = schema.walk(data, true);
        assertTrue(result.getValidationMessages().isEmpty());
    }

    @Test
    void walk_invalidData_hasMessages() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"A\",\"age\":-1}");
        ValidationResult result = schema.walk(data, true);
        assertTrue(result.getValidationMessages().size() >= 2);
    }

    @Test
    void validate_validData_noErrors() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"Alice\",\"age\":30}");
        Set<ValidationMessage> errors = schema.validate(data);
        assertTrue(errors.isEmpty());
    }

    @Test
    void validate_invalidData_hasErrors() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"A\",\"age\":-1}");
        Set<ValidationMessage> errors = schema.validate(data);
        assertTrue(errors.size() >= 2);

        for (ValidationMessage msg : errors) {
            assertNotNull(msg.getType());
            assertNotNull(msg.getInstanceLocation());
            assertNotNull(msg.getSchemaLocation());
            assertNotNull(msg.getEvaluationPath());
        }
    }

    @Test
    void listOutput_invalid_hasDetails() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"A\",\"age\":-1}");
        OutputUnit list = schema.validate(data, OutputFormat.LIST);
        assertFalse(list.isValid());
        assertNotNull(list.getDetails());
        assertFalse(list.getDetails().isEmpty());
    }

    @Test
    void hierarchicalOutput_invalid_hasDetails() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"A\",\"age\":-1}");
        OutputUnit hier = schema.validate(data, OutputFormat.HIERARCHICAL);
        assertFalse(hier.isValid());
        assertNotNull(hier.getDetails());
    }
}
