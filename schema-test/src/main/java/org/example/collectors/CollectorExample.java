package org.example.collectors;

import com.networknt.schema.Collector;
import com.networknt.schema.CollectorContext;
import com.networknt.schema.ExecutionContext;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Demonstrates the Collector and CollectorContext classes in
 * json-schema-validator 1.5.x.
 *
 * Collectors allow gathering information during validation walks, such as
 * collecting all evaluated properties or paths visited.
 *
 * Key classes:
 * - Collector&lt;E&gt;: Interface for collecting validation info
 * - CollectorContext: Context holding collector instances
 * - AbstractCollector&lt;E&gt;: Base collector implementation
 *
 * In 2.x:
 * - CollectorContext stays similar
 * - Collector interface stays similar
 */
public class CollectorExample {

    /**
     * Demonstrates accessing CollectorContext from ExecutionContext.
     * Uses: ExecutionContext.getCollectorContext(), CollectorContext
     */
    public void demonstrateCollectorContext(String schemaContent, String instanceContent) throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        // Validate with a consumer that accesses the collector context
        Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON,
                (Consumer<ExecutionContext>) ctx -> {
                    CollectorContext collectorContext = ctx.getCollectorContext();
                    System.out.println("CollectorContext available: " + (collectorContext != null));
                });

        System.out.println("Validation errors: " + errors);
    }

    /**
     * Demonstrates creating a custom Collector implementation.
     * Uses: Collector&lt;E&gt; interface
     */
    public static class PropertyCollector implements Collector<List<String>> {
        private final List<String> collectedProperties = new ArrayList<>();

        @Override
        public List<String> collect() {
            return new ArrayList<>(collectedProperties);
        }

        @Override
        public void combine(Object o) {
            if (o instanceof String) {
                collectedProperties.add((String) o);
            }
        }

        public void addProperty(String property) {
            collectedProperties.add(property);
        }
    }

    /**
     * Demonstrates using CollectorContext to store and retrieve named collectors.
     * Uses: CollectorContext.add(String, Object), CollectorContext.get(String)
     */
    public void demonstrateNamedCollectors(String schemaContent, String instanceContent) throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON,
                (Consumer<ExecutionContext>) ctx -> {
                    CollectorContext collectorContext = ctx.getCollectorContext();

                    // Add a named collector
                    collectorContext.add("myData", "some-value");
                });

        System.out.println("Validation errors: " + errors);
    }

    /**
     * Validates and collects metadata using the ExecutionContext consumer pattern.
     */
    public void validateAndCollect(String schemaContent, String instanceContent) throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        final List<String> validatedPaths = new ArrayList<>();

        Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON);

        // After validation, inspect the errors for collected path info
        for (ValidationMessage error : errors) {
            validatedPaths.add(error.getInstanceLocation().toString());
        }

        System.out.println("Validated paths with errors: " + validatedPaths);
        System.out.println("Total errors: " + errors.size());
    }

    public static void main(String[] args) throws Exception {
        CollectorExample example = new CollectorExample();

        String schema = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\" },\n" +
                "    \"age\": { \"type\": \"integer\" },\n" +
                "    \"tags\": { \"type\": \"array\", \"items\": { \"type\": \"string\" } }\n" +
                "  },\n" +
                "  \"required\": [\"name\", \"age\"]\n" +
                "}";

        String instance = "{\"name\": 123, \"tags\": [1, 2]}";

        System.out.println("=== Collector Context Demo ===");
        example.demonstrateCollectorContext(schema, instance);

        System.out.println("\n=== Named Collectors Demo ===");
        example.demonstrateNamedCollectors(schema, instance);

        System.out.println("\n=== Validate and Collect ===");
        example.validateAndCollect(schema, instance);
    }
}
