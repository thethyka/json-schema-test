package org.example.walk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.ValidationResult;
import com.networknt.schema.walk.JsonSchemaWalkListener;
import com.networknt.schema.walk.WalkEvent;
import com.networknt.schema.walk.WalkFlow;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Demonstrates item (array) walk listeners and WalkFlow.SKIP / WalkFlow.ABORT.
 *
 * Migration notes (1.5.x -> 2.x):
 * - addItemWalkListener() deprecated -> builder.itemWalkListener()
 * - getArrayItemWalkListeners() renamed
 * - WalkFlow enum may be restructured
 */
public class ItemWalkExample {

    public static void main(String[] args) throws Exception {
        System.out.println(">>> walk/ItemWalkExample");
        ObjectMapper mapper = new ObjectMapper();

        JsonNode schemaNode = mapper.readTree(
                "{\"type\":\"object\","
                        + "\"properties\":{"
                        + "  \"tags\":{\"type\":\"array\",\"items\":{\"type\":\"string\"}},"
                        + "  \"scores\":{\"type\":\"array\",\"items\":{\"type\":\"integer\"}}"
                        + "}}");
        JsonNode data = mapper.readTree(
                "{\"tags\":[\"alpha\",\"beta\",\"gamma\"],\"scores\":[10,20,30]}");

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V201909);

        // ---- 1. Item walk listener (deprecated add) ----
        System.out.println("--- Item walk listener ---");
        SchemaValidatorsConfig config1 = new SchemaValidatorsConfig();
        List<String> itemPaths = new ArrayList<>();

        config1.addItemWalkListener(new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent walkEvent) {
                String path = walkEvent.getInstanceLocation().toString();
                itemPaths.add(path);
                System.out.println("  Item walk start: " + path
                        + ", node=" + walkEvent.getInstanceNode());
                return WalkFlow.CONTINUE;
            }

            @Override
            public void onWalkEnd(WalkEvent walkEvent, Set<ValidationMessage> msgs) {
                System.out.println("  Item walk end: " + walkEvent.getInstanceLocation());
            }
        });

        // Access item walk listeners
        List<JsonSchemaWalkListener> itemListeners = config1.getArrayItemWalkListeners();
        System.out.println("Registered item listeners: " + itemListeners.size());

        JsonSchema schema1 = factory.getSchema(schemaNode, config1);
        ValidationResult result1 = schema1.walk(data, true);
        System.out.println("Items walked: " + itemPaths);
        System.out.println("Validation errors: " + result1.getValidationMessages().size());

        // ---- 2. Item walk listener (builder pattern) ----
        System.out.println("\n--- Item walk listener (builder) ---");
        SchemaValidatorsConfig config2 = SchemaValidatorsConfig.builder()
                .itemWalkListener(new JsonSchemaWalkListener() {
                    @Override
                    public WalkFlow onWalkStart(WalkEvent walkEvent) {
                        System.out.println("  [Builder] item: " + walkEvent.getInstanceLocation());
                        return WalkFlow.CONTINUE;
                    }

                    @Override
                    public void onWalkEnd(WalkEvent e, Set<ValidationMessage> m) {
                    }
                })
                .build();

        JsonSchema schema2 = factory.getSchema(schemaNode, config2);
        schema2.walk(data, false);

        // ---- 3. WalkFlow.SKIP - skip walk but continue listeners ----
        System.out.println("\n--- WalkFlow.SKIP ---");
        SchemaValidatorsConfig skipConfig = new SchemaValidatorsConfig();
        List<String> skipPaths = new ArrayList<>();

        skipConfig.addItemWalkListener(new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent walkEvent) {
                skipPaths.add(walkEvent.getInstanceLocation().toString());
                System.out.println("  SKIP item: " + walkEvent.getInstanceLocation());
                return WalkFlow.SKIP; // Skip the walk method, continue other listeners
            }

            @Override
            public void onWalkEnd(WalkEvent walkEvent, Set<ValidationMessage> msgs) {
                System.out.println("  SKIP end: " + walkEvent.getInstanceLocation()
                        + " (still fires)");
            }
        });

        JsonSchema skipSchema = factory.getSchema(schemaNode, skipConfig);
        skipSchema.walk(data, true);
        System.out.println("Paths with SKIP: " + skipPaths);

        // ---- 4. WalkFlow.ABORT - abort walk entirely ----
        System.out.println("\n--- WalkFlow.ABORT ---");
        SchemaValidatorsConfig abortConfig = new SchemaValidatorsConfig();
        List<String> abortPaths = new ArrayList<>();

        abortConfig.addItemWalkListener(new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent walkEvent) {
                abortPaths.add(walkEvent.getInstanceLocation().toString());
                System.out.println("  ABORT item: " + walkEvent.getInstanceLocation());
                return WalkFlow.ABORT; // Abort all walk listeners and walk method
            }

            @Override
            public void onWalkEnd(WalkEvent walkEvent, Set<ValidationMessage> msgs) {
                System.out.println("  ABORT end (should not fire): "
                        + walkEvent.getInstanceLocation());
            }
        });

        JsonSchema abortSchema = factory.getSchema(schemaNode, abortConfig);
        abortSchema.walk(data, true);
        System.out.println("Paths with ABORT: " + abortPaths);

        // ---- 5. Multiple item listeners (deprecated addItemWalkListeners) ----
        System.out.println("\n--- Bulk item listeners ---");
        SchemaValidatorsConfig bulkConfig = new SchemaValidatorsConfig();
        List<JsonSchemaWalkListener> bulkListeners = new ArrayList<>();
        bulkListeners.add(new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent e) {
                System.out.println("  [Bulk-1] " + e.getInstanceLocation());
                return WalkFlow.CONTINUE;
            }

            @Override
            public void onWalkEnd(WalkEvent e, Set<ValidationMessage> m) {
            }
        });
        bulkListeners.add(new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent e) {
                System.out.println("  [Bulk-2] " + e.getInstanceLocation());
                return WalkFlow.CONTINUE;
            }

            @Override
            public void onWalkEnd(WalkEvent e, Set<ValidationMessage> m) {
            }
        });
        bulkConfig.addItemWalkListeners(bulkListeners);

        JsonSchema bulkSchema = factory.getSchema(schemaNode, bulkConfig);
        bulkSchema.walk(data, false);

        System.out.println("Item walk examples - done!");
    }
}
