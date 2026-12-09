# Requirements Model and capability realization

2026-12-10

## Requirements document order and rationale

Will opens the requirements document so a stakeholder can express an intent
before a detailed analysis exists. Vision Model replaces the earlier Motivation
Model and starts with Vision. Mission, Value and Goal follow. Outcome and
Indicator belong to Goal. Context Model records Problem and Opportunity
alongside the system boundary. Strategy Model explains the selected approach,
its Policy and Risk, and the resulting demand for BusinessCapability.

Capability Model, Feature Model and UseCase Model describe functional requirements.
Architecture Model opens system requirements to identify where Quality Model,
Interface Model and Operational Model requirements apply. Refine the same
architecture from principles and constraints to dependencies and deployed
configuration. Context describes the system in its surroundings.

The [worked example](../../../notes/capability-model-ir-support-proposal.md)
shows why a quality measurement and a stakeholder outcome need separate
evidence. Document order guides authoring. Explicit references carry the
semantic relationships across sections.

## Decision on Feature use and MoSCoW

Business, Application, Domain and Component Capabilities each use Features
at their own layer. Trace dependencies between Features separately. Keep
UseCases under ApplicationCapability and record Feature use on Scenario
steps so a fallback can satisfy the same goal through a different function.

Prioritizing a whole Capability would make optional lookup methods appear
mandatory. Record MoSCoW per Release and Feature instead. In the library
example AF2 moves from Should Have in REL1 to Must Have in REL2 while
the ability to find a branch stays the same. Preserve both decisions and
check the dependencies of each selected path. This decision concerns the
requirements design and leaves the shipped CML grammar and IR unchanged.

## Preserve ideas and decisions to revisit

A Capability or Feature at any layer can be an Idea, Deferred, Under Review
or Accepted. A useful idea can be deferred before a Release exists. Record
the reason and trigger when known. Keep candidate references separate from
delivery dependencies and maintain each item's decision history independently.
Only an explicit Release assessment yields a MoSCoW priority. This is an
authoring decision for future support.

## Why capability demand starts with Will

The same catalog search can serve several stakeholder goals. To explain
why an application needs it, the [design](../../../design/cml-capability-model.md)
now links Will to a stakeholder in a Context Model that describes the system
boundary, internal composition and external exchanges. Vision expresses the
desired future, Mission assigns responsibility and Goal gives a testable
outcome. Explicit demand links lead from Goal through Strategy to BusinessCapability and
then to the existing realization chain.

AI may propose a Goal from a UseCase narrative. The responsible party decides
whether to adopt the proposal. Record the decision and its source so later
evidence can inform reconsideration. The [fictional library example](../../../notes/capability-model-ir-support-proposal.md)
illustrates how a fast search can leave the stakeholder's Goal open.

## Four layers and usage evidence

The Phase 64 usage model tied each usage observation to one Component.
Users can achieve a single outcome through several cooperating Components.
We therefore adopted [four capability layers](../../../design/cml-capability-model.md)
with many-to-many realization between BusinessCapability, ApplicationCapability,
DomainCapability and ComponentCapability. Group UseCases by ApplicationCapability
and retain a shared UseCase identity across groups.

For now, include ComponentUsageCapability in ApplicationCapability and keep
the original usage observations as attributed evidence. This lets requirements
and discovery inform the same user outcome while preserving contract versions
and provider relationships. Revisit the split if those observations require
independent ownership, approval or versioning.

The [Phase 64 contract](../../../spec/component-usage-capability.md) governs
existing artifacts. The [mapping examples](../../../notes/capability-model-ir-support-proposal.md)
explain how to preserve their meaning during future IR and grammar work.
