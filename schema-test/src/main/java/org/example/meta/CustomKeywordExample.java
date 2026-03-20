package org.example.meta;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.AbstractKeyword;
import com.networknt.schema.BaseJsonValidator;
import com.networknt.schema.ErrorMessageType;
import com.networknt.schema.ExecutionContext;
import com.networknt.schema.InputFormat;
import com.networknt.schema.JsonMetaSchema;
import com.networknt.schema.JsonNodePath;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.JsonValidator;
import com.networknt.schema.Keyword;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.ValidationContext;
import com.networknt.schema.ValidationMessage;

import java.util.Collections;
import java.util.Set;

/**
 * Demonstrates creating a custom keyword using the 1.5.x API.
 *
 * Key classes used:
 * - AbstractKeyword: Base class for keyword definitions
 * - Keyword: Interface for keyword definitions
 * - JsonValidator: Interface for keyword validators
 * - BaseJsonValidator: Base class for keyword validators
 * - ValidationContext: Context passed during keyword creation
 *
 * In 2.x:
 * - AbstractKeyword -> keyword.AbstractKeyword
 * - Keyword -> keyword.Keyword
 * - JsonValidator -> keyword.KeywordValidator
 * - BaseJsonValidator -> keyword.BaseKeywordValidator
 * - ValidationContext -> SchemaContext
 */
public class CustomKeywordExample {

    /**
     * A custom keyword "x-notBlank" that validates a string is not blank.
     * Extends AbstractKeyword which implements Keyword.
     */
    static class NotBlankKeyword extends AbstractKeyword {
        public NotBlankKeyword() {
            super("x-notBlank");
        }

        /**
         * Factory method to create the validator for this keyword.
         * Uses: Keyword.newValidator(SchemaLocation, JsonNodePath, JsonNode,
         * JsonSchema, ValidationContext)
         *
         * In 2.x: Keyword.newValidator(SchemaLocation, NodePath, JsonNode,
         * Schema, SchemaContext)
         */
        @Override
        public JsonValidator newValidator(SchemaLocation schemaLocation,
                JsonNodePath evaluationPath,
                JsonNode schemaNode,
                JsonSchema parentSchema,
                ValidationContext validationContext) {
            // Only applies when the keyword value is true
            if (!schemaNode.asBoolean(false)) {
                return null;
            }
            return new NotBlankValidator(schemaLocation, evaluationPath,
                    schemaNode, parentSchema, this, validationContext);
        }
    }

    /**
     * Validator for the x-notBlank keyword.
     * Extends BaseJsonValidator (which implements JsonValidator).
     *
     * In 2.x:
     * - BaseJsonValidator -> keyword.BaseKeywordValidator
     * - JsonValidator -> keyword.KeywordValidator
     */
    /**
     * Custom ErrorMessageType for the x-notBlank keyword.
     * Uses: ErrorMessageType interface
     *
     * In 2.x: ErrorMessageType is removed; use message keys instead.
     */
    static final ErrorMessageType NOT_BLANK_ERROR = () -> "x-notBlank";

    static class NotBlankValidator extends BaseJsonValidator {
        public NotBlankValidator(SchemaLocation schemaLocation,
                JsonNodePath evaluationPath,
                JsonNode schemaNode,
                JsonSchema parentSchema,
                Keyword keyword,
                ValidationContext validationContext) {
            super(schemaLocation, evaluationPath, schemaNode, parentSchema,
                    NOT_BLANK_ERROR, keyword, validationContext, false);
        }

        /**
         * The validate method on JsonValidator.
         * Uses: JsonValidator.validate(ExecutionContext, JsonNode, JsonNode,
         * JsonNodePath)
         *
         * In 2.x: KeywordValidator.validate(ExecutionContext, JsonNode,
         * JsonNode, NodePath)
         */
        @Override
        public Set<ValidationMessage> validate(ExecutionContext executionContext,
                JsonNode node,
                JsonNode rootNode,
                JsonNodePath instanceLocation) {
            if (node != null && node.isTextual()) {
                String text = node.textValue();
                if (text != null && !text.trim().isEmpty()) {
                    return Collections.emptySet();
                }
            }
            return Collections.singleton(
                    message().instanceLocation(instanceLocation)
                            .instanceNode(node)
                            .locale(executionContext.getExecutionConfig().getLocale())
                            .arguments("x-notBlank")
                            .build());
        }
    }

    /**
     * Build a custom meta-schema that includes the x-notBlank keyword.
     * Uses: JsonMetaSchema.builder(), Keyword, AbstractKeyword
     */
    public static JsonSchemaFactory createFactoryWithCustomKeyword() {
        JsonMetaSchema customMeta = JsonMetaSchema.builder(
                "https://json-schema.org/draft/2020-12/schema",
                JsonMetaSchema.getV202012())
                .keyword(new NotBlankKeyword())
                .build();

        return JsonSchemaFactory.builder()
                .defaultMetaSchemaIri(customMeta.getIri())
                .metaSchema(customMeta)
                .build();
    }

    /**
     * Demonstrate JsonValidator interface methods:
     * - getSchemaLocation()
     * - getEvaluationPath()
     * - getKeyword()
     * - getSchemaNode()
     */
    public static void inspectValidators(JsonSchema schema) {
        System.out.println("--- Inspecting JsonValidator instances ---");
        for (JsonValidator validator : schema.getValidators()) {
            System.out.println("  keyword: " + validator.getKeyword()
                    + ", schemaLocation: " + validator.getSchemaLocation()
                    + ", evaluationPath: " + validator.getEvaluationPath());
        }
    }

    /**
     * Demonstrate ValidationContext access.
     * Uses: JsonSchema.getValidationContext()
     *
     * In 2.x: Schema.getSchemaContext() -> SchemaContext
     */
    public static void inspectValidationContext(JsonSchema schema) {
        System.out.println("\n--- ValidationContext ---");
        ValidationContext ctx = schema.getValidationContext();
        System.out.println("ValidationContext class: " + ctx.getClass().getName());
        System.out.println("  MetaSchema IRI: " + ctx.getMetaSchema().getIri());
        System.out.println("  JsonSchemaFactory class: "
                + ctx.getJsonSchemaFactory().getClass().getName());
        System.out.println("  Config class: " + ctx.getConfig().getClass().getName());
        System.out.println("  SchemaReferences: " + ctx.getSchemaReferences().size());
        System.out.println("  SchemaResources: " + ctx.getSchemaResources().size());
        System.out.println("  DynamicAnchors: " + ctx.getDynamicAnchors().size());
        if (ctx.activeDialect().isPresent()) {
            System.out.println("  Active dialect: " + ctx.activeDialect().get());
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(">>> meta/CustomKeywordExample");

        // ---- 1. Custom keyword validation ----
        System.out.println("--- Custom x-notBlank keyword ---");
        JsonSchemaFactory factory = createFactoryWithCustomKeyword();

        String schemaContent = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\", \"x-notBlank\": true },\n" +
                "    \"optional\": { \"type\": \"string\" }\n" +
                "  },\n" +
                "  \"required\": [\"name\"]\n" +
                "}";

        JsonSchema schema = factory.getSchema(schemaContent);

        // Valid input
        Set<ValidationMessage> errors = schema.validate(
                "{\"name\": \"Alice\"}", InputFormat.JSON);
        System.out.println("Valid (non-blank): " + errors.size() + " errors");

        // Blank string should fail
        errors = schema.validate("{\"name\": \"   \"}", InputFormat.JSON);
        System.out.println("Blank string: " + errors.size() + " errors");
        errors.forEach(e -> System.out.println("  " + e.getMessage()));

        // Empty string should fail
        errors = schema.validate("{\"name\": \"\"}", InputFormat.JSON);
        System.out.println("Empty string: " + errors.size() + " errors");

        // ---- 2. Keyword and AbstractKeyword ----
        System.out.println("\n--- Keyword interface ---");
        Keyword keyword = new NotBlankKeyword();
        System.out.println("Keyword value: " + keyword.getValue());
        System.out.println("Keyword class: " + keyword.getClass().getName());
        System.out.println("Is AbstractKeyword: " + (keyword instanceof AbstractKeyword));

        // ---- 3. JsonValidator inspection ----
        inspectValidators(schema);

        // ---- 4. ValidationContext access ----
        inspectValidationContext(schema);

        System.out.println("\nCustom keyword examples - done!");
    }
}
