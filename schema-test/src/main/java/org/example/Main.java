package org.example;

/**
 * Main entry point for the json-schema-validator 1.5.x test suite.
 *
 * This project contains example code using the 1.5.x API surface to serve as
 * a test bed for OpenRewrite migration recipes that uplift to 2.x.
 *
 * Run individual examples directly from their own main() methods, or
 * use this class to run them all.
 *
 * Packages:
 * basic/ - BasicValidation, SchemaFromClasspath, SchemaFromString
 * config/ - SchemaValidatorsConfigExample, ExecutionContextExample,
 * FailFastExample
 * drafts/ - DraftVersionExamples (V4, V6, V7, V201909, V202012, auto-detect)
 * errors/ - ValidationMessageHandling, ErrorMessageTypeUsage, ExceptionHandling
 * formats/ - FormatValidationExample
 * meta/ - JsonMetaSchemaExample, VocabularyExample, CustomKeywordExample
 * output/ - OutputFormatExamples (DEFAULT, BOOLEAN, FLAG, LIST, HIERARCHICAL)
 * paths/ - JsonNodePathExample, SchemaLocationExample
 * refs/ - RefResolutionExample, RemoteSchemaExample
 * collectors/ - CollectorExample
 * walk/ - WalkingExample, KeywordWalkExample, ItemWalkExample
 * serialization/ - JsonNodeReaderExample
 * annotations/ - AnnotationExample
 * resource/ - SchemaResourceExample
 * result/ - ResultExample
 * introspection/ - SchemaIntrospectionExample
 */
public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("============================================");
        System.out.println("  json-schema-validator 1.5.x Test Suite");
        System.out.println("============================================\n");

        System.out.println(">>> basic/BasicValidation");
        org.example.basic.BasicValidation.main(args);

        System.out.println("\n>>> basic/SchemaFromClasspath");
        org.example.basic.SchemaFromClasspath.main(args);

        System.out.println("\n>>> basic/SchemaFromString");
        org.example.basic.SchemaFromString.main(args);

        System.out.println("\n>>> config/SchemaValidatorsConfigExample");
        org.example.config.SchemaValidatorsConfigExample.main(args);

        System.out.println("\n>>> config/ExecutionContextExample");
        org.example.config.ExecutionContextExample.main(args);

        System.out.println("\n>>> config/FailFastExample");
        org.example.config.FailFastExample.main(args);

        System.out.println("\n>>> drafts/DraftVersionExamples");
        org.example.drafts.DraftVersionExamples.main(args);

        System.out.println("\n>>> errors/ValidationMessageHandling");
        org.example.errors.ValidationMessageHandling.main(args);

        System.out.println("\n>>> errors/ErrorMessageTypeUsage");
        org.example.errors.ErrorMessageTypeUsage.main(args);

        System.out.println("\n>>> errors/ExceptionHandling");
        org.example.errors.ExceptionHandling.main(args);

        System.out.println("\n>>> formats/FormatValidationExample");
        org.example.formats.FormatValidationExample.main(args);

        System.out.println("\n>>> meta/JsonMetaSchemaExample");
        org.example.meta.JsonMetaSchemaExample.main(args);

        System.out.println("\n>>> meta/VocabularyExample");
        org.example.meta.VocabularyExample.main(args);

        System.out.println("\n>>> output/OutputFormatExamples");
        org.example.output.OutputFormatExamples.main(args);

        System.out.println("\n>>> paths/JsonNodePathExample");
        org.example.paths.JsonNodePathExample.main(args);

        System.out.println("\n>>> paths/SchemaLocationExample");
        org.example.paths.SchemaLocationExample.main(args);

        System.out.println("\n>>> refs/RefResolutionExample");
        org.example.refs.RefResolutionExample.main(args);

        System.out.println("\n>>> refs/RemoteSchemaExample");
        org.example.refs.RemoteSchemaExample.main(args);

        System.out.println("\n>>> collectors/CollectorExample");
        org.example.collectors.CollectorExample.main(args);

        System.out.println("\n>>> walk/WalkingExample");
        org.example.walk.WalkingExample.main(args);

        System.out.println("\n>>> walk/KeywordWalkExample");
        org.example.walk.KeywordWalkExample.main(args);

        System.out.println("\n>>> walk/ItemWalkExample");
        org.example.walk.ItemWalkExample.main(args);

        System.out.println("\n>>> serialization/JsonNodeReaderExample");
        org.example.serialization.JsonNodeReaderExample.main(args);

        System.out.println("\n>>> annotations/AnnotationExample");
        org.example.annotations.AnnotationExample.main(args);

        System.out.println("\n>>> resource/SchemaResourceExample");
        org.example.resource.SchemaResourceExample.main(args);

        System.out.println("\n>>> result/ResultExample");
        org.example.result.ResultExample.main(args);

        System.out.println("\n>>> meta/CustomKeywordExample");
        org.example.meta.CustomKeywordExample.main(args);

        System.out.println("\n>>> introspection/SchemaIntrospectionExample");
        org.example.introspection.SchemaIntrospectionExample.main(args);

        System.out.println("\n============================================");
        System.out.println("  All examples completed!");
        System.out.println("============================================");
    }
}