package org.example.output;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.*;
import com.networknt.schema.output.OutputUnit;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class OutputFormatTest {

    private static JsonSchema schema;
    private static final ObjectMapper mapper = new ObjectMapper();

    @BeforeAll
    static void setup() {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        schema = factory.getSchema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\", \"minLength\": 2 },\n" +
                "    \"age\": { \"type\": \"integer\", \"minimum\": 0 },\n" +
                "    \"role\": { \"type\": \"string\", \"enum\": [\"admin\",\"user\"] }\n" +
                "  },\n" +
                "  \"required\": [\"name\", \"age\", \"role\"]\n" +
                "}");
    }

    @Test
    void defaultFormat_valid_empty() throws Exception {
        Set<ValidationMessage> errors = schema.validate(
                mapper.readTree("{\"name\":\"Alice\",\"age\":25,\"role\":\"admin\"}"));
        assertTrue(errors.isEmpty());
    }

    @Test
    void defaultFormat_invalid_hasErrors() throws Exception {
        Set<ValidationMessage> errors = schema.validate(
                mapper.readTree("{\"name\":\"A\",\"age\":-5,\"role\":\"guest\"}"));
        assertTrue(errors.size() >= 3);
    }

    @Test
    void booleanFormat_valid_true() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"Alice\",\"age\":25,\"role\":\"admin\"}");
        boolean valid = schema.validate(data, OutputFormat.BOOLEAN);
        assertTrue(valid);
    }

    @Test
    void booleanFormat_invalid_false() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"A\",\"age\":-5,\"role\":\"guest\"}");
        boolean valid = schema.validate(data, OutputFormat.BOOLEAN);
        assertFalse(valid);
    }

    @Test
    void flagFormat_valid() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"Alice\",\"age\":25,\"role\":\"admin\"}");
        var flag = schema.validate(data, OutputFormat.FLAG);
        assertTrue(flag.isValid());
    }

    @Test
    void flagFormat_invalid() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"A\",\"age\":-5,\"role\":\"guest\"}");
        var flag = schema.validate(data, OutputFormat.FLAG);
        assertFalse(flag.isValid());
    }

    @Test
    void listFormat_invalid_hasDetails() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"A\",\"age\":-5,\"role\":\"guest\"}");
        OutputUnit list = schema.validate(data, OutputFormat.LIST);
        assertFalse(list.isValid());
        assertNotNull(list.getDetails());
        assertFalse(list.getDetails().isEmpty());
    }

    @Test
    void hierarchicalFormat_invalid_hasDetails() throws Exception {
        JsonNode data = mapper.readTree("{\"name\":\"A\",\"age\":-5,\"role\":\"guest\"}");
        OutputUnit hier = schema.validate(data, OutputFormat.HIERARCHICAL);
        assertFalse(hier.isValid());
        assertNotNull(hier.getDetails());
    }
}
