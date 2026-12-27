# Phase 99 Checklist — Functions and Rules in CML

status=planned
execution_started=false

Plan: [Phase 99](phase-99.md)

## P99-01 — Fixtures and grammar proposal

- [ ] Fixtures cover the four rule kinds, a shared Function, an inline body and a
  table with default rows.
- [ ] Every CML construct in the fixtures corresponds to the accepted P114-04
  specification, or is returned to it as a question.
- [ ] The use of an optional attribute without `exists` has one accepted meaning.
- [ ] The way to generate a UniversalId from Cozy on Scala 2.12 is decided.
- [ ] The type model shared with Phase 95 and its owner are recorded.

## P99-02 — Parsing and checking

- [ ] FUNCTION, RULESET and RULE appear in the CML semantic model with source positions.
- [ ] A RULE outside a RULESET is an error with its position.
- [ ] The command writes one valid ID into each RULE without an ID, and changes no other
  text. A second run changes nothing. A build never writes an ID.
- [ ] A missing, malformed or duplicate ID, and a duplicate RULESET or rule name, are
  errors with their positions, as accepted in P114-04.
- [ ] An unknown Function, a wrong argument, a result type not allowed for the
  kind, and both or neither of reference and body are errors with their position.
- [ ] A use of an association with several values without all or any is an error.
- [ ] A wrong table column, type or empty input cell is an error. Each row has a name that
  its path can use.
- [ ] The CML grammar note describes RULESET instead of a top-level RULE.

## P99-03 — Expressions

- [ ] The accepted core is parsed, resolved against CML types and checked for
  multiplicity.
- [ ] Absence, false and evaluation failure stay distinct.
- [ ] Each condition has a stable position that a reason can name.
- [ ] Rounding is explicit, and `and` and `or` stop when the result is known.

## P99-04 — Generation

- [ ] Generated Scala builds the RuleSet and compiles against the CNCF release
  that provides the model.
- [ ] A generated Function returns `Consequence[Determination[T]]`, where T is its declared
  type. The Conclusion names the deciding conditions or table row and the Facts
  used. A confidential value appears only as `Confidential`.
- [ ] An unsupported construct is reported during generation, not at runtime.
- [ ] Each generated rule has its ID, its path and the Component version. The path equals
  the one that CNCF uses for lookup.
- [ ] The same CML generates the same output.

## P99-05 — Acceptance with CNCF

- [ ] A generated rule and the equivalent RuleSet written in Scala give the same
  value and reason, including unknown, and the same failure (CNCF P114-05.e and
  P114-09).
- [ ] The shared expression cases pass for generated code and for the CNCF
  evaluator.
- [ ] Cozy tests, documents, handoff and an independent review are complete.
