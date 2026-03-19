package org.example.serialization;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.serialization.JsonMapperFactory;
import com.networknt.schema.serialization.YamlMapperFactory;

public class SerializationExample {
    public static void main(String[] args) throws Exception {
        System.out.println(">>> serialization/SerializationExample");
        
        // Demonstrating JsonMapperFactory available in 1.5.x
        var jsonMapper = JsonMapperFactory.getInstance();
        JsonNode node = jsonMapper.readTree("{\"key\": \"value\"}");
        System.out.println("JSON parsed: " + node.get("key").asText());
        
        // Demonstrating YamlMapperFactory available in 1.5.x
        var yamlMapper = YamlMapperFactory.getInstance();
        JsonNode yamlNode = yamlMapper.readTree("key: value");
        System.out.println("YAML parsed: " + yamlNode.get("key").asText());
        
        System.out.println("Serialization examples - done!");
    }
}
