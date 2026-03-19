package org.example.errors;

import com.networknt.schema.ErrorMessageType;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.ValidatorTypeCode;

import java.util.Set;

/**
 * Demonstrates the usage of ErrorMessageType and ValidatorTypeCode.
 *
 * In 2.x:
 * - ErrorMessageType is REMOVED entirely. No replacement.
 * Instead, use message keys from Error to distinguish errors.
 * - ValidatorTypeCode -> keyword.KeywordType
 * Error codes are removed; the keyword name/type is used instead.
 *
 * This file exercises these 1.5.x concepts heavily so the migration recipe can
 * transform them.
 */
public class ErrorMessageTypeUsage {

    /**
     * Demonstrates accessing ValidatorTypeCode values.
     * Uses: ValidatorTypeCode enum constants
     *
     * In 2.x: ValidatorTypeCode -> KeywordType
     */
    public void printValidatorTypeCodes() {
        System.out.println("=== ValidatorTypeCode Constants ===");
        System.out.println("REQUIRED:    " + ValidatorTypeCode.REQUIRED);
        System.out.println("TYPE:        " + ValidatorTypeCode.TYPE);
        System.out.println("MINIMUM:     " + ValidatorTypeCode.MINIMUM);
        System.out.println("MAXIMUM:     " + ValidatorTypeCode.MAXIMUM);
        System.out.println("MIN_LENGTH:  " + ValidatorTypeCode.MIN_LENGTH);
        System.out.println("MAX_LENGTH:  " + ValidatorTypeCode.MAX_LENGTH);
        System.out.println("PATTERN:     " + ValidatorTypeCode.PATTERN);
        System.out.println("ENUM:        " + ValidatorTypeCode.ENUM);
        System.out.println("CONST:       " + ValidatorTypeCode.CONST);
        System.out.println("MIN_ITEMS:   " + ValidatorTypeCode.MIN_ITEMS);
        System.out.println("MAX_ITEMS:   " + ValidatorTypeCode.MAX_ITEMS);
        System.out.println("UNIQUE_ITEMS:" + ValidatorTypeCode.UNIQUE_ITEMS);
        System.out.println("ALL_OF:      " + ValidatorTypeCode.ALL_OF);
        System.out.println("ANY_OF:      " + ValidatorTypeCode.ANY_OF);
        System.out.println("ONE_OF:      " + ValidatorTypeCode.ONE_OF);
        System.out.println("NOT:         " + ValidatorTypeCode.NOT);
        System.out.println("FORMAT:      " + ValidatorTypeCode.FORMAT);
        System.out.println("REF:         " + ValidatorTypeCode.REF);
    }

    /**
     * Uses ValidatorTypeCode to get error code value.
     * Uses: ValidatorTypeCode.getErrorCode()
     *
     * In 2.x: Error codes are removed entirely.
     */
    public void printErrorCodes() {
        System.out.println("=== Error Codes (removed in 2.x) ===");
        System.out.println("REQUIRED error code:  " + ValidatorTypeCode.REQUIRED.getErrorCode());
        System.out.println("TYPE error code:      " + ValidatorTypeCode.TYPE.getErrorCode());
        System.out.println("MINIMUM error code:   " + ValidatorTypeCode.MINIMUM.getErrorCode());
        System.out.println("PATTERN error code:   " + ValidatorTypeCode.PATTERN.getErrorCode());
        System.out.println("ENUM error code:      " + ValidatorTypeCode.ENUM.getErrorCode());
    }

    /**
     * Matches ValidationMessage type against ValidatorTypeCode.
     * Uses: ValidationMessage.getType(), ValidatorTypeCode.getValue()
     *
     * In 2.x: error.getType() returns keyword name, error codes removed.
     */
    public void matchErrorsByTypeCode(String schemaContent, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        Set<ValidationMessage> errors = schema.validate(instanceContent, InputFormat.JSON);

        for (ValidationMessage error : errors) {
            String errorType = error.getType();

            // Matching against keyword names from ValidatorTypeCode
            if ("required".equals(errorType)) {
                System.out.println("REQUIRED violation: " + error.getMessage());
            } else if ("type".equals(errorType)) {
                System.out.println("TYPE violation: " + error.getMessage());
            } else if ("minimum".equals(errorType)) {
                System.out.println("MINIMUM violation: " + error.getMessage());
            } else if ("maxLength".equals(errorType)) {
                System.out.println("MAX_LENGTH violation: " + error.getMessage());
            } else if ("pattern".equals(errorType)) {
                System.out.println("PATTERN violation: " + error.getMessage());
            } else if ("enum".equals(errorType)) {
                System.out.println("ENUM violation: " + error.getMessage());
            } else {
                System.out.println("OTHER (" + errorType + "): " + error.getMessage());
            }
        }
    }

    /**
     * Demonstrates using ErrorMessageType interface.
     * Uses: ErrorMessageType, CustomErrorMessageType
     *
     * In 2.x: ErrorMessageType is removed entirely.
     */
    public void demonstrateErrorMessageType() {
        // ErrorMessageType is an interface implemented by ValidatorTypeCode
        ErrorMessageType requiredType = ValidatorTypeCode.REQUIRED;
        System.out.println("ErrorMessageType.getErrorCode(): " + requiredType.getErrorCode());

        // CustomErrorMessageType can be created
        ErrorMessageType customType = new ErrorMessageType() {
            @Override
            public String getErrorCode() {
                return "CUSTOM_ERROR";
            }
        };
        System.out.println("Custom ErrorMessageType: " + customType.getErrorCode());
    }

    public static void main(String[] args) {
        ErrorMessageTypeUsage example = new ErrorMessageTypeUsage();

        // Print all validator type codes
        example.printValidatorTypeCodes();

        // Print error codes
        example.printErrorCodes();

        // Match errors by type code
        String schema = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\", \"minLength\": 3, \"maxLength\": 50 },\n" +
                "    \"age\": { \"type\": \"integer\", \"minimum\": 0 },\n" +
                "    \"role\": { \"enum\": [\"admin\", \"user\"] },\n" +
                "    \"code\": { \"type\": \"string\", \"pattern\": \"^[A-Z]{3}$\" }\n" +
                "  },\n" +
                "  \"required\": [\"name\", \"age\", \"role\"]\n" +
                "}";

        String badInstance = "{\"name\": \"AB\", \"age\": -1, \"role\": \"guest\", \"code\": \"abc\"}";

        System.out.println("\n=== Matching errors by type code ===");
        example.matchErrorsByTypeCode(schema, badInstance);

        System.out.println("\n=== ErrorMessageType demo ===");
        example.demonstrateErrorMessageType();
    }
}
