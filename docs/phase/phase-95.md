# Phase 95 — Generate AI Response Schemas from CML Values

status=planned
execution_started=false

Planned: 2026-12-05

Progress: [Phase 95 checklist](phase-95-checklist.md)

Consumer: sm-workflow Phase 31. Schedule the producer delivery before Phase 31 adopts the generator, outside the March 10 demo work.

## Goal

Generate a Scala value object, a provider-independent standard JSON Schema, and a separate AI response schema for each supported target from the same CML definition through the ordinary Cozy generation command. Use the [CML Value contract](../spec/cml-value-datatype-contract.md) as the starting point.

## Planned Steps

1. P95-01 — Model review verdicts, requests for missing evidence and repair proposals as fixtures. Map field presence, multiplicity, enumerations and variant-specific fields to existing CML constructs. Extend CML syntax or normalized metadata only for gaps demonstrated by those fixtures.
2. P95-02 — Generate typed values and schemas from the normalized model. Specify how absent, null and empty collections are represented. Exercise the target provider dialect and identify unsupported shapes with the CML type and field before dispatch.
3. P95-03 — Run the normal generator, compile the generated types and compare decoding with schema validation on the same valid and invalid records. Change a field or variant and regenerate the value type and both kinds of schema. Deliver the qualified generator revision and artifact, invocation, fixtures, outputs and test evidence to sm-workflow Phase 31.

## Acceptance

For OpenAI Structured Outputs, generate a formal JSON Schema using the supported strict subset. Reuse the domain schema body when it already conforms. Require an object root, list every declared property in `required`, and set `additionalProperties: false` on each object. Use a nullable wire value for an optional field only when its mapping preserves the CML meaning. Diagnose unrepresentable shapes during generation. Textus AI supplies the strict response-format envelope separately. See the [OpenAI Structured Outputs guide](https://developers.openai.com/api/docs/guides/structured-outputs/).

The standard schema declares its JSON Schema dialect and describes the domain JSON representation for independent validation. Provider restrictions apply only to the AI artifact. Where a target needs a different wire representation, document the mapping and test that conversion preserves the domain value; reject unsupported mappings before dispatch.

For each supported AI target, Cozy emits the JSON Schema object in the dialect accepted by that target's structured-output request. A consumer can load it and pass it as the response schema through Textus AI without rewriting fields, required lists or variants. Qualify this at request construction by comparing the outgoing schema object with the generated fixture. Textus AI owns the request envelope and transport.

From a clean consumer fixture, the documented command reproduces all three artifact types. For each supported response variant, fixtures verify field presence and type, allowed enum values and variant selection. Cozy owns reusable modeling and generation. sm-workflow owns its application CML definitions, the applicable criteria of an issued request and formal review admission.
