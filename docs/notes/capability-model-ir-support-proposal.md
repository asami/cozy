# Capability Model IR Support Proposal

Status: exploratory
Date: 2026-09-16
Development item: DEV-032

## Applying the December 10 Requirements Model

This fictional library example follows the [design](../design/cml-capability-model.md).
The performance threshold is illustrative.

### Concept and planning

- **Will.** Library staff want to spare readers unnecessary trips.
- **Vision Model.** Readers can decide which branch to visit before leaving
  home. The library takes responsibility for accurate guidance across branches
  and values readers' time. The Goal is for a reader to identify a branch
  with a loanable copy at search time without staff assistance. Measure the
  share of participants who independently select a correct branch.
- **Context Model.** Readers, librarians and operations staff use or maintain
  the search site. Its interface and search server query external circulation
  systems. A catalog entry alone leaves availability unclear. Existing branch
  queries offer a way to check it. Protect borrower privacy and verify the
  assumption that branches can identify the same title consistently.
- **Strategy Model.** Search across branches and prioritize loanable copies.
  Reduce the risk of stale information by showing the observation time and
  marking failed branch lookups as unknown.

### Functional requirements

Providing access to the collection (BusinessCapability) requires helping
readers find a branch with an available copy (ApplicationCapability).
A reader searches by title and a librarian checks another branch. These
UseCases share the ability to determine loan eligibility from current loans
and holds (DomainCapability). Catalog search and circulation lookup are
the relevant contracts (ComponentCapability).

The first UseCaseSlice covers searching by title and choosing one branch.
Include a scenario where one branch cannot report availability. If two
ComponentUsageCapability records describe the same user outcome, retain
their source identities and Component owners when grouping them under
ApplicationCapability. A circulation lookup can also support reservations.

### Feature use and MoSCoW by Release in the library example

Each pair records Capability → Feature in one layer. B1 uses cross-branch
guidance BF1, A1 uses the branch status display AF6, D2 uses freshness and
suspension checks DF2, and C2 uses response conversion CF2. The separate
Feature dependency path is BF1 → AF6 → DF2 → CF2.

For librarian lookup UC2, the main Scenario uses direct bibliographic ID
search AF2 followed by AF6. The fallback uses title search AF1 followed by
AF6. An author can therefore assign AF2 Should Have in REL1 and Must Have
in REL2 when retyping a title becomes unacceptable. AF6 remains necessary
on both paths. A future projection should preserve both release decisions
and the exact step references. A conflicting second priority for REL1/AF2
should be reported separately from an absent assessment.

### Ideas and deferred library requirements

Keep A1 (find a branch) Accepted. Defer A3 (borrow several books in fewer
visits) until reader interviews. Defer AF7 (compare branches on a map for
several books) until location data becomes available. The proposed uses
from A1 and A3 to AF7 stay outside the delivery projection. Moving A3 to
Under Review should leave AF7 Deferred. Capture search by cover color as
an Idea with no ID or Release. Contrast these entries with AF5, explicitly
excluded from REL1. A future round-trip test should preserve that distinction.

### System requirements

- **Architecture Model.** The search server combines branch responses.
  The interface presents availability and observation time for each branch.
- **Quality Model.** Under normal load, measure elapsed time from search
  submission to result display. A candidate criterion is a 95th percentile
  of at most two seconds.
- **Interface Model.** Send the catalog identifier over HTTPS. Display the
  returned status and timestamp, or show unknown if a lookup fails.
- **Operational Model.** Monitor lookup failures by branch. After recovery,
  check the displayed status of a known title against each branch.

A fast response can still direct a reader to a branch where every copy is
on loan. Compare the reader's choice with actual availability at search
time to assess the Goal independently of response time.

## Original IR proposal

## Purpose

Add authoring, normalization, validation, and generation support for Capability
Model IR. Capability is a non-instantiated model element, like Use Case Model.
It connects requirements and scenarios to Component architecture and executable
realizations without becoming a runtime entity or executable Operation.

Cozy owns the source-to-generated boundary. CNCF owns the externally admitted
Component Capability contract, and Textus CBD Support owns its catalog and
presentation.

## Proposed model

```text
Use Case set
  -> Application Capability

Use Case Scenario
  -> Component Capability

Application Capability
  -> realization mapping
  -> Component Capability set

Component Capability
  -> realization reference
  -> Operation / Workflow / StateMachine
```

Application Capability expresses what the Application must be able to do.
Component Capability expresses what a Component provides or requires. Neither
record contains control-flow ordering, retries, compensation, authorization,
or runtime state.

## Cozy responsibilities

- define or adopt the eventual CML syntax after the semantic contract is
  accepted;
- parse Capability declarations and references into an explicit internal IR;
- preserve stable identity, source location, description, model references,
  provided/required direction, and realization references;
- validate duplicate, missing, ambiguous, cyclic, or incompatible references;
- reject procedure/order semantics inside Capability realization declarations;
- generate the CNCF-admitted versioned Component Capability projection;
- preserve multi-CML source provenance and deterministic output identity;
- provide source-correlated diagnostics and executable specifications.

## Boundary rules

- Cozy does not define CNCF runtime meaning or cbd-support query semantics.
- Capability does not alias Operation, Workflow, Permission, Guard, endpoint,
  Skill, or Agent Tool.
- `realization` is a model mapping, not instantiation or execution.
- Availability, Authorization, and Guard remain separate models/metadata.
- Provisional keywords in SimpleModeling journals are working notation, not an
  accepted parser contract.

## Development slices

1. Consume the accepted CNCF Capability identity/projection contract.
2. Freeze Capability IR and its relation to Use Case, Component, Operation,
   Workflow, and StateMachine identities.
3. Admit CML syntax and parser/metamodel support.
4. Add semantic validation and diagnostics.
5. Generate the versioned CNCF projection with source provenance.
6. Prove a real multi-model fixture through CNCF and cbd-support consumers.

## Open design questions

- Whether Application Capability and Component Capability use one construct
  with an explicit scope or two source constructs.
- Whether `provides`, `requires`, and `realizes` are declarations or reference
  edges in the normalized IR.
- Whether input/output model references belong to Capability v1 or only to
  executable realizations.
- How Capability references participate in existing generation provenance and
  cross-file identity resolution.
