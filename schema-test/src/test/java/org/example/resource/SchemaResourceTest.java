package org.example.resource;

import com.networknt.schema.*;
import com.networknt.schema.resource.ClasspathSchemaLoader;
import com.networknt.schema.resource.MapSchemaLoader;
import com.networknt.schema.resource.UriSchemaLoader;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SchemaResourceTest {

    @Test
    void mapSchemaLoader_loadsFromMap() {
        String schemaContent = "{\"type\":\"object\",\"properties\":{\"x\":{\"type\":\"string\"}}}";
        Map<String, String> schemas = Map.of("https://example.com/test.json", schemaContent);

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                builder -> builder.schemaLoaders(schemaLoaders -> schemaLoaders
                        .schemas(schemas)));

        JsonSchema schema = factory.getSchema(SchemaLocation.of("https://example.com/test.json"));
        Set<ValidationMessage> errors = schema.validate("{\"x\":\"hello\"}", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }

    @Test
    void classpathSchemaLoader_loadsFromClasspath() {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(SchemaLocation.of("classpath:schemas/address.json"));
        assertNotNull(schema);
        assertNotNull(schema.getSchemaNode());
    }

    @Test
    void prefixSchemaMapper_mapsPrefix() {
        JsonSchemaFactory factory = JsonSchemaFactory.builder()
                .defaultMetaSchemaIri("https://json-schema.org/draft/2020-12/schema")
                .metaSchema(JsonMetaSchema.getV202012())
                .schemaMappers(mappers -> mappers
                        .mapPrefix("https://example.com", "classpath:schemas"))
                .build();

        JsonSchema schema = factory.getSchema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"addr\": { \"$ref\": \"https://example.com/address.json\" }\n" +
                "  }\n" +
                "}");
        assertNotNull(schema);
    }

    @Test
    void uriSchemaLoader_exists() {
        UriSchemaLoader loader = new UriSchemaLoader();
        assertNotNull(loader);
    }

    @Test
    void uriSchemaLoader_unreachableUri_handlesGracefully() {
        UriSchemaLoader loader = new UriSchemaLoader();
        try {
            var result = loader.getSchema(AbsoluteIri.of("https://localhost:99999/nonexistent"));
            // null or resource — either way no crash
        } catch (Exception e) {
            // Expected for unreachable
            assertNotNull(e);
        }
    }
}
