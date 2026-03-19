package org.example.drafts;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.SpecVersionDetector;
import com.networknt.schema.ValidationMessage;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Set;

/**
 * Demonstrates creating schemas for each supported draft version using
 * SpecVersion.VersionFlag.
 *
 * In 2.x these migrate to:
 * - SpecVersion.VersionFlag.V4 -> SpecificationVersion.DRAFT_04
 * - SpecVersion.VersionFlag.V6 -> SpecificationVersion.DRAFT_06
 * - SpecVersion.VersionFlag.V7 -> SpecificationVersion.DRAFT_07
 * - SpecVersion.VersionFlag.V201909 -> SpecificationVersion.DRAFT_2019_09
 * - SpecVersion.VersionFlag.V202012 -> SpecificationVersion.DRAFT_2020_12
 *
 * Also: JsonSchemaFactory.getInstance(VersionFlag) ->
 * SchemaRegistry.withDialect(Dialects.getDraft...)
 * And: SpecVersionDetector is used to auto-detect draft version from schema.
 */
public class DraftVersionExamples {

    private static final ObjectMapper mapper = new ObjectMapper();

    // =====================================================================
    // Draft 4
    // =====================================================================

    /**
     * Create a Draft 4 schema using SpecVersion.VersionFlag.V4.
     * Draft 4 uses "id" instead of "$id" and does not support if/then/else.
     */
    public Set<ValidationMessage> validateDraft4(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V4);
        SchemaLocation location = SchemaLocation.of("classpath:schemas/draft4/user-v4.json");
        JsonSchema schema = factory.getSchema(location);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Draft 4 inline schema with features specific to v4.
     * Uses: exclusiveMinimum as boolean (Draft 4 style), additionalProperties.
     */
    public Set<ValidationMessage> validateDraft4Inline(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"$schema\": \"http://json-schema.org/draft-04/schema#\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"score\": {\n" +
                "      \"type\": \"integer\",\n" +
                "      \"minimum\": 0,\n" +
                "      \"exclusiveMinimum\": true,\n" +
                "      \"maximum\": 100\n" +
                "    }\n" +
                "  },\n" +
                "  \"required\": [\"score\"]\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V4);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    // =====================================================================
    // Draft 6
    // =====================================================================

    /**
     * Create a Draft 6 schema using SpecVersion.VersionFlag.V6.
     * Draft 6 introduces $id, const, contains, propertyNames.
     */
    public Set<ValidationMessage> validateDraft6(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V6);
        SchemaLocation location = SchemaLocation.of("classpath:schemas/draft6/config-v6.json");
        JsonSchema schema = factory.getSchema(location);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Draft 6 inline with const keyword.
     */
    public Set<ValidationMessage> validateDraft6Inline(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"$schema\": \"http://json-schema.org/draft-06/schema#\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"version\": { \"const\": 2 },\n" +
                "    \"tags\": {\n" +
                "      \"type\": \"array\",\n" +
                "      \"contains\": { \"type\": \"string\", \"const\": \"required-tag\" }\n" +
                "    }\n" +
                "  },\n" +
                "  \"required\": [\"version\"]\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V6);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    // =====================================================================
    // Draft 7
    // =====================================================================

    /**
     * Create a Draft 7 schema using SpecVersion.VersionFlag.V7.
     * Draft 7 introduces if/then/else, readOnly, writeOnly, contentEncoding,
     * contentMediaType.
     */
    public Set<ValidationMessage> validateDraft7(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
        SchemaLocation location = SchemaLocation.of("classpath:schemas/draft7/event-v7.json");
        JsonSchema schema = factory.getSchema(location);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Draft 7 inline with if/then/else.
     */
    public Set<ValidationMessage> validateDraft7IfThenElse(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"$schema\": \"http://json-schema.org/draft-07/schema#\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"type\": { \"type\": \"string\", \"enum\": [\"residential\", \"business\"] },\n" +
                "    \"companyName\": { \"type\": \"string\" }\n" +
                "  },\n" +
                "  \"required\": [\"type\"],\n" +
                "  \"if\": {\n" +
                "    \"properties\": { \"type\": { \"const\": \"business\" } }\n" +
                "  },\n" +
                "  \"then\": {\n" +
                "    \"required\": [\"companyName\"]\n" +
                "  }\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    // =====================================================================
    // Draft 2019-09
    // =====================================================================

    /**
     * Create a Draft 2019-09 schema using SpecVersion.VersionFlag.V201909.
     * Introduces $anchor, $recursiveRef, $recursiveAnchor,
     * unevaluatedProperties/Items,
     * minContains, maxContains.
     */
    public Set<ValidationMessage> validateDraft201909(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V201909);
        SchemaLocation location = SchemaLocation.of("classpath:schemas/draft201909/document-v201909.json");
        JsonSchema schema = factory.getSchema(location);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Draft 2019-09 inline with unevaluatedProperties.
     */
    public Set<ValidationMessage> validateDraft201909Unevaluated(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"$schema\": \"https://json-schema.org/draft/2019-09/schema\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\" },\n" +
                "    \"age\": { \"type\": \"integer\" }\n" +
                "  },\n" +
                "  \"unevaluatedProperties\": false\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V201909);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    // =====================================================================
    // Draft 2020-12
    // =====================================================================

    /**
     * Create a Draft 2020-12 schema using SpecVersion.VersionFlag.V202012.
     * Introduces prefixItems, $dynamicRef, $dynamicAnchor.
     */
    public Set<ValidationMessage> validateDraft202012(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        SchemaLocation location = SchemaLocation.of("classpath:schemas/draft202012/article-v202012.json");
        JsonSchema schema = factory.getSchema(location);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Draft 2020-12 inline with prefixItems.
     */
    public Set<ValidationMessage> validateDraft202012PrefixItems(String instanceContent) {
        String schemaContent = "{\n" +
                "  \"$schema\": \"https://json-schema.org/draft/2020-12/schema\",\n" +
                "  \"type\": \"array\",\n" +
                "  \"prefixItems\": [\n" +
                "    { \"type\": \"string\" },\n" +
                "    { \"type\": \"integer\" },\n" +
                "    { \"type\": \"boolean\" }\n" +
                "  ],\n" +
                "  \"items\": false\n" +
                "}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    // =====================================================================
    // Auto-detection with SpecVersionDetector
    // =====================================================================

    /**
     * Auto-detect the draft version from the $schema keyword using
     * SpecVersionDetector.
     * Uses: SpecVersionDetector.detect(JsonNode)
     */
    public SpecVersion.VersionFlag detectVersion(String schemaContent) throws Exception {
        JsonNode schemaNode = mapper.readTree(schemaContent);
        return SpecVersionDetector.detect(schemaNode);
    }

    /**
     * Auto-detect and validate using detected version.
     */
    public Set<ValidationMessage> validateAutoDetect(String schemaContent, String instanceContent) throws Exception {
        SpecVersion.VersionFlag version = detectVersion(schemaContent);
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(version);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    public static void main(String[] args) throws Exception {
        DraftVersionExamples example = new DraftVersionExamples();

        // Draft 4
        String v4User = "{\"username\": \"admin\", \"password\": \"secret123\", \"role\": \"admin\"}";
        System.out.println("Draft 4: " + example.validateDraft4(v4User));

        String v4Score = "{\"score\": 0}"; // exclusiveMinimum=true means > 0
        System.out.println("Draft 4 exclusive min: " + example.validateDraft4Inline(v4Score));

        // Draft 6
        String v6Config = "{\"appName\": \"MyApp\", \"version\": \"1.0.0\", \"features\": {\"darkMode\": true}}";
        System.out.println("Draft 6: " + example.validateDraft6(v6Config));

        // Draft 7 if/then/else
        String business = "{\"type\": \"business\"}"; // missing companyName
        System.out.println("Draft 7 if/then: " + example.validateDraft7IfThenElse(business));

        // Draft 2019-09 unevaluated
        String withExtra = "{\"name\": \"Alice\", \"age\": 30, \"extra\": \"field\"}";
        System.out.println("Draft 2019-09 unevaluated: " + example.validateDraft201909Unevaluated(withExtra));

        // Draft 2020-12 prefixItems
        String tuple = "[\"hello\", 42, true]";
        System.out.println("Draft 2020-12 prefixItems (valid): " + example.validateDraft202012PrefixItems(tuple));

        String badTuple = "[\"hello\", 42, true, \"extra\"]"; // items: false -> no extra items
        System.out.println("Draft 2020-12 prefixItems (extra): " + example.validateDraft202012PrefixItems(badTuple));

        // Auto-detect
        String schemaWithVersion = "{\"$schema\": \"http://json-schema.org/draft-07/schema#\", \"type\": \"string\"}";
        SpecVersion.VersionFlag detected = example.detectVersion(schemaWithVersion);
        System.out.println("Auto-detected version: " + detected);
    }
}
