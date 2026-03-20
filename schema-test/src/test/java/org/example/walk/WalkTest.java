package org.example.walk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.*;
import com.networknt.schema.walk.JsonSchemaWalkListener;
import com.networknt.schema.walk.WalkEvent;
import com.networknt.schema.walk.WalkFlow;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WalkTest {

    private static final ObjectMapper mapper = new ObjectMapper();

    private static final String SCHEMA = "{\n" +
            "  \"type\": \"object\",\n" +
            "  \"properties\": {\n" +
            "    \"name\": { \"type\": \"string\" },\n" +
            "    \"age\": { \"type\": \"integer\" }\n" +
            "  },\n" +
            "  \"required\": [\"name\"]\n" +
            "}";

    @Test
    void walk_validData_withValidation_noErrors() throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SCHEMA);
        JsonNode data = mapper.readTree("{\"name\":\"Alice\",\"age\":30}");

        ValidationResult result = schema.walk(data, true);
        assertTrue(result.getValidationMessages().isEmpty());
    }

    @Test
    void walk_invalidData_withValidation_hasErrors() throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SCHEMA);
        JsonNode data = mapper.readTree("{\"name\":123,\"age\":\"notAnInt\"}");

        ValidationResult result = schema.walk(data, true);
        assertTrue(result.getValidationMessages().size() >= 2);
    }

    @Test
    void walk_withoutValidation_noErrors() throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SCHEMA);
        JsonNode data = mapper.readTree("{\"name\":123}");

        ValidationResult result = schema.walk(data, false);
        assertTrue(result.getValidationMessages().isEmpty());
    }

    @Test
    void walk_nullData_succeeds() throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SCHEMA);

        ValidationResult result = schema.walk(null, false);
        assertNotNull(result);
    }

    @Test
    void propertyWalkListener_fires() throws Exception {
        List<String> walked = new ArrayList<>();

        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .propertyWalkListener(new JsonSchemaWalkListener() {
                    @Override
                    public WalkFlow onWalkStart(WalkEvent event) {
                        walked.add(event.getInstanceLocation().toString());
                        return WalkFlow.CONTINUE;
                    }

                    @Override
                    public void onWalkEnd(WalkEvent event, Set<ValidationMessage> errors) {
                    }
                })
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SCHEMA, config);
        JsonNode data = mapper.readTree("{\"name\":\"Alice\",\"age\":30}");

        schema.walk(data, true);
        assertFalse(walked.isEmpty(), "Property walk listener should have fired");
    }
}
