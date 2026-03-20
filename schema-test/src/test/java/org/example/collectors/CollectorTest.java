package org.example.collectors;

import com.networknt.schema.*;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class CollectorTest {

    private static final String SCHEMA = "{\n" +
            "  \"type\": \"object\",\n" +
            "  \"properties\": {\n" +
            "    \"name\": { \"type\": \"string\" },\n" +
            "    \"age\": { \"type\": \"integer\" }\n" +
            "  },\n" +
            "  \"required\": [\"name\", \"age\"]\n" +
            "}";

    @Test
    void collectorContext_isAvailable() {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SCHEMA);

        final boolean[] contextFound = { false };
        schema.validate("{\"name\":\"Alice\",\"age\":30}", InputFormat.JSON,
                (Consumer<ExecutionContext>) ctx -> {
                    contextFound[0] = ctx.getCollectorContext() != null;
                });

        assertTrue(contextFound[0]);
    }

    @Test
    void propertyCollector_collectAndCombine() {
        CollectorExample.PropertyCollector collector = new CollectorExample.PropertyCollector();
        collector.addProperty("name");
        collector.addProperty("age");
        collector.combine("email");

        var collected = collector.collect();
        assertEquals(3, collected.size());
        assertTrue(collected.contains("name"));
        assertTrue(collected.contains("age"));
        assertTrue(collected.contains("email"));
    }

    @Test
    void namedCollectors_addAndRetrieve() {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SCHEMA);

        final String[] retrievedValue = { null };
        schema.validate("{\"name\":\"Alice\",\"age\":30}", InputFormat.JSON,
                (Consumer<ExecutionContext>) ctx -> {
                    CollectorContext cc = ctx.getCollectorContext();
                    cc.add("myKey", "myValue");
                    retrievedValue[0] = (String) cc.get("myKey");
                });

        assertEquals("myValue", retrievedValue[0]);
    }
}
