package org.example.annotations;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.*;
import com.networknt.schema.annotation.JsonNodeAnnotation;
import com.networknt.schema.annotation.JsonNodeAnnotations;
import com.networknt.schema.output.OutputUnit;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AnnotationTest {

    private static final ObjectMapper mapper = new ObjectMapper();

    @Test
    void annotationBuilder_createsAnnotation() {
        JsonNodePath instanceLoc = new JsonNodePath(PathType.JSON_POINTER).append("name");
        JsonNodePath evalPath = new JsonNodePath(PathType.JSON_POINTER).append("properties").append("name");
        SchemaLocation schemaLoc = SchemaLocation.of("https://example.com/schema#/properties/name");

        JsonNodeAnnotation annotation = JsonNodeAnnotation.builder()
                .keyword("type")
                .instanceLocation(instanceLoc)
                .evaluationPath(evalPath)
                .schemaLocation(schemaLoc)
                .value("string")
                .build();

        assertEquals("type", annotation.getKeyword());
        assertEquals("string", annotation.getValue());
        assertNotNull(annotation.getInstanceLocation());
        assertNotNull(annotation.getEvaluationPath());
        assertNotNull(annotation.getSchemaLocation());
    }

    @Test
    void annotationsCollection_putAndRetrieve() {
        JsonNodePath instanceLoc = new JsonNodePath(PathType.JSON_POINTER).append("name");
        JsonNodePath evalPath = new JsonNodePath(PathType.JSON_POINTER).append("properties").append("name");
        SchemaLocation schemaLoc = SchemaLocation.of("https://example.com/schema#/properties/name");

        JsonNodeAnnotation annotation = JsonNodeAnnotation.builder()
                .keyword("type")
                .instanceLocation(instanceLoc)
                .evaluationPath(evalPath)
                .schemaLocation(schemaLoc)
                .value("string")
                .build();

        JsonNodeAnnotations annotations = new JsonNodeAnnotations();
        annotations.put(annotation);

        Map<JsonNodePath, List<JsonNodeAnnotation>> map = annotations.asMap();
        assertFalse(map.isEmpty());
    }

    @Test
    void annotationsFormatter_returnsNonEmpty() {
        JsonNodePath instanceLoc = new JsonNodePath(PathType.JSON_POINTER).append("name");
        JsonNodePath evalPath = new JsonNodePath(PathType.JSON_POINTER).append("properties").append("name");
        SchemaLocation schemaLoc = SchemaLocation.of("https://example.com/schema#/properties/name");

        JsonNodeAnnotation annotation = JsonNodeAnnotation.builder()
                .keyword("type")
                .instanceLocation(instanceLoc)
                .evaluationPath(evalPath)
                .schemaLocation(schemaLoc)
                .value("string")
                .build();

        JsonNodeAnnotations annotations = new JsonNodeAnnotations();
        annotations.put(annotation);

        String formatted = JsonNodeAnnotations.Formatter.format(annotations.asMap());
        assertNotNull(formatted);
        assertFalse(formatted.isEmpty());
    }

    @Test
    void listOutput_validData_isValid() throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(
                "{\"type\":\"object\",\"properties\":{\"title\":{\"type\":\"string\",\"default\":\"untitled\"}}}");
        JsonNode data = mapper.readTree("{\"title\":\"hello\"}");

        OutputUnit output = schema.validate(data, OutputFormat.LIST);
        assertTrue(output.isValid());
    }

    @Test
    void walk_validData_noMessages() throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(
                "{\"type\":\"object\",\"properties\":{\"title\":{\"type\":\"string\"}},\"required\":[\"title\"]}");
        JsonNode data = mapper.readTree("{\"title\":\"hello\"}");

        ValidationResult result = schema.walk(data, true);
        assertTrue(result.getValidationMessages().isEmpty());
    }
}
