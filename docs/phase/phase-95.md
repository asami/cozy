# Phase 95 — Generate target schemas from CML

status=planned
execution_started=false

Planned: 2026-12-05

Progress: [Phase 95 checklist](phase-95-checklist.md)

Consumer: sm-workflow Phase 31. Schedule the producer delivery before Phase 31 adopts the generator, outside the March 10 demo work.

## Goal

Normalize CML definitions into a general-purpose schema model. Generate the
Scala value object and the selected schema outputs directly from that model
through the ordinary Cozy generation command. Start with the
[CML Value contract](../spec/cml-value-datatype-contract.md) and deliver
standard JSON Schema, OpenAI Structured Outputs and Claude Code CLI schemas
for the Phase 31 consumer.

## Schema model and output mappings

Represent named types and references, record fields, value constraints,
presence and nullability, collection cardinality, enumerations and
variants in the normalized model. Preserve the identities and source
locations needed to diagnose a mapping problem. Keep each output's format
and compatibility rules in its own mapping. A mapping either preserves the
model's meaning or identifies the unsupported type or field.

Treat the order of fields within a record as a schema characteristic. Use
the CML declaration order by default. Carry that order through normalization
and generation so each output can use it according to its own semantics.
For JSON Schema, emit properties in model order and validate JSON objects
independently of member order. An XML mapping can use model order for an
ordered sequence of child elements. A Protobuf mapping maintains field
numbers independently of declaration order.

Use the same model when adding other output mappings. For XML Schema, the
mapping can describe elements, ordering and namespaces. For SQL, entity and
storage metadata can describe tables, column types, keys and indexes, with
schema migration handled by the database workflow. For Protobuf, use stable
field and enum numbers and retain reservations for removed fields. gRPC
service generation can pair those messages with normalized CML operations.
These mappings are follow-on targets. Phase 95 acceptance covers the
Phase 31 deliverables below.

## Deliverables for sm-workflow Phase 31

Generate the following artifacts from the same normalized CML contract.

- The Scala value type and the standard, OpenAI and Claude Code JSON Schemas.
- **Wire codecs** for the supported AI targets. The codecs convert between
  the canonical domain representation and each target's wire representation,
  preserving the meanings of omission, explicit null and empty collections.
- **Contract manifest.** Record the contract identity and version, source
  CML digest, generator revision, per-target capability profile and version,
  schema digest, codec version, wire mapping and validators for deferred
  constraints.
- **Transformation report.** Identify each target's applicable mapping by
  CML type and field or variant. Classify it as native, transformed, deferred
  or unsupported. Record the wire conversion, the validator for a deferred
  constraint or the diagnostic for an unsupported mapping, as applicable.

Deliver the generated artifacts together with the qualified generator
revision and artifact, reproduction command, CML fixtures and test evidence.

## Planned Steps

1. P95-01 — Model review verdicts, requests for missing evidence and repair proposals as fixtures. Map field presence, multiplicity, enumerations and variant-specific fields to existing CML constructs. Extend CML syntax or normalized metadata only for gaps demonstrated by those fixtures.
2. P95-02 — Generate the Phase 31 artifacts from the common model. Specify how absent, null and empty collections are represented. Exercise both AI output formats and identify unsupported shapes with the CML type and field before dispatch.
3. P95-03 — Run the normal generator, compile the generated types and codecs, and compare decoding with schema validation on the same valid and invalid records. Change a field or variant and verify that the schemas, codecs and their metadata agree with the regenerated contract. Deliver the qualified artifacts and evidence to sm-workflow Phase 31.

## Acceptance

For OpenAI Structured Outputs, generate a formal JSON Schema using the supported strict subset. Reuse the domain schema body when it already conforms. Require an object root, list every declared property in `required`, and set `additionalProperties: false` on each object. Use a nullable wire value for an optional field only when its mapping preserves the CML meaning. Diagnose unrepresentable shapes during generation. Textus AI supplies the strict response-format envelope separately. See the [OpenAI Structured Outputs guide](https://developers.openai.com/api/docs/guides/structured-outputs/).

The standard schema declares its JSON Schema dialect and describes the domain JSON representation for independent validation. Provider restrictions apply only to the AI artifact. Where a target needs a different wire representation, document the mapping and test that conversion preserves the domain value; reject unsupported mappings before dispatch.

For each supported AI target, Cozy emits the JSON Schema object accepted by
that target's structured-output interface. The OpenAI request uses the
generated schema through Textus AI, and Claude Code receives its generated
schema through `--json-schema`. Qualify each integration by comparing the
supplied schema with the generated fixture. The respective execution
adapters own envelopes and transport.

From a clean consumer fixture, the documented command reproduces the full
Phase 31 artifact set. For each supported response variant, fixtures verify
field presence and type, allowed enum values and variant selection.
Round-trip supported values through each wire codec. Verify that the
manifest identifies the actual outputs and that every deferred constraint
in the report points to the validation that enforces it. Cozy owns reusable
modeling and generation. sm-workflow owns its application CML definitions,
the applicable criteria of an issued request and formal review admission.
