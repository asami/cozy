# Why CML describes a Rule as a Function and Metadata

Date: 2026-12-25\
Status: design rationale, not a contract\
Related: [Functions and Rules in CML](../../../notes/cml-function-and-rule.md), [Phase 99](../../../phase/phase-99.md)

## Problem

A rule in CML has to become something CNCF can evaluate. At present CML has no
function definition, a rule can only be referenced, and RuleSets are assembled by
hand in Scala. The rule kinds also mixed two questions: how a result is computed,
and what it is used for.

## Selected structure

The owner chose Rule = Function + Metadata.

- **One Function, several uses.** The same condition can stop processing in one
  rule and only warn in another.
- **DecisionTable leaves the kinds.** A table is a way to compute a result, like
  an expression. It can then serve any kind that allows its result type.
- **A clear point of replacement.** Only the Function body can be replaced from
  outside. The Metadata, which carries the business meaning, stays in the CML.

This replaces the list in the
[2026-11-26 entry](../11/2026-11-26-application-generation-poc-business-rules.md),
which names Constraint, Calculation, DecisionTable, Derivation and Production. That
entry remains as the record of its date. Production was dropped because starting an
action belongs to state machines, workflows and Operations, and the rule only
judges.

## Alternatives

| Question | Selected or proposed | Alternative | Reason |
| --- | --- | --- | --- |
| What Cozy generates | Proposed: Scala that builds the CNCF RuleSet directly | A separate program form for execution | The Function already holds its checked body, and compatibility is not a goal |
| Default expression language | Proposed: CCL | FEEL | CCL uses CML types and keeps absence and failure apart. FEEL has existing implementations, but returns null on failure |
| Expression in CML | Proposed: compile to Scala | Interpret at runtime | Errors are found during generation. Interpretation is still needed for external expressions, which CNCF owns |
| Where the model lives | Proposed: CNCF | A library shared with Cozy | Cozy only has to generate code that builds it |

## Tradeoffs

- Two ways to run an expression, compiled and interpreted, can disagree. One
  checked expression form and one shared set of test cases are needed.
- CCL needs its first implementation before a rule can be written in it. This
  makes the expression work the largest part of Phase 99.
- The specification is settled first in CNCF P114-04. Starting the grammar earlier
  would fix names that are still proposals.
