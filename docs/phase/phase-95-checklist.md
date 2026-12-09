# Phase 95 Checklist — Generate target schemas from CML

status=planned
execution_started=false

Plan: [Phase 95](phase-95.md)

## P95-01 — Model the response variants

- [ ] Map review verdict, evidence request and repair fixtures to existing CML features. Record any required language change with its motivating fixture.
- [ ] Verify the normalized model represents the shared type, reference,
  field, presence, cardinality, constraint and variant semantics needed by
  the schema outputs. Keep target-specific mappings at generation time.

## P95-02 — Generate the Phase 31 artifacts

- [ ] Generate the Scala value type, standard JSON Schema, OpenAI strict
  schema and Claude Code CLI schema directly from the same normalized
  model. Verify selection of the requested schema outputs.
- [ ] Use a record with non-alphabetical CML declarations. Verify that the
  normalized field order and each generated declaration or property list
  follow that order by default. Validate equivalent JSON objects with
  different member orders.
- [ ] Verify the OpenAI strict JSON Schema fixture has an object root, exhaustive required lists and closed objects at every level. Round-trip a nullable field and report an unrepresentable CML shape before dispatch.
- [ ] Verify that both structured-output interfaces receive the generated
  schema for their selected target. Validate a Claude Code
  `structured_output` fixture against the same CML value.
- [ ] Generate and compile the OpenAI and Claude Code wire codecs. Round-trip
  supported values through each codec and cover omission, explicit null and
  empty collections.
- [ ] Verify that the contract manifest records the contract identity and
  version, source CML digest, generator revision and each target's profile
  version, schema digest, codec version, wire mapping and deferred validators.
  Match these entries to the generated artifacts.
- [ ] Verify that the transformation report identifies native, transformed,
  deferred and unsupported mappings by target and CML type and field or
  variant. Confirm that deferred constraints have an enforcing validator and
  unsupported mappings have a generation-time diagnostic.

## P95-03 — Qualify and deliver

- [ ] Compile and decode the generated values and validate the domain fixtures
  against the standard schema. Reproduce the full artifact set from a clean
  fixture, then change a CML field or variant and verify the regenerated
  schemas, codecs, manifest and report agree with the new contract.
- [ ] Deliver the generated value types, three schemas, wire codecs,
  contract manifest and transformation report to sm-workflow Phase 31.
  Include the tested generator revision and artifact, reproduction command,
  fixture inputs and qualification results.
