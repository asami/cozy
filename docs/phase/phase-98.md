# Phase 98 — SalesOrder CQRS generation and CNCF handoff

status=planned
execution_started=false

Planned: 2026-12-12 JST

Progress: [Phase 98 checklist](phase-98-checklist.md)

Scope: Cozy producer delivery for the separate SalesOrder example. Item Catalog
remains the independent minimum sample and the first Takumi delivery. This
phase does not change its schedule, alter the current demo release, or move
existing phase priorities.

## Goal

Use a SalesOrder root that owns two SalesOrderItem lines to qualify model
generation for a named domain command and separate summary/detail Views.
Deliver the typed generator output necessary for an existing CNCF runtime to
execute the command and consume the read-side contract. Reuse the
[aggregate/View AST](../design/aggregate-view-ast-contract.md) and the closed
[Phase 76 producer boundary](phase-76.md); the planned
[Phase 51 Flutter projection](phase-51.md) is neither reopened nor a prerequisite.

## P98-01 — Establish the generated baseline

Admit the smallest SalesOrder CML fixture: order-local line identity, a nested
ordered collection, one named changeLineQuantity command, and independent
summary/detail View declarations. Keep order lines inside the root and do not
generate independent line CRUD. Verify parse, normalized semantics, generated
Scala, codecs and compile. Distinguish unsupported CML, missing generator
behavior, and use of unsupported runtime versions.

## P98-02 — Generate one named business command binding

Qualify a public, typed operation that binds the order ID, line number and
quantity to an explicit existing Aggregate command port. Address the Cozy-side
gap where conventional update generation does not automatically expose an
arbitrary named Aggregate command. Reuse a supported declared operation path
where possible; add only the necessary reusable generator capability. A command
declaration alone must not imply an executable method body. Preserve existing
conventional update generation; reject missing, ambiguous or unsupported
bindings explicitly rather than route to generic Entity CRUD. Keep the keyed
line replacement, domain rule and unchanged field checks at the declared domain
operation boundary; do not synthesize arbitrary business logic.

## P98-03 — Generate the read and Display handoff

Use independent named summary/detail read contracts. Qualify the typed source
fields and preserve stable order identity and line ordering. Keep the calculated
total a declared server-owned read mapping; use an explicit typed mapping when
required rather than invent CML expression semantics. Reuse the existing typed
Display ABI to deliver the producer output or explicit binding point. The
Display does formatting and presentation, not arithmetic or persistence.

## P98-04 — Verify against the existing CNCF consumer

From the generated artifact, confirm one accepted command and a fresh Query for
the same seeded order. Start at ¥2,900; change line 1 quantity from 2 to 3 and
read ¥4,100; reject quantity 0 and confirm the read remains unchanged. Compare
actual persistence, semantic View and typed Display, keeping browser/Flutter
composition outside this producer phase. Record exact Cozy/CNCF revisions,
selected toolchain and boundary evidence. If the candidate CNCF release fails
after a valid generated contract is admitted, retain a minimal, owner-attributed
reproduction and expected behavior. Prefer an existing CNCF phase or fix path;
request a new CNCF phase only for a confirmed runtime capability gap not already
covered. No CNCF phase is created by this plan.
