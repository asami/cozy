# Phase 95 Checklist — Generate AI Response Schemas from CML Values

status=planned
execution_started=false

Plan: [Phase 95](phase-95.md)

## P95-01 — Model the response variants

- [ ] Map review verdict, evidence request and repair fixtures to existing CML features. Record any required language change with its motivating fixture.

## P95-02 — Generate values and schemas

- [ ] Generate the Scala value type, standard JSON Schema and separate target-specific AI schema artifacts from the same model, covering required, optional, repeated, enumerated and variant-specific fields.
- [ ] Verify the OpenAI strict JSON Schema fixture has an object root, exhaustive required lists and closed objects at every level. Round-trip a nullable field and report an unrepresentable CML shape before dispatch.
- [ ] Supply the target-specific AI schema fixture directly to the structured-output request builder and verify that the outgoing schema is structurally equal to the fixture.

## P95-03 — Qualify and deliver

- [ ] Compile and decode the generated values and validate the domain fixtures against the standard schema. Exercise a target-specific wire representation and verify its decoded value against the same domain fixture. Verify regeneration after changing the model.
- [ ] Give the Phase 31 consumer the tested generator revision and usable artifact, reproduction command, fixture inputs, generated outputs and qualification results.
