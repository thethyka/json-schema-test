package org.example.basic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

/**
 * Demonstrates the most fundamental usage of json-schema-validator 1.5.x:
 * - Creating a JsonSchemaFactory with a SpecVersion.VersionFlag
 * - Loading a schema from a JSON string
 * - Validating a JsonNode and getting a Set<ValidationMessage>
 *
 * In 2.x this migrates to:
 * - JsonSchemaFactory -> SchemaRegistry
 * - JsonSchema -> Schema
 * - SpecVersion.VersionFlag -> SpecificationVersion
 * - Set<ValidationMessage> -> List<Error>
 */
public class BasicValidation {

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Validates a JSON instance against an inline schema using JsonNode.
     * Uses: JsonSchemaFactory, SpecVersion.VersionFlag, JsonSchema,
     * ValidationMessage
     */
    public Set<ValidationMessage> validateWithJsonNode(String schemaContent, String instanceContent) throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        JsonNode instanceNode = mapper.readTree(instanceContent);
        Set<ValidationMessage> errors = schema.validate(instanceNode);
        return errors;
    }

    /**
     * Validates a JSON string directly using InputFormat.
     * Uses: JsonSchema.validate(String, InputFormat)
     */
    public Set<ValidationMessage> validateWithInputFormat(String schemaContent, String instanceContent)
            throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON);
        return errors;
    }

    /**
     * Validates YAML input using InputFormat.YAML.
     * Uses: InputFormat.YAML
     */
    public Set<ValidationMessage> validateYamlInput(String schemaContent, String yamlInstanceContent) throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        Set<ValidationMessage> errors = schema.validate(yamlInstanceContent, InputFormat.YAML);
        return errors;
    }

    /**
     * Demonstrates a simple valid input returning empty errors.
     */
    public boolean isValid(String schemaContent, String instanceContent) throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON);
        return errors.isEmpty();
    }

    /**
     * Demonstrates creating a factory with a config and validating.
     * Uses: SchemaValidatorsConfig, SchemaValidatorsConfig.Builder
     */
    public Set<ValidationMessage> validateWithConfig(String schemaContent, String instanceContent) throws Exception {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder().build();
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON);
        return errors;
    }

    public static void main(String[] args) throws Exception {
        BasicValidation example = new BasicValidation();

        String schema = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\" },\n" +
                "    \"age\": { \"type\": \"integer\", \"minimum\": 0 }\n" +
                "  },\n" +
                "  \"required\": [\"name\", \"age\"]\n" +
                "}";

        // Valid instance
        String validInstance = "{\"name\": \"Alice\", \"age\": 30}";
        Set<ValidationMessage> noErrors = example.validateWithJsonNode(schema, validInstance);
        System.out.println("Valid instance errors: " + noErrors);

        // Invalid instance - missing required field
        String invalidInstance = "{\"name\": \"Bob\"}";
        Set<ValidationMessage> errors = example.validateWithJsonNode(schema, invalidInstance);
        System.out.println("Invalid instance errors: " + errors);

        // Using InputFormat directly
        Set<ValidationMessage> inputFormatErrors = example.validateWithInputFormat(schema, invalidInstance);
        System.out.println("InputFormat errors: " + inputFormatErrors);

        // Check validity
        boolean isValid = example.isValid(schema, validInstance);
        System.out.println("Is valid: " + isValid);
    }
}
