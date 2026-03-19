package org.example.output;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.OutputFormat;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.output.OutputFlag;
import com.networknt.schema.output.OutputUnit;

import java.util.Set;

/**
 * Demonstrates the various OutputFormat options in json-schema-validator 1.5.x.
 *
 * OutputFormat types:
 * - OutputFormat.DEFAULT: Returns Set&lt;ValidationMessage&gt; (standard)
 * - OutputFormat.BOOLEAN: Returns Boolean — true/false
 * - OutputFormat.FLAG: Returns OutputUnit with a flag (valid true/false)
 * - OutputFormat.LIST: Returns OutputUnit with a flat list of results
 * - OutputFormat.HIERARCHICAL: Returns OutputUnit with hierarchical structure
 *
 * In 2.x:
 * - OutputFormat stays similar but results change from Set to List
 * - ValidationMessage -> Error
 */
public class OutputFormatExamples {

    private static final String TEST_SCHEMA = "{\n" +
            "  \"type\": \"object\",\n" +
            "  \"properties\": {\n" +
            "    \"name\": { \"type\": \"string\", \"minLength\": 2 },\n" +
            "    \"age\": { \"type\": \"integer\", \"minimum\": 0, \"maximum\": 150 },\n" +
            "    \"role\": { \"type\": \"string\", \"enum\": [\"admin\", \"user\"] }\n" +
            "  },\n" +
            "  \"required\": [\"name\", \"age\", \"role\"]\n" +
            "}";

    /**
     * Default output format — returns Set&lt;ValidationMessage&gt;.
     * Uses: OutputFormat.DEFAULT
     */
    public Set<ValidationMessage> validateDefault(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(TEST_SCHEMA);

        return schema.validate(instanceContent, InputFormat.JSON, OutputFormat.DEFAULT);
    }

    /**
     * Boolean output format — returns just true/false.
     * Uses: OutputFormat.BOOLEAN
     */
    public boolean validateBoolean(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(TEST_SCHEMA);

        return schema.validate(instanceContent, InputFormat.JSON, OutputFormat.BOOLEAN);
    }

    /**
     * Flag output format — returns OutputFlag with valid flag.
     * Uses: OutputFormat.FLAG -> returns OutputFlag (not OutputUnit)
     */
    public OutputFlag validateFlag(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(TEST_SCHEMA);

        return schema.validate(instanceContent, InputFormat.JSON, OutputFormat.FLAG);
    }

    /**
     * List output format — returns OutputUnit with flat list of all results.
     * Uses: OutputFormat.LIST
     */
    public OutputUnit validateList(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(TEST_SCHEMA);

        return schema.validate(instanceContent, InputFormat.JSON, OutputFormat.LIST);
    }

    /**
     * Hierarchical output format — returns OutputUnit with nested structure.
     * Uses: OutputFormat.HIERARCHICAL
     */
    public OutputUnit validateHierarchical(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(TEST_SCHEMA);

        return schema.validate(instanceContent, InputFormat.JSON, OutputFormat.HIERARCHICAL);
    }

    /**
     * Inspect OutputFlag properties.
     * Uses: OutputFlag.isValid()
     */
    public void inspectFlagOutput(String instanceContent) {
        OutputFlag result = validateFlag(instanceContent);
        System.out.println("=== Flag Output ===");
        System.out.println("  isValid: " + result.isValid());
    }

    /**
     * Inspect OutputUnit properties for the List output.
     * Uses: OutputUnit.getDetails(), OutputUnit.isValid()
     */
    public void inspectListOutput(String instanceContent) {
        OutputUnit result = validateList(instanceContent);
        System.out.println("=== List Output ===");
        System.out.println("  isValid: " + result.isValid());
        if (result.getDetails() != null) {
            System.out.println("  Details count: " + result.getDetails().size());
            for (OutputUnit detail : result.getDetails()) {
                System.out.println("    - valid=" + detail.isValid()
                        + ", instanceLocation=" + detail.getInstanceLocation()
                        + ", keyword=" + detail.getEvaluationPath());
            }
        }
    }

    /**
     * Inspect OutputUnit properties for the Hierarchical output.
     */
    public void inspectHierarchicalOutput(String instanceContent) {
        OutputUnit result = validateHierarchical(instanceContent);
        System.out.println("=== Hierarchical Output ===");
        System.out.println("  isValid: " + result.isValid());
        printOutputUnitTree(result, 1);
    }

    private void printOutputUnitTree(OutputUnit unit, int depth) {
        String indent = "  ".repeat(depth);
        if (unit.getDetails() != null) {
            for (OutputUnit detail : unit.getDetails()) {
                System.out.println(indent + "- valid=" + detail.isValid()
                        + ", instanceLocation=" + detail.getInstanceLocation()
                        + ", evaluationPath=" + detail.getEvaluationPath());
                printOutputUnitTree(detail, depth + 1);
            }
        }
    }

    /**
     * Demonstrates using OutputFormat with JsonNode input.
     * Uses: schema.validate(JsonNode, OutputFormat)
     */
    public boolean validateJsonNodeBoolean(JsonNode instanceNode) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(TEST_SCHEMA);

        return schema.validate(instanceNode, OutputFormat.BOOLEAN);
    }

    public static void main(String[] args) {
        OutputFormatExamples example = new OutputFormatExamples();

        String validInstance = "{\"name\": \"Alice\", \"age\": 30, \"role\": \"admin\"}";
        String invalidInstance = "{\"name\": \"A\", \"age\": -5, \"role\": \"guest\"}";

        // Default output
        System.out.println("Default (valid): " + example.validateDefault(validInstance));
        System.out.println("Default (invalid): " + example.validateDefault(invalidInstance));

        // Boolean output
        System.out.println("\nBoolean (valid): " + example.validateBoolean(validInstance));
        System.out.println("Boolean (invalid): " + example.validateBoolean(invalidInstance));

        // Flag output
        System.out.println();
        example.inspectFlagOutput(validInstance);
        example.inspectFlagOutput(invalidInstance);

        // List output
        System.out.println();
        example.inspectListOutput(invalidInstance);

        // Hierarchical output
        System.out.println();
        example.inspectHierarchicalOutput(invalidInstance);
    }
}
