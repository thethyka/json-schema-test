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

class KeywordWalkTest {

    private static final ObjectMapper mapper = new ObjectMapper();

    private static final String SCHEMA = "{\n" +
            "  \"type\": \"object\",\n" +
            "  \"properties\": {\n" +
            "    \"name\": { \"type\": \"string\" }\n" +
            "  },\n" +
            "  \"required\": [\"name\"]\n" +
            "}";

    @Test
    void keywordWalkListener_forType_fires() throws Exception {
        List<String> typeKeywords = new ArrayList<>();

        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .keywordWalkListener("type", new JsonSchemaWalkListener() {
                    @Override
                    public WalkFlow onWalkStart(WalkEvent event) {
                        typeKeywords.add(event.getKeyword());
                        return WalkFlow.CONTINUE;
                    }

                    @Override
                    public void onWalkEnd(WalkEvent event, Set<ValidationMessage> errors) {
                    }
                })
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SCHEMA, config);
        JsonNode data = mapper.readTree("{\"name\":\"Alice\"}");

        schema.walk(data, true);
        assertFalse(typeKeywords.isEmpty(), "Type keyword walk listener should have fired");
        assertTrue(typeKeywords.stream().allMatch("type"::equals));
    }
}
