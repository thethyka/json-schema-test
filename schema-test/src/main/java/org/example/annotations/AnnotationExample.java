package org.example.annotations;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonNodePath;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.OutputFormat;
import com.networknt.schema.PathType;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationResult;
import com.networknt.schema.annotation.JsonNodeAnnotation;
import com.networknt.schema.annotation.JsonNodeAnnotations;
import com.networknt.schema.output.OutputUnit;

import java.util.List;
import java.util.Map;

/**
 * Demonstrates JsonNodeAnnotation, JsonNodeAnnotations, and annotation
 * collection
 * from the json-schema-validator 1.5.x annotation package.
 *
 * Migration notes (1.5.x -> 2.x):
 * - JsonNodeAnnotation -> Annotation
 * - JsonNodeAnnotation.Builder -> Annotation.Builder
 * - JsonNodeAnnotations -> Annotations
 * - JsonNodeAnnotations.Formatter -> Annotations.Formatter
 * - JsonNodeAnnotationPredicate -> AnnotationPredicate (if applicable)
 */
public class AnnotationExample {

    public static void main(String[] args) throws Exception {
        System.out.println(">>> annotations/AnnotationExample");
        ObjectMapper mapper = new ObjectMapper();

        // ---- 1. Build JsonNodeAnnotation manually ----
        System.out.println("--- JsonNodeAnnotation.builder() ---");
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

        System.out.println("Annotation keyword: " + annotation.getKeyword());
        System.out.println("Annotation instanceLocation: " + annotation.getInstanceLocation());
        System.out.println("Annotation evaluationPath: " + annotation.getEvaluationPath());
        System.out.println("Annotation schemaLocation: " + annotation.getSchemaLocation());
        Object val = annotation.getValue();
        System.out.println("Annotation value: " + val);

        // ---- 2. JsonNodeAnnotations collection ----
        System.out.println("\n--- JsonNodeAnnotations ---");
        JsonNodeAnnotations annotations = new JsonNodeAnnotations();
        annotations.put(annotation);

        // Build another annotation
        JsonNodeAnnotation annotation2 = JsonNodeAnnotation.builder()
                .keyword("minLength")
                .instanceLocation(instanceLoc)
                .evaluationPath(evalPath.append("minLength"))
                .schemaLocation(SchemaLocation.of("https://example.com/schema#/properties/name/minLength"))
                .value(1)
                .build();
        annotations.put(annotation2);

        // Access as map
        Map<JsonNodePath, List<JsonNodeAnnotation>> annotMap = annotations.asMap();
        System.out.println("Annotations map keys: " + annotMap.keySet());
        for (Map.Entry<JsonNodePath, List<JsonNodeAnnotation>> entry : annotMap.entrySet()) {
            System.out.println("  Path " + entry.getKey() + ":");
            for (JsonNodeAnnotation a : entry.getValue()) {
                System.out.println("    keyword=" + a.getKeyword() + ", value=" + a.getValue());
            }
        }

        // ---- 3. JsonNodeAnnotations.Formatter ----
        System.out.println("\n--- JsonNodeAnnotations.Formatter ---");
        String formatted = JsonNodeAnnotations.Formatter.format(annotMap);
        System.out.println("Formatted annotations:\n" + formatted);

        // ---- 4. Collecting annotations during validation ----
        System.out.println("\n--- Collecting annotations from validation ---");
        JsonNode schemaNode = mapper.readTree(
                "{\"type\":\"object\","
                        + "\"properties\":{"
                        + "  \"title\":{\"type\":\"string\",\"default\":\"untitled\"},"
                        + "  \"count\":{\"type\":\"integer\",\"default\":0}"
                        + "},"
                        + "\"required\":[\"title\"]}");
        JsonNode dataNode = mapper.readTree("{\"title\":\"hello\",\"count\":5}");

        JsonSchemaFactory factoryInstance = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factoryInstance.getSchema(schemaNode);

        // Use LIST output format which includes annotations
        OutputUnit listOutput = schema.validate(dataNode, OutputFormat.LIST);
        System.out.println("LIST output valid: " + listOutput.isValid());
        if (listOutput.getDetails() != null) {
            for (OutputUnit detail : listOutput.getDetails()) {
                System.out.println("  detail path: " + detail.getInstanceLocation()
                        + ", valid=" + detail.isValid());
                if (detail.getAnnotations() != null) {
                    Map<String, Object> annots = detail.getAnnotations();
                    for (Map.Entry<String, Object> e : annots.entrySet()) {
                        System.out.println("    annotation: " + e.getKey() + "=" + e.getValue());
                    }
                }
            }
        }

        // Use HIERARCHICAL output format
        OutputUnit hierOutput = schema.validate(dataNode, OutputFormat.HIERARCHICAL);
        System.out.println("\nHIERARCHICAL output valid: " + hierOutput.isValid());

        // ---- 5. Annotations via walk ----
        System.out.println("\n--- Annotations via walk ---");
        ValidationResult walkResult = schema.walk(dataNode, true);
        System.out.println("Walk validation messages: " + walkResult.getValidationMessages().size());

        System.out.println("Annotation examples - done!");
    }
}
