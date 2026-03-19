package org.example.result;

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
import com.networknt.schema.output.OutputUnit;

import java.util.Set;

/**
 * Demonstrates JsonNodeResult and JsonNodeResults from
 * the json-schema-validator 1.5.x API.
 *
 * Migration notes (1.5.x -> 2.x):
 * - JsonNodeResult -> InstanceResult
 * - JsonNodeResults -> InstanceResults
 * - ValidationResult -> Result
 */
public class ResultExample {

    public static void main(String[] args) throws Exception {
        System.out.println(">>> result/ResultExample");
        ObjectMapper mapper = new ObjectMapper();

        // ---- 1. ValidationResult from walk ----
        System.out.println("--- ValidationResult from walk ---");
        JsonNode schemaNode = mapper.readTree(
                "{\"type\":\"object\","
                        + "\"properties\":{"
                        + "  \"name\":{\"type\":\"string\",\"minLength\":2},"
                        + "  \"age\":{\"type\":\"integer\",\"minimum\":0}"
                        + "},"
                        + "\"required\":[\"name\"]}");

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaNode);

        // Valid data
        JsonNode validData = mapper.readTree("{\"name\":\"Alice\",\"age\":30}");
        ValidationResult validResult = schema.walk(validData, true);
        System.out.println("Valid walk - messages: " + validResult.getValidationMessages().size());

        // Invalid data
        JsonNode invalidData = mapper.readTree("{\"name\":\"A\",\"age\":-1}");
        ValidationResult invalidResult = schema.walk(invalidData, true);
        System.out.println("Invalid walk - messages: " + invalidResult.getValidationMessages().size());
        invalidResult.getValidationMessages()
                .forEach(msg -> System.out.println("  " + msg.getInstanceLocation() + ": " + msg.getMessage()));

        // ---- 2. ValidationResult from validate ----
        System.out.println("\n--- ValidationResult from validate ---");
        Set<com.networknt.schema.ValidationMessage> errors = schema.validate(validData);
        System.out.println("Validate valid data errors: " + errors.size());

        errors = schema.validate(invalidData);
        System.out.println("Validate invalid data errors: " + errors.size());
        for (com.networknt.schema.ValidationMessage msg : errors) {
            System.out.println("  type=" + msg.getType()
                    + ", path=" + msg.getInstanceLocation()
                    + ", schemaPath=" + msg.getSchemaLocation()
                    + ", evaluationPath=" + msg.getEvaluationPath());
        }

        // ---- 3. OutputUnit results ----
        System.out.println("\n--- OutputUnit from LIST ---");
        OutputUnit listOutput = schema.validate(invalidData, OutputFormat.LIST);
        System.out.println("LIST valid: " + listOutput.isValid());
        if (listOutput.getDetails() != null) {
            for (OutputUnit detail : listOutput.getDetails()) {
                System.out.println("  instance: " + detail.getInstanceLocation()
                        + ", valid=" + detail.isValid()
                        + ", errors=" + detail.getErrors());
            }
        }

        System.out.println("\n--- OutputUnit from HIERARCHICAL ---");
        OutputUnit hierOutput = schema.validate(invalidData, OutputFormat.HIERARCHICAL);
        System.out.println("HIERARCHICAL valid: " + hierOutput.isValid());
        printHierarchy(hierOutput, 0);

        // ---- 4. JsonNodePath construction (used in results) ----
        System.out.println("\n--- JsonNodePath in results ---");
        JsonNodePath rootPath = new JsonNodePath(PathType.JSON_POINTER);
        JsonNodePath namePath = rootPath.append("name");
        JsonNodePath agePath = rootPath.append("age");
        System.out.println("Root: " + rootPath);
        System.out.println("Name: " + namePath);
        System.out.println("Age: " + agePath);

        // ---- 5. SchemaLocation in results ----
        System.out.println("\n--- SchemaLocation in results ---");
        SchemaLocation loc = SchemaLocation.of("#/properties/name/type");
        System.out.println("SchemaLocation: " + loc);

        System.out.println("Result examples - done!");
    }

    private static void printHierarchy(OutputUnit unit, int depth) {
        String indent = "  ".repeat(depth);
        System.out.println(indent + "path=" + unit.getInstanceLocation()
                + ", valid=" + unit.isValid());
        if (unit.getErrors() != null && !unit.getErrors().isEmpty()) {
            System.out.println(indent + "  errors: " + unit.getErrors());
        }
        if (unit.getDetails() != null) {
            for (OutputUnit child : unit.getDetails()) {
                printHierarchy(child, depth + 1);
            }
        }
    }
}
