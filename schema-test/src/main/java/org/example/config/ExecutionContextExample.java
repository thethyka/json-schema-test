package org.example.config;

import com.networknt.schema.ExecutionContext;
import com.networknt.schema.ExecutionContextCustomizer;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Demonstrates usage of ExecutionContext and ExecutionConfig for per-execution
 * customization.
 *
 * In 1.5.x, execution context is customized via:
 * - Consumer&lt;ExecutionContext&gt; lambda passed to validate()
 * - ExecutionContextCustomizer interface set on SchemaValidatorsConfig
 *
 * In 2.x:
 * - ExecutionContext stays as ExecutionContext
 * - ExecutionConfig stays as ExecutionConfig
 * - readOnly/writeOnly move from SchemaValidatorsConfig to ExecutionConfig
 * - ExecutionContextCustomizer ->
 * SchemaRegistryConfig.executionContextCustomizer
 */
public class ExecutionContextExample {

    /**
     * Customize execution context per validation run using
     * ExecutionContextCustomizer on config.
     * Uses: ExecutionContextCustomizer,
     * SchemaValidatorsConfig.builder().executionContextCustomizer(...)
     *
     * In 2.x: SchemaRegistryConfig.builder().executionContextCustomizer(...)
     */
    public Set<ValidationMessage> validateWithCustomizer(String schemaContent, String instanceContent) {
        ExecutionContextCustomizer customizer = (executionContext, validationContext) -> {
            executionContext.getExecutionConfig().setLocale(Locale.ENGLISH);
            executionContext.getExecutionConfig().setFormatAssertionsEnabled(true);
        };

        SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                .executionContextCustomizer(customizer)
                .build();

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent, config);

        return schema.validate(instanceContent, InputFormat.JSON);
    }

    /**
     * Customize execution context inline using Consumer&lt;ExecutionContext&gt;
     * passed to validate().
     * Uses: schema.validate(String, InputFormat, Consumer&lt;ExecutionContext&gt;)
     */
    public Set<ValidationMessage> validateWithConsumer(String schemaContent, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        Consumer<ExecutionContext> executionCustomizer = ctx -> {
            ctx.getExecutionConfig().setLocale(Locale.ENGLISH);
            ctx.getExecutionConfig().setFormatAssertionsEnabled(true);
        };

        return schema.validate(instanceContent, InputFormat.JSON, executionCustomizer);
    }

    /**
     * Demonstrates setting failFast via Consumer&lt;ExecutionContext&gt;.
     * Uses: ExecutionConfig.setFailFast(true)
     */
    public Set<ValidationMessage> validateFailFast(String schemaContent, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON, (Consumer<ExecutionContext>) ctx -> {
            ctx.getExecutionConfig().setFailFast(true);
        });
    }

    /**
     * Demonstrates overriding locale per execution using Consumer.
     */
    public Set<ValidationMessage> validateWithLocaleOverride(String schemaContent, String instanceContent,
            Locale locale) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON, (Consumer<ExecutionContext>) ctx -> {
            ctx.getExecutionConfig().setLocale(locale);
        });
    }

    /**
     * Demonstrates using ExecutionContextCustomizer as a lambda with validate().
     * Uses: schema.validate(String, InputFormat, ExecutionContextCustomizer)
     */
    public Set<ValidationMessage> validateWithExecutionContextCustomizer(String schemaContent, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        ExecutionContextCustomizer customizer = (executionContext, validationContext) -> {
            executionContext.getExecutionConfig().setFormatAssertionsEnabled(true);
        };

        return schema.validate(instanceContent, InputFormat.JSON, customizer);
    }

    /**
     * Demonstrates combining multiple execution config settings.
     */
    public Set<ValidationMessage> validateWithCombinedExecutionConfig(String schemaContent, String instanceContent) {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        JsonSchema schema = factory.getSchema(schemaContent);

        return schema.validate(instanceContent, InputFormat.JSON, (Consumer<ExecutionContext>) ctx -> {
            ctx.getExecutionConfig().setLocale(Locale.ENGLISH);
            ctx.getExecutionConfig().setFormatAssertionsEnabled(true);
            ctx.getExecutionConfig().setFailFast(false);
        });
    }

    public static void main(String[] args) {
        ExecutionContextExample example = new ExecutionContextExample();

        String schema = "{\n" +
                "  \"type\": \"object\",\n" +
                "  \"properties\": {\n" +
                "    \"name\": { \"type\": \"string\" },\n" +
                "    \"email\": { \"type\": \"string\", \"format\": \"email\" },\n" +
                "    \"age\": { \"type\": \"integer\", \"minimum\": 0, \"maximum\": 150 }\n" +
                "  },\n" +
                "  \"required\": [\"name\", \"email\", \"age\"]\n" +
                "}";

        // Multiple validation errors
        String invalid = "{\"name\": 123, \"email\": \"bad\", \"age\": -5}";

        // With customizer on config
        Set<ValidationMessage> customizerErrors = example.validateWithCustomizer(schema, invalid);
        System.out.println("ExecutionContextCustomizer on config: " + customizerErrors);

        // With Consumer lambda
        Set<ValidationMessage> consumerErrors = example.validateWithConsumer(schema, invalid);
        System.out.println("Consumer<ExecutionContext> lambda: " + consumerErrors);

        // FailFast
        try {
            Set<ValidationMessage> failFastErrors = example.validateFailFast(schema, invalid);
            System.out.println("FailFast errors: " + failFastErrors);
        } catch (Exception e) {
            System.out.println("FailFast exception: " + e.getMessage());
        }

        // Locale override
        Set<ValidationMessage> localeErrors = example.validateWithLocaleOverride(schema, invalid, Locale.FRENCH);
        System.out.println("French locale: " + localeErrors);

        // Combined config
        Set<ValidationMessage> combinedErrors = example.validateWithCombinedExecutionConfig(schema, invalid);
        System.out.println("Combined execution config: " + combinedErrors);
    }
}
