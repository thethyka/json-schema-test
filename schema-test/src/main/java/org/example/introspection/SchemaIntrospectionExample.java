package org.example.introspection;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.DefaultJsonMetaSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.JsonMetaSchema;
import com.networknt.schema.JsonMetaSchemaFactory;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.JsonSchemaIdValidator;
import com.networknt.schema.JsonSchemaRef;
import com.networknt.schema.JsonValidator;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationContext;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.ValidatorTypeCode;
import com.networknt.schema.VocabularyFactory;
import com.networknt.schema.walk.JsonSchemaWalker;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Demonstrates schema introspection and internal API types in 1.5.x
 * that are renamed or removed in 2.x.
 *
 * Key classes covered:
 * - JsonSchemaFactory (-> SchemaRegistry)
 * - JsonSchema (-> Schema) introspection: getSchemaNode(), getValidators(),
 * getValidationContext(), getId(), findSchemaResourceRoot()
 * - JsonValidator (-> keyword.KeywordValidator) — accessed via getValidators()
 * - JsonSchemaWalker (-> walk.Walker) — supertype of JsonValidator
 * - ValidationContext (-> SchemaContext) — accessed via getValidationContext()
 * - ValidatorTypeCode (-> keyword.KeywordType) — getVersionCode()
 * - VersionCode (-> SpecificationVersionRange) — package-private enum
 * - JsonSchemaRef (-> SchemaRef) — reference wrapper
 * - JsonSchemaIdValidator (-> SchemaIdValidator) — $id validation
 * - JsonMetaSchemaFactory (-> dialect.DialectRegistry) — meta-schema factory
 * - DefaultJsonMetaSchemaFactory — default implementation
 * - VocabularyFactory (-> vocabulary.VocabularyRegistry)
 */
public class SchemaIntrospectionExample {

    public static void main(String[] args) throws Exception {
        System.out.println(">>> introspection/SchemaIntrospectionExample");

        // ---- 1. Schema introspection ----
        System.out.println("--- JsonSchema introspection ---");
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        String schemaContent = "{\n" +
                "  \"$id\": \"https://example.com/test\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\", \"minLength\": 1 },\n" +
                "    \"age\": { \"type\": \"integer\", \"minimum\": 0 }\n" +
                "  },\n" +
                "  \"required\": [\"name\"]\n" +
                "}";

        JsonSchema schema = factory.getSchema(schemaContent);

        // getSchemaNode() — returns the JsonNode of the schema
        JsonNode schemaNode = schema.getSchemaNode();
        System.out.println("Schema node type: " + schemaNode.getNodeType());
        System.out.println("Schema has properties: " + schemaNode.has("properties"));

        // getSchemaLocation()
        SchemaLocation schemaLoc = schema.getSchemaLocation();
        System.out.println("Schema location: " + schemaLoc);

        // getId()
        String id = schema.getId();
        System.out.println("Schema $id: " + id);

        // isSchemaResourceRoot()
        System.out.println("Is schema resource root: " + schema.isSchemaResourceRoot());

        // findSchemaResourceRoot()
        JsonSchema root = schema.findSchemaResourceRoot();
        System.out.println("Schema resource root: " + root.getSchemaLocation());

        // findLexicalRoot()
        JsonSchema lexRoot = schema.findLexicalRoot();
        System.out.println("Lexical root: " + lexRoot.getSchemaLocation());

        // findAncestor()
        JsonSchema ancestor = schema.findAncestor();
        System.out.println("Ancestor: " + (ancestor != null ? ancestor.getSchemaLocation() : "null"));

        // ---- 2. getValidators() — List<JsonValidator> ----
        System.out.println("\n--- getValidators() -> List<JsonValidator> ---");
        List<JsonValidator> validators = schema.getValidators();
        System.out.println("Validator count: " + validators.size());
        for (JsonValidator validator : validators) {
            System.out.println("  keyword: " + validator.getKeyword()
                    + " (class: " + validator.getClass().getSimpleName() + ")"
                    + ", schemaLocation: " + validator.getSchemaLocation()
                    + ", evaluationPath: " + validator.getEvaluationPath());

            // JsonValidator extends JsonSchemaWalker — prove it
            boolean isWalker = validator instanceof JsonSchemaWalker;
            System.out.println("    is JsonSchemaWalker: " + isWalker);
        }

        // ---- 3. ValidatorTypeCode and VersionCode ----
        System.out.println("\n--- ValidatorTypeCode and VersionCode ---");
        // ValidatorTypeCode -> keyword.KeywordType in 2.x
        // VersionCode -> SpecificationVersionRange in 2.x (package-private)
        ValidatorTypeCode[] codes = {
                ValidatorTypeCode.TYPE,
                ValidatorTypeCode.REQUIRED,
                ValidatorTypeCode.MINIMUM,
                ValidatorTypeCode.MAXIMUM,
                ValidatorTypeCode.MIN_LENGTH,
                ValidatorTypeCode.PATTERN,
                ValidatorTypeCode.ENUM,
                ValidatorTypeCode.ALL_OF,
                ValidatorTypeCode.ANY_OF,
                ValidatorTypeCode.ONE_OF,
                ValidatorTypeCode.REF,
                ValidatorTypeCode.IF_THEN_ELSE,
                ValidatorTypeCode.UNEVALUATED_PROPERTIES,
                ValidatorTypeCode.PREFIX_ITEMS,
        };

        for (ValidatorTypeCode code : codes) {
            // getVersionCode() returns VersionCode enum (package-private in 1.5.x)
            // VersionCode -> SpecificationVersionRange in 2.x
            Object versionCode = code.getVersionCode();
            System.out.println("  " + code.getValue()
                    + " -> VersionCode: " + versionCode);
        }

        // ---- 4. JsonSchemaRef ----
        System.out.println("\n--- JsonSchemaRef ---");
        // JsonSchemaRef -> SchemaRef in 2.x
        // Wrap a schema in a Supplier-based ref
        Supplier<JsonSchema> schemaSupplier = () -> schema;
        JsonSchemaRef ref = new JsonSchemaRef(schemaSupplier);
        JsonSchema resolvedSchema = ref.getSchema();
        System.out.println("JsonSchemaRef resolved: " + resolvedSchema.getSchemaLocation());
        System.out.println("JsonSchemaRef class: " + ref.getClass().getName());

        // ---- 5. JsonSchemaIdValidator ----
        System.out.println("\n--- JsonSchemaIdValidator ---");
        // JsonSchemaIdValidator -> SchemaIdValidator in 2.x
        // Use the DEFAULT instance
        JsonSchemaIdValidator idValidator = JsonSchemaIdValidator.DEFAULT;
        System.out.println("Default JsonSchemaIdValidator: " + idValidator.getClass().getName());

        // Wire into config
        SchemaValidatorsConfig configWithIdValidator = SchemaValidatorsConfig.builder()
                .schemaIdValidator(idValidator)
                .build();
        JsonSchema schemaWithIdVal = factory.getSchema(schemaContent, configWithIdValidator);
        Set<ValidationMessage> errors = schemaWithIdVal.validate("{\"name\":\"Alice\"}", InputFormat.JSON);
        System.out.println("Validation with custom schemaIdValidator: " + errors.size() + " errors");

        // ---- 6. JsonMetaSchemaFactory / DefaultJsonMetaSchemaFactory ----
        System.out.println("\n--- JsonMetaSchemaFactory ---");
        // JsonMetaSchemaFactory -> dialect.DialectRegistry in 2.x
        JsonMetaSchemaFactory metaSchemaFactory = DefaultJsonMetaSchemaFactory.getInstance();
        System.out.println("DefaultJsonMetaSchemaFactory class: " + metaSchemaFactory.getClass().getName());

        // Use to get a meta-schema
        JsonMetaSchema resolved = metaSchemaFactory.getMetaSchema(
                "https://json-schema.org/draft/2020-12/schema",
                factory,
                SchemaValidatorsConfig.builder().build());
        System.out.println("Resolved meta-schema IRI: " + resolved.getIri());

        // Wire into factory builder as custom metaSchemaFactory
        JsonSchemaFactory customFactory = JsonSchemaFactory.builder()
                .defaultMetaSchemaIri("https://json-schema.org/draft/2020-12/schema")
                .metaSchema(JsonMetaSchema.getV202012())
                .metaSchemaFactory(metaSchemaFactory)
                .build();
        errors = customFactory.getSchema(schemaContent).validate("{\"name\":\"Bob\"}", InputFormat.JSON);
        System.out.println("Factory with custom metaSchemaFactory: " + errors.size() + " errors");

        // ---- 7. VocabularyFactory ----
        System.out.println("\n--- VocabularyFactory ---");
        // VocabularyFactory -> vocabulary.VocabularyRegistry in 2.x
        VocabularyFactory customVocabFactory = iri -> {
            System.out.println("  VocabularyFactory.getVocabulary called with: " + iri);
            return null; // return null to fall back to defaults
        };
        System.out.println("VocabularyFactory class: " + customVocabFactory.getClass().getName());

        // Wire into meta-schema builder
        JsonMetaSchema metaWithVocab = JsonMetaSchema.builder(
                "https://json-schema.org/draft/2020-12/schema",
                JsonMetaSchema.getV202012())
                .vocabularyFactory(customVocabFactory)
                .build();
        System.out.println("Meta-schema with VocabularyFactory IRI: " + metaWithVocab.getIri());

        // ---- 8. ValidationContext ----
        System.out.println("\n--- ValidationContext ---");
        // ValidationContext -> SchemaContext in 2.x
        ValidationContext valCtx = schema.getValidationContext();
        System.out.println("ValidationContext: " + valCtx.getClass().getName());
        System.out.println("  MetaSchema: " + valCtx.getMetaSchema().getIri());
        System.out.println("  Factory: " + valCtx.getJsonSchemaFactory().getClass().getName());
        System.out.println("  Config: " + valCtx.getConfig().getClass().getName());

        System.out.println("\nSchema introspection examples - done!");
    }
}
