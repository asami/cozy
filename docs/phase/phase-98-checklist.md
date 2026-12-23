# Phase 98 checklist — SalesOrder CQRS generation and CNCF handoff

status=closed
closed_at=2026-12-23
execution_started=true

Use the [Phase oracle](phase-98.md#shared-salesorder-reference) and
[producer design](../journal/2026/12/2026-12-22-phase-98-sales-order-producer-design.md).
Each item requires accepted evidence from its owning Step. Begin with the
first incomplete dependency. Record a blocked boundary without checking it.

## P98-01-model — Normalize a self-contained SalesOrder fixture

- [x] P98-01-model: Parse the checked-in CML through the ordinary producer. Trace root ownership, ordered nested values, local line key, command inputs, declared event and both named reads to normalized metadata with source locations.
- [x] P98-01-model.b: Distinguish unsupported syntax, missing normalization and missing implementation. Reject ambiguous ownership or duplicate line keys at the responsible boundary. Preserve conventional SimpleEntity behavior.

## P98-01 — Compile and package the generated baseline

- [x] P98-01: Generate Scala from a clean fixture, compile the Scala 3 consumer, package a CAR and inventory generated versus supplied sources, dependencies and selectors. Confirm that the intended consumer tests run under the selected build.
- [x] P98-01.b: Round-trip ordered lines with exact IDs, SKUs, prices and quantities. Repeat with reordered lines and a second order reusing line 1. Prove there is no independent line persistence, route or CRUD.
- [x] P98-01.c: Map the anticipated root event to each read contract. Record unsupported capabilities explicitly and reserve committed-event evidence for P98-04.

## P98-02 — Bind the named Aggregate command

- [x] P98-02: Compile and invoke exactly one typed changeLineQuantity binding to the declared Aggregate implementation. Verify ID, local line number, quantity, observed root revision, access metadata and result. Preserve the conventional update regression.
- [x] P98-02.b: Reject absent, ambiguous, wrong-owner and incompatible bindings with attributable diagnostics. Verify no generic CRUD fallback or synthesized business body.
- [x] P98-02.c: Exercise the supplied domain operation at 1 and 99 and reject 0, 100, missing membership and overflow. Verify keyed replacement, unchanged sibling and prices, and server-owned totals.

## P98-03-views — Generate distinct typed Query outputs

- [x] P98-03-views: Resolve separate summary and detail selectors and types. Identify generated fields and explicit application mappings, including the revision carrier. Reject missing or ambiguous sources.
- [x] P98-03-views.b: Verify both shapes and all values against the Phase oracle. Vary child order and count. Confirm read purity and prove conventional View names alone cannot pass.

## P98-03 — Admit the selected Display contract

- [x] P98-03: Record P126-01 decisions and P126-02 evidence with actual ABI and provider versions. Identify emitted definitions, typed adapters, deferred features and owners. Stop on an unsupported required mapping.
- [x] P98-03.b: Compile and load the actual generated CAR. Verify provider discovery and authorized admission of both typed outputs. Refuse incompatible definitions and regress the existing v1 fixture.
- [x] P98-03.c: Exercise localized labels, typed money and quantity, read-only totals, variable ordered groups with stable row keys and one quantity action. Verify formatting preserves the View and creates no second write.

## P98-04-runtime — Verify the committed change and refusal cases

- [x] P98-04-runtime: Use fresh storage and the packaged producer. Prove one authorized change from 2 to 3 on line 1, one root commit and one corresponding change event. Correlate both independently reloaded Views and Display to the committed root and revision.
- [x] P98-04-runtime.b: Compare persisted lines, count, subtotals and totals with the shared oracle. Reject quantity 0 after success and read back quantity 3 and ¥4,100.
- [x] P98-04-runtime.c: Reject 100, stale revision, unknown order, unknown line, denied access and arithmetic overflow. Compare state, revision and committed-event count before and after each refusal. Verify bounded refresh and no automatic replay.

## P98-04 — Deliver reproducible qualification evidence

- [x] P98-04: Record exact Cozy and CNCF source revisions, artifact coordinates, toolchain, seed, selectors, ABI, access conditions, commands and observed results in docs/spec/sales-order-cqrs-handoff.md. Attach the producer matrix and owner-attributed reproductions for remaining limitations.
- [x] P98-04.b: Map the verified local SNAPSHOT candidate to Toolchain Runner P2-00. Record the exact CAR and CNCF runtime, their source revisions and digests, and the verified routes. Record formal qualification of the released pair as follow-up work owned by Cozy with CNCF.
- [x] P98-04.c: Verify the reproduction from clean inputs and check the regression results for conventional update, existing Logical UI and independent Item Catalog behavior. Keep browser acceptance separate.

## Closure and release evidence

The seven Step commits are `4c8ffc4b`, `1d340300`, `f2cc27fa`, `5e0049fc`, `4f5695fc`, `8cf5ad22`, `79a39609`.
The integrated repair is recorded in `e154a366`.
Full tests recorded 4,182 successes and zero failures. The focused
normalization suite recorded 16 successes. Independent Phase review accepted
the repaired candidate, and the original session reached local closure.

P2-00 verifies
the fixed local candidate for the demo. Formal distribution requires Cozy and
CNCF to qualify the exact released pair and its affected routes in the follow-up
release work.
