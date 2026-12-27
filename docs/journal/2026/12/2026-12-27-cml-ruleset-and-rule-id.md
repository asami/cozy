# RULESET and rule identifiers in CML

Date: 2026-12-27

Result: [Functions and Rules in CML](../../../notes/cml-function-and-rule.md),
[Phase 99](../../../phase/phase-99.md)

The owner accepted how rules are grouped and identified in CML. CNCF records the model in
[goldenport-cncf PR 8](https://github.com/asami/goldenport-cncf/pull/8).

## RULESET by nesting

Rules are written inside a RULESET, as services are inside a Component. The path of a rule
then follows from the text. An attribute that names the RuleSet in each rule was not chosen,
because the name is repeated and a typing error makes a new RuleSet. A RULE outside a RULESET
is an error, so no default RuleSet with a hidden name is needed. This replaces the top-level
`# RULE` that the CML grammar note planned.

FUNCTION stays outside, because rules in several RuleSets can use one Function. A body that
only one rule uses is written in that RULE, so it needs no name.

## No priority

The Metadata first had a rule priority. It only orders processing. It has no effect on the
result when all violations are collected and a derivation cannot overwrite, so the owner
removed it.

## Version of the Component

A version in each RULESET must be raised by hand, and a forgotten change gives two contents
with one version. The Component version avoids this. The cost is that a RuleSet gets a new
version with each release, even when its rules did not change.

## An ID that is written once

An error must name its rule even after the rule is renamed or moved, so the path alone is not
enough. The ID is a UniversalId. A build cannot generate it, because each build would make a
different one. A tool therefore generates it once and writes it into the CML.

UniversalId is defined in goldenport-core on Scala 3, while Cozy runs on Scala 2.12. How Cozy
generates one is not decided.
