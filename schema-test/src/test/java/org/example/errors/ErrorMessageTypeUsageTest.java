package org.example.errors;

import com.networknt.schema.ValidatorTypeCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ErrorMessageTypeUsageTest {

    @Test
    void validatorTypeCodes_exist() {
        assertNotNull(ValidatorTypeCode.REQUIRED);
        assertNotNull(ValidatorTypeCode.TYPE);
        assertNotNull(ValidatorTypeCode.MINIMUM);
        assertNotNull(ValidatorTypeCode.MIN_LENGTH);
        assertNotNull(ValidatorTypeCode.PATTERN);
        assertNotNull(ValidatorTypeCode.ENUM);
    }

    @Test
    void validatorTypeCode_hasValue() {
        assertEquals("required", ValidatorTypeCode.REQUIRED.getValue());
        assertEquals("type", ValidatorTypeCode.TYPE.getValue());
        assertEquals("minimum", ValidatorTypeCode.MINIMUM.getValue());
    }

    @Test
    void validatorTypeCode_hasErrorCode() {
        assertNotNull(ValidatorTypeCode.REQUIRED.getErrorCode());
        assertFalse(ValidatorTypeCode.REQUIRED.getErrorCode().isEmpty());
    }
}
