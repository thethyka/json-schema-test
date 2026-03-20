package org.example.introspection;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.*;
import com.networknt.schema.walk.JsonSchemaWalker;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class SchemaIntrospectionTest {

    private static JsonSchemaFactory factory;
    private static JsonSchema schema;

    @BeforeAll
    static void setup() {
        factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        schema = factory.getSchema("{\n" +
                "  \"$id\": \"https://example.com/test\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\", \"minLength\": 1 },\n" +
                "    \"age\": { \"type\": \"integer\", \"minimum\": 0 }\n" +
                "  },\n" +
                "  \"required\": [\"name\"]\n" +
                "}");
    }

    @Test
    void getSchemaNode_returnsJsonNode() {
        JsonNode node = schema.getSchemaNode();
        assertNotNull(node);
        assertTrue(node.has("properties"));
    }

    @Test
    void getSchemaLocation_notNull() {
        assertNotNull(schema.getSchemaLocation());
    }

    @Test
    void getId_returnsExpected() {
        assertEquals("https://example.com/test", schema.getId());
    }

    @Test
    void isSchemaResourceRoot_true() {
        assertTrue(schema.isSchemaResourceRoot());
    }

    @Test
    void findSchemaResourceRoot_notNull() {
        assertNotNull(schema.findSchemaResourceRoot());
    }

    @Test
    void findLexicalRoot_notNull() {
        assertNotNull(schema.findLexicalRoot());
    }

    @Test
    void getValidators_nonEmpty() {
        List<JsonValidator> validators = schema.getValidators();
        assertNotNull(validators);
        assertFalse(validators.isEmpty());
    }

    @Test
    void validators_haveKeywordsAndLocations() {
        for (JsonValidator validator : schema.getValidators()) {
            assertNotNull(validator.getKeyword());
            assertNotNull(validator.getSchemaLocation());
            assertNotNull(validator.getEvaluationPath());
        }
    }

    @Test
    void validators_areJsonSchemaWalkers() {
        for (JsonValidator validator : schema.getValidators()) {
            assertInstanceOf(JsonSchemaWalker.class, validator);
        }
    }

    @Test
    void validatorTypeCode_hasValue() {
        assertEquals("type", ValidatorTypeCode.TYPE.getValue());
        assertEquals("required", ValidatorTypeCode.REQUIRED.getValue());
        assertEquals("minimum", ValidatorTypeCode.MINIMUM.getValue());
    }

    @Test
    void validatorTypeCode_getVersionCode_notNull() {
        Object versionCode = ValidatorTypeCode.TYPE.getVersionCode();
        assertNotNull(versionCode);
    }

    @Test
    void jsonSchemaRef_resolvesSchema() {
        Supplier<JsonSchema> supplier = () -> schema;
        JsonSchemaRef ref = new JsonSchemaRef(supplier);
        JsonSchema resolved = ref.getSchema();
        assertNotNull(resolved);
        assertEquals(schema.getSchemaLocation(), resolved.getSchemaLocation());
    }

    @Test
    void jsonSchemaIdValidator_defaultExists() {
        assertNotNull(JsonSchemaIdValidator.DEFAULT);
    }

    @Test
    void jsonSchemaIdValidator_wiredIntoConfig() {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .schemaIdValidator(JsonSchemaIdValidator.DEFAULT)
                .build();
        JsonSchema s = factory.getSchema("{\"type\":\"object\"}", config);
        Set<ValidationMessage> errors = s.validate("{}", InputFormat.JSON);
        assertNotNull(errors);
    }

    @Test
    void defaultJsonMetaSchemaFactory_exists() {
        JsonMetaSchemaFactory msf = DefaultJsonMetaSchemaFactory.getInstance();
        assertNotNull(msf);
    }

    @Test
    void defaultJsonMetaSchemaFactory_resolvesMetaSchema() {
        JsonMetaSchemaFactory msf = DefaultJsonMetaSchemaFactory.getInstance();
        JsonMetaSchema resolved = msf.getMetaSchema(
                "https://json-schema.org/draft/2020-12/schema",
                factory,
                SchemaValidatorsConfig.builder().build());
        assertNotNull(resolved);
        assertNotNull(resolved.getIri());
    }

    @Test
    void vocabularyFactory_callable() {
        VocabularyFactory vf = iri -> null;
        assertNotNull(vf);
        assertNull(vf.getVocabulary("https://example.com/vocab"));
    }

    @Test
    void validationContext_notNull() {
        ValidationContext ctx = schema.getValidationContext();
        assertNotNull(ctx);
        assertNotNull(ctx.getMetaSchema());
        assertNotNull(ctx.getMetaSchema().getIri());
        assertNotNull(ctx.getJsonSchemaFactory());
        assertNotNull(ctx.getConfig());
    }
}
