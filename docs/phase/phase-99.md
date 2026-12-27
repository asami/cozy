# Phase 99 — Functions and Rules in CML

status=planned
execution_started=false

Planned: 2026-12-25

Progress: [Phase 99 checklist](phase-99-checklist.md)\
Notes: [Functions and Rules in CML](../notes/cml-function-and-rule.md)\
Strategy: [DEV-046](../strategy/cozy-development-strategy.md#9-development-item-status)\
Consumer: CNCF Phase 114 Stage 2 ([goldenport-cncf PR 8](https://github.com/asami/goldenport-cncf/pull/8))

## Goal

Let a Component define functions, decision tables and rules in CML, and generate
Scala that builds the CNCF standard rule model from them.

## Entry condition

The owner accepts the specification in CNCF P114-04, including the handoff to
Cozy, and authorizes implementation. P99-01 can prepare fixtures and the grammar
proposal as input to P114-04. No later Step starts before acceptance. P99-04 also
needs the goldenport-core release that holds Determination.

## Scope

- FUNCTION, RULESET and RULE in the CML grammar and semantic model.
- A command that generates the ID of a rule once and writes it into the CML.
- The first implementation of the default expression language, as far as functions,
  rules and table cells need it.
- Checking with source positions.
- Generation of Scala that builds the RuleSet, with expressions compiled. A generated
  Function returns a Determination, the value with a Conclusion that explains it.
- Default table rows in CML.

## Outside this Phase

- Evaluation, external definitions, FEEL at runtime, and approval of definitions.
  CNCF owns them.
- Conversion to Drools or Jena, which CNCF Phase 114.2 studies.
- Using the expression language for state machine guards, Workflow conditions and
  other placements named in the CCL note. The implementation should allow it, and
  a later item adopts it.
- The declaration of Entities and attributes that become Ideas. CNCF P114-11
  decides its form first.
- Business logic in generated Flutter clients.

## Relation to existing Phases

- [Phase 95](phase-95.md) owns the normalized type and field model for schema
  outputs. Phase 99 uses it for parameters and results. If Phase 95 has not been
  delivered, P99-01 records which part is needed and agrees on one owner, so that
  two models do not appear.
- [Phase 98](phase-98.md) is closed. Its SalesOrder fixture can be reused for an
  example without reopening it.
- Phases 90 to 97 keep their status and priority. This registration does not
  change them.

## Planned Steps

1. P99-01 — Write the fixtures: a Constraint and a Guideline sharing one
   Function, a Calculation, a Derivation, and a table with default rows. Map them
   to the grammar proposal and return the findings to P114-04.
2. P99-02 — Parse FUNCTION, RULESET and RULE. Check names, IDs, types,
   multiplicity, result types and table columns. Provide the command that writes IDs,
   and align the CML grammar note.
3. P99-03 — Implement the accepted core of the default expression language and its
   checks, with a stable position for each condition.
4. P99-04 — Generate Scala that builds the RuleSet, and compile it in a consumer
   fixture.
5. P99-05 — Verify with CNCF that a generated rule and the equivalent RuleSet
   written in Scala give the same values and reasons, and hand over the qualified
   generator.
