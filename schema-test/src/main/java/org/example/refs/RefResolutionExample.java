package org.example.refs;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

/**
 * Demonstrates $ref resolution and related classes in json-schema-validator
 * 1.5.x.
 *
 * Key classes:
 * - RefValidator: Handles $ref keyword resolution
 * - RecursiveRefValidator: Handles $recursiveRef (Draft 2019-09)
 * - DynamicRefValidator: Handles $dynamicRef (Draft 2020-12)
 * - JsonSchemaRef: Reference wrapper around a JsonSchema
 * - JsonSchemaIdValidator: Validates correctness of $id values
 *
 * In 2.x:
 * - JsonSchemaRef -> SchemaRef
 * - JsonSchemaIdValidator -> SchemaIdValidator
 * - External resources not fetched by default (opt-in required)
 */
public class RefResolutionExample {

    /**
     * Validates an instance against a schema with $ref to local $defs.
     * Uses: $ref with JSON Pointer to $defs
     */
    public Set<ValidationMessage> validateWithLocalRef(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"$schema\": \"https://json-schema.org/draft/2020-12/schema\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"billing_address\": { \"$ref\": \"#/$defs/address\" },\n" +
                "    \"shipping_address\": { \"$ref\": \"#/$defs/address\" }\n" +
                "  },\n" +
                "  \"required\": [\"billing_address\"],\n" +
                "  \"$defs\": {\n" +
                "    \"address\": {\n" +
                "      \"type\": \"object\",\n" +
                "      \"properties\": {\n" +
                "        \"street\": { \"type\": \"string\" },\n" +
                "        \"city\": { \"type\": \"string\" },\n" +
                "        \"zip\": { \"type\": \"string\", \"pattern\": \"^[0-9]{5}$\" }\n" +
                "      },\n" +
                "      \"required\": [\"street\", \"city\", \"zip\"]\n" +
                "    }\n" +
                "  }\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Validates using schemas that cross-reference each other via classpath.
     * The order.json references person.json and product.json.
     * Uses: SchemaLocation with classpath, cross-schema $ref
     */
    public Set<ValidationMessage> validateWithCrossSchemaRef(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        SchemaLocation location = SchemaLocation.of("classpath:schemas/order.json");
        JsonSchema schema = factory.getSchema(location);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Validates with $ref caching enabled.
     * Uses: SchemaValidatorsConfig.builder().cacheRefs(true)
     */
    public Set<ValidationMessage> validateWithCachedRefs(String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .cacheRefs(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        SchemaLocation location = SchemaLocation.of("classpath:schemas/order.json");
        JsonSchema schema = factory.getSchema(location, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Validates with preloaded schema tree.
     * Uses: SchemaValidatorsConfig.builder().preloadJsonSchema(true)
     */
    public Set<ValidationMessage> validateWithPreload(String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .preloadJsonSchema(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        SchemaLocation location = SchemaLocation.of("classpath:schemas/order.json");
        JsonSchema schema = factory.getSchema(location, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Validates using allOf with $ref — the employee schema references person via
     * allOf.
     * Uses: classpath:schemas/complex/all-of-example.json
     */
    public Set<ValidationMessage> validateAllOfRef(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        SchemaLocation location = SchemaLocation.of("classpath:schemas/complex/all-of-example.json");
        JsonSchema schema = factory.getSchema(location);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Demonstrates recursive schema references (self-referencing).
     */
    public Set<ValidationMessage> validateRecursiveRef(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"$schema\": \"https://json-schema.org/draft/2020-12/schema\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\" },\n" +
                "    \"children\": {\n" +
                "      \"type\": \"array\",\n" +
                "      \"items\": { \"$ref\": \"#\" }\n" +
                "    }\n" +
                "  },\n" +
                "  \"required\": [\"name\"]\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Demonstrates $dynamicRef and $dynamicAnchor (Draft 2020-12).
     */
    public Set<ValidationMessage> validateDynamicRef(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"$schema\": \"https://json-schema.org/draft/2020-12/schema\",\n" +
                "  \"$id\": \"https://example.com/tree\",\n" +
                "  \"$dynamicAnchor\": \"node\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"data\": true,\n" +
                "    \"children\": {\n" +
                "      \"type\": \"array\",\n" +
                "      \"items\": { \"$dynamicRef\": \"#node\" }\n" +
                "    }\n" +
                "  },\n" +
                "  \"required\": [\"data\"]\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    public static void main(String[] args) {
        RefResolutionExample example = new RefResolutionExample();

        // Local $ref to $defs
        String validLocalRef = "{\n" +
                "  \"billing_address\": {\n" +
                "    \"street\": \"123 Main St\",\n" +
                "    \"city\": \"Springfield\",\n" +
                "    \"zip\": \"62704\"\n" +
                "  }\n" +
                "}";
        System.out.println("Local $ref (valid): " + example.validateWithLocalRef(validLocalRef));

        String invalidLocalRef = "{\n" +
                "  \"billing_address\": {\n" +
                "    \"street\": \"123 Main St\",\n" +
                "    \"city\": \"Springfield\",\n" +
                "    \"zip\": \"ABCDE\"\n" +
                "  }\n" +
                "}";
        System.out.println("Local $ref (invalid zip): " + example.validateWithLocalRef(invalidLocalRef));

        // Recursive schema
        String treeValid = "{\n" +
                "  \"name\": \"root\",\n" +
                "  \"children\": [\n" +
                "    { \"name\": \"child1\" },\n" +
                "    { \"name\": \"child2\", \"children\": [{ \"name\": \"grandchild\" }] }\n" +
                "  ]\n" +
                "}";
        System.out.println("Recursive $ref (valid): " + example.validateRecursiveRef(treeValid));

        String treeInvalid = "{\n" +
                "  \"name\": \"root\",\n" +
                "  \"children\": [\n" +
                "    { \"children\": [] }\n" +
                "  ]\n" +
                "}";
        System.out.println("Recursive $ref (missing name): " + example.validateRecursiveRef(treeInvalid));

        // $dynamicRef
        String dynamicValid = "{\"data\": 42, \"children\": [{\"data\": \"hello\"}]}";
        System.out.println("$dynamicRef (valid): " + example.validateDynamicRef(dynamicValid));
    }
}
