package org.example.basic;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Set;

/**
 * Demonstrates loading schemas from the classpath using SchemaLocation.
 *
 * Uses:
 * - JsonSchemaFactory.getInstance(VersionFlag)
 * - SchemaLocation.of("classpath:...")
 * - factory.getSchema(SchemaLocation, SchemaValidatorsConfig)
 *
 * In 2.x:
 * - JsonSchemaFactory -> SchemaRegistry
 * - JsonSchema -> Schema
 * - SchemaLocation stays the same
 */
public class SchemaFromClasspath {

    /**
     * Load schema from classpath resource and validate.
     * Uses: SchemaLocation, JsonSchemaFactory.getSchema(SchemaLocation)
     */
    public Set<ValidationMessage> validateFromClasspath(String classpathResource, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        SchemaLocation schemaLocation = SchemaLocation.of("classpath:" + classpathResource);
        JsonSchema schema = factory.getSchema(schemaLocation);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Load the address schema from classpath and validate.
     */
    public Set<ValidationMessage> validateAddress(String addressJson) {
        return validateFromClasspath("schemas/address.json", addressJson);
    }

    /**
     * Load the product schema from classpath and validate.
     */
    public Set<ValidationMessage> validateProduct(String productJson) {
        return validateFromClasspath("schemas/product.json", productJson);
    }

    /**
     * Load a Draft 4 schema from classpath.
     * Uses: SpecVersion.VersionFlag.V4
     */
    public Set<ValidationMessage> validateDraft4FromClasspath(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V4);
        SchemaLocation schemaLocation = SchemaLocation.of("classpath:schemas/draft4/user-v4.json");
        JsonSchema schema = factory.getSchema(schemaLocation);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Load a Draft 7 schema from classpath.
     * Uses: SpecVersion.VersionFlag.V7
     */
    public Set<ValidationMessage> validateDraft7FromClasspath(String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
        SchemaLocation schemaLocation = SchemaLocation.of("classpath:schemas/draft7/event-v7.json");
        JsonSchema schema = factory.getSchema(schemaLocation);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    public static void main(String[] args) {
        SchemaFromClasspath example = new SchemaFromClasspath();

        // Valid address
        String validAddress = "{" +
                "\"streetAddress\": \"123 Main St\"," +
                "\"city\": \"Springfield\"," +
                "\"state\": \"IL\"," +
                "\"postalCode\": \"62704\"," +
                "\"country\": \"US\"" +
                "}";
        Set<ValidationMessage> addressErrors = example.validateAddress(validAddress);
        System.out.println("Address validation errors: " + addressErrors);

        // Invalid address - bad postal code
        String invalidAddress = "{" +
                "\"streetAddress\": \"123 Main St\"," +
                "\"city\": \"Springfield\"," +
                "\"state\": \"IL\"," +
                "\"postalCode\": \"ABC\"," +
                "\"country\": \"US\"" +
                "}";
        Set<ValidationMessage> invalidAddressErrors = example.validateAddress(invalidAddress);
        System.out.println("Invalid address errors: " + invalidAddressErrors);

        // Valid product
        String validProduct = "{" +
                "\"productId\": 1," +
                "\"productName\": \"Widget\"," +
                "\"price\": 9.99," +
                "\"tags\": [\"sale\"]," +
                "\"inStock\": true" +
                "}";
        Set<ValidationMessage> productErrors = example.validateProduct(validProduct);
        System.out.println("Product validation errors: " + productErrors);
    }
}
