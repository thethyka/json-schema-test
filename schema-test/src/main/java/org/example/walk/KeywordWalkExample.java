package org.example.walk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.walk.JsonSchemaWalkListener;
import com.networknt.schema.walk.WalkEvent;
import com.networknt.schema.walk.WalkFlow;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Demonstrates keyword-specific walk listeners using the 1.5.x walk API.
 *
 * Migration notes (1.5.x -> 2.x):
 * - addKeywordWalkListener(keyword, listener) API changes
 * - SchemaValidatorsConfig.ALL_KEYWORD_WALK_LISTENER_KEY constant usage
 * - getKeywordWalkListenersMap() renamed
 */
public class KeywordWalkExample {

    public static void main(String[] args) throws Exception {
        System.out.println(">>> walk/KeywordWalkExample");
        ObjectMapper mapper = new ObjectMapper();

        JsonNode schemaNode = mapper.readTree(
                "{\"type\":\"object\","
                        + "\"properties\":{\"name\":{\"type\":\"string\",\"minLength\":2},"
                        + "\"tags\":{\"type\":\"array\",\"items\":{\"type\":\"string\"}}},"
                        + "\"required\":[\"name\"]}");
        JsonNode data = mapper.readTree("{\"name\":\"Jo\",\"tags\":[\"a\",\"b\"]}");

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V201909);

        // ---- 1. Keyword-specific walk listener (deprecated add) ----
        System.out.println("--- Keyword-specific listener (type keyword) ---");
        SchemaValidatorsConfig config1 = new SchemaValidatorsConfig();

        config1.addKeywordWalkListener("type", new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent walkEvent) {
                System.out.println("  [type] walk start: " + walkEvent.getInstanceLocation()
                        + " keyword=" + walkEvent.getKeyword());
                return WalkFlow.CONTINUE;
            }

            @Override
            public void onWalkEnd(WalkEvent walkEvent, Set<ValidationMessage> msgs) {
                System.out.println("  [type] walk end: errors=" + msgs.size());
            }
        });

        JsonSchema schema1 = factory.getSchema(schemaNode, config1);
        schema1.walk(data, true);

        // ---- 2. All-keyword walk listener (deprecated add, no keyword arg) ----
        System.out.println("\n--- All-keyword listener ---");
        SchemaValidatorsConfig config2 = new SchemaValidatorsConfig();
        List<String> allKeywords = new ArrayList<>();

        config2.addKeywordWalkListener(new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent walkEvent) {
                allKeywords.add(walkEvent.getKeyword());
                return WalkFlow.CONTINUE;
            }

            @Override
            public void onWalkEnd(WalkEvent e, Set<ValidationMessage> m) {
            }
        });

        // Access the ALL_KEYWORD_WALK_LISTENER_KEY constant
        String allKey = SchemaValidatorsConfig.ALL_KEYWORD_WALK_LISTENER_KEY;
        System.out.println("All-keyword key: " + allKey);

        // Access the keyword walk listeners map
        Map<String, List<JsonSchemaWalkListener>> listenerMap = config2.getKeywordWalkListenersMap();
        System.out.println("Keyword listener map keys: " + listenerMap.keySet());

        JsonSchema schema2 = factory.getSchema(schemaNode, config2);
        schema2.walk(data, true);
        System.out.println("Keywords encountered: " + allKeywords);

        // ---- 3. Keyword walk listener (builder pattern) ----
        System.out.println("\n--- Keyword listener (builder) ---");
        SchemaValidatorsConfig config3 = SchemaValidatorsConfig.builder()
                .keywordWalkListener("properties", new JsonSchemaWalkListener() {
                    @Override
                    public WalkFlow onWalkStart(WalkEvent walkEvent) {
                        System.out.println("  [builder/properties] walk: " + walkEvent.getInstanceLocation());
                        return WalkFlow.CONTINUE;
                    }

                    @Override
                    public void onWalkEnd(WalkEvent e, Set<ValidationMessage> m) {
                    }
                })
                .keywordWalkListener(new JsonSchemaWalkListener() {
                    @Override
                    public WalkFlow onWalkStart(WalkEvent walkEvent) {
                        System.out.println("  [builder/all] keyword=" + walkEvent.getKeyword());
                        return WalkFlow.CONTINUE;
                    }

                    @Override
                    public void onWalkEnd(WalkEvent e, Set<ValidationMessage> m) {
                    }
                })
                .build();

        JsonSchema schema3 = factory.getSchema(schemaNode, config3);
        schema3.walk(data, false);

        // ---- 4. Multiple keyword listeners for same keyword ----
        System.out.println("\n--- Multiple listeners for 'required' ---");
        SchemaValidatorsConfig config4 = new SchemaValidatorsConfig();
        List<JsonSchemaWalkListener> requiredListeners = new ArrayList<>();
        requiredListeners.add(new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent e) {
                System.out.println("  [required-1] " + e.getInstanceLocation());
                return WalkFlow.CONTINUE;
            }

            @Override
            public void onWalkEnd(WalkEvent e, Set<ValidationMessage> m) {
            }
        });
        requiredListeners.add(new JsonSchemaWalkListener() {
            @Override
            public WalkFlow onWalkStart(WalkEvent e) {
                System.out.println("  [required-2] " + e.getInstanceLocation());
                return WalkFlow.CONTINUE;
            }

            @Override
            public void onWalkEnd(WalkEvent e, Set<ValidationMessage> m) {
            }
        });
        config4.addKeywordWalkListeners("required", requiredListeners);

        JsonSchema schema4 = factory.getSchema(schemaNode, config4);
        schema4.walk(data, false);

        System.out.println("Keyword walk examples - done!");
    }
}
