package org.example.drafts;

import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DraftVersionTest {

    private final DraftVersionExamples example = new DraftVersionExamples();

    @Test
    void draft4_validUser_noErrors() {
        Set<ValidationMessage> errors = example.validateDraft4(
                "{\"username\":\"alice\",\"password\":\"secret12\",\"role\":\"admin\"}");
        assertTrue(errors.isEmpty());
    }

    @Test
    void draft4_exclusiveMinimum_hasErrors() {
        Set<ValidationMessage> errors = example.validateDraft4Inline(
                "{\"score\": 0}");
        assertFalse(errors.isEmpty());
    }

    @Test
    void draft6_validConfig_noErrors() {
        Set<ValidationMessage> errors = example.validateDraft6(
                "{\"appName\":\"MyApp\",\"version\":\"1.0.0\"}");
        assertTrue(errors.isEmpty());
    }

    @Test
    void draft7_ifThenElse_missingConditionalField_hasErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateDraft7IfThenElse(
                "{\"type\":\"business\"}");
        assertFalse(errors.isEmpty(), "Business type should require companyName");
    }

    @Test
    void draft201909_unevaluatedProperties_hasErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateDraft201909Unevaluated(
                "{\"name\":\"Alice\",\"age\":30,\"extra\":\"field\"}");
        assertFalse(errors.isEmpty());
    }

    @Test
    void draft202012_prefixItems_valid_noErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateDraft202012PrefixItems(
                "[\"hello\", 42, true]");
        assertTrue(errors.isEmpty());
    }

    @Test
    void draft202012_prefixItems_extraItem_hasErrors() throws Exception {
        Set<ValidationMessage> errors = example.validateDraft202012PrefixItems(
                "[\"hello\", 42, true, \"extra\"]");
        assertFalse(errors.isEmpty());
    }
}
