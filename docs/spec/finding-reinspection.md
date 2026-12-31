# Bounded CML reinspection

`cozy.lint.CozyFindingReinspection.inspectEntityString(path, sourceRevision,
inspectionRevision, Selection(sourceIdentity, entity, attribute))` evaluates the
existing `cml.domain.string-attribute` rule on one explicit CML file and one
exact entity attribute. `sourceIdentity`, entity and attribute identify the
subject; path, line, severity and message are diagnostic metadata. Revisions
are explicit caller-supplied references. The caller must bind those references
to its actual source and inspection records; the API does not prove the binding.

`evaluation` is `completed` only when the selected attribute resolves uniquely
in the normalized model and the ordinary parser and rule evaluation complete; a completed evaluation
may have no findings. A missing or ambiguous subject is `unsupported`, a read,
parse or evaluation error is `failed`. Each result has
`dispositionMapping = unsupported`: Phase 77 has no entity-attribute target.
A caller must not insert this result into CNCF completed target coverage or
promote the member to an enclosing component. The normalized model does not
establish that duplicate source declarations were preserved or uniquely bound;
source-level duplicate/ownership validation remains a host obligation. In particular, a disappeared
finding cannot establish resolution through this API alone. Other CML rules,
CAR checks and Scala checks are not evaluated by this API.

`attributeDeclarations(source, outputRoot, sourceRevision, generationRevision)`
reads persisted CML and checks that the actual generated
`<package>.finding.<Component>FindingDispositions` file exactly equals the
current projection produced by the existing generator. It returns the CML owner,
heading and properties with the emitted artifact path and symbol. A missing or
changed artifact fails attribution. An empty declaration set returns no
attributions. The caller supplies and binds the source and generation revisions
and independently validates generation provenance. This check is not provenance
validation, an inspection, or attribution of arbitrary generated diagnostics.

The host composes supported observations with CNCF's actual provider only when
it has an exact shared rule/finding/target identity and completed rule-target
coverage. Unavailable, unsupported and failed scopes remain separately visible;
they are never added to CNCF's completed set. CNCF owns interpretation and the
handwritten/generated Scala provider. This boundary neither runs that provider
nor implements Fix, Accept, Defer or Configure. Executable specifications:
`cozy.lint.CozyFindingReinspectionSpec` and
`cozy.modeler.CmlFindingDispositionSpec`.

`inspectPortableEntityString` is a separate, bounded candidate API for the
same existing rule. It resolves a single explicitly authored component, one
raw entity declaration and one direct attribute table row against the typed
component projection. Supported identifiers use ordinary ASCII entity and
field names. On that exact scope it returns a V1 key with rule
`cml.domain.string-attribute`, occurrence `raw-string`, the component scope and
`entity-attribute:<entity>#<attribute>`. A completed observation contains that
key even when the finding disappears after a type change; diagnostic path and
line are not key fields. Ambiguous or unsupported input yields no key and must
not contribute completed coverage. Read or parsing failures are failed, not
fixed. Source and inspection revision values still require host binding.

The disposition declaration admission uses the same resolver, and accepts this
entity-attribute category only for that exact rule and occurrence. Existing
component, service and operation targets retain their existing behavior. The
portable observation and authored declarations are inputs to CNCF V1; this API
does not interpret them or apply configuration. Use the separate attribution
API below to identify the selected generated case-class parameter. The host
owns the CNCF interpretation cycle and any Scala provider checks.

`attributeEntityParameter(source, outputRoot, sourceRevision,
generationRevision, entity, attribute)` supports the bounded ordinary
`modeler-scala-value` CNCF-target projection. It uses the same direct CML and
typed component/member resolver, the producer's plain entity transformer and
its case-class parameter sequence, then reproduces the ordinary generated
realm and compares the one selected Scala file byte-for-byte with the file on
disk. It reports the exact generated owner, member, `CaseClassParameter` mode
and artifact path separately from the CML V1 key. A missing, modified or
ambiguous file/parameter is rejected. Inheritance, renamed fields, unsupported
identifiers and other generation modes are not claimed. This is a bounded
source-to-output attribution, not proof of revision binding or provenance; the
host must validate those separately. It does not execute CNCF's Scala provider
or claim a completed Scala rule/target inspection.

`inspectPortableEntityStringWithPolicy` accepts an explicit effective boolean
policy for this one rule and selected subject. Enabled executes the ordinary
inspection. The explicit `allowRawString` allowance keeps the underlying raw
finding in `rawFindings` but removes the prohibition from the effective finding
set after the actual rule completed. Disabled skips the rule and returns
unsupported coverage and no key; it cannot establish that a finding was fixed
or that the rule completed. A Configure disposition does
not automatically change this policy. The host retains the selected policy and
CNCF remains responsible for disposition interpretation.
