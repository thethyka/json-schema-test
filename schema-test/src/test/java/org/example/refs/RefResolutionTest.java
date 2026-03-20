package org.example.refs;

import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RefResolutionTest {

    private final RefResolutionExample example = new RefResolutionExample();

    @Test
    void localRef_validAddress_noErrors() throws Exception {
        String valid = "{\n" +
                "  \"billing_address\": {\n" +
                "    \"street\": \"123 Main St\",\n" +
                "    \"city\": \"Springfield\",\n" +
                "    \"zip\": \"62704\"\n" +
                "  }\n" +
                "}";
        Set<ValidationMessage> errors = example.validateWithLocalRef(valid);
        assertTrue(errors.isEmpty());
    }

    @Test
    void localRef_invalidZip_hasErrors() throws Exception {
        String invalid = "{\n" +
                "  \"billing_address\": {\n" +
                "    \"street\": \"123 Main St\",\n" +
                "    \"city\": \"Springfield\",\n" +
                "    \"zip\": \"ABCDE\"\n" +
                "  }\n" +
                "}";
        Set<ValidationMessage> errors = example.validateWithLocalRef(invalid);
        assertFalse(errors.isEmpty());
    }

    @Test
    void recursiveRef_validTree_noErrors() throws Exception {
        String valid = "{\"name\":\"root\",\"children\":[{\"name\":\"child\",\"children\":[]}]}";
        Set<ValidationMessage> errors = example.validateRecursiveRef(valid);
        assertTrue(errors.isEmpty());
    }

    @Test
    void recursiveRef_missingChildName_hasErrors() throws Exception {
        String invalid = "{\"name\":\"root\",\"children\":[{\"children\":[]}]}";
        Set<ValidationMessage> errors = example.validateRecursiveRef(invalid);
        assertFalse(errors.isEmpty());
    }
}
