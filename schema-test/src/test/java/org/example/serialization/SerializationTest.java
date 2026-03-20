package org.example.serialization;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.*;
import com.networknt.schema.serialization.DefaultJsonNodeReader;
import com.networknt.schema.serialization.JsonMapperFactory;
import com.networknt.schema.serialization.JsonNodeReader;
import com.networknt.schema.serialization.YamlMapperFactory;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SerializationTest {

    @Test
    void jsonMapperFactory_returnsMapper() {
        ObjectMapper mapper = JsonMapperFactory.getInstance();
        assertNotNull(mapper);
    }

    @Test
    void yamlMapperFactory_returnsMapper() {
        ObjectMapper mapper = YamlMapperFactory.getInstance();
        assertNotNull(mapper);
    }

    @Test
    void defaultReader_readsJson() throws Exception {
        JsonNodeReader reader = DefaultJsonNodeReader.builder().build();
        JsonNode node = reader.readTree("{\"key\":\"value\"}", InputFormat.JSON);
        assertEquals("value", node.get("key").asText());
    }

    @Test
    void defaultReader_readsYaml() throws Exception {
        JsonNodeReader reader = DefaultJsonNodeReader.builder().build();
        JsonNode node = reader.readTree("name: Alice\nage: 30", InputFormat.YAML);
        assertEquals("Alice", node.get("name").asText());
        assertEquals(30, node.get("age").asInt());
    }

    @Test
    void defaultReader_readsJsonStream() throws Exception {
        JsonNodeReader reader = DefaultJsonNodeReader.builder().build();
        byte[] bytes = "{\"from\":\"stream\"}".getBytes(StandardCharsets.UTF_8);
        JsonNode node = reader.readTree(new ByteArrayInputStream(bytes), InputFormat.JSON);
        assertEquals("stream", node.get("from").asText());
    }

    @Test
    void customReader_wiredIntoFactory_validates() {
        JsonNodeReader reader = DefaultJsonNodeReader.builder()
                .jsonMapper(new ObjectMapper())
                .build();
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                builder -> builder.jsonNodeReader(reader));

        JsonSchema schema = factory.getSchema("{\"type\":\"object\",\"properties\":{\"n\":{\"type\":\"string\"}}}");
        Set<ValidationMessage> errors = schema.validate("{\"n\":\"hello\"}", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }

    @Test
    void customReader_yamlValidation() {
        JsonNodeReader reader = DefaultJsonNodeReader.builder()
                .jsonMapper(JsonMapperFactory.getInstance())
                .yamlMapper(YamlMapperFactory.getInstance())
                .build();
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                builder -> builder.jsonNodeReader(reader));

        JsonSchema schema = factory.getSchema("{\"type\":\"object\",\"properties\":{\"n\":{\"type\":\"string\"}}}");
        Set<ValidationMessage> errors = schema.validate("n: hello", InputFormat.YAML);
        assertTrue(errors.isEmpty());
    }
}
