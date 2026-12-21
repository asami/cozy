# SalesOrder CQRS generation and consumer qualification

Date: 2026-12-22
Status: Proposed implementation design for [Phase 98](../../../phase/phase-98.md).
The examples below are expected results. No candidate has been qualified.

## The decision to test the generated boundary

One order must survive a write and two independent reads. Three shortcuts
would make a plausible demonstration pass while leaving the producer broken.
A command name can exist without an executable binding. Two names can describe
the same read shape. A UI can display a locally calculated total even if the
order was never committed. Test these boundaries separately, then replay them
through the same packaged artifact.

| Evidence in the current tree | Consequence for the design |
| --- | --- |
| The [AST contract](../../../design/aggregate-view-ast-contract.md) separates Aggregate commands and a View with queries. [ModelTypeProjector](../../../../src/main/scala/cozy/modeler/ModelTypeProjector.scala) carries command definitions. | Trace the actual normalized input, including implementation and event references. Do not assume support for two independent View blocks. |
| [ModelRuntimeDefinitionProjector](../../../../src/main/scala/cozy/modeler/ModelRuntimeDefinitionProjector.scala) copies command metadata into AggregateDefinition. It constructs a ViewDefinition per entity and merges declared names with conventional summary/detail names for SimpleEntity descendants. | Require resolvable operation and output types. Synthetic names alone cannot satisfy either binding. |
| The existing [order fixture](../../../../src/test/resources/cozy/modeler/order-single-record-aggregate.cml) uses an ordered nested value collection. The [external update proof](../../../../src/sbt-test/cozy/aggregate-external-update-proof/check-aggregate-external-update-proof.sh) imports application sources from a workstation checkout. | Reuse the nested-value pattern and check in a self-contained application fixture. Keep external samples and machine-specific paths out of acceptance. |
| [Phase 76](../../../phase/phase-76.md) established Scala source generation and provider discovery. [LogicalUiScalaGenerator](../../../../src/main/scala/cozy/modeler/LogicalUiScalaGenerator.scala) and its [ABI spec](../../../../src/test/scala/cozy/modeler/LogicalUiAbiGenerationSpec.scala) provide regression targets. | Generate against the selected ABI, compile a real consumer and check provider discovery. Source inspection cannot demonstrate admission. |

## Producer structure

Keep one small project in `src/test/fixtures/sales-order-cqrs`. Separate the
CML, deterministic seed, hand-written domain implementation, explicit adapters
and expected outputs. Regenerate into an empty managed output directory. Never
patch emitted Scala or check in a CAR as the test oracle. Use the ordinary
Cozy producer and a separate Scala 3 consumer. The consumer must have no
binary dependency on the Scala 2.12 generator.

Use [the nested codec fixture in the build](../../../../build.sbt) as a pattern
for a consumer compiled against the configured CNCF dependency. Its existing
root testOnly dependency does not establish that a new fixture runs under
root test. Wire the new consumer checks into the selected test path and
assert that the intended suite ran. Avoid a recursive build by depending on
the producer's compile output only. Package and load the actual CAR through
the supported component path. Keep the loaded artifact coordinates, source
revisions, toolchain, selectors and test results together. Treat the current
dependency pin as a baseline to inspect, never as proof of ABI compatibility.

### Normalization and identity

Resolve SalesOrder as the only persistent root. Model SalesOrderItem as an
ordered owned value. A key consists of the stored order ID and its local
line number. SO-001 is a lookup value. A collection index, SKU or display
label is unsuitable for selecting a line. Reject duplicate numbers in one
order and exercise a second order reusing line 1. Round-trip the exact
sequence through the generated codec. Use a reordered fixture to catch
positional updates. Inspect the generated operation inventory for accidental
line CRUD as well as checking the storage shape.

### One write path

Resolve the declared public operation to exactly one typed port on the
owning Aggregate. Compare owner, input names and types, revision carrier,
authorization metadata, result and event declaration before emission. Preserve
the contract's actual selector even if its spelling differs from the CML
name. Reuse an existing operation route when it passes this test. Extend the
reusable resolver only where the fixture demonstrates a gap. Diagnostics
identify the declaration, candidates and mismatched field or owner. Never
guess from a similar name or silently substitute conventional update.

The generated adapter forwards the order ID, line number, requested quantity
and observed root revision through the admitted carrier. Only the supplied
domain implementation validates membership and the 1–99 rule, replaces the
selected line and computes checked whole-yen amounts. Server authorization
and the revision guard remain mandatory. Never trust caller-supplied prices,
totals or access decisions. CNCF owns the transaction, committed change event
and projection delivery. Preserve the existing conventional update route on
its own fixture. A lost response requires a state check before another user
decision. Never automatically repeat an uncertain command.

### Two read paths and one selected Display contract

Resolve distinct query selectors and result mappings from the same root.
A single View declaration with named queries can supply both when admitted.
Where the source lacks expression semantics, bind an explicit typed server
mapper and record it as application code. Never infer formulas from labels.
Produce the summary from the full order and the detail from ordered children.
Use the same checked amount rules. Carry the observed revision through the
supported response metadata or a documented read contract. Associate the
committed event and both reads by root ID and revision. Never make event
production depend on a View definition.

Use the [CNCF decision and adopted scope](https://github.com/asami/goldenport-cncf/blob/main/docs/phase/phase-126.md)
at P98-03. Record a matrix for each semantic field, generated Scala type,
explicit adapter, provider registration, runtime ABI and supported behavior.
Preserve v1 output. Emit an extension only for an explicitly selected ABI.
Exercise a collection and a detail record with a variable-size group. Use
line number as the row key within the order and vary cardinality to rule
out a pair of hard-coded fields. Check Japanese labels, typed JPY currency,
quantity units and read-only amounts. Bind quantity input to one authorized
business action. Formatting must leave the source unchanged. No parallel
Display mutation or client-side calculation is allowed.

## Acceptance and release sequencing

1. Generate, compile and package locally. Record which behaviors are emitted,
   supplied by the fixture, or unavailable. A missing upstream grammar feature
   belongs to its owner. Never fabricate a normalized model to pass parsing.
2. Admit the exact artifact against a compatible CNCF consumer. P126-02 can
   qualify its side with a local reference before receiving Cozy output.
   P98-03 requires the recorded P126-01 decision and P126-02 evidence for the
   required subset. A missing required feature blocks this handoff only.
3. Run the [SO-001 oracle](../../../phase/phase-98.md#shared-salesorder-reference)
   with isolated storage. Compare persisted state, both Queries and Display
   before and after the command. If projection is pending, poll reads within
   a bound and fail with the observed revision on timeout. Snapshot state,
   revision and event count around every refusal. Use separate fixtures for
   overflow and unknown identities. Record expected and actual values.
4. Supply a candidate report for release selection. Reuse evidence for an
   identical artifact and configuration. A changed pair requires fresh
   verification of the affected boundaries. Record released coordinates and
   actual evidence separately. If publication is pending, retain
   the P98-04-runtime proof and leave P98-04 open. Toolchain Runner P2-00
   can then reuse the qualified pair. Producer evidence alone cannot certify
   a future release or a Flutter browser run.

Keep the first failing input, generated fragment, diagnostic and reproduction
with its owner. Cozy owns normalization, generation and packaging defects.
The sample owns the supplied business logic. CNCF owns failures after valid
admission in persistence, event delivery, authorization or Display consumption.
Toolchain Runner owns browser composition. Use the existing repair or Phase
path before proposing additional work. This design authorizes no publication.
