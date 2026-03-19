package org.example.meta;

import com.networknt.schema.JsonMetaSchema;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.NonValidationKeyword;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

/**
 * Demonstrates usage of JsonMetaSchema and its builder for creating custom
 * meta-schemas.
 *
 * In 2.x:
 * - JsonMetaSchema -> dialect.Dialect
 * - JsonMetaSchemaFactory -> dialect.DialectRegistry
 * - The builder API changes to the Dialect builder
 *
 * Key 1.5.x classes:
 * - JsonMetaSchema: Represents a meta-schema uniquely identified by its IRI
 * - JsonMetaSchema.Builder: Builder for constructing custom meta-schemas
 * - JsonMetaSchema.FormatKeywordFactory: Factory for creating format keywords
 * - DefaultJsonMetaSchemaFactory: Default factory for resolving meta-schemas
 * - DisallowUnknownJsonMetaSchemaFactory: Factory that rejects unknown
 * meta-schemas
 */
public class JsonMetaSchemaExample {

    /**
     * Create a factory with a default meta-schema.
     * Uses: JsonSchemaFactory.builder().defaultMetaSchemaIri(String)
     */
    public Set<ValidationMessage> validateWithDefaultMetaSchema(String schemaContent, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.builder()
                .defaultMetaSchemaIri(JsonMetaSchema.getV202012().getIri())
                .metaSchema(JsonMetaSchema.getV202012())
                .build();

        JsonSchema schema = factory.getSchema(schemaContent);
        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Get standard meta-schemas for each draft version.
     * Uses: JsonMetaSchema.getV4(), getV6(), getV7(), getV201909(), getV202012()
     *
     * In 2.x: These become Dialects.getDraft04(), getDraft06(), etc.
     */
    public void printStandardMetaSchemas() {
        System.out.println("=== Standard Meta-Schemas ===");
        System.out.println("V4 IRI:       " + JsonMetaSchema.getV4().getIri());
        System.out.println("V6 IRI:       " + JsonMetaSchema.getV6().getIri());
        System.out.println("V7 IRI:       " + JsonMetaSchema.getV7().getIri());
        System.out.println("V201909 IRI:  " + JsonMetaSchema.getV201909().getIri());
        System.out.println("V202012 IRI:  " + JsonMetaSchema.getV202012().getIri());
    }

    /**
     * Inspect the keywords of a meta-schema.
     * Uses: JsonMetaSchema.getKeywords()
     */
    public void inspectMetaSchemaKeywords() {
        JsonMetaSchema v202012 = JsonMetaSchema.getV202012();
        System.out.println("Draft 2020-12 keywords:");
        v202012.getKeywords().forEach((name, keyword) -> {
            System.out.println("  " + name + " -> " + keyword.getClass().getSimpleName());
        });
    }

    /**
     * Build a custom meta-schema extending Draft 2020-12 with a custom keyword.
     * Uses: JsonMetaSchema.builder(), NonValidationKeyword
     *
     * In 2.x: Builder changes to Dialect builder pattern
     */
    public Set<ValidationMessage> validateWithCustomMetaSchema(String schemaContent, String instanceContent) {
        // Build custom meta-schema extending 2020-12 with a custom non-validation
        // keyword
        JsonMetaSchema customMetaSchema = JsonMetaSchema.builder(
                "https://example.com/custom-meta-schema", JsonMetaSchema.getV202012())
                .keyword(new NonValidationKeyword("x-custom-info"))
                .keyword(new NonValidationKeyword("x-deprecated"))
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.builder()
                .defaultMetaSchemaIri(customMetaSchema.getIri())
                .metaSchema(customMetaSchema)
                .build();

        JsonSchema schema = factory.getSchema(schemaContent);
        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Build a factory that only supports specific meta-schemas.
     * Uses: JsonSchemaFactory.builder().metaSchema(JsonMetaSchema)
     */
    public Set<ValidationMessage> validateWithRestrictedMetaSchemas(String schemaContent, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.builder()
                .defaultMetaSchemaIri(JsonMetaSchema.getV202012().getIri())
                .metaSchema(JsonMetaSchema.getV202012())
                .metaSchema(JsonMetaSchema.getV201909())
                .build();

        JsonSchema schema = factory.getSchema(schemaContent);
        return schema.validate(instanceContent, InputFormat.JSON);
    }

    public static void main(String[] args) {
        JsonMetaSchemaExample example = new JsonMetaSchemaExample();

        // Print standard meta-schemas
        example.printStandardMetaSchemas();

        // Inspect keywords
        System.out.println();
        example.inspectMetaSchemaKeywords();

        // Validate with default meta-schema
        String schema = "{\"type\": \"object\", \"properties\": {\"x\": {\"type\": \"integer\"}}}";
        String valid = "{\"x\": 42}";
        System.out.println("\nDefault meta-schema: " + example.validateWithDefaultMetaSchema(schema, valid));

        // Custom meta-schema with custom keyword
        String schemaWithCustom = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"x-custom-info\": \"This is a custom annotation\",\n" +
                "  \"x-deprecated\": true,\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\" }\n" +
                "  },\n" +
                "  \"required\": [\"name\"]\n" +
                "}";
        System.out.println("Custom meta-schema (valid): " +
                example.validateWithCustomMetaSchema(schemaWithCustom, "{\"name\": \"test\"}"));
        System.out.println("Custom meta-schema (invalid): " +
                example.validateWithCustomMetaSchema(schemaWithCustom, "{}"));
    }
}
