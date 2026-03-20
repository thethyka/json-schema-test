package org.example.paths;

import com.networknt.schema.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SchemaLocationTest {

    @Test
    void schemaLocation_hasAbsoluteIri() {
        SchemaLocation loc = SchemaLocation.of("https://example.com/schemas/person.json");
        assertNotNull(loc.getAbsoluteIri());
    }

    @Test
    void schemaLocation_withFragment() {
        SchemaLocation loc = SchemaLocation.of("https://example.com/schema#/properties/name");
        assertNotNull(loc.getFragment());
    }

    @Test
    void schemaId_constants_exist() {
        assertNotNull(SchemaId.V4);
        assertNotNull(SchemaId.V6);
        assertNotNull(SchemaId.V7);
        assertNotNull(SchemaId.V201909);
        assertNotNull(SchemaId.V202012);
    }

    @Test
    void absoluteIri_resolve() {
        AbsoluteIri base = AbsoluteIri.of("https://example.com/schemas/person.json");
        AbsoluteIri resolved = base.resolve("address.json");
        assertTrue(resolved.toString().endsWith("address.json"));
    }

    @Test
    void validationErrors_haveSchemaLocation() {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema("{\"type\":\"object\",\"required\":[\"x\"]}");
        Set<ValidationMessage> errors = schema.validate("{}", InputFormat.JSON);

        assertFalse(errors.isEmpty());
        for (ValidationMessage error : errors) {
            assertNotNull(error.getSchemaLocation());
        }
    }
}
