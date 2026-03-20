package org.example.meta;

import com.networknt.schema.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CustomKeywordTest {

    @Test
    void customKeyword_validNonBlank_noErrors() {
        JsonSchemaFactory factory = CustomKeywordExample.createFactoryWithCustomKeyword();
        JsonSchema schema = factory.getSchema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\", \"x-notBlank\": true }\n" +
                "  },\n" +
                "  \"required\": [\"name\"]\n" +
                "}");
        Set<ValidationMessage> errors = schema.validate("{\"name\": \"Alice\"}", InputFormat.JSON);
        assertTrue(errors.isEmpty());
    }

    @Test
    void customKeyword_blankString_hasErrors() {
        JsonSchemaFactory factory = CustomKeywordExample.createFactoryWithCustomKeyword();
        JsonSchema schema = factory.getSchema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\", \"x-notBlank\": true }\n" +
                "  },\n" +
                "  \"required\": [\"name\"]\n" +
                "}");
        Set<ValidationMessage> errors = schema.validate("{\"name\": \"   \"}", InputFormat.JSON);
        assertEquals(1, errors.size());
    }

    @Test
    void customKeyword_emptyString_hasErrors() {
        JsonSchemaFactory factory = CustomKeywordExample.createFactoryWithCustomKeyword();
        JsonSchema schema = factory.getSchema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\", \"x-notBlank\": true }\n" +
                "  },\n" +
                "  \"required\": [\"name\"]\n" +
                "}");
        Set<ValidationMessage> errors = schema.validate("{\"name\": \"\"}", InputFormat.JSON);
        assertEquals(1, errors.size());
    }

    @Test
    void keywordInterface_valueIsCorrect() {
        Keyword keyword = new CustomKeywordExample.NotBlankKeyword();
        assertEquals("x-notBlank", keyword.getValue());
        assertInstanceOf(AbstractKeyword.class, keyword);
    }

    @Test
    void schema_getValidators_notEmpty() {
        JsonSchemaFactory factory = CustomKeywordExample.createFactoryWithCustomKeyword();
        JsonSchema schema = factory.getSchema("{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\", \"x-notBlank\": true }\n" +
                "  }\n" +
                "}");
        List<JsonValidator> validators = schema.getValidators();
        assertFalse(validators.isEmpty());
    }

    @Test
    void schema_getValidationContext_notNull() {
        JsonSchemaFactory factory = CustomKeywordExample.createFactoryWithCustomKeyword();
        JsonSchema schema = factory.getSchema("{\"type\": \"object\"}");
        ValidationContext ctx = schema.getValidationContext();
        assertNotNull(ctx);
        assertNotNull(ctx.getMetaSchema());
        assertNotNull(ctx.getMetaSchema().getIri());
        assertNotNull(ctx.getJsonSchemaFactory());
        assertNotNull(ctx.getConfig());
    }
}
