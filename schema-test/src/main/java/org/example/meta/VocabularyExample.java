package org.example.meta;

import com.networknt.schema.JsonMetaSchema;
import com.networknt.schema.JsonSchemaFactory;

import java.util.Map;

/**
 * Demonstrates the Vocabulary and VocabularyFactory classes in 1.5.x.
 *
 * In 2.x:
 * - VocabularyFactory -> vocabulary.VocabularyRegistry
 * - Vocabulary stays similar
 *
 * Vocabularies represent a collection of keywords that are part of a dialect.
 * Each vocabulary has an IRI identifier and a set of keywords.
 */
public class VocabularyExample {

    /**
     * Inspect the vocabularies of a meta-schema.
     * Uses: JsonMetaSchema.getVocabularies()
     */
    public void printVocabularies() {
        JsonMetaSchema draft202012 = JsonMetaSchema.getV202012();

        System.out.println("=== Draft 2020-12 Vocabularies ===");
        Map<String, Boolean> vocabularies = draft202012.getVocabularies();
        if (vocabularies != null) {
            vocabularies.forEach((iri, required) -> {
                System.out.println("  " + iri + " (required: " + required + ")");
            });
        } else {
            System.out.println("  No explicit vocabularies (may not be exposed in this API version)");
        }

        // Also check other drafts
        System.out.println("\n=== Draft 2019-09 Vocabularies ===");
        JsonMetaSchema draft201909 = JsonMetaSchema.getV201909();
        Map<String, Boolean> v201909Vocab = draft201909.getVocabularies();
        if (v201909Vocab != null) {
            v201909Vocab.forEach((iri, required) -> {
                System.out.println("  " + iri + " (required: " + required + ")");
            });
        }
    }

    /**
     * Demonstrates that earlier drafts (V4, V6, V7) don't have explicit
     * vocabularies.
     */
    public void printPreVocabularyDrafts() {
        System.out.println("=== Pre-Vocabulary Drafts ===");

        System.out.println("V4 IRI: " + JsonMetaSchema.getV4().getIri());
        System.out.println("V4 vocabularies: " + JsonMetaSchema.getV4().getVocabularies());

        System.out.println("V6 IRI: " + JsonMetaSchema.getV6().getIri());
        System.out.println("V6 vocabularies: " + JsonMetaSchema.getV6().getVocabularies());

        System.out.println("V7 IRI: " + JsonMetaSchema.getV7().getIri());
        System.out.println("V7 vocabularies: " + JsonMetaSchema.getV7().getVocabularies());
    }

    /**
     * Create a factory using specific meta-schemas only.
     * Uses: JsonSchemaFactory.builder().metaSchema(JsonMetaSchema)
     */
    public JsonSchemaFactory createFactoryWithSpecificDialects() {
        return JsonSchemaFactory.builder()
                .defaultMetaSchemaIri(JsonMetaSchema.getV202012().getIri())
                .metaSchema(JsonMetaSchema.getV202012())
                .metaSchema(JsonMetaSchema.getV201909())
                .build();
    }

    public static void main(String[] args) {
        VocabularyExample example = new VocabularyExample();

        example.printVocabularies();
        System.out.println();
        example.printPreVocabularyDrafts();

        System.out.println("\n=== Factory with specific dialects ===");
        JsonSchemaFactory factory = example.createFactoryWithSpecificDialects();
        System.out.println("Factory created: " + factory);
    }
}
