package org.example.serialization;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.InputFormat;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.serialization.DefaultJsonNodeReader;
import com.networknt.schema.serialization.JsonMapperFactory;
import com.networknt.schema.serialization.JsonNodeReader;
import com.networknt.schema.serialization.YamlMapperFactory;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Demonstrates JsonNodeReader, DefaultJsonNodeReader, and mapper factories
 * from the json-schema-validator 1.5.x serialization package.
 *
 * Migration notes (1.5.x -> 2.x):
 * - JsonNodeReader -> NodeReader
 * - DefaultJsonNodeReader -> DefaultNodeReader
 * - DefaultJsonNodeReader.Builder -> DefaultNodeReader.Builder
 * - DefaultJsonNodeReader.BuilderSupport -> DefaultNodeReader.BuilderSupport
 */
public class JsonNodeReaderExample {

    public static void main(String[] args) throws Exception {
        System.out.println(">>> serialization/JsonNodeReaderExample");

        // ---- 1. JsonMapperFactory singleton ----
        System.out.println("--- JsonMapperFactory ---");
        ObjectMapper jsonMapper = JsonMapperFactory.getInstance();
        System.out.println("JsonMapper class: " + jsonMapper.getClass().getName());
        JsonNode node = jsonMapper.readTree("{\"key\":\"value\"}");
        System.out.println("Parsed via JsonMapperFactory: " + node);

        // ---- 2. YamlMapperFactory singleton ----
        System.out.println("\n--- YamlMapperFactory ---");
        ObjectMapper yamlMapper = YamlMapperFactory.getInstance();
        System.out.println("YamlMapper class: " + yamlMapper.getClass().getName());
        JsonNode yamlNode = yamlMapper.readTree("key: value\nname: test");
        System.out.println("Parsed via YamlMapperFactory: " + yamlNode);

        // ---- 3. DefaultJsonNodeReader (default builder) ----
        System.out.println("\n--- DefaultJsonNodeReader (default) ---");
        JsonNodeReader reader = DefaultJsonNodeReader.builder().build();
        System.out.println("Reader class: " + reader.getClass().getName());

        // Read JSON string
        JsonNode jsonResult = reader.readTree("{\"hello\":\"world\"}", InputFormat.JSON);
        System.out.println("Read JSON string: " + jsonResult);

        // Read JSON from InputStream
        InputStream jsonStream = new ByteArrayInputStream(
                "{\"from\":\"stream\"}".getBytes(StandardCharsets.UTF_8));
        JsonNode streamResult = reader.readTree(jsonStream, InputFormat.JSON);
        System.out.println("Read JSON stream: " + streamResult);

        // Read YAML string
        JsonNode yamlResult = reader.readTree("name: Alice\nage: 30", InputFormat.YAML);
        System.out.println("Read YAML string: " + yamlResult);

        // Read YAML from InputStream
        InputStream yamlStream = new ByteArrayInputStream(
                "color: blue\ncount: 5".getBytes(StandardCharsets.UTF_8));
        JsonNode yamlStreamResult = reader.readTree(yamlStream, InputFormat.YAML);
        System.out.println("Read YAML stream: " + yamlStreamResult);

        // ---- 4. DefaultJsonNodeReader with custom mappers ----
        System.out.println("\n--- DefaultJsonNodeReader (custom mappers) ---");
        ObjectMapper customJson = new ObjectMapper();
        ObjectMapper customYaml = YamlMapperFactory.getInstance();

        JsonNodeReader customReader = DefaultJsonNodeReader.builder()
                .jsonMapper(customJson)
                .yamlMapper(customYaml)
                .build();

        JsonNode customResult = customReader.readTree("{\"custom\":true}", InputFormat.JSON);
        System.out.println("Custom reader JSON: " + customResult);

        JsonNode customYamlResult = customReader.readTree("custom: true", InputFormat.YAML);
        System.out.println("Custom reader YAML: " + customYamlResult);

        // ---- 5. Wiring JsonNodeReader into JsonSchemaFactory ----
        System.out.println("\n--- JsonSchemaFactory with custom JsonNodeReader ---");
        JsonNodeReader wiredReader = DefaultJsonNodeReader.builder()
                .jsonMapper(new ObjectMapper())
                .build();
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                builder -> builder.jsonNodeReader(wiredReader));

        // Also demonstrate creating factory with separate reader instance
        JsonNodeReader separateReader = DefaultJsonNodeReader.builder()
                .jsonMapper(JsonMapperFactory.getInstance())
                .yamlMapper(YamlMapperFactory.getInstance())
                .build();
        JsonSchemaFactory factory2 = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                builder -> builder.jsonNodeReader(separateReader));
        System.out.println("Second factory created: " + factory2.getClass().getName());

        String schemaJson = "{\"type\":\"object\",\"properties\":{\"n\":{\"type\":\"string\"}}}";
        JsonSchema schema = factory.getSchema(schemaJson);

        // Validate JSON string input
        Set<ValidationMessage> errors = schema.validate(
                "{\"n\":\"hello\"}", InputFormat.JSON);
        System.out.println("JSON validation errors: " + errors.size());

        // Validate YAML string input
        errors = schema.validate("n: hello", InputFormat.YAML);
        System.out.println("YAML validation errors: " + errors.size());

        // ---- 6. Static builder access via JsonNodeReader interface ----
        System.out.println("\n--- JsonNodeReader.builder() static access ---");
        DefaultJsonNodeReader.Builder readerBuilder = DefaultJsonNodeReader.builder();
        System.out.println("Builder class: " + readerBuilder.getClass().getName());

        System.out.println("JsonNodeReader examples - done!");
    }
}
