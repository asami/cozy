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

## Decided

- A Rule is a Function and Metadata.
- A Function takes Facts and returns a result. Its body is an expression, a
  table or an external implementation.
- Metadata says how the result is used: the kind, target, applicability
  condition, validity period, explanation, grounds and message. The accepted form
  also has a priority; CNCF proposes to remove it.
- The kinds are Constraint, Guideline, Calculation and Derivation. DecisionTable
  is a form of a Function body, not a kind. Production is not a rule kind.
- A body can be written as an expression in CML and should be projectable to
  Scala. A table can have its default rows in CML.
- Expression languages are selectable. The default is not decided.
- A missing or conflicting attribute gives unknown, kept apart from not matched.
- A Constraint or Guideline that is false gives its reason. Functions of the other
  kinds give a reason too.
- Compatibility is not considered, because rules are not in operation yet.

## Proposed CML form

FUNCTION and RULE are separate sections. A RULE refers to a Function by name, or
holds a body that only it uses.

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

# RULE

## PublishedAfterSource

- KIND :: constraint
- PREMISE :: book : Book
- PREMISE :: source : Book
- PREMISE :: (book, basedOn, source)
- MESSAGE :: The publication year is earlier than that of the source book.
- FUNCTION :: publishedAfterSource(book, source)
```

Giving both a reference and a body, or neither, is an error. The section names
and properties are proposals until P114-04 is accepted.

## Work for Cozy

1. **Parse** FUNCTION and RULE into the CML semantic model, keeping source
   locations.
2. **Check** names, types, multiplicity, the result type for each kind, table
   columns, and references to a Function.
3. **Generate** Scala that builds the CNCF RuleSet, with each expression as
   compiled code. No second form for execution is generated.
4. **Report** an unsupported construct during generation, with its CML position.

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
| Section names, premises across objects and triples, and inline bodies | P114-04 |
| How a Conclusion holds the reason, and how the position of a condition is named | P114-04 |
| How one checked CCL library serves Cozy on Scala 2.12 and CNCF on Scala 3 | P114-04, Phase 99 |
| How a Component declares the Entities and attributes that become Ideas. If this is written in CML, Cozy needs a separate item | CNCF P114-11 |
