package org.example.meta;

import com.networknt.schema.JsonMetaSchema;
import com.networknt.schema.JsonSchemaFactory;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MetaSchemaTest {

    @Test
    void standardMetaSchemas_haveIri() {
        assertNotNull(JsonMetaSchema.getV4().getIri());
        assertNotNull(JsonMetaSchema.getV6().getIri());
        assertNotNull(JsonMetaSchema.getV7().getIri());
        assertNotNull(JsonMetaSchema.getV201909().getIri());
        assertNotNull(JsonMetaSchema.getV202012().getIri());
    }

    @Test
    void v202012_hasKeywords() {
        Map<String, ?> keywords = JsonMetaSchema.getV202012().getKeywords();
        assertNotNull(keywords);
        assertFalse(keywords.isEmpty());
    }

    @Test
    void v202012_hasVocabularies() {
        Map<String, Boolean> vocabularies = JsonMetaSchema.getV202012().getVocabularies();
        assertNotNull(vocabularies);
        assertFalse(vocabularies.isEmpty());
    }

    @Test
    void v4v6v7_vocabulariesMayBeNullOrEmpty() {
        // Pre-vocabulary drafts may return null or empty
        Map<String, Boolean> v4Vocab = JsonMetaSchema.getV4().getVocabularies();
        // Just asserting no exception — value can be null/empty
        assertNotNull(JsonMetaSchema.getV4().getIri());
    }

    @Test
    void factoryWithSpecificDialects_creates() {
        VocabularyExample example = new VocabularyExample();
        JsonSchemaFactory factory = example.createFactoryWithSpecificDialects();
        assertNotNull(factory);
    }
}
