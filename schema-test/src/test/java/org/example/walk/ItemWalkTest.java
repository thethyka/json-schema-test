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

class ItemWalkTest {

    private static final ObjectMapper mapper = new ObjectMapper();

    private static final String SCHEMA = "{\n" +
            "  \"type\": \"object\",\n" +
            "  \"properties\": {\n" +
            "    \"tags\": { \"type\": \"array\", \"items\": { \"type\": \"string\" } },\n" +
            "    \"scores\": { \"type\": \"array\", \"items\": { \"type\": \"integer\" } }\n" +
            "  }\n" +
            "}";

    @Test
    void itemWalkListener_firesForArrayItems() throws Exception {
        List<String> itemPaths = new ArrayList<>();

        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .itemWalkListener(new JsonSchemaWalkListener() {
                    @Override
                    public WalkFlow onWalkStart(WalkEvent event) {
                        itemPaths.add(event.getInstanceLocation().toString());
                        return WalkFlow.CONTINUE;
                    }

                    @Override
                    public void onWalkEnd(WalkEvent event, Set<ValidationMessage> errors) {
                    }
                })
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SCHEMA, config);
        JsonNode data = mapper.readTree("{\"tags\":[\"alpha\",\"beta\"],\"scores\":[10,20]}");

        schema.walk(data, true);
        assertFalse(itemPaths.isEmpty(), "Item walk listener should fire for array items");
    }
}
