package org.example.walk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.ExecutionContext;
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
 * Demonstrates property walk listeners, WalkEvent inspection, and WalkFlow
 * control
 * using the json-schema-validator 1.5.x walk API.
 *
 * Migration notes (1.5.x -> 2.x):
 * - JsonSchemaWalkListener -> WalkListener
 * - WalkEvent fields renamed (getSchema -> getSchema on Schema not JsonSchema)
 * - SchemaValidatorsConfig walk methods -> SchemaRegistryConfig equivalents
 * - addPropertyWalkListener() deprecated -> use builder pattern
 */
public class WalkingExample {

    public static void main(String[] args) throws Exception {
        System.out.println(">>> walk/WalkingExample");
        ObjectMapper mapper = new ObjectMapper();

        JsonNode schemaNode = mapper.readTree(
                "{\"type\":\"object\",\"properties\":{\"name\":{\"type\":\"string\"},\"age\":{\"type\":\"integer\"}}}");
        JsonNode validData = mapper.readTree("{\"name\":\"John\",\"age\":30}");
        JsonNode invalidData = mapper.readTree("{\"name\":123,\"age\":\"notAnInt\"}");

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V201909);

        // ---- 1. Property Walk Listener (deprecated add method) ----
        System.out.println("--- Property walk listener (deprecated add) ---");
        SchemaValidatorsConfig config = new SchemaValidatorsConfig();
        List<String> walkedPaths = new ArrayList<>();

        config.addPropertyWalkListener(new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent walkEvent) {
                String path = walkEvent.getInstanceLocation().toString();
                walkedPaths.add(path);
                System.out.println("  Walk start: path=" + path
                        + ", keyword=" + walkEvent.getKeyword()
                        + ", node=" + walkEvent.getInstanceNode());
                // Inspect WalkEvent fields
                JsonNode rootNode = walkEvent.getRootNode();
                JsonSchema parentSchema = walkEvent.getSchema();
                System.out.println("    rootNode type: " + (rootNode != null ? rootNode.getNodeType() : "null"));
                System.out.println("    schema node: " + parentSchema.getSchemaNode());
                return WalkFlow.CONTINUE;
            }

            @Override
            public void onWalkEnd(WalkEvent walkEvent, Set<ValidationMessage> validationMessages) {
                System.out.println("  Walk end: path=" + walkEvent.getInstanceLocation()
                        + ", errors=" + validationMessages.size());
            }
        });

        JsonSchema schema = factory.getSchema(schemaNode, config);

        // Walk WITH validation
        System.out.println("Walking with validation (valid data):");
        ValidationResult result = schema.walk(validData, true);
        System.out.println("Validation messages: " + result.getValidationMessages().size());

        walkedPaths.clear();
        System.out.println("\nWalking with validation (invalid data):");
        result = schema.walk(invalidData, true);
        System.out.println("Validation messages: " + result.getValidationMessages().size());

        // Walk WITHOUT validation
        walkedPaths.clear();
        System.out.println("\nWalking without validation:");
        result = schema.walk(validData, false);
        System.out.println("Properties walked: " + walkedPaths);

        // ---- 2. Property Walk Listener (builder pattern) ----
        System.out.println("\n--- Property walk listener (builder) ---");
        SchemaValidatorsConfig builderConfig = SchemaValidatorsConfig.builder()
                .propertyWalkListener(new JsonSchemaWalkListener() {
                    @Override
                    public WalkFlow onWalkStart(WalkEvent walkEvent) {
                        System.out.println("  [Builder] walk: " + walkEvent.getInstanceLocation());
                        return WalkFlow.CONTINUE;
                    }

                    @Override
                    public void onWalkEnd(WalkEvent walkEvent, Set<ValidationMessage> msgs) {
                        // no-op
                    }
                })
                .build();
        JsonSchema builderSchema = factory.getSchema(schemaNode, builderConfig);
        builderSchema.walk(validData, false);

        // ---- 3. Walking with null data (schema-only walk) ----
        System.out.println("\n--- Walking with null data ---");
        schema.walk(null, false);

        // ---- 4. WalkFlow enum values ----
        System.out.println("\n--- WalkFlow enum ---");
        for (WalkFlow flow : WalkFlow.values()) {
            System.out.println("  " + flow.name() + " -> " + flow.getName()
                    + ": " + flow.getDescription());
        }

        // ---- 5. Multiple property listeners ----
        System.out.println("\n--- Multiple walk listeners ---");
        SchemaValidatorsConfig multiConfig = new SchemaValidatorsConfig();
        multiConfig.addPropertyWalkListener(new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent event) {
                System.out.println("  Listener-A: " + event.getInstanceLocation());
                return WalkFlow.CONTINUE;
            }

            @Override
            public void onWalkEnd(WalkEvent e, Set<ValidationMessage> m) {
            }
        });
        multiConfig.addPropertyWalkListener(new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent event) {
                System.out.println("  Listener-B: " + event.getInstanceLocation());
                return WalkFlow.CONTINUE;
            }

            @Override
            public void onWalkEnd(WalkEvent e, Set<ValidationMessage> m) {
            }
        });

        List<JsonSchemaWalkListener> listeners = multiConfig.getPropertyWalkListeners();
        System.out.println("Registered property listeners: " + listeners.size());
        JsonSchema multiSchema = factory.getSchema(schemaNode, multiConfig);
        multiSchema.walk(validData, false);

        // ---- 6. Walk with ExecutionContext ----
        System.out.println("\n--- Walk with ExecutionContext ---");
        ExecutionContext ctx = new ExecutionContext();
        ValidationResult ctxResult = schema.walk(ctx, validData, true);
        System.out.println("Context walk errors: " + ctxResult.getValidationMessages().size());

        System.out.println("Walking examples - done!");
    }
}
