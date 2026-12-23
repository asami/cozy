# docs/phase

## SalesOrder CQRS generation and CNCF handoff — closed — 2026-12-23

[Phase 98](phase-98.md) / [checklist](phase-98-checklist.md) qualifies the shared SalesOrder reference for CNCF Phase 126 and Toolchain Runner Phase 2 through a named Aggregate command, two semantic Views and typed Display. [Producer design](../journal/2026/12/2026-12-22-phase-98-sales-order-producer-design.md) guides seven Steps across four milestones. The accepted fixed SNAPSHOT and its consumer instructions are in the [SalesOrder handoff](../spec/sales-order-cqrs-handoff.md). Cozy and CNCF own formal released-pair qualification as follow-up work.

## Textus component initialization — planned — 2026-12-14

[Phase 97](phase-97.md) / [checklist](phase-97-checklist.md) extends `cozy init component` with CML and development document inputs. Only `--ai` installs project-local AI assets. Takumi consumes the generated project in Toolchain Runner Phase 1.

## CML generation for AI response contracts — planned — 2026-12-05

[Phase 95](phase-95.md) / [checklist](phase-95-checklist.md) delivers the generator consumed by sm-workflow Phase 31 after the March 10 demo. Its execution slot is open.

## Logic tree overview and node details — planned — 2026-11-25

[Phase 96](phase-96.md) / [checklist](phase-96-checklist.md), DEV-044: ロジックツリーの初期画面で親子関係を木として示し、論点を選ぶと詳細カードを開く。実装は未着手。

## Shared bibliography and PDF references — planned — 2026-11-20

[Phase 94](phase-94.md) / [checklist](phase-94-checklist.md) plans shared bibliography definitions across Document Projects and numbered, document-local references in Japanese and English article PDFs. It retains SmartDox's existing `bib:[key]` syntax. Implementation is unstarted and all checklist items are OPEN.

## LexiDox Phase 92/93 alignment — planned — 2026-11-18

The [joint delivery plan](../notes/lexidox-phase92-93-integration.md) binds both Phase checklists to canonical LX-J01–LX-J08: one producer grammar/metadata lineage, identity resolution before display selection, independent concept/knowledge-form/display roles and shared source fixtures. Phase 92 supplies the semantic baseline; its checklist evidence is complete, with document-repair review and native local closure pending at this record. Release status follows the retained sm-workflow result. Phase 93 has four accepted Steps and actual integrated evidence; documentation-repair re-review and native release closure remain pending. Existing priorities are unchanged.

## Glossary labels and term/pattern presentation — in progress — 2026-11-21

[Phase 93](phase-93.md) / [checklist](phase-93-checklist.md), DEV-043: glossary-owned labels and original-language pattern names flow into HTML and LaTeX/PDF color and typography. Three profiles select original-language, established-Japanese-translation or Japanese preference. PDF selects at generation time; HTML selects its initial default at generation time and allows reader switching. Include supported versioned Core-side term identity/presentation intent and its Document/renderer handoff, including bold/color pattern styling; retain current Core compatibility. Explicitly include required LexiDox grammar/schema, parser/validation, examples and serialization/metadata delivery, with compatibility and source-to-output acceptance. Confirm glossary/SmartDox ownership and accepted producer delivery before integration. All four Steps are accepted; actual bilingual output and full validation are recorded in the [evidence journal](../journal/2026/11/2026-11-21-phase-93-native-renderer-acceptance.md). Documentation-repair re-review and native release closure remain pending. The DDD guide adopts the feature after Phase completion and usable delivery. Existing Phase priorities remain unchanged.

## LexiDox typed sections and Knowledge Space — planned — 2026-11-16

[Phase 92](phase-92.md) / [checklist](phase-92-checklist.md), DEV-041: 型付き標準節と自由節、Knowledge Space/Context、Term/Concept識別をSmartDoxの正規出力からCozyのBoK連携へ渡します。[当初案](lexidox-typed-schema-proposal.md)を計画入力として保持します。P92-01〜04は受入済みで、統合検証とPhase通常検証は成功しました。文書修復のレビューとnative local closureはこの記録時点で未了です。番号の割当は既存Phaseの優先順位を変更しません。

## Document and section structure patterns — 2026-11-15

[Phase 91](phase-91.md) / [checklist](phase-91-checklist.md): 文書構造5型と節構造9型をCoreの後継版へ結び付けます。全6 Stepは受入・コミット済み、Phase validation 289のcompile/testは成功しました。独立Phaseレビューでの修復と後続の完了状態は[Phase記録](phase-91.md)およびPhaseのnative記録を参照してください。

## Internal document packages — in progress — 2026-11-19

[Phase 90](phase-90.md) / [checklist](phase-90-checklist.md): 案件内source/で原稿を管理し、同期対象外のWorkRootで生成して完成物のみを配置します。4 Stepはローカルコミット済みで、受入実績は[記録](../journal/2026/11/2026-11-19-phase90-native-acceptance.md)を参照してください。記録修復後の再レビューとnative最終閉鎖は未了です。既存Phaseの優先順位は変更しません。

2026-11-15追記: Git管理でも中間物・ログ・キャッシュを対象外とし、原稿・設定・必要な画像の追跡と完成物の管理方針を保持する要件を追加しました。

## Strict Scala 3 consumer delivery — planned — 2026-11-09

[Phase 89: delivery](phase-89.md) / [checklist](phase-89-checklist.md), DEV-042, records
COZY-01–COZY-05, all OPEN. Qualify existing SimpleModeler strictEquality output,
Cozy-owned emitters and normal generated compilation; adopt accepted Core safe
collection APIs afterward. This bounded plan changes no numbered Phase priority
or existing acceptance and starts no implementation.

2026-11-16追記: consumerは旧6.12から移ったsm-workflow 8.1です。確認済みの受渡し表を参照し、未確認のproducer-local契約と受入改訂は消費前に特定します。

## Document body figures and tables — closed — 2026-10-25

[Phase 87](phase-87.md) / [checklist](phase-87-checklist.md) is CLOSED under local release binding `cozy-p87-release-20261025@1`, effective
after the distinct native release commit/closure receipt are verified.
P87-01 source authoring and P87-02 admission/materialization are accepted after
focused specifications, protected Step review and independent repair closure.
P87-03 native CLI/local-build integration is accepted after 51/51 specifications
and protected review PASS. P87-04 native article/PDF continuity is accepted
after 44/44 specifications, actual paired PDF inspection and Step review PASS.
P87-05 integrated acceptance is accepted after 47/47 specifications and Step
review PASS. The sole comprehensive Phase review passed; final ordinary FULL
passed 3,972 tests with zero failures (23 existing cancellations). The final
local closure binds all 24 criteria and the canonical follow-up journals. It adds claim-linked figure/table body blocks, localized explanatory
content, native confirmation/reader HTML and continuity into the existing
SmartDox article/PDF routes. The
[specification](../spec/document-project-explanatory-figures-and-tables.md)
keeps Core meaning separate from presentation and preserves existing v1,
asset-free v2 behavior and all other Phase priorities.

## Application Function generation — planned — 2026-10-25

[Phase 88](phase-88.md) / [checklist](phase-88-checklist.md) retains the incoming Application Function Subcomponent
Generation plan, including local/AWS/Google adapters and the AuthHandle-aware
Function security boundary. It was renumbered from the incoming planned Phase
87 to preserve the closed figure/table Phase 87. Scope and priorities are
unchanged; no implementation or acceptance is claimed.

## POWERTYPE persistence-code follow-up — 2026-10-19

[Implementation plan](powertype-persistence-code-plan.md): Workbench Phase 1
STEP-2 driven Core/Cozy/SimpleModeler dependency work for explicit fixed numeric
codes. Connected implementation accepted under the Workbench STEP-2 local
acceptance binding. Closed Phase
78 and CNCF Phase 100/115 remain closed.

## Phase 78 — 2026-10-18

[Phase 78](phase-78.md) is CLOSED; its [checklist](phase-78-checklist.md) is complete.
Both delivery Steps, declared structured datatype generation, current CNCF
generated consumer compilation and separate-JVM restart/readback are accepted.
The sole comprehensive review with focused repair closure and final Cozy FULL
validation passed. HYG-P78-001 remains separately recorded; no successor is started.

## Phase 76 — 2026-10-13

[Phase 76](phase-76.md) is CLOSED with all 24 criteria accepted. All six Step commits
are retained; full producer validation and recovery full review passed. The generated
CNCF consumer handoff is accepted. Other Phase priorities remain unchanged.


Purpose: engineering work management.

Phase status index (individual Phase/checklist files are authoritative):

- PLANNED UI producer sequence, split applied 2026-10-08:
  [Phase 50](phase-50.md) owns candidate preview and actual compact main flow
  (6.5h expected, gpt-6.1-sol/high), with its [main-route checklist](phase-50-checklist.md).
- PLANNED successor: [Phase 50.1](phase-50.1.md) owns remaining branches,
  responsive/IR decisions, all 59 original outcomes and exact target-ready
  acceptance (6.5h expected, gpt-6.1-sol/high), with its [complete checklist](phase-50.1-checklist.md).
  Final-only / sbt-full-suite defers only repository-full tests from 50 to
  final owner 50.1; both keep focused/review/Step/release obligations.
- Unchanged planned successor: [Phase 51](phase-51.md), Flutter Target
  Projection, starts from the accepted target-ready authority of 50.1.

- CLOSED: [Phase 65](phase-65.md), CBD Support Dart Model and API Code Generation. All nine outcomes/eight original boxes/four groups are closed; four native Steps, sole full Phase review PASS and repository-full tests PASS bind P65-RELEASE-CLOSURE-001 r1. The [checklist](phase-65-checklist.md) retains live007, historical limits and the exact separate Hygiene journal.
- [Phase 82](phase-82.md) / [checklist](phase-82-checklist.md) — PLANNED CAR
  distribution verification and optional signatures. Renumbered from the local
  Phase 76 plan on 2026-10-13; GitHub Phase 76 keeps Logical UI ABI production.

- [Phase 81](phase-81.md) / [checklist](phase-81-checklist.md) — PLANNED CML-derived
  review scope metadata, driven by sm-workflow Phase 6 with CNCF 106 and
  cbd-support 15. Deliver the bounded Step -> integrated review -> repair/Final
  handoff using existing metadata paths; no active media/site Phase is resumed
  or expanded. GitHub Phase 80 retains its separate site-tag-navigation allocation.

- Historical closed phase: `phase-46.md`: Content Core Story Flow and
  per-unit Explanation Structure are frozen as one typed logical-presentation
  authority. The accepted handoff preserves the closed Phase 36/37/41/45.*
  history.
- Historical closed local phase: `phase-46.1.md`: it consumed the Phase 46
  handoff for Cozy-local slides, video, integrated confirmation HTML, receipts,
  semantic coverage, review, validation, and release closure. Under
  `P461-DEC-ROOT-001`, Article 8 driver promotion, acceptance, and confirmation
  remain separately created work and are excluded from this closed Phase. No
  successor Phase is selected or started by this closure.
- Historical closed phase: `phase-34.md`: BoK Metadata Input Admission
  Hardening. CFB3 fixture correction, focused review, and candidate final full
  Cozy test receipt `22693-20260824T094231Z` (`test`, 1,376 succeeded, 0
  failed, 8 canceled, 100 suites, 0 aborted, SBT/wrapper 0, lock released)
  close Phase 34. No SmartDox/Textus consumer execution or acceptance is
  claimed.
- No Phase 35 successor work is started. Its superseded planning records remain
  only as unexecuted history. SmartDox Phase 8 `LITERAL8-03` remains separate
  for generated-site and Textus BoK consumer acceptance.
- Historical closed phase: `phase-33.md`: Declared Cozy Runtime Selection for
  CAR Publication. It established CAR-owned `project.yaml build.cozyVersion`
  as the publication runtime authority, without a temporary `.cozy` override.
- Historical closed phase: `phase-29.md`: Project-Owned Site BoK Metadata
  Finalization. It introduced `cozy bok finalize-metadata` without site build,
  SmartDox, Antora, Arcadia, media, publication, or deployment action; runtime
  generated-site acceptance remains separately owned by SmartDox Phase 8
  `LITERAL8-03`; its transferred Cozy correction was resolved in the closed
  Phase 34 final validation.
- Earlier closed phase: `phase-31.md`: Video Encoding Policy Profiles.
  VP31-01 through VP31-03 are complete. Lightweight 1280x720, 18 fps, CRF 32
  is the encoding baseline.
- Earlier closed phase: `phase-32.md`: CML Source-Result Canonical Naming.
  It owns only the canonical `Resolved.projectRelativePath` migration and its
  explicit retired-name boundary.
- Planned phase: `phase-47.md`: CML Composite StateMachine and Workflow
  Modeling. It extends the existing StateMachine model with Composite
  StateMachine semantics and treats Workflow as a specialization/profile that
  reuses composite semantics as far as possible. Its planned child phases
  retain the linked action/transaction and compilation/testability contracts;
  it is coordinated with CNCF Phases 64 through 64.2.
- Closed CML source/lowering and ABI producer chain: [Phase 62](phase-62.md),
  [Phase 62.1](phase-62.1.md), and [Phase 62.2](phase-62.2.md) respectively
  fix first-class `WORKFLOW` lowering, the generic StateMachine API/SPI and
  `Completed | Suspended | Failed` ABI, and deterministic ABI/bootstrap
  generation. [Phase 62.3](phase-62.3.md) is closed after proving the
  Skill-driven fixture, handing frozen producer evidence to CNCF `sm-workflow`,
  and running the serial sequence's one aggregate full SBT validation. Required
  SPI -> Provider -> ActionExecution replaces historical InvocationBinding
  wording. UI Workflow, Flutter and Workflow Connection remain future work.
- Closed generation-integration sequence: [Phase 63](phase-63.md) owns the
  multi-source provenance contract and Cozy aggregation validation; its closed
  successor [Phase 63.1](phase-63.1.md) consumed that authority for the
  sbt-cozy bridge and `simplemodeling-model` driver receipt. Each child
  completed its own full SBT validation. Neither weakens provenance nor closes
  the independent CNCF Phase 74.1.
- `sm-workflow` runtime-control sequence: [Phase 66](phase-66.md) is
  COMPLETE at Cozy delivery of Retry / Timeout declarations, deterministic
  generated ABI and the CNCF handoff. CNCF owns connection and its remaining
  validation; historical S66.3 metadata receiver/fixture evidence is preserved.
  [Phase 67](phase-67.md) is COMPLETE at Cozy producer delivery of Deadline,
  Timer/Wait, Cancellation and durable suspension/resumption metadata, with
  its [CNCF82 handoff](phase-67-cncf-handoff.md) accepted through S67.1-S67.3.
  The sole comprehensive review passed; final Cozy validation/local release
  evidence is recorded in the [checklist](phase-67-checklist.md). CNCF Phase 82 separately
  owns receiver integration and scheduling/lifecycle runtime behavior.
  [Phase 68](phase-68.md) is COMPLETE for failure/execution-safety; all three Steps and
  its [CNCF83 handoff](phase-68-cncf-handoff.md) are accepted. The sole full Phase
  review and final Cozy validation passed; the containing local release completes
  closure as recorded in the [checklist](phase-68-checklist.md). CNCF83 owns runtime enforcement.
  [Phase 69](phase-69.md) is COMPLETE for semantic iteration: all three Steps
  and the [CNCF84 handoff](phase-69-cncf-handoff.md) are accepted. The sole full
  Phase review and final Cozy full suite passed; the containing local release
  closes its [checklist](phase-69-checklist.md). CNCF84 owns receiver/runtime work.
  Cozy owns source semantics and generated ABI; CNCF owns runtime execution.
- Deferred producer follow-up: [Phase 70](phase-70.md) specifies a future
  generalized Composite StateMachine semantic artifact with typed rules,
  actions, provenance, deterministic encoding, and producer diagnostics. It
  starts only from a concrete post-`sm-workflow` consumer requirement and
  hands the accepted producer artifact to CNCF Phase 89 for admission,
  discovery, compatibility diagnostics, and runtime projection.
  [Phase 70.1](phase-70.1.md) is superseded before implementation. The released
  Cozy Phase 62.3 fixture remains the producer handoff for CNCF Phase 77 and
  `sm-workflow` Phase 1. Existing CNCF-driven Cozy StateMachine changes remain
  a separate later bounded task.
- Closed CAM producer ABI: [Phase 73](phase-73.md) turned the existing
  Candidate-Admission Model design direction into a bounded CML
  StateMachine/Workflow producer contract for a candidate-producing semantic
  Action, typed candidate/result/rationale/evidence, deterministic admission, provenance,
  diagnostics, and compatibility. It consumes the user-selected CNCF Phase 77
  design authority and provides the missing Cozy producer handoff that enables
  its `sm-workflow` development.
  CAM-73-01 through CAM-73-04 and the CB-73-01/02 repairs are complete; Cozy
  closed this producer boundary on 2026-09-23. CNCF Phase 77.1 CWF-77-04C
  subsequently accepted the named ABI fixture, schema, provenance, and
  compatibility in commit `3006494cdd279c44c37831387184554f7a202f23`.
  Later compatible-release consumption remains `DP-73-01`. This additive
  producer boundary does not change the closed Phase 62.3 fixture or claim
  CNCF runtime, provider, or application completion.
- Closed provisional local phase: [Phase 74](phase-74.md) defines the minimum
  Abstract/Logical UI runtime List/Detail contract and fixture-led acceptance
  while preserving Phase 43/50 semantic authority. It records Cozy local
  provisional evidence only: CNCF Phase 96 may consume the contract before a
  separate future Android mock integration acceptance; no protocol, client, or
  Android-completion claim is made here. Step 74.1 is accepted, and the one full
  Phase review plus cycle-1 focused closure review have no remaining blocker;
  final repository validation passed 2,053 tests in 161 suites (0 failed,
  8 canceled), and the distinct local release closes its provisional acceptance.
- Local media repair sequence, split applied 2026-09-29; serial order:

  - [Phase 71](phase-71.md): CLOSED for real Core-rooted video bootstrap,
    operation/producer contract and digest-purpose inventory; 7h expected,
    Sol high.
  - [Phase 71.1](phase-71.1.md): document/media and inventoried adjacent
    application hash removal, timestamps and explicit adoption; CLOSED.
    Current user-defined completion criteria are satisfied: warning-free clean
    main/test compile at 20:28:10 JST and all 16 Storyboard review tests passed
    at 20:30:25 JST. The [normal closure record](../journal/2026/10/2026-10-01-phase-71.1-normal-closure.md)
    preserves original criteria and their explicit consolidation. Existing
    work was committed locally as `a4687b7`; no push is claimed.
  - [Phase 71.2](phase-71.2.md): remaining video hashes, dialogue continuity
    and pronunciation propagation/actual synthesis; CLOSED by its distinct
    local release, with 331/170/165 successful focused-test results and actual
    native driver evidence. See the [normal closure record](../journal/2026/10/2026-10-03-phase-71.2-normal-closure.md).
  - [Phase 71.3](phase-71.3.md): complete local site/PDF currentness and
    purpose-bound publication-integrity adapters; 6h, Terra high.
  - [Phase 71.4](phase-71.4.md): video-ending/narration implementation and
    corresponding Executable Specifications, with the existing JA representative
    actually generated and audibly played through EOF first; CLOSED on 2026-10-08 by its distinct release. Already implemented
    hash removals remain, but further removal is not a completion condition.
  - [Phase 71.5](phase-71.5.md): remaining management-hash and artifact-protection
    removal; CLOSED on 2026-10-10 by the distinct release carrying
    `P715-RELEASE-20261010@1`. All six Steps, the sole full Phase review PASS and
    the post-removal JA34 generation/assembly/hearing/end-card/EOF are accepted.
    Four-root repository-full SBT and broader integration remain deferred-not-run
    to 71.7; retained warnings and unverified historical records are not rewritten.
  - [Phase 71.6](phase-71.6.md): per-tool host/Docker selection, local encoders
    and mixed rendering/encoding; CLOSED projection on 2026-10-11 under distinct
    release binding `P716-RELEASE-20261011@1`, effective only on parent verification
    of its native release commit. All three Steps and representative software/
    hardware media/current hearing are accepted; 233 focused specifications in
    nine suites pass with no warnings and serial lock release. Sole full Phase
    review PASS is accepted at ledger revision 8; three nonblocking maintenance
    Hygiene records remain separate. Remaining combinations, benchmark and
    repository-full SBT remain deferred-not-run to 71.7.
  - [Phase 71.7](phase-71.7.md): remaining media/site/packaging and locale/player
    coverage, native encoder comparison and one aggregate full SBT
    suite; PLANNED, after 71.6.

  The [2026-10-08 execution plan](phase-71.md#current-series-execution-plan--2026-10-08)
  retains the historical Phase 75 priority and accepted S07 pause. Phase 75
  closed with `218ea19`; 75.1 closed with `e1e1db5`. The user explicitly resumed
  the same 71.4 Goal; representative JA generation, final build and audible EOF
  are accepted, with F04 committed as `d0b646a`. Its distinct Phase release
  closes 71.4. Phase 71.5 subsequently closes under `P715-RELEASE-20261010@1`;
  Phase 71.6 has its final closed projection under `P716-RELEASE-20261011@1`,
  effective only on verification of the distinct native release commit;
  remaining planning is 71.7, which is planned and unstarted. Do not repeat accepted preservation work
  or use the old S08 manifest to expand 71.4 again.
  71.4 first delivers the working real video route; 71.5 keeps it working while
  removing protection; 71.6 runs software and hardware mixed routes before
  expanding branches. 71.7 consumes these results and completes remaining
  coverage, its fixed comparison matrix and the aggregate suite. Existing Step/Phase reviews and commits remain;
  no helper-level review gates or new subphases are added.
  This document does not stop a live command, change a Goal or close a Phase.
  Phase 75 keeps its own validation/release and is not an aggregate-chain member.

  Under the [2026-10-05 completion decision](../journal/2026/10/2026-10-05-phase-71-completion-boundaries.md),
  unfinished removal moves to 71.5; integration and full validation moved to 71.7.
  The 2026-10-08 revision restores representative main-route execution to
  71.4–71.6; only remaining breadth and full validation stay in 71.7.
  Current declarations name 71.7 across the chain. Earlier committed handoffs
  naming 71.4 remain historical; no result is rewritten or unrun test called
  passed. The closed 71–71.3 results and all review/repair history remain.
  71.4–71.6 require their actual representative routes, normal review and
  commits; remaining native breadth and full SBT stay deferred. Reuse relevant accepted results without new hash,
  comparison-copy or unchanged-input proofs. Do not reopen predecessors for
  later integration defects; fix those within 71.7's finite selected scenarios.
  Earlier main-route failures are fixed in their owning Phase before closure.
  Ordinary format/path/domain validity and standard codec behavior remain;
  [removal](../design/artifact-protection-removal.md) introduces no replacement
  protection. Existing Specs for retained behavior stay; only obsolete
  protection expectations are removed or amended.
  The unchanged former numeric successor is [Phase 72](phase-72.md), CML
  Failure Model; the split did not start or renumber it. Updated 2026-10-03:
  Phase 72 is COMPLETE, with SOURCE and ABI accepted at
  `6c15b65cd83181fdf61aa8674c9a847f79751805` and
  `1d9c80775e74f7d0ba0dd60f1cf4730ef84c3843`. Its
  [CNCF91/sm-workflow HANDOFF](phase-72-cncf-handoff.md) is authored with
  static validation accepted and independent Step review PASS; its manual
  HANDOFF commit `783a48552de5fa6a4b34a8dfe9c1184f005de62f` is accepted,
  and the sole Phase-wide review and final full validation passed. The containing
  local release closes the [checklist](phase-72-checklist.md).
  Receiver/runtime integration and workflow/AI wiring remain
  recipient-owned prerequisites.
- [Phase 75](phase-75.md): Historical Artifact Preservation and Canonical
  Media Deployment; CLOSED in its current checklist, COZY-75-10/09. The 2026-10-06 split retains
  completed recovery/decision history and the original identity. Expected 6.5h,
  gpt-6.1-sol/high; each-phase full SBT validation, independent review and release.
  Canonical data store: `maven-repository/media/<ja|en>/<category>/<article>/`;
  payloads are not committed/pushed to GitHub. Closed UI Phase 74 is unchanged.
- [Phase 75.1](phase-75.1.md): Public Document Contract and Site Recovery;
  CLOSED on 2026-10-08 with local release `e1e1db5`. The required integrated
  full validation, independent review and closure are complete in its current
  checklist. Historical delivery plan and execution-stop context follow.
  The 2026-10-07 user priority was the current simplemodeling.org
  build through its normal entry: restore what `runweb-production.sh` could
  previously do, then deliver video/article-PDF/summary-slide-PDF management
  and working article-card links. Both are required. Drive that actual site
  first; retain its necessary repairs from SDX-75-01–04 and COZY-75-04–09.
  Additional generic coverage, operations tooling beyond that requirement,
  and optional improvements are explicitly
  [deferred](phase-75.1-deferred.md). At that planning point, required integrated
  full validation, independent review and closing remained; the accepted
  `e1e1db5` closure supersedes that pending status. The earlier 7.5h estimate is historical,
  not a remaining-time forecast. Later numeric Phase identities stay unchanged.
  Execution batches are A: previous normal-site behavior, B: artifact management
  through actual cards, C: integrated validation/closing. Necessary P751-02/03
  connections are built together. The earlier development Goal capacity stop
  and planning-only update remain historical; neither is a current stop
  prerequisite. This status correction starts no successor Goal.
  See the [split proposal](../notes/phase-75-split-proposal.md) and retained
  [2026-10-05 priority decision](../journal/2026/10/2026-10-05-phase-75-artifact-deployment-priority.md).
- CBD Support semantic-metadata sequence: `phase-54.md` establishes
  capability inventory, stable identity, explicit absence, and versioned
  publication. `phase-54.md` and `phase-54.1.md` are CLOSED;
  [Phase 54.2](phase-54.2.md) Classification is CLOSED with all three Steps
  CLOSED (`3cc21f3`, `1294676`, `036a553`). S54.2.3 fixtures/[handoff](../design/cml-classification-metadata-handoff.md)
  passed 102 focused tests and independent lightweight review. The sole full
  Phase review and accepted M0 cycle 1 have no remaining blockers. Ordinary
  full validation passed 2730 tests / 189 suites; this distinct parent manual
  local release binds the final canonical closure. [Phase 54.3](phase-54.3.md) Workflow and StateMachine is CLOSED with
  all three Steps (`feb4ba8`, `4a57f37`, `2ef722d`), 141 focused tests, sole
  full Phase review PASS and 2769 successful full tests / 192 suites
  (9 pre-existing canceled cases). Its distinct parent manual local
  release binds P543-CLOSURE-001 revision 1 and the
  [dynamic handoff](../design/cml-dynamic-metadata-handoff.md). [Phase 54.4](phase-54.4.md) Use Case and Actor is CLOSED with all three
  Steps (`fcfa285`, `2ea6137`, `8d204fd`), 181 focused tests, sole full Phase
  review PASS and 2802 successful full tests / 195 suites (9 pre-existing
  canceled cases). Its distinct parent manual local release binds
  P544-CLOSURE-001 revision 1 and the
  [Use Case handoff](../design/cml-use-case-metadata-handoff.md).
  [Phase 54.5](phase-54.5.md) Terminology/BoK is CLOSED with all three Steps
  (`81cd3bb`, `3501758`, `09d9ca8`), 214 focused tests, sole full Phase review
  PASS and 2835 successful full tests / 198 suites (9 pre-existing canceled
  cases). Its distinct parent manual local release binds `P545-CLOSURE-001@1`
  and the [Terminology handoff](../design/cml-terminology-metadata-handoff.md).
  [Phase 54.6](phase-54.6.md) Event Storming traversal is CLOSED with all three
  native Steps (`1d928b3`, `661e11b`, `2360d78`), 247 focused tests in 19 suites,
  sole independent full Phase review PASS and 2868 successful full tests in 201
  suites (9 pre-existing optional/deferred canceled cases). Its distinct parent
  manual local release binds `P546-CLOSURE-001@1`; its native commit and closure
  receipt are verified after committing these final records. The
  [Causal handoff](../design/cml-causal-metadata-handoff.md) is frozen.
  [Phase 54.7](phase-54.7.md) is CLOSED in the final release content: all three
  native Steps are CLOSED; the sole independent full Phase review is PASS.
  Ordinary full validation passed 2895 tests in 204 suites, zero failures/aborted
  suites and nine existing optional/deferred cancellations. Cozy owns the completed
  producer contract, fixtures and [publication handoff](../design/cml-semantic-publication-handoff.md).
  The distinct final release contains canonical closure and binds `P547-CLOSURE-001@1`;
  its native release OID, committed-tree receipt and final requirement audit are
  verified after committing and retained in parent workflow evidence.
  The sequence is a Cozy
  Following children remain PLANNED and unstarted: `phase-54.6.md` Event
  Storming traversal and `phase-54.7.md` consumer fixtures. The sequence is a Cozy
  semantic supplier for Textus CBD Support and does not implement its UI or
  publish SimpleModeling.org.
- Closed Document Project scaffold phase: `phase-48.md` adds the
  strict, authoring-incomplete presentation-semantics sibling for the selected
  public profiles while preserving the closed Phase 46/46.1 contracts.
  `phase-49.md` is the retained Work Product/state/public-operation-grammar
  child, followed by `phase-49.1.md` for read-only workflow surfaces,
  `phase-49.2.md` for public confirmation routing, and `phase-49.3.md` for
  stale propagation plus Article-9-shaped local acceptance. The approved
  `phase-56.md` sequence has completed typed native provider execution,
  `phase-56.1.md` atomic evidence closure, and `phase-56.2.md` closed
  executable state plus structural-by-default verification. Phase 57 is closed
  for selection-only public-export admission; `phase-57.1.md` is closed for
  the versioned manifest/receipt, five currentness authorities, and project-free
  bundle verification under its single-operator export conditions.
  `phase-57.2.md` is closed for the typed SimpleModeling.org target, original
  site-aware registration, stale/partial rejection and snapshot revalidation.
  `phase-57.3.md` is closed for native task-private publication preparation,
  its client-only skill and executable failure proof. This greenfield sequence
  does not preserve the
  legacy article-media workflow.
- Closed recursive Content Core phase: `phase-58.md` proves one recursive,
  locale-independent `content/core.yaml` and projects the real Article 9 logic
  into a visual tree HTML and one-page-per-Step slide HTML. It does not reopen
  completed Phase 46/46.1 history or migrate every Document Project; its
  nonblocking `HYG-P58-001` remains separately tracked.
- Closed Document/Summary authoring phase: `phase-58.1.md` defines
  media-independent Document Description and Summary Description DSLs over
  Phase 58, using `content/<locale>/document.yaml` and `summary.yaml` for the
  real Article 9 vertical slice. It separates prose and concise semantic
  content from HTML chrome and physical presentation, preserves distinct local
  Structure and child-Step Flow, and leaves publication and site integration
  outside its closed boundary.
- Phase 58.2 is complete after formal normal acceptance of the resumed Article
  9 confirmation boundary. The retained focused evidence and browser checks
  remain historical provenance; the independent full review identified and the
  bounded receipt-authority repair closed one export-currentness regression,
  followed by latest-tree full validation and this distinct local release
  commit. The instruction
  `レスポンシブは考慮しなくていよい。サンプルを完全に再現して。`
  prioritizes complete sample/Desktop layout and functionality; no responsive
  redesign or mobile/full-responsive parity claim is authorized here without
  observation. V1 behavior and typed authority boundaries remain intact;
  publication and site integration remain outside its boundary.
- Planned successor: `phase-59.md` connects the closed v2
  `content/<locale>/summary.yaml` authority to the already accepted Phase 40
  summary-slide PDF route through an explicit, strict Visual Page projection.
  It reuses the existing renderer, PDF verification, receipt, and currentness
  path; it does not begin site integration or redesign a renderer.
- Closed split sequence: [Phase 60](phase-60.md) delivered Document
  Confirmation Views and Article HTML Build Targets through P600-01 to P600-05.
  [Phase 60.1](phase-60.1.md) delivered the goal-driven Codex DSL
  dependency-resolution and generation workflow through P600-06 to P600-08.
  The shared source remains the Document Description, actual `index.dox`
  rendering remains delegated to SmartDox, and local targets retain ordinary
  make-level timestamps without hash-based artifact management. The serial
  `final-only` sequence's repository-full SBT validation is bound by Phase
  60.1's distinct final release; neither closed checklist starts Phase 61 or
  changes the independent Phase 59/61 priorities.
- Closed predecessor and planned final-only video sequence: [Phase 61](phase-61.md)
  is CLOSED for P610-01/P610-02, freezing the speech/display, timing,
  compatibility and evidence contract and accepting the opt-in middle-dot
  policy. Its successor [Phase 61.1](phase-61.1.md) is PLANNED and implements
  scene-authored trailing silence, pipeline/currentness integration and
  isolated acceptance through P610-03 to P610-05; only Phase 61.1's P610-03
  through P610-05 are OPEN, and it owns the sequence's one repository-full SBT
  suite. This does not
  change Phase 59/60 priority or authorize external-project video/publication
  work.
- Historical closed local phase: `phase-55.md` preserves one effective
  site-root/site-config authority through build, receipt validation,
  `register-site`, and `register-site-wip`. It is an independent prerequisite
  for the Phase 57 SimpleModeling.org target binding; its closure makes no
  publication, deployment, upload, push, adapter-deletion, or external-consumer
  claim.
- Historical closed phase: `phase-30.md`: Unified Storyboard and
  Three-Gate Video Review Workflow. Under the explicit 2026-08-26
  one-Phase authorization, its internal Steps are P30-00 through P30-03. The
  intended workflow is
  `storyboard.md review -> optional image-backed visual-story review ->
  confirmation video review -> final video and rendered-video evidence review`.
  Content-review and video-review PPTX artifacts are optional inspection or
  distribution outputs, not workflow gates. The closure validates Cozy-owned
  artifacts and does not claim SmartDox/Textus or other consumer acceptance.
  Phase 36 is complete under its accepted closure status; Phase 37 is complete
  under its separate release closure. Its logical explanation composition and
  projection contract does not claim external consumer acceptance.
- Historical closed phase: `phase-36.md`: Common Visual Page and Cross-Media
  Presentation Contract. VIS36-01 through VIS36-06 are DONE. Its closed
  Cross-media Review route is accepted in `245ec94dccc8abcf81cb810cd0630d91ebb15e05`;
  its representative article-summary fixture, separate image inspection, full
  review, duplicate-JSON repair, and focused closure re-review are recorded in
  the Phase 36 checklist. No push, publish, or downstream-consumer acceptance
  is claimed; Phase 37 is complete under its own release closure.
- Historical closed phase: `phase-37.md`: Logical Explanation Composition and
  Media Projection. It separates Subject Pattern from Narrative /
  Argument-oriented Explanation Pattern, validates and copies authored logical
  composition, and projects it independently through Phase 36 Visual Pages.
  The closure includes the one full Phase review, its bounded repair and
  focused closure re-review, and full Cozy validation. No publication, push,
  or downstream consumer acceptance is claimed.
- Earlier closed phase: `phase-38.md`: Generated BoK Knowledge Boundary. It
  separates public SmartDox source from generated RDF/graph/Manual/History/UI,
  aligns scaffold and diagnostics, and accepts the reorganized
  `bok-knowledgehub` driver without publication, push, or downstream consumer
  acceptance.
- Historical closed phase: `phase-39.md`: PDF Command Contract and Semantics.
  It makes `cozy pdf --help` discoverable and clarifies LaTeX format versus
  media profile semantics. Markdown image admission and PDF receipts remain
  deferred to `DEV-012`.
- Earlier closed phase: `phase-39.1.md`: Cozy Launcher PDF Portability. It
  establishes selected-runtime discovery and supported-working-directory path
  portability without changing the Phase 39 PDF command contract.
- Earlier closed phase: `phase-40.md`: Article and Summary Slide PDF
  Generation and Currentness. It generates and verifies localized article and
  summary-slide PDFs, keeps PPTX internal, and freezes the current
  media-package handoff.
- Historical closed phase: `phase-40.1.md`: Article and Summary Slide PDF
  Registration and Driver Acceptance. It closes the normal and WIP PDF
  registration contract. Operational acceptance on a SimpleModeling.org
  article is deferred as `P401-DC-001` to the post-Phase-42 Article 8
  authoring loop; no external driver change is claimed here.
- Earlier closed phase: `phase-41.md`: Explanation Structure Review HTML.
  It combines Explanation Pattern/Step flow, Step-to-Page mapping, per-page
  Logical Pattern/Relations, and per-page Visual Pattern/parameters in one
  self-contained confirmation HTML. Its local closure includes final Cozy
  validation, one Phase review, and two focused closure reviews; no external
  consumer acceptance is claimed.
- Predecessor closed phase: `phase-42.1.md`: Document Project Evidence, Review
  Projection, and Driver Acceptance. It closes evidence-derived state,
  deterministic review/dashboard projection, and one standalone-directory plus
  one isolated non-Article-8 BoK driver locally. Its full review's four
  blockers were disposed by one accepted focused repair cycle; no external
  consumer acceptance, provider execution, registration, publication,
  deployment, upload, or push is claimed.
- Earlier closed local phase: `phase-43.md`: Logical UI Model and Review
  HTML. It follows the accepted Phase 42.1 closure, projects Application Core,
  three-layer use cases, and public Component vocabulary into accepted Logical
  Screen Compositions, and stops before Flutter or target-framework
  generation. Independent full Phase review receipt `P43-FULL-REVIEW-001` is
  `PASS` with zero Current Phase Blockers. Final serialized Cozy validation
  receipt `P43-FINAL-TEST-013`, invocation `86897-20260901T171129Z`, completed
  successfully with 1,677 succeeded, 126 suites completed, and 0
  failed/aborted; SBT and wrapper exits were 0. The local Phase release commit
  binds this accepted closure; no commit SHA is recorded before that commit
  exists. No external consumer acceptance or external operation is claimed.
- Historical closed local phase: `phase-44.md`: SimpleModeler Concurrent
  Generation Isolation. It removes cross-request declared-type registry
  replacement from SimpleModeler, proves different-model generation isolation
  in one JVM, and restores the failed `ModelerScalaGenerationSpec` validation
  boundary under normal test parallelism. Its final normal-parallel Cozy gate
  `P44-HYG-FINAL-VAL-001` / `86195-20260902T004624Z` completed with 1,677
  succeeded, 126 suites, and 0 failures. The local Phase closure also resolves
  the 2026-09-02 Hygiene Resolution Batch; no external operation or consumer
  acceptance is claimed.
- Historical closed local phase: `phase-45.2.md`: Document Project Alignment
  and Article 8 Local Acceptance. It completed localized-artifact alignment and
  shared-infographic currentness as a private Cozy contract, and accepted the
  Article 8 driver only through normal read-only `index.dox` source projection.
  The retained full-review baseline and focused closure review passed with no
  Current Phase Blocker; final Cozy validation `P452-VAL-012` /
  `50285-20260903T122237Z` passed 1,710 tests with 0 failures (8 canceled; 126
  suites; SBT/wrapper 0; lock released). No publication, deployment, upload,
  push, registration, or external consumer acceptance is claimed.
- Earlier closed phase: `phase-45.md`: Document Project v2 Authoring
  Contract and Content Core Acceptance. It replaces the unoperated v1 kernel
  with a closed v2 descriptor contract and completes the Content Core
  candidate/feedback/revision/explicit-human-acceptance loop with complete
  provenance. `P45-02D-VAL-010` passed 59 focused Document Project specs,
  focused re-review sealed `CB-P45-001` through `CB-P45-003`, and
  `P45-FINAL-VAL-011` / `67794-20260902T164202Z` passed 1,695 tests in 126
  suites with 0 failures. Its pre-existing read-only dashboard may show
  selected `article-review-html` as `No action: contract-only in Phase 45`,
  without a renderer/CLI/output or action capability. Its ordered successor
  `phase-45.1.md` is closed for new article/video review projections and the
  expanded user dashboard/action surface; `phase-45.2.md` is closed locally
  for localized-artifact alignment, shared-media currentness, and Article 8
  local acceptance.
- Earlier closed local phase: `phase-45.1.md`: Document Project Review
  Projections and User Action Dashboard. It completed P45-03/P45-04, the
  independent Phase full review and focused closure re-review, and final Cozy
  validation `P451-FINAL-VAL-001` / `40446-20260903T040445Z` (1,707 succeeded,
  0 failed, 126 suites; SBT/wrapper 0; lock released). It makes no Phase 45.2,
  Article 8, publication, deployment, upload, push, provider, or external
  consumer-acceptance claim.
- Earlier closed phase: `phase-28.2.md`: SimpleModeling.org Part 5
  Integration and Regression; `AM28-03` and `AM28-04` are complete.
- Most recent split predecessor: `phase-28.1.md`: WIP Local Article Media
  Registration; `AM28-02` is complete.
- Earlier closed phase: `phase-28.md`: Project Configuration and Profile
  Resolution; `AM28-00` and `AM28-01` are complete.
- Prior closed phase: `phase-27.md`: SmartDox Site Media Registration;
  `AM27-04`: Review, Validation, and Closure is complete.
- Prior closed phase: `phase-26.md`: Article Media Publication and BoK
  Integration. Its SmartDox dependency was satisfied by accepted closed Phase 1
  commit `fa21316973416c24bca7f8e366d65572c72720b7` and development coordinate
  `org.smartdox:smartdox_2.12:2.4.17-SNAPSHOT`; public/non-SNAPSHOT publication
  was not a start gate.
- Separately planned/blocked phase: `phase-24.md`: Component Skill Distribution
  (awaiting its own CNCF Skill Bundle contract).
- Earlier closed phase: `phase-25.md`: Entity Revision Generator Alignment
  (CBD Support runtime-selection acceptance is separately tracked as P8-61).

Belongs:

- current phase or stage status
- completion criteria
- checklist ledger
- remaining work
- handoff position

Not allowed:

- exploratory design notes
- speculative requirements
- historical diary-style records
- normative design or specification text

This directory is the work ledger layer. See
`ai/directive/core/document-lifecycle.md`. Phase 26 contract authority is
`docs/design/article-media-publication.md` and
`docs/spec/article-media-publication.md`. Phase 27 contract authority is
`docs/design/smartdox-site-media-registration.md` and
`docs/spec/smartdox-site-media-registration.md`.
Phase 28 normative design/spec authority is
`docs/design/simplemodeling-org-wip-article-media.md` and
`docs/spec/simplemodeling-org-wip-article-media.md`; this authority is frozen,
and AM28-00/AM28-01 implementation, review, and completion evidence are
complete. The approved split is recorded in `phase-28.md`, `phase-28.1.md`, and
`phase-28.2.md`; numbering preserves the original Phase identity and does not
consume later integer phases.

Phase 30 is one explicitly authorized Phase with internal Step/Slice ledger
`P30-00` through `P30-03`. Its normative Storyboard design/spec are recorded
in `docs/design/video-storyboard.md` and `docs/spec/video-storyboard.md`.
No child Phase 30.1, 30.2, or 30.3 is created or required. Its closure records
the completed Cozy-owned workflow only; it neither starts a successor Phase
nor claims external consumer acceptance.

Phase 36 is the closed common Visual Page successor to the representation and
identity principles established by Phase 30. Its canonical status authority is
`phase-36.md` plus `phase-36-checklist.md`; accepted normative
design/specification is recorded in `docs/design/visual-page.md` plus
`docs/spec/visual-page.md`. VIS36-01 through VIS36-06 are DONE. P36-06's
accepted structural route and representative article-summary evidence have
passed the independent Phase review, bounded duplicate-JSON repair, and
focused closure re-review. Phase 37 is complete under its independent release
closure, and no external consumer acceptance is claimed.

Phase 37 is the closed logical explanation-composition successor to Phase 36.
Its canonical status authority is `phase-37.md` plus
`phase-37-checklist.md`, and normative design/specification is recorded in
`docs/design/explanation-composition.md` and
`docs/spec/explanation-composition.md`. Its closure records Cozy deterministic
validation, review, and projection only; it makes no publication, push, or
downstream consumer acceptance claim.

Phase 38 is closed for the generated BoK knowledge boundary. Its canonical
status authority is `phase-38.md` plus `phase-38-checklist.md`.

Phase 39 is closed for PDF command contract and semantics. Its canonical
status authority is `phase-39.md` plus `phase-39-checklist.md`. It excludes
handwritten source heading numbers: source headings remain unnumbered and
renderer-owned numbering remains the expected route. Markdown image admission
and PDF receipts remain deferred to `DEV-012`. Its ordered child, Phase 39.1,
is closed for `cozy-launcher` runtime-discovery and working-directory
portability; its authority is `phase-39.1.md` plus `phase-39.1-checklist.md`.

Phase 40 is closed for article and summary-slide PDF generation and
currentness. Its canonical authority is `phase-40.md` plus
`phase-40-checklist.md`. It keeps any PPTX renderer artifact internal and
outside public registration or distribution. Phase 40.1 owns the separate
normal/WIP registry mutation contract.

Phase 40.1 is closed. Its canonical authority is `phase-40.1.md` plus
`phase-40.1-checklist.md`: normal/WIP PDF registration is complete, while
external-driver operational acceptance is explicitly deferred as post-Phase-42
`P401-DC-001`.

Phase 41 is closed for integrated explanation-structure review. Its canonical
authority is `phase-41.md` plus `phase-41-checklist.md`. It reuses the closed
Phase 36/37 semantic authorities, uses a repository-controlled accepted Visual
Page fixture as its representative driver, and keeps generated HTML as
self-contained review evidence rather than semantic or renderer authority. Its
local closure does not claim external consumer acceptance.

Phase 42 is complete locally for the Document Project contract kernel and
Workflow Instance model. Its canonical authority is `phase-42.md` plus
`phase-42-checklist.md`. DP42-01/DP42-02 accepted the authored source
scaffold/command behavior and frozen contract/model boundary; its final Cozy
validation passed. The distinct local release commit records the closure and
makes no external consumer-acceptance claim.

Phase 42.1 is closed locally for evidence-derived state, append-only attempts,
deterministic review/dashboard projection, and standalone-directory plus
non-Article-8 BoK driver acceptance. Its canonical authority is
`phase-42.1.md` plus `phase-42.1-checklist.md`; it consumed Phase 42's frozen
public kernel without reopening it. Both phases use the non-normative input in
`docs/notes/document-project-workflow-management-specification-proposal.md`
and exclude implicit registration, publication, deployment, upload, and
legacy-article migration.

Phase 43 is closed locally as the Logical UI successor after Phase 42.1. Its
canonical work-ledger authority is `phase-43.md` plus
`phase-43-checklist.md`; its non-normative planning input is
`docs/notes/logical-ui-model-specification-proposal.md`. Independent full
Phase review receipt `P43-FULL-REVIEW-001` is `PASS` with zero Current Phase
Blockers. Final serialized Cozy validation receipt `P43-FINAL-TEST-013`,
invocation `86897-20260901T171129Z`, completed successfully with 1,677
succeeded, 126 suites completed, and 0 failed/aborted; SBT and wrapper exits
were 0. The local Phase release commit binds this accepted closure; no commit
SHA is recorded before that commit exists. Phase 42.1 remains the predecessor,
and no external operation or consumer acceptance is claimed.

The original 14–20 hour Phase 45 plan was split on 2026-09-02 into an ordered
three-Phase sequence. [Phase 45](phase-45.md) is complete for the closed v2
authoring state and the Content Core candidate/explicit-human-acceptance loop;
P45-01 and P45-02 are complete. Its pre-existing read-only dashboard may show a selected
`article-review-html` item as `No action: contract-only in Phase 45`, without
adding a renderer/CLI/output or action capability. [Phase 45.1](phase-45.1.md)
is closed locally for new article/video review projections and the expanded
user dashboard/action surface. [Phase 45.2](phase-45.2.md) is closed locally
for localized-artifact alignment, shared-media currentness, and one Article 8
local acceptance. Its separately granted SimpleModeling.org root was used only
for the selected normal Doxsite source projection; none of the three Phases
authorizes publication, deployment, upload, push, registration, or
external-service mutation. Their canonical ledgers are the matching
`-checklist.md` files. The sequence consumes the closed Phase 41, 42, and 42.1
contracts without retaining `cozy.document-project.v1` compatibility.

Phase 46.1 is limited to Cozy-local slide/video projection,
confirmation-HTML, receipt, semantic-coverage, review, validation, and release
closure. Article 8 driver promotion, acceptance, and confirmation are
separately created work under `P461-DEC-ROOT-001` and are excluded from this
Phase; no successor Phase is created here.

Phase 47 was executed separately from closed Phase 33. Its work-ledger authority
is `phase-47.md`, with child ledgers `phase-47.1.md`, `phase-47.2.md`,
`phase-47.2.1.md`, and `phase-47.2.2.md`. On 2026-09-08, the former 19–24 hour
Phase 47.2 plan was approved as the ordered `47.2 -> 47.2.1 -> 47.2.2`
sequence: consumer UnitOfWork planning/test foundation, Cozy logical-action
compiler/generated ABI, then Cozy's Order/Payment/Shipment composition
handoff. Phase 47.2 closed with full validation and release commit `94319cd`;
Phase 47.2.2 closes the Cozy producer boundary only; CNCF Phase 64.2
retains consumer execution acceptance. Its non-normative planning inputs are
`docs/notes/cml-composite-statemachine-workflow-proposal.md` and
`docs/journal/2026/09/2026-09-05-composite-statemachine-workflow-modeling-direction.md`.

Phase 90の最終ローカル完了は[Phase文書](phase-90.md)末尾のnative受付記録とnative Terminalを参照します。上記は記録修復時点の状態です。
