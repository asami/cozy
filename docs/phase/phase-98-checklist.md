# Phase 98 checklist — SalesOrder CQRS generation and CNCF handoff

status=planned
execution_started=false

Use the [Phase oracle](phase-98.md#shared-salesorder-reference) and
[producer design](../journal/2026/12/2026-12-22-phase-98-sales-order-producer-design.md).
Each item requires accepted evidence from its owning Step. Begin with the
first incomplete dependency. Record a blocked boundary without checking it.

## P98-01-model — Normalize a self-contained SalesOrder fixture

- [ ] P98-01-model: Parse the checked-in CML through the ordinary producer. Trace root ownership, ordered nested values, local line key, command inputs, declared event and both named reads to normalized metadata with source locations.
- [ ] P98-01-model.b: Distinguish unsupported syntax, missing normalization and missing implementation. Reject ambiguous ownership or duplicate line keys at the responsible boundary. Preserve conventional SimpleEntity behavior.

## P98-01 — Compile and package the generated baseline

- [ ] P98-01: Generate Scala from a clean fixture, compile the Scala 3 consumer, package a CAR and inventory generated versus supplied sources, dependencies and selectors. Confirm that the intended consumer tests run under the selected build.
- [ ] P98-01.b: Round-trip ordered lines with exact IDs, SKUs, prices and quantities. Repeat with reordered lines and a second order reusing line 1. Prove there is no independent line persistence, route or CRUD.
- [ ] P98-01.c: Map the anticipated root event to each read contract. Record unsupported capabilities explicitly and reserve committed-event evidence for P98-04.

## P98-02 — Bind the named Aggregate command

- [ ] P98-02: Compile and invoke exactly one typed changeLineQuantity binding to the declared Aggregate implementation. Verify ID, local line number, quantity, observed root revision, access metadata and result. Preserve the conventional update regression.
- [ ] P98-02.b: Reject absent, ambiguous, wrong-owner and incompatible bindings with attributable diagnostics. Verify no generic CRUD fallback or synthesized business body.
- [ ] P98-02.c: Exercise the supplied domain operation at 1 and 99 and reject 0, 100, missing membership and overflow. Verify keyed replacement, unchanged sibling and prices, and server-owned totals.

## P98-03-views — Generate distinct typed Query outputs

- [ ] P98-03-views: Resolve separate summary and detail selectors and types. Identify generated fields and explicit application mappings, including the revision carrier. Reject missing or ambiguous sources.
- [ ] P98-03-views.b: Verify both shapes and all values against the Phase oracle. Vary child order and count. Confirm read purity and prove conventional View names alone cannot pass.

## P98-03 — Admit the selected Display contract

- [ ] P98-03: Record P126-01 decisions and P126-02 evidence with actual ABI and provider versions. Identify emitted definitions, typed adapters, deferred features and owners. Stop on an unsupported required mapping.
- [ ] P98-03.b: Compile and load the actual generated CAR. Verify provider discovery and authorized admission of both typed outputs. Refuse incompatible definitions and regress the existing v1 fixture.
- [ ] P98-03.c: Exercise localized labels, typed money and quantity, read-only totals, variable ordered groups with stable row keys and one quantity action. Verify formatting preserves the View and creates no second write.

## P98-04-runtime — Verify the committed change and refusal cases

- [ ] P98-04-runtime: Use fresh storage and the packaged producer. Prove one authorized change from 2 to 3 on line 1, one root commit and one corresponding change event. Correlate both independently reloaded Views and Display to the committed root and revision.
- [ ] P98-04-runtime.b: Compare persisted lines, count, subtotals and totals with the shared oracle. Reject quantity 0 after success and read back quantity 3 and ¥4,100.
- [ ] P98-04-runtime.c: Reject 100, stale revision, unknown order, unknown line, denied access and arithmetic overflow. Compare state, revision and committed-event count before and after each refusal. Verify bounded refresh and no automatic replay.

## P98-04 — Deliver reproducible qualification evidence

- [ ] P98-04: Record exact Cozy and CNCF source revisions, artifact coordinates, toolchain, seed, selectors, ABI, access conditions, commands and observed results in docs/spec/sales-order-cqrs-handoff.md. Attach the producer matrix and owner-attributed reproductions for remaining limitations.
- [ ] P98-04.b: Map the evidence to Toolchain Runner P2-00. Record the exact released Cozy and CNCF pair and verified routes. Keep this item open until the released pair is qualified. Recheck any changed boundary before reusing candidate results.
- [ ] P98-04.c: Verify the reproduction from clean inputs and check the regression results for conventional update, existing Logical UI and independent Item Catalog behavior. Keep browser acceptance separate.

## Closure and release evidence

Require full Phase tests and independent review before closure. The release
handoff remains open until the exact released pair, routes and results are
recorded. P2-00 must verify any outstanding release evidence before demo use.
