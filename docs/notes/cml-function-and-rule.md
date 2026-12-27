# Functions and Rules in CML

Status: working note, not a contract\
Date: 2026-12-25\
Plan: [Phase 99](../phase/phase-99.md)\
Rationale: [Why CML describes a Rule as a Function and Metadata](../journal/2026/12/2026-12-25-cml-function-and-rule-direction.md)

CNCF is planning a standard rule model: the CML description of rules as objects,
managed by the Component. This note covers the Cozy side, which is the grammar,
checking and Scala generation. The model, its evaluation and external
definitions belong to CNCF, in the note
`standard-rule-model-provisional-specification.md` of
[goldenport-cncf PR 8](https://github.com/asami/goldenport-cncf/pull/8). When the
two notes differ, the CNCF note is newer for the model.

## Where the rules are used

Textus has three stages: Information, which people confirm in `textus-knowledge-workbench`,
Ideas, and Facts, which `textus-fact-lens` provides. A rule takes Facts. CNCF evaluates the
rules generated from CML in two places: in Operations, which pass their own objects as
Facts, and for `textus-fact-lens`, where rules derive more Facts.

## Decided

- A Rule is a Function and Metadata.
- A Function takes Facts and returns a result. Its body is an expression, a
  table or an external implementation.
- Metadata says how the result is used: the kind, target, applicability
  condition, validity period, explanation, grounds and message. A rule has no priority.
- The kinds are Constraint, Guideline, Calculation and Derivation. DecisionTable
  is a form of a Function body, not a kind. Production is not a rule kind.
- A Constraint and a Guideline give a boolean. A Calculation and a Derivation give any
  declared type.
- There is no report-only Constraint. A rule that should only report is a Guideline.
- FUNCTION stays outside a RULESET, and a RULE refers to it by name. An expression or table
  that only one rule uses can be written inside that RULE.
- An association with several values needs an explicit quantifier, all or any.
- A derived result is a triple by default.
- A body can be written as an expression in CML and should be projectable to
  Scala. A table can have its default rows in CML.
- Expression languages are selectable. The default is not decided.
- A missing or conflicting attribute gives unknown, kept apart from not matched.
- A Constraint or Guideline that is false gives its reason. Functions of the other
  kinds give a reason too.
- Compatibility is not considered, because rules are not in operation yet.
- Every RULE is written in a RULESET, as a SERVICE is in a COMPONENT. A RULE outside a
  RULESET is an error.
- A RULESET has no version of its own. Its version is that of the Component.
- The path of a rule follows the nesting and is written as the path of an Operation is,
  for example `/event-component/registration/within-capacity`. A row of a decision table
  is pointed to by its name, for example `.../rows/gold`.
- The ID of a rule is a UniversalId of goldenport-core. A Cozy tool generates it once and
  writes it into the CML.

## CML form

The nesting of RULESET and RULE and the place of FUNCTION are decided. FUNCTION is outside a
RULESET, so that rules in several RuleSets can use one Function.

```text
# FUNCTION

## publishedAfterSource

- OUTPUT :: boolean
- EXPRESSION :: book.publicationYear >= source.publicationYear

### PARAMETER

| name   | type | multiplicity |
|--------+------+--------------|
| book   | Book | 1            |
| source | Book | 1            |

# RULESET

## publication

### RULE

#### PublishedAfterSource

- ID :: cncf-rule-rule-1798186712345-3kTMd9XzQ1vRb7LwYp2HsA
- KIND :: constraint
- PREMISE :: book : Book
- PREMISE :: source : Book
- PREMISE :: (book, basedOn, source)
- MESSAGE :: The publication year is earlier than that of the source book.
- FUNCTION :: publishedAfterSource(book, source)
```

Giving both a reference and a body, or neither, is an error. The other
properties are proposals until P114-04 is accepted.

## Identifier and path of a rule

An error that a rule causes names the rule by its ID and its path. For Cozy this means:

- A command of Cozy finds rules without an ID, generates one for each and writes it into
  the CML. The author keeps the changed file. Nobody writes an ID by hand.
- A build does not generate an ID, because each build would make a new one. The ID stays
  when a rule is renamed, moved or changed.
- **Proposed:** a missing, malformed or duplicate ID is an error in generation. A copied
  RULE is the likely cause of a duplicate. CNCF checks the same when it loads a RuleSet.
- **Proposed:** two RULESETs with one name in a Component, or two rules with one name in a
  RULESET, are an error after normalization of the names.
- The generated RuleSet has the ID, path and Component version of each rule. The path uses
  the existing normalization of Component and Operation names.
- **Proposed:** a Function has a path, `/<component>/<function>`, and no ID.

## Work for Cozy

1. **Parse** FUNCTION, RULESET and RULE into the CML semantic model, keeping source
   locations.
2. **Check** names, types, multiplicity, the result type for each kind, table
   columns, quantifiers, and references to a Function.
3. **Generate** Scala that builds the CNCF RuleSet, with each expression as
   compiled code. No second form for execution is generated.
4. **Report** an unsupported construct during generation, with its CML position.
5. **Write** a generated ID into each RULE that has none, by a separate command.

## Evaluation result and reason

**Decided:** the value of a Function and the Metadata are separate. The declared type
of a Function is the type of its value only. An evaluation returns
`Consequence[Determination[T]]`.
`Determination` is a goldenport-core type that holds the value and a `Conclusion`, which
explains why the value was determined. Information that Conclusion lacks is added to
Conclusion. It is separate from the Metadata in the definition of a Rule. The function
type is a type declaration in goldenport-core, not a class:
`type DeterminationFunction[-A, +T] = A => Consequence[Determination[T]]`.

```text
Rule          = Function + Metadata   (kind, target, applicability condition, ...)
Determination = value    + Conclusion (reason, Facts used, rule version, ...)
```

**Proposed:** the reason names what decided the result and the Facts used, by
identifier, version and attribute. It may also hold the values that decided the result, if
confidential ones are held as `Confidential`, the goldenport-core type that masks them
([goldenport-core PR 2](https://github.com/asami/goldenport-core/pull/2)).
For Cozy this means:

- OUTPUT in CML declares the type of the value only. An expression that calls
  another Function receives a plain value.
- A generated Function is an ordinary Scala function of this shape, without a base class.
  Its identifier and version are not part of it. Cozy generates them into the RuleSet,
  next to the function.
- The Conclusion names the conditions that decided the result. A condition that was not
  evaluated, because `and` or `or` had stopped, is not included.
- Generated Scala and the CNCF evaluator name a condition in the same way. The
  checked expression therefore needs a stable position for each condition.
- Generated code passes a confidential value to the Conclusion only as `Confidential`.
  The class comes from the confidentiality of the attribute.
- For a table, the reason names the selected row and the columns compared, or says
  that no row matched.

The extension of Conclusion, where the identifier and version of a Function are held, and
how CNCF represents not matched and unknown are settled in CNCF P114-04. Cozy defines no type of its own, so
generation needs the goldenport-core release that holds them.

## Starting point

From reading the source at `722119c`; nothing was run.

- No FUNCTION or RULE section handling was found in the modeler. `rule` exists as
  a reference target in the dynamic and causal metadata, without a definition
  behind it, and expressions in that metadata are kept as text.
- [CCL](cml-constraint-language.md) is a design note without an implementation.
  It is the proposed default expression language, for functions as well as
  constraints.
- [Phase 95](../phase/phase-95.md) plans a normalized model of CML types, fields,
  presence and multiplicity for schema outputs. Parameters and results of a
  Function need the same type information, so Phase 99 should use that model, not
  add another.

## Points where the CML grammar note differs

[CML Grammar (Latest)](cml-grammar-latest.md) was written before these decisions. It is not
changed here, and P99-02 aligns it with the implementation.

- It names a top-level `# RULE` as a target that is not implemented. RULESET replaces it.
- It lists nine `rule.kind` values, such as `validation`, `guard`, `policy` and `workflow`,
  and puts calculation under `derivation`. The standard rule model has four kinds. Guards
  and workflow rules belong to state machines and workflows. How the note keeps its
  BoK-level classification without the same name is open.
- Its structured form has `STATEMENT` and `APPLIES_TO`, which the proposal above does not.

## Missing values: CCL and unknown

CCL has no null. An absent value is expressed by multiplicity, and the author has
to state how absence is interpreted before a Constraint yields a Boolean. The new
decision says that a missing attribute makes the rule result unknown.

Proposal: keep both, at different levels.

- Inside a CCL expression nothing changes. Unknown is not a CCL value.
- Around it, the rule evaluation in CNCF finds that a needed attribute is
  missing, and returns unknown without treating the expression as false.
- An expression that handles absence itself, for example with `exists`, is
  evaluated normally.

Whether an optional attribute used without `exists` is an error in checking or
gives unknown at runtime is open. P114-04 has to answer it, because the CCL note
suggests the former. This is P114-04.l.

## Open questions

| Question | Settled by |
| --- | --- |
| Default expression language and the first alternative (proposal: CCL, then FEEL) | P114-04 |
| Premises across objects and triples, and how a quantifier is written | P114-04 |
| How Cozy on Scala 2.12 generates a UniversalId, which goldenport-core defines on Scala 3 | P114-04, Phase 99 |
| How a table row gets its name in CML | P114-04 |
| How a Conclusion holds the reason, and how the position of a condition is named | P114-04 |
| How one checked CCL library serves Cozy on Scala 2.12 and CNCF on Scala 3 | P114-04, Phase 99 |
| How a Component declares the Entities and attributes that become Ideas. If this is written in CML, Cozy needs a separate item | CNCF P114-11 |
