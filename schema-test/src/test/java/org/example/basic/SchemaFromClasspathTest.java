package org.example.basic;

import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SchemaFromClasspathTest {

    private final SchemaFromClasspath example = new SchemaFromClasspath();

    @Test
    void validAddress_noErrors() {
        Set<ValidationMessage> errors = example.validateAddress(
                "{\"streetAddress\":\"123 Main St\",\"city\":\"Springfield\"," +
                        "\"state\":\"IL\",\"postalCode\":\"62704\",\"country\":\"US\"}");
        assertTrue(errors.isEmpty());
    }

    @Test
    void invalidPostalCode_hasErrors() {
        Set<ValidationMessage> errors = example.validateAddress(
                "{\"streetAddress\":\"123 Main St\",\"city\":\"Springfield\"," +
                        "\"state\":\"IL\",\"postalCode\":\"ABC\",\"country\":\"US\"}");
        assertFalse(errors.isEmpty());
    }

    @Test
    void validProduct_noErrors() {
        Set<ValidationMessage> errors = example.validateProduct(
                "{\"productId\":1,\"productName\":\"Widget\",\"price\":9.99," +
                        "\"tags\":[\"sale\"],\"inStock\":true}");
        assertTrue(errors.isEmpty());
    }

    @Test
    void draft4SchemaLoads() {
        Set<ValidationMessage> errors = example.validateDraft4FromClasspath(
                "{\"username\":\"alice\",\"email\":\"alice@example.com\"}");
        assertNotNull(errors);
    }

    @Test
    void draft7SchemaLoads() {
        Set<ValidationMessage> errors = example.validateDraft7FromClasspath(
                "{\"eventName\":\"conf\",\"eventDate\":\"2024-01-01\"}");
        assertNotNull(errors);
    }
}
