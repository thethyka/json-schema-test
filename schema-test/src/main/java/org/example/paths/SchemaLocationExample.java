package org.example.paths;

import com.networknt.schema.AbsoluteIri;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaId;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

/**
 * Demonstrates SchemaLocation, SchemaId, and AbsoluteIri usage in 1.5.x.
 *
 * In 2.x:
 * - SchemaLocation stays the same
 * - SchemaId -> dialect.DialectId
 * - AbsoluteIri stays the same
 *
 * SchemaLocation = canonical IRI of the schema + JSON Pointer fragment pointing
 * to subschema.
 * SchemaId = identifies the $schema keyword value (the dialect).
 * AbsoluteIri = IRI without the fragment part.
 */
public class SchemaLocationExample {

    /**
     * Create SchemaLocation instances and inspect them.
     * Uses: SchemaLocation.of(String), SchemaLocation.getAbsoluteIri(),
     * getFragment()
     */
    public void demonstrateSchemaLocation() {
        System.out.println("=== SchemaLocation ===");

        // From a simple URI
        SchemaLocation loc1 = SchemaLocation.of("https://example.com/schemas/person.json");
        System.out.println("Location 1: " + loc1);
        System.out.println("  Absolute IRI: " + loc1.getAbsoluteIri());
        System.out.println("  Fragment: " + loc1.getFragment());

        // From a URI with fragment (JSON Pointer to subschema)
        SchemaLocation loc2 = SchemaLocation.of("https://example.com/schemas/person.json#/properties/name");
        System.out.println("Location 2: " + loc2);
        System.out.println("  Absolute IRI: " + loc2.getAbsoluteIri());
        System.out.println("  Fragment: " + loc2.getFragment());

        // From classpath
        SchemaLocation loc3 = SchemaLocation.of("classpath:schemas/address.json");
        System.out.println("Location 3 (classpath): " + loc3);
        System.out.println("  Absolute IRI: " + loc3.getAbsoluteIri());

        // With $defs reference
        SchemaLocation loc4 = SchemaLocation.of("https://example.com/order.json#/$defs/orderItem");
        System.out.println("Location 4 ($defs): " + loc4);
        System.out.println("  Absolute IRI: " + loc4.getAbsoluteIri());
        System.out.println("  Fragment: " + loc4.getFragment());
    }

    /**
     * Demonstrates SchemaId for known $schema values.
     * Uses: SchemaId constants
     *
     * In 2.x: SchemaId -> DialectId
     */
    public void demonstrateSchemaId() {
        System.out.println("\n=== SchemaId (dialect identifiers) ===");
        System.out.println("V4:       " + SchemaId.V4);
        System.out.println("V6:       " + SchemaId.V6);
        System.out.println("V7:       " + SchemaId.V7);
        System.out.println("V201909:  " + SchemaId.V201909);
        System.out.println("V202012:  " + SchemaId.V202012);
    }

    /**
     * Demonstrates AbsoluteIri creation and usage.
     * Uses: AbsoluteIri
     */
    public void demonstrateAbsoluteIri() {
        System.out.println("\n=== AbsoluteIri ===");

        AbsoluteIri iri1 = AbsoluteIri.of("https://example.com/schemas/person.json");
        System.out.println("IRI 1: " + iri1);
        System.out.println("  toString: " + iri1.toString());

        AbsoluteIri iri2 = AbsoluteIri.of("https://json-schema.org/draft/2020-12/schema");
        System.out.println("IRI 2: " + iri2);

        // Resolve relative IRIs
        AbsoluteIri base = AbsoluteIri.of("https://example.com/schemas/");
        AbsoluteIri resolved = base.resolve("address.json");
        System.out.println("Base: " + base);
        System.out.println("Resolved: " + resolved);
    }

    /**
     * Demonstrates getting schema location from validation messages.
     * Uses: ValidationMessage.getSchemaLocation() -> SchemaLocation
     */
    public void getSchemaLocationFromErrors() {
        String schemaContent = "{\n" +
                "  \"$id\": \"https://example.com/test-schema\",\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\" },\n" +
                "    \"nested\": {\n" +
                "      \"type\": \"object\",\n" +
                "      \"properties\": {\n" +
                "        \"value\": { \"type\": \"integer\" }\n" +
                "      },\n" +
                "      \"required\": [\"value\"]\n" +
                "    }\n" +
                "  },\n" +
                "  \"required\": [\"name\", \"nested\"]\n" +
                "}";

        String instance = "{\"name\": 123, \"nested\": {\"value\": \"not-int\"}}";

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);
        Set<ValidationMessage> errors = schema.validate(instance, InputFormat.JSON);

        System.out.println("\n=== Schema Locations from Errors ===");
        for (ValidationMessage error : errors) {
            SchemaLocation loc = error.getSchemaLocation();
            System.out.println("Error: " + error.getMessage());
            System.out.println("  Schema location: " + loc);
            System.out.println("  Absolute IRI: " + loc.getAbsoluteIri());
            System.out.println("  Fragment: " + loc.getFragment());
            System.out.println();
        }
    }

    /**
     * Load a schema by SchemaLocation and validate.
     * Uses: JsonSchemaFactory.getSchema(SchemaLocation)
     */
    public Set<ValidationMessage> loadAndValidate(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        SchemaLocation location = SchemaLocation.of("classpath:schemas/product.json");
        JsonSchema schema = factory.getSchema(location);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    public static void main(String[] args) {
        SchemaLocationExample example = new SchemaLocationExample();

        example.demonstrateSchemaLocation();
        example.demonstrateSchemaId();
        example.demonstrateAbsoluteIri();
        example.getSchemaLocationFromErrors();

        // Load and validate
        String product = "{\"productId\": 1, \"productName\": \"Widget\", \"price\": 9.99}";
        Set<ValidationMessage> errors = example.loadAndValidate(product);
        System.out.println("Product validation: " + errors);
    }
}
