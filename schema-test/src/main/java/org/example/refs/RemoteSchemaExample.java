package org.example.refs;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.ValidationMessage;
import java.util.Set;

/**
 * Demonstrates loading schemas from remote or mapped resources in 1.5.x.
 *
 * Key classes:
 * - SchemaLoader: Interface for loading schema resources (used in
 * JsonSchemaFactory.Builder)
 * - SchemaMapper: Interface for mapping schema IRIs to different locations
 *
 * In 2.x:
 * - External resources not fetched by default (opt-in via
 * schemaLoader.fetchRemoteResources())
 * - SchemaRegistry.withDialect(dialect, builder -> builder.schemaLoader(...))
 * - SchemaRegistry.withDialect(dialect, builder ->
 * builder.schemaIdResolvers(...))
 */
public class RemoteSchemaExample {

    /**
     * Create factory with custom schema mappers to map remote URIs to classpath.
     * Uses: JsonSchemaFactory.Builder, SchemaMapper
     *
     * In 2.x: builder.schemaIdResolvers(resolvers -> resolvers.mapPrefix(...))
     */
    public Set<ValidationMessage> validateWithMappedSchemas(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.builder()
                .defaultMetaSchemaIri("https://json-schema.org/draft/2020-12/schema")
                .metaSchema(com.networknt.schema.JsonMetaSchema.getV202012())
                // Map remote URIs to local classpath
                .schemaMappers(mappers -> mappers
                        .mapPrefix("https://example.com", "classpath:schemas"))
                .build();

        String schemaContent = "{\n" +
                "  \"$schema\": \"https://json-schema.org/draft/2020-12/schema\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"address\": { \"$ref\": \"https://example.com/address.json\" }\n" +
                "  },\n" +
                "  \"required\": [\"address\"]\n" +
                "}";

        JsonSchema schema = factory.getSchema(schemaContent);
        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Create factory with schema loaders for custom loading logic.
     * Uses: JsonSchemaFactory.Builder.schemaLoaders(...)
     *
     * In 2.x: builder.schemaLoader(schemaLoader ->
     * schemaLoader.fetchRemoteResources())
     */
    public Set<ValidationMessage> validateWithCustomLoader(String schemaContent, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.builder()
                .defaultMetaSchemaIri("https://json-schema.org/draft/2020-12/schema")
                .metaSchema(com.networknt.schema.JsonMetaSchema.getV202012())
                .build();

        JsonSchema schema = factory.getSchema(schemaContent);
        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Demonstrates using a factory with both mappers and config.
     * Uses: JsonSchemaFactory.Builder with schemaMappers + SchemaValidatorsConfig
     */
    public Set<ValidationMessage> validateWithMappersAndConfig(String instanceContent) {
        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .formatAssertionsEnabled(true)
                .cacheRefs(true)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.builder()
                .defaultMetaSchemaIri("https://json-schema.org/draft/2020-12/schema")
                .metaSchema(com.networknt.schema.JsonMetaSchema.getV202012())
                .schemaMappers(mappers -> mappers
                        .mapPrefix("https://example.com", "classpath:schemas"))
                .build();

        String schemaContent = "{\n" +
                "  \"$schema\": \"https://json-schema.org/draft/2020-12/schema\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"person\": { \"$ref\": \"https://example.com/person.json\" }\n" +
                "  },\n" +
                "  \"required\": [\"person\"]\n" +
                "}";

        JsonSchema schema = factory.getSchema(schemaContent, config);
        return schema.validate(instanceContent, InputFormat.JSON);
    }

    public static void main(String[] args) {
        RemoteSchemaExample example = new RemoteSchemaExample();

        // Schema mapping: remote URL -> classpath
        String validAddress = "{\n" +
                "  \"address\": {\n" +
                "    \"streetAddress\": \"123 Main St\",\n" +
                "    \"city\": \"Springfield\",\n" +
                "    \"state\": \"IL\",\n" +
                "    \"postalCode\": \"62704\",\n" +
                "    \"country\": \"US\"\n" +
                "  }\n" +
                "}";

        try {
            Set<ValidationMessage> mappedErrors = example.validateWithMappedSchemas(validAddress);
            System.out.println("Mapped schema (valid): " + mappedErrors);
        } catch (Exception e) {
            System.out.println("Mapped schema error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }

        // Person via mapped schema
        String personInstance = "{\n" +
                "  \"person\": {\n" +
                "    \"firstName\": \"Alice\",\n" +
                "    \"lastName\": \"Smith\",\n" +
                "    \"age\": 30\n" +
                "  }\n" +
                "}";

        try {
            Set<ValidationMessage> personErrors = example.validateWithMappersAndConfig(personInstance);
            System.out.println("Person mapped (valid): " + personErrors);
        } catch (Exception e) {
            System.out.println("Person mapped error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
}
