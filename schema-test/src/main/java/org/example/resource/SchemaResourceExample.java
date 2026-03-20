package org.example.resource;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.AbsoluteIri;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.resource.InputStreamSource;
import com.networknt.schema.resource.SchemaLoader;
import com.networknt.schema.resource.SchemaLoaders;
import com.networknt.schema.resource.SchemaMapper;
import com.networknt.schema.resource.SchemaMappers;
import com.networknt.schema.resource.ClasspathSchemaLoader;
import com.networknt.schema.resource.MapSchemaLoader;
import com.networknt.schema.resource.MapSchemaMapper;
import com.networknt.schema.resource.MetaSchemaMapper;
import com.networknt.schema.resource.PrefixSchemaMapper;
import com.networknt.schema.resource.UriSchemaLoader;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Demonstrates SchemaLoader, SchemaMapper, and resource wiring from
 * the json-schema-validator 1.5.x resource package.
 *
 * Migration notes (1.5.x -> 2.x):
 * - SchemaLoader -> ResourceLoader
 * - SchemaLoaders -> ResourceLoaders
 * - SchemaMapper -> SchemaIdResolver (method map() -> resolve())
 * - SchemaMappers -> SchemaIdResolvers
 * - ClasspathSchemaLoader -> ClasspathResourceLoader
 * - UriSchemaLoader -> IriResourceLoader
 * - MapSchemaLoader -> MapResourceLoader
 * - MapSchemaMapper -> MapSchemaIdResolver
 * - PrefixSchemaMapper -> PrefixSchemaIdResolver
 * - MetaSchemaMapper -> MetaSchemaIdResolver
 */
public class SchemaResourceExample {

        public static void main(String[] args) throws Exception {
                System.out.println(">>> resource/SchemaResourceExample");
                ObjectMapper mapper = new ObjectMapper();

                // ---- 1. Custom SchemaLoader (functional interface) ----
                System.out.println("--- Custom SchemaLoader ---");
                String inlineSchema = "{\"type\":\"object\",\"properties\":{\"x\":{\"type\":\"string\"}}}";

                SchemaLoader customLoader = new SchemaLoader() {
                        @Override
                        public InputStreamSource getSchema(AbsoluteIri absoluteIri) {
                                System.out.println("  Custom loader invoked for: " + absoluteIri);
                                if ("https://example.com/my-schema".equals(absoluteIri.toString())) {
                                        return () -> new ByteArrayInputStream(
                                                        inlineSchema.getBytes(StandardCharsets.UTF_8));
                                }
                                return null;
                        }
                };

                JsonSchemaFactory customFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                                builder -> builder.schemaLoaders(schemaLoaders -> schemaLoaders.add(customLoader)));

                JsonSchema customSchema = customFactory.getSchema(
                                SchemaLocation.of("https://example.com/my-schema"));
                Set<ValidationMessage> errors = customSchema.validate(
                                mapper.readTree("{\"x\":\"hello\"}"));
                System.out.println("Custom loader validation errors: " + errors.size());

                // ---- 2. MapSchemaLoader ----
                System.out.println("\n--- MapSchemaLoader ---");
                Map<String, String> schemaMap = new HashMap<>();
                schemaMap.put("https://example.com/person",
                                "{\"type\":\"object\",\"properties\":{\"name\":{\"type\":\"string\"}},\"required\":[\"name\"]}");
                schemaMap.put("https://example.com/address",
                                "{\"type\":\"object\",\"properties\":{\"city\":{\"type\":\"string\"}}}");

                MapSchemaLoader mapLoader = new MapSchemaLoader(schemaMap);

                // Check a known IRI
                InputStreamSource source = mapLoader.getSchema(AbsoluteIri.of("https://example.com/person"));
                if (source != null) {
                        try (InputStream is = source.getInputStream()) {
                                JsonNode loaded = mapper.readTree(is);
                                System.out.println("MapSchemaLoader loaded: " + loaded);
                        }
                }

                // Wire into factory via schemaLoaders builder
                JsonSchemaFactory mapFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                                builder -> builder.schemaLoaders(schemaLoaders -> schemaLoaders.add(mapLoader)));

                JsonSchema personSchema = mapFactory.getSchema(
                                SchemaLocation.of("https://example.com/person"));
                errors = personSchema.validate(mapper.readTree("{\"name\":\"Alice\"}"));
                System.out.println("Person valid: " + errors.isEmpty());
                errors = personSchema.validate(mapper.readTree("{}"));
                System.out.println("Person missing name errors: " + errors.size());

                // ---- 3. MapSchemaLoader via function ----
                System.out.println("\n--- MapSchemaLoader (function) ---");
                MapSchemaLoader funcLoader = new MapSchemaLoader(schemaMap::get);
                source = funcLoader.getSchema(AbsoluteIri.of("https://example.com/address"));
                System.out.println("Function loader found address: " + (source != null));

                // ---- 4. SchemaLoaders builder (schemas shortcut) ----
                System.out.println("\n--- SchemaLoaders.builder().schemas() ---");
                JsonSchemaFactory schemasFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                                builder -> builder.schemaLoaders(schemaLoaders -> schemaLoaders.schemas(schemaMap)));

                JsonSchema addrSchema = schemasFactory.getSchema(
                                SchemaLocation.of("https://example.com/address"));
                errors = addrSchema.validate(mapper.readTree("{\"city\":\"NYC\"}"));
                System.out.println("Address schema valid: " + errors.isEmpty());

                // ---- 5. SchemaLoaders builder (function shortcut) ----
                System.out.println("\n--- SchemaLoaders.builder().schemas(Function) ---");
                JsonSchemaFactory funcFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                                builder -> builder
                                                .schemaLoaders(schemaLoaders -> schemaLoaders.schemas(schemaMap::get)));

                JsonSchema funcSchema = funcFactory.getSchema(
                                SchemaLocation.of("https://example.com/person"));
                errors = funcSchema.validate(mapper.readTree("{\"name\":\"Bob\"}"));
                System.out.println("Function factory valid: " + errors.isEmpty());

                // ---- 6. UriSchemaLoader ----
                System.out.println("\n--- UriSchemaLoader ---");
                // UriSchemaLoader -> IriResourceLoader in 2.x
                UriSchemaLoader uriLoader = new UriSchemaLoader();
                System.out.println("UriSchemaLoader class: " + uriLoader.getClass().getName());
                // Attempt to load a non-existent URI — returns null or throws
                try {
                        InputStreamSource uriSource = uriLoader.getSchema(
                                        AbsoluteIri.of("https://localhost:99999/nonexistent"));
                        System.out.println("UriSchemaLoader result: " + (uriSource != null ? "found" : "null"));
                } catch (Exception e) {
                        System.out.println("UriSchemaLoader for unreachable URI: " + e.getClass().getSimpleName());
                }

                // Wire UriSchemaLoader into factory
                JsonSchemaFactory uriFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                                builder -> builder.schemaLoaders(schemaLoaders -> schemaLoaders.add(uriLoader)));
                System.out.println("Factory with UriSchemaLoader created: " + uriFactory.getClass().getName());

                // ---- 7. ClasspathSchemaLoader ----
                System.out.println("\n--- ClasspathSchemaLoader ---");
                ClasspathSchemaLoader cpLoader = new ClasspathSchemaLoader();
                System.out.println("ClasspathSchemaLoader class: " + cpLoader.getClass().getName());

                // Test loading from classpath
                InputStreamSource cpSource = cpLoader.getSchema(
                                AbsoluteIri.of("classpath:schemas/basic-schema.json"));
                System.out.println("Classpath loader found schema: " + (cpSource != null));

                // ---- 8. Custom SchemaMapper (functional interface) ----
                System.out.println("\n--- Custom SchemaMapper ---");
                SchemaMapper customMapper = new SchemaMapper() {
                        @Override
                        public AbsoluteIri map(AbsoluteIri absoluteIri) {
                                String iri = absoluteIri.toString();
                                if (iri.startsWith("https://remote.example.com/")) {
                                        String mapped = iri.replace("https://remote.example.com/",
                                                        "https://example.com/");
                                        System.out.println("  Mapped: " + iri + " -> " + mapped);
                                        return AbsoluteIri.of(mapped);
                                }
                                return null;
                        }
                };

                JsonSchemaFactory mapperFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                                builder -> {
                                        builder.schemaMappers(schemaMappers -> schemaMappers.add(customMapper));
                                        builder.schemaLoaders(schemaLoaders -> schemaLoaders.schemas(schemaMap));
                                });

                // This should map remote.example.com/person -> example.com/person
                JsonSchema mappedSchema = mapperFactory.getSchema(
                                SchemaLocation.of("https://remote.example.com/person"));
                errors = mappedSchema.validate(mapper.readTree("{\"name\":\"Charlie\"}"));
                System.out.println("Mapped schema valid: " + errors.isEmpty());

                // ---- 9. PrefixSchemaMapper ----
                System.out.println("\n--- PrefixSchemaMapper ---");
                PrefixSchemaMapper prefixMapper = new PrefixSchemaMapper(
                                "https://cdn.example.com/schemas/", "classpath:");
                AbsoluteIri mapped = prefixMapper.map(
                                AbsoluteIri.of("https://cdn.example.com/schemas/person.json"));
                System.out.println("Prefix mapped: " + mapped);

                AbsoluteIri notMapped = prefixMapper.map(
                                AbsoluteIri.of("https://other.com/schema.json"));
                System.out.println("Not matched returns: " + notMapped);

                // Wire via schemaMappers builder shortcut
                JsonSchemaFactory prefixFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                                builder -> builder.schemaMappers(
                                                schemaMappers -> schemaMappers.mapPrefix(
                                                                "https://cdn.example.com/schemas/", "classpath:")));
                System.out.println("Prefix factory created successfully");

                // ---- 10. MapSchemaMapper ----
                System.out.println("\n--- MapSchemaMapper ---");
                Map<String, String> mappings = new HashMap<>();
                mappings.put("https://old.example.com/v1/schema", "https://example.com/person");

                MapSchemaMapper mapSchemaMapper = new MapSchemaMapper(mappings);
                AbsoluteIri mapResult = mapSchemaMapper.map(
                                AbsoluteIri.of("https://old.example.com/v1/schema"));
                System.out.println("MapSchemaMapper mapped: " + mapResult);

                AbsoluteIri mapMiss = mapSchemaMapper.map(
                                AbsoluteIri.of("https://unknown.com/schema"));
                System.out.println("MapSchemaMapper miss: " + mapMiss);

                // MapSchemaMapper with function
                MapSchemaMapper funcMapper = new MapSchemaMapper(mappings::get);
                System.out.println("Function MapSchemaMapper: " + funcMapper.getClass().getName());

                // Wire via schemaMappers builder shortcut
                JsonSchemaFactory mappingsFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012,
                                builder -> {
                                        builder.schemaMappers(schemaMappers -> schemaMappers.mappings(mappings));
                                        builder.schemaLoaders(schemaLoaders -> schemaLoaders.schemas(schemaMap));
                                });
                System.out.println("Mappings factory created successfully");

                // ---- 11. MetaSchemaMapper ----
                System.out.println("\n--- MetaSchemaMapper ---");
                MetaSchemaMapper metaMapper = new MetaSchemaMapper();
                System.out.println("MetaSchemaMapper class: " + metaMapper.getClass().getName());

                // Meta schemas are mapped to classpath
                AbsoluteIri metaMapped = metaMapper.map(
                                AbsoluteIri.of("https://json-schema.org/draft/2020-12/schema"));
                System.out.println("Meta schema mapped: " + metaMapped);

                // ---- 12. InputStreamSource (functional interface) ----
                System.out.println("\n--- InputStreamSource ---");
                InputStreamSource iss = () -> new ByteArrayInputStream(
                                "{\"type\":\"string\"}".getBytes(StandardCharsets.UTF_8));
                try (InputStream is = iss.getInputStream()) {
                        JsonNode issNode = mapper.readTree(is);
                        System.out.println("InputStreamSource result: " + issNode);
                }

                // ---- 13. SchemaLoaders collection ----
                System.out.println("\n--- SchemaLoaders.builder() ---");
                SchemaLoaders loaders = SchemaLoaders.builder()
                                .add(customLoader)
                                .add(mapLoader)
                                .build();
                System.out.println("SchemaLoaders size: " + loaders.size());

                // ---- 14. SchemaMappers collection ----
                System.out.println("\n--- SchemaMappers.builder() ---");
                SchemaMappers mappers = SchemaMappers.builder()
                                .add(customMapper)
                                .add(prefixMapper)
                                .add(mapSchemaMapper)
                                .mapPrefix("https://another.com/", "classpath:")
                                .mappings(mappings)
                                .build();
                System.out.println("SchemaMappers size: " + mappers.size());

                System.out.println("Schema resource examples - done!");
        }
}
