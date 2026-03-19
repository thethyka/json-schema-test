package org.example.basic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

/**
 * Demonstrates creating schemas from inline JSON strings.
 *
 * Uses:
 * - JsonSchemaFactory.getInstance(VersionFlag)
 * - factory.getSchema(String) — schema data as a raw JSON string
 * - factory.getSchema(JsonNode) — schema data as a pre-parsed JsonNode
 *
 * In 2.x:
 * - JsonSchemaFactory -> SchemaRegistry
 * - factory.getSchema(String) -> schemaRegistry.getSchema(schemaData,
 * InputFormat.JSON)
 * - JsonSchema -> Schema
 */
public class SchemaFromString {

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Create schema from a raw JSON string.
     * Uses: factory.getSchema(String schemaContent)
     */
    public Set<ValidationMessage> validateUsingStringSchema(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"$schema\": \"https://json-schema.org/draft/2020-12/schema\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"id\": { \"type\": \"integer\" },\n" +
                "    \"name\": { \"type\": \"string\", \"minLength\": 1 },\n" +
                "    \"active\": { \"type\": \"boolean\" }\n" +
                "  },\n" +
                "  \"required\": [\"id\", \"name\"]\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Create schema from a pre-parsed JsonNode.
     * Uses: factory.getSchema(JsonNode schemaNode)
     */
    public Set<ValidationMessage> validateUsingJsonNodeSchema(String instanceContent) throws Exception {
        String schemaContent = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"temperature\": { \"type\": \"number\", \"minimum\": -273.15 },\n" +
                "    \"unit\": { \"type\": \"string\", \"enum\": [\"celsius\", \"fahrenheit\", \"kelvin\"] }\n" +
                "  },\n" +
                "  \"required\": [\"temperature\", \"unit\"]\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonNode schemaNode = mapper.readTree(schemaContent);
        JsonSchema schema = factory.getSchema(schemaNode);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Demonstrates a complex inline schema with nested objects, arrays, enums,
     * patterns.
     */
    public Set<ValidationMessage> validateComplexInlineSchema(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"orderId\": { \"type\": \"string\", \"pattern\": \"^ORD-[0-9]+$\" },\n" +
                "    \"items\": {\n" +
                "      \"type\": \"array\",\n" +
                "      \"items\": {\n" +
                "        \"type\": \"object\",\n" +
                "        \"properties\": {\n" +
                "          \"sku\": { \"type\": \"string\" },\n" +
                "          \"quantity\": { \"type\": \"integer\", \"minimum\": 1 },\n" +
                "          \"price\": { \"type\": \"number\", \"exclusiveMinimum\": 0 }\n" +
                "        },\n" +
                "        \"required\": [\"sku\", \"quantity\", \"price\"]\n" +
                "      },\n" +
                "      \"minItems\": 1\n" +
                "    },\n" +
                "    \"status\": { \"enum\": [\"pending\", \"confirmed\", \"shipped\"] }\n" +
                "  },\n" +
                "  \"required\": [\"orderId\", \"items\", \"status\"]\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Schema with additionalProperties set to false.
     */
    public Set<ValidationMessage> validateNoAdditionalProperties(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"x\": { \"type\": \"number\" },\n" +
                "    \"y\": { \"type\": \"number\" }\n" +
                "  },\n" +
                "  \"additionalProperties\": false\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    public static void main(String[] args) throws Exception {
        SchemaFromString example = new SchemaFromString();

        // Valid
        String valid = "{\"id\": 1, \"name\": \"Test\", \"active\": true}";
        System.out.println("String schema errors: " + example.validateUsingStringSchema(valid));

        // Invalid - id is a string
        String invalid = "{\"id\": \"not-a-number\", \"name\": \"Test\"}";
        System.out.println("String schema invalid: " + example.validateUsingStringSchema(invalid));

        // JsonNode schema
        String temp = "{\"temperature\": 25.5, \"unit\": \"celsius\"}";
        System.out.println("JsonNode schema errors: " + example.validateUsingJsonNodeSchema(temp));

        // Additional properties violation
        String withExtra = "{\"x\": 1.0, \"y\": 2.0, \"z\": 3.0}";
        System.out.println("Additional props errors: " + example.validateNoAdditionalProperties(withExtra));
    }
}
