# Cozy Development Strategy

Date: 2026-07-28
Updated: 2026-12-25 (Asia/Tokyo)

Status: active

## Functions and rules in CML — planned — 2026-12-25

[Phase 99](../phase/phase-99.md) / [checklist](../phase/phase-99-checklist.md), DEV-046, adds FUNCTION, RULESET and RULE to CML and generates Scala that builds the CNCF standard rule model. A Rule is a Function and Metadata. The Phase waits for the specification in CNCF P114-04 and changes no existing Phase or priority. See the [note](../notes/cml-function-and-rule.md).

## Textus component initialization — planned — 2026-12-14

[Phase 97](../phase/phase-97.md) / [checklist](../phase/phase-97-checklist.md) extends `cozy init component` with CML and development document inputs. Only `--ai` installs project-local AI assets. Takumi consumes the generated project in Toolchain Runner Phase 1.

## Logic tree overview and node details — planned — 2026-11-25

[Phase 96](../phase/phase-96.md) / [checklist](../phase/phase-96-checklist.md), DEV-044, makes Core Step containment the primary view of the native v2 logic-tree overview. Selecting a node opens its detail card with the question, claims, explanation pattern and supporting roles. The Phase 96 plan has its own acceptance ledger.

## Shared bibliography and PDF references — planned — 2026-11-20

[Phase 94](../phase/phase-94.md) / [checklist](../phase/phase-94-checklist.md) plans a shared bibliography catalog for Document Projects. Authors use SmartDox's existing `bib:[key]` syntax. Article PDFs number citations in first-use order and display only cited entries in the final References section. The initial acceptance covers Japanese and English PDFs and reproducible offline builds. The plan is unstarted and all checklist items are OPEN.

## LexiDox knowledge/presentation alignment — planned — 2026-11-18

[Phases 92 and 93 share one delivery plan](../notes/lexidox-phase92-93-integration.md) under canonical LX-J01–LX-J08. One SmartDox grammar/parser/schema/metadata lineage serves the semantic baseline and compatible presentation extension. Resolve semantic identities/Space before selecting labels, keep classification/knowledge forms/display roles distinct and reuse source fixtures to preserve canonical knowledge across profiles. Both Phase contracts/checklists bind to one coordinated producer decision record; no implementation or priority change starts here.

## Glossary labels and term/pattern presentation — in progress — 2026-11-21

[Phase 93](../phase/phase-93.md) / [checklist](../phase/phase-93-checklist.md), DEV-043, adds glossary-owned labels, original-language pattern defaults and shared semantic styling for HTML and LaTeX/PDF. Three presentation profiles prefer original-language names, established Japanese translations, or Japanese names. PDF selection occurs at generation time; HTML has a generated default and a reader switch. Include supported versioned Core-side term identity, label/presentation intent and propagation through localized Documents into renderer output, with English pattern names, bold emphasis and optional configured color. Explicitly include LexiDox source grammar/schema, examples, parser/validation and serialization/metadata delivery, reusing relevant Phase 92 contracts. Preserve existing Core/LexiDox compatibility and confirm canonical glossary/writing-policy and SmartDox producer contracts before integration. Named design patterns remain distinct from Phase 91 explanation patterns and Phase 92 knowledge-form metadata. Actual output acceptance and usable delivery precede live DDD document adoption. All four Steps are accepted, and actual bilingual output and full validation are recorded in the [evidence journal](../journal/2026/11/2026-11-21-phase-93-native-renderer-acceptance.md). Documentation-repair re-review and native release closure remain pending; existing priorities are unchanged.

## LexiDox typed sections and Knowledge Space — planned — 2026-11-16

[Phase 92](../phase/phase-92.md) / [checklist](../phase/phase-92-checklist.md), DEV-041, adopts the [original proposal](../phase/lexidox-typed-schema-proposal.md) as planning input. It owns Cozy's consumption and BoK integration of typed sections, free sections, Knowledge Space/Context and Term/Concept identities; SmartDox owns source parsing and initial metadata/RDF production. All four Steps were accepted, proof-04 and Phase normal validation passed, and independent technical review identified only closure-record discrepancies. The checklist evidence is complete; review of the document repair and native local closure remain pending at this record, with release status governed by the retained sm-workflow result. Phase 93's compatible presentation extension has separate acceptance. Allocation changes no existing Phase priority.

## Strict Scala 3 generation integration — planned — 2026-11-16 registration

[Phase 89](../phase/phase-89.md) / [checklist](../phase/phase-89-checklist.md), DEV-042, retains the 2026-11-09 SLP-COZY plan and COZY-01–COZY-05. Its consumer is sm-workflow Phase 8.1, formerly 6.12. Qualify the normal generator and Cozy-owned emitters for B independently of Core-dependent C adoption. Use the confirmed coordination contract; producer-local contract locations and accepted handoffs remain unconfirmed until recorded for consumption. No implementation or acceptance is claimed.

## Internal document packages — in progress — 2026-11-19

[Phase 90](../phase/phase-90.md) adds editable internal-document packages with source/ and selected top-level deliverables. Native rendering uses an external workspace, with no transient files in the synchronized package tree. Existing publication export and Phase priorities remain unchanged. See the [proposal](../notes/document-project-private-package.md).

The 2026-11-15 refinement also excludes intermediate outputs, logs and caches from Git while keeping sources, persistent configuration and required images trackable. Deliverable tracking follows the project's selected policy. Phase 90 has four locally committed Steps; the accepted qualified evidence and pre-repair Phase checks are recorded in the [acceptance journal](../journal/2026/11/2026-11-19-phase90-native-acceptance.md). The current repair re-review and native final closure remain pending.

The [2026-11-16 scope refinement](../journal/2026/11/2026-11-16-phase90-bilingual-media-resource-scope.md) includes Japanese and English article PDFs, infographics, summary slides, audio and video in Phase 90, alongside existing confirmation HTML. All native producer workspaces and shared toolchain/renderer/style inputs participate in external WorkRoot handling. Preserve editable sources and selected final products; use isolated copies of the Runtime Evidence Model and Knowledge Harness articles as paired JA/EN acceptance cases, including relocation and failure/interruption behavior. This is a plan update, not media regeneration or execution start.

## Document explanation figures and tables — closed — 2026-10-25

[Phase 87](../phase/phase-87.md) is CLOSED under local release binding
`cozy-p87-release-20261025@1`, effective after its distinct native commit and
closure receipt are verified. The initial planning-only record is retained. It represents figures and tables
as localized body explanations linked to explicit Core claims, retaining short
logic-tree labels and correspondence through confirmation/reader HTML, derived
SmartDox articles and the existing article-PDF route. Core owns the claims,
compared subjects/axes and Relations; Documents own image references/captions/
alternative text and table headings/rows/cells. Existing Summary diagrams
remain a separate explicit selection. The
[specification](../spec/document-project-explanatory-figures-and-tables.md)
and [checklist](../phase/phase-87-checklist.md) record the accepted capability
and actual JA/EN acceptance. P87-01 source authoring
and P87-02 admission/materialization are accepted after focused specifications,
protected Step review and independent repair closure. P87-03 native CLI/local-build
integration is accepted after 51/51 specifications and protected review PASS.
P87-04 native article/PDF continuity is accepted after 44/44 specifications,
actual paired PDF inspection and independent Step review PASS. P87-05 integrated acceptance is accepted after 47/47 specifications and
independent Step review PASS. The sole comprehensive Phase review passed,
and final ordinary FULL passed 3,972 tests with zero failures (23 existing
cancellations). All 24 closure criteria and the separate HYG-P87-001/002 and
DEV-P87-001 follow-ups are bound to the final local release.
Existing priorities and closed Phases are preserved.

## Application Function generation — planned — 2026-10-25

[Phase 88](../phase/phase-88.md) retains the GitHub-side Application Function
Subcomponent Generation plan and its CNCF Phase 75/92 dependencies. It keeps
provider-neutral CML, complete Container realization, common TypeScript logic,
local/AWS/Google adapters and AuthHandle-aware security generation. The incoming
planned Phase 87 was renumbered to preserve the closed figure/table Phase 87;
no implementation, acceptance or priority change is introduced by this sync.

The [Phase 88 checklist](../phase/phase-88-checklist.md), registered on 2026-11-16, covers P88-01–P88-06 and explicitly retains AuthHandle negative paths, multi-Domain orchestration, Domain-side authorization and supported downstream limits in closure. All items remain OPEN. Local integration does not establish separately scoped live cloud acceptance.

## DataStore producer status — 2026-10-18

[Phase 78](../phase/phase-78.md) is CLOSED. Declared String, XJson,
XSemiStructuredData, class/native and collection identities are preserved through
the existing generator and accepted CNCF consumer, including separate-JVM
restart/readback. Both delivery Steps, the sole Phase review with focused repair
closure and final Cozy FULL validation are complete. CNCF Phase 100, Workbench,
migration ancestry and separately recorded Hygiene retain their own scope;
other Phase priorities remain unchanged and no successor is started.

## Logical UI producer status — 2026-10-13

[Phase 76](../phase/phase-76.md) is CLOSED with all 24 criteria accepted. All six Step commits
are retained; full producer validation and recovery full review passed. The generated
CNCF consumer handoff is accepted. Other Phase priorities remain unchanged.

## Purpose

This document defines Cozy's standalone development strategy.

Cozy is no longer only a CML-to-Scala generator. Its role is expanding into a
compiler and publication toolchain for engineering knowledge.

The strategic direction is:

```text
source repository
  -> engineering model extraction
  -> generated publication knowledge
  -> SmartDox site BoK source
  -> CAR/SAR/repository artifacts
```

## Strategic Roles

Cozy owns compiler-like responsibilities:

- CML and SmartDox-based model compilation
- sbt project scaffold generation
- CAR/SAR project and archive generation
- engineering metadata extraction from source repositories
- normalized publication source generation
- AI-facing catalog source generation

SmartDox site owns rendering responsibilities:

- HTML/PDF/site projection
- navigation
- multilingual presentation
- site-specific layout

SimpleModeling.org owns the published knowledge platform structure:

- `/ja`
- `/en`
- `/glossary`
- `/ontology`
- `/schema`
- `/smartdox`
- `/textus`
- `/catalog`
- `/samples`
- `/repository`
- `/maven` (legacy compatibility)

Cozy should generate the semantic inputs that allow SmartDox site to build the
BoK and AI-facing engineering knowledge platform.

## Boundary Principles

### Cozy Generates Publication Knowledge

Cozy should produce stable, normalized publication sources such as:

- catalog metadata
- sample metadata
- source tree manifests
- component metadata
- topology metadata
- runtime artifact metadata
- generated SmartDox fragments when needed

These outputs belong in a generated `src/main/publication` workspace.

### SmartDox Site Renders Publication Knowledge

SmartDox site should consume generated publication knowledge and render it into
`website.d`.

It should not become responsible for extracting repository semantics or
packaging release artifacts.

### warehouse Stores Persistent Artifacts

Release artifacts such as CAR, SAR, ZIP packages, checksums, and Maven artifacts
should be treated as persistent and versioned.

They should not be confused with disposable `website.d` output.

## Roadmap

### Phase 4: State Machine Integration Alignment

Status: completed.

Purpose:

- align Cozy state machine generation with CNCF/core execution primitives

### Phase 5: Engineering Publication Compiler

Status: completed.

Purpose:

- create knowledge source from sbt projects
- generate SmartDox site BoK inputs
- align output with the SimpleModeling.org AI-era site structure

Primary reference:

- `docs/journal/2026/05/engineering-publication-compiler.md`
- `/Users/asami/src/dev2025/simplemodeling-org/docs/journal/2026/05/site-structure-expansion-for-ai-era-engineering-knowledge-platform.md`

### Phase 6: Component Repository Publication and Scaffolding

Status: completed.

Purpose:

- make CAR/SAR catalog and publication flow first-class Cozy workflows
- align `cozy`, `sbt-cozy`, and `textus` around component repository metadata
- add Cozy-owned component initialization/scaffolding for projects such as
  `textus-knowledge-editor`
- validate packaged CAR runtime compatibility metadata against the resolved CNCF
  runtime descriptor, while keeping bridge generation defaults rooted in the
  consuming sbt project

Primary reference:

- `docs/phase/phase-6.md`
- `docs/phase/phase-6-checklist.md`
- `docs/journal/2026/05/car-sar-catalog-publish-plan-2026-05-20.md`

### Phase 7: BoK Source and Site Operations Toolchain

Status: completed.

Purpose:

- make BoK source creation, category management, HTML build, and local preview
  first-class Cozy workflows
- support source-project and published-site project separation by default
- use SmartDox category-driven structure without `site-structure.yaml`
- support Japanese single-locale BoK operation with root `website.d` output
- use the standard Textus toolchain Docker image for Antora-based HTML generation

Primary reference:

- `docs/phase/phase-7.md`
- `docs/phase/phase-7-checklist.md`

### Phase 8: Video Knowledge Pipeline

Status: completed.

Purpose:

- make scripted video production a first-class Cozy workflow
- transform recorded demos into transcript, caption, RDF, and Playwright
  replay assets
- formalize and validate the unified Textus toolchain Docker image used by BoK,
  SmartDox PDF, and video workflows
- use the Textus toolchain Docker image for BoK HTML generation, SmartDox PDF
  rendering, video capture, encoding, Node, Remotion, Playwright,
  ffmpeg/ffprobe, whisper.cpp, transcription model/data, and related heavy
  dependencies while keeping Cozy responsible for orchestration and knowledge
  outputs
- consume the unified `ghcr.io/asami/textus-toolchain` image owned by
  `textus-toolchain-runner`, using the current SmartDox PDF dependency image
  line as the baseline
- integrate VOICEVOX as an external HTTP service rather than bundling it into
  the toolchain image
- generate RDF source files from video projects, scripts, timing metadata, and
  artifact provenance
- make Remotion the standard rendering direction while keeping Python/Pillow as
  an intentional toolchain-contained helper path, never as a required host
  dependency

Primary reference:

- `docs/phase/phase-8.md`
- `docs/phase/phase-8-checklist.md`

### Phase 9: Video Publication Registration and BoK Integration

Status: closed.

Purpose:

- complete the registry boundary for `.video/` package publication
- make `src/main/publication` the BoK-facing source of truth for video RDF and
  provenance metadata
- keep generated video artifacts in warehouse/work areas and outside source
  packages
- preserve the existing `publish-video` command surface while enriching its
  publication registry output

Primary reference:

- `docs/phase/phase-9.md`
- `docs/phase/phase-9-checklist.md`

### Phase 10: One-Stop BoK Build and Operation Integration

Status: closed.

Purpose:

- integrate BoK source, publication registry, artifact repository contents, and
  SmartDox site generation under `cozy bok`
- add BoK-level video publication and publication update commands
- make `bok build` consume registered publication metadata and merge registered
  RDF artifacts without running heavy video generation
- preserve source/work/artifact/site boundaries for BoK operation

Primary reference:

- `docs/phase/phase-10.md`
- `docs/phase/phase-10-checklist.md`

### Phase 11: BoK Publication and Upload Workflow Productionization

Status: closed.

Purpose:

- make `cozy bok publish` safe and repeatable for production BoK publication
  operation
- add dry-run, preflight, operation manifest, and step-level diagnostics
- keep upload implementation as a project-owned external workflow command
- preserve Phase 10 source, publication registry, artifact repository, and site output
  boundaries

Primary reference:

- `docs/phase/phase-11.md`
- `docs/phase/phase-11-checklist.md`

### Phase 12: KnowledgeHub BoK Operational Onboarding

Status: closed.

Purpose:

- use `/Users/asami/src/Project2026/bok-knowledgehub` as a real BoK operation
  driver for `cozy bok`
- align KnowledgeHub BoK source, `conf/cozy/config.yaml`, generated scaffold
  docs, and current Cozy defaults
- verify `bok build`, `bok publish --dry-run`, and upload workflow readiness
- convert operational friction into focused Cozy improvements and follow-up
  backlog
- expand BoK knowledge types from terms, projects, scenarios, bibliography, and
  event / actor / role term types toward mono-koto analysis

Primary reference:

- `docs/phase/phase-12.md`
- `docs/phase/phase-12-checklist.md`

### Phase 13: BoK Tag Knowledge Navigation

Status: closed.

Purpose:

- make tags a first-class BoK navigation surface
- keep tags distinct from categories and glossary terms
- connect articles, terms, scenarios, projects, bibliography entries, history,
  and RDF resources through lightweight cross-cutting labels
- render tag dashboards, tag hub pages, and tag-aware RDF navigation
- connect Project knowledge to Component Repository CAR artifact knowledge
  through repository catalog metadata, CAR version pages, descriptors, ABI
  manifests, CML sidecars, and model metadata
- preserve empty-tag fallback behavior for existing BoK projects

Primary reference:

- `docs/phase/phase-13.md`
- `docs/phase/phase-13-checklist.md`

### Phase 14: SIE Integration

Status: closed.

Purpose:

- make SIE (`textus-semantic-integration-engine`) a first-class integration
  surface for Cozy BoK and CAR/SAR publication workflows
- publish a BoK KnowledgeSource manifest at
  `metadata/cncf/knowledge-source.json` so SIE can ingest generated BoK sites
  without scraping rendered HTML
- connect BoK project metadata, SIE CAR/SAR repository catalog entries, and
  SIE-derived RDF / Information metadata
- keep Cozy responsible for BoK publication integration, validation,
  diagnostics, and UI navigation
- keep SIE responsible for semantic integration runtime behavior and
  Information-schema materialization
- verify KnowledgeHub with at least one SIE-linked project without mutating
  published release coordinates

Primary reference:

- `docs/phase/phase-14.md`
- `docs/phase/phase-14-checklist.md`
- `docs/journal/2026/06/bok-sie-integration-handoff-2026-06-28.md`

### Phase 15: CAR Project Metadata Centralization

Status: closed.

Purpose:

- make each generated CAR independently buildable from its own `project.yaml`;
- centralize CAR identity, Scala version, exact development dependencies,
  descriptor metadata, and runtime compatibility;
- distinguish the exact CNCF version used for development from the CNCF
  runtime versions required by the CAR;
- keep generated `build.sbt` files limited to SBT/Cozy projection and wiring;
- apply the same contract to `init component`, `car-sbt-project`, `car`, and
  `car-sar` layouts.

Primary reference:

- `docs/phase/phase-15.md`
- `docs/phase/phase-15-checklist.md`
- `docs/design/car-project-metadata-ownership.md`
- `docs/spec/car-project-scaffold.md`

### Phase 16: CML Value and Datatype Refactoring

Status: closed.

Documentation workflow:

- preserve point-in-time investigations and decisions in `docs/journal`;
- keep the latest implementation specification in `docs/notes`;
- implement and verify them with executable specifications and driver CARs;
- promote verified contracts to `docs/design`, `docs/spec`, and accepted
  grammar documents after implementation.

Purpose:

- restore `VALUE` as the single structural concept for operation payloads;
- define reusable command/query inputs as `# VALUE` plus `input-kind`;
- reject operation-kind and input-kind mismatches deterministically;
- support anonymous and named operation-local input Values;
- support anonymous and named operation-local output Results;
- resolve simple outputs such as `UnitResult` and `IntResult` through a
  CNCF-owned predefined Result catalog;
- retain top-level `# COMMAND`, `# QUERY`, current inline Values, and operation
  convenience forms as explicitly tested compatibility grammar;
- move new scaffold output to canonical Value grammar and migrate a
  representative CAR without silent API/ABI changes;
- use `textus-user-notification` as the primary migration driver and
  `textus-user-account` as the larger operation-contract and literate-metadata
  regression driver;
- audit string-only Values and Datatypes in both drivers instead of preserving
  nominal wrappers without model semantics;
- redefine accepted plain Datatypes as generated nominal scalar types with
  scalar Wire/datastore representation, without preserving the former Scala
  `String` source contract or adding a compatibility mode;
- propagate nominal types through entity and operation surfaces and validate
  the breaking migration in both driver CARs;
- model finite vocabularies as powertypes and transition-owned lifecycle state
  with statemachines;
- use the existing `name = Name` and `title = I18nTitle` semantics as the
  predefined text baseline, classify remaining text families from the same
  model, and carry explicit text-length constraints through generation and
  runtime metadata;
- keep `title` as one locale-aware value structure capable of holding either a
  single locale entry or multiple locale entries;
- model localized label/title/text values as I18N data with preserved locale
  entries and explicit fallback policy, not as an incidental `string` wrapper.

Primary reference:

- `docs/phase/phase-16.md`
- `docs/phase/phase-16-checklist.md`
- `docs/journal/2026/07/cml-operation-value-refactoring-discussion-2026-07-15.md`
- `docs/notes/cml-operation-value-refactoring-spec-proposal.md`

### Future Phase: Model-Driven CAR Project Scaffolding

Purpose:

- make `car-sbt-project` scaffold generation model-driven instead of
  Notice-template-driven
- connect scaffold options to generated CML, factory overrides, and web metadata

### Phase 17: Profile-Driven Video Scaffolding

Status: closed.

Purpose:

- add a first-class video scaffold command, provisionally
  `cozy video scaffold`, that creates a valid Git-managed `<slug>.video/`
  source package;
- generate `index.dox`, `video.yaml`, the initial script/storyboard, and an
  `assets/` contract that can be inspected and built by the existing
  `cozy video` workflow;
- vary the initial scene composition by profile rather than forcing every
  video into one template;
- provide at least an explanation profile and an
  explanation-demo-explanation profile, with room for additional profiles
  after their composition contracts are specified;
- keep profiles responsible for sequence, section roles, timing defaults, and
  asset slots, not for embedding third-party media;
- extract the reusable visual-effect vocabulary demonstrated by the local
  `0714.techfirst.lt` video source into renderer-owned effect primitives and
  named profiles instead of leaving scene scripts dependent on a project-local
  effect tool;
- support reusable transition primitives such as fade, film-burn, slide,
  wipe/soft-wipe, cross-zoom, linear/zoom blur, flip, dreamy zoom, ripple, and
  cross-warp where the renderer implements them;
- support reusable background, text-motion, and accent primitives such as
  flow/roadmap lines, spring pop/stagger, fade rise, underline sweep, and
  scanline;
- compose primitives into three independent purpose profiles:
  section-start visual effects, summary visual effects, and final-page visual
  effects;
- provide a section-start profile based on the left-to-right line sweep used
  by `0714.techfirst.lt`, without requiring a standalone section title page;
- provide a summary profile that introduces the summary, keeps overview and
  conclusion content on one page, and can emphasize the conclusion after the
  overview;
- provide a final-page profile that clearly signals completion with an End
  card, controlled entrance/hold behavior, and an optional completion chime,
  without presenting new explanatory content;
- keep composition profiles and visual-effect profiles orthogonal so an
  explanation or explanation-demo-explanation scaffold can choose each of the
  three visual roles independently;
- write the selected effect profiles into scaffolded `video.yaml` rather than
  hard-coding them into generated scene JSON;
- generate license-safe placeholder frames for every visual asset slot by
  default;
- do not copy, download, or reference the video assets currently published
  below `0714.techfirst.lt/assets` from the default scaffold because their
  redistribution license is not established;
- render the placeholder frame when an optional asset slot has no project
  file, and render the configured image when the project supplies the expected
  file under `assets/` or maps the slot to an explicit project-local path;
- keep asset files and their license/provenance declarations owned by the
  generated video project, and fail clearly when an explicitly configured
  required asset is missing or unreadable;
- make scaffold output deterministic and cover each profile, placeholder-only
  rendering, configured-asset rendering, and missing-asset diagnostics with
  executable specifications;
- cover effect-profile selection, deterministic primitive expansion, unknown
  profile diagnostics, and renderer capability diagnostics with executable
  specifications.

Initial scaffold configuration shape:

```yaml
profile: explanation-demo-explanation
visual-effects:
  section-start: line-sweep
  summary: overview-and-conclusion
  final-page: end-card
assets:
  # Project-owned image files may be assigned to generated asset slots.
```

Initial boundary:

- no network asset fetching during scaffold or build;
- no bundled copyrighted sample media;
- no automatic license inference;
- effect profiles resolve to renderer-neutral primitives before rendering;
- renderer adapters report unsupported primitives explicitly and do not
  silently substitute unrelated effects;
- existing video renderers consume resolved asset slots and expanded effect
  primitives without introducing a renderer implementation per composition
  profile.

### Phase 18: Shared Video Pronunciation Dictionary

Status: closed.

Purpose:

- provide shared video readings through a bundled UTF-8 definition file;
- apply the dictionary only at the VOICEVOX request boundary;
- preserve script-local pronunciation overrides;
- use deterministic longest matching without converting generated readings
  again;
- keep authored narration, captions, and generated metadata unchanged.

### Phase 19: Knowledge-Centered Media Packages

Status: closed.

Purpose:

- bind image and video representations to one BoK knowledge unit;
- separate AI-assisted semantic work from deterministic Cozy operations;
- provide inspect, plan, build, verify, and profile-based publish commands;
- keep reusable packages free of machine-specific absolute paths;
- keep large generated media outside source control while preserving reviewable
  briefs, scripts, SVG masters, PNG representations, and provenance.

### Phase 20: Multi-Provider Narration and Cozy-Complete Video Build

Status: closed.

Purpose:

- make narration synthesis a provider-neutral Cozy Video contract rather than
  a VOICEVOX-only implementation;
- support VOICEVOX as an external HTTP provider, macOS `say` as a host-only
  provider, and Piper as the portable English TTS provider through the Textus
  toolchain Docker image;
- keep scene timing, pronunciation conversion, canonical WAV normalization,
  combined audio, and synthesis provenance under Cozy ownership;
- keep macOS system voices outside the Linux toolchain image and reject invalid
  provider/execution-mode combinations before starting synthesis;
- add a pinned, license-audited Piper runtime and English voice models to the
  `textus-toolchain-runner` image without runtime network fetching;
- migrate the Japanese and English SimpleModeling.org Overview videos away from
  project-local effect tools and manual ffmpeg commands;
- generate both Overview videos through Cozy commands alone, using built-in
  Remotion effects, provider-selected narration, final assembly, and ffprobe
  verification;
- add a generic credit catalog/profile/resolver that derives character-material
  and voice credits from actual build usage;
- generate the in-video credit page and publication-ready credit text from one
  effective localized credit set;
- allow a user-level default profile to cover Asami's recurring credits without
  per-video credit configuration;
- keep legal interpretation, third-party asset redistribution, and YouTube
  upload outside the phase boundary.

Primary reference:

- `docs/phase/phase-20.md`
- `docs/phase/phase-20-checklist.md`
- `docs/journal/2026/07/video-credit-profile-handoff-2026-07-20.md`

### Phase 21: Component Repository Discovery

Status: closed.

Purpose:

- add a CNCF-owned public repository index that can enumerate CAR and SAR
  catalogs without HTTP directory listing or repository crawling;
- update and validate that index deterministically from Cozy CAR/SAR
  publication;
- let Textus Launcher retrieve and cache configured public indexes and let
  CNCF Launcher present equivalent admitted development/local identities;
- extend Cozy BoK Component Repository pages from the existing CAR and
  SIE-referenced SAR knowledge to complete indexed CAR/SAR navigation;
- keep artifact availability, runtime registration, and runtime health as
  separate facts.

Primary reference:

- `docs/phase/phase-21.md`
- `docs/phase/phase-21-checklist.md`

### Phase 22: BoK Knowledge Map Component Handoff

Status: closed.

Purpose:

- extend `cozy.rdf-graph-summary.v1` graph nodes with optional source-declared
  `componentRef` metadata;
- permit `componentRef` only for `node_type = "component-reference"`;
- validate every declared CAR/SAR identity against the selected generation's
  component-reference index;
- reject absent, ambiguous, mismatched, malformed, or wrong-node-type
  component references as deterministic build diagnostics;
- keep CAR/SAR nodes existence-only and leave capability, dependency,
  compatibility, operation, and usage detail to Textus CBD Support;
- provide Textus BoK Knowledge Map with a portable, source-attributed handoff
  payload without browser-side CBD queries or label/id inference.

Primary reference:

- `docs/phase/phase-22.md`
- `docs/phase/phase-22-checklist.md`
- `docs/journal/2026/07/bok-knowledge-map-component-handoff-2026-07-23.md`

### Phase 23: Scalar Entity Persistence Round-trip

Status: closed.

Purpose:

- reproduce the generated scalar restoration failure and identify whether the
  cause is generator behavior, dependency-version skew, model-kind selection,
  or optional/update datastore shape;
- make generated nominal scalar `DATATYPE` values preserve validation while
  round-tripping through Entity create, update/upsert, and fresh load;
- preserve required and optional field shapes and reject malformed scalar data
  deterministically;
- keep structured `VALUE` and multi-field `DATATYPE` record behavior distinct;
- verify the corrected contract through User Account, User Notification, and
  CBD Support;
- return CBD Support P8-42 to the Entity Aggregate boundary without its
  temporary private persistence codec.

Primary reference:

- `docs/phase/phase-23.md`
- `docs/phase/phase-23-checklist.md`
- `docs/notes/scalar-entity-persistence-roundtrip-implementation-proposal.md`

### Phase 24: Component Skill Distribution

Status: planned after Phase 23 and CNCF Phase 66 CAR Skill Bundle Contract
closure.

Purpose:

- define one CNCF-owned `SkillBundleManifest` for component Codex skills;
- have Cozy validate source and package the declared bundle into a CAR;
- have CNCF Launcher install and diagnose an unreleased development bundle;
- have Textus Launcher install, update, and remove the equivalent bundle from
  a released/local/cache CAR;
- keep installation explicit, staged, non-destructive, and separate from CAR
  execution or MCP invocation;
- keep Cozy Launcher responsible only for selecting and invoking the Cozy
  runtime, not for installing component skills.
- consume CNCF Phase 66 as the sole `SK24-01` contract supplier; after its
  item-by-item evidence handoff, begin Cozy-owned CAR projection at `SK24-02`
  without redefining the CNCF schema, codec, or validation semantics.

Primary reference:

- `docs/phase/phase-24.md`
- `docs/phase/phase-24-checklist.md`
- CNCF repository `docs/phase/phase-66.md`
- CNCF repository `docs/phase/phase-66-checklist.md`

### Phase 25: Entity Revision Generator Alignment

Status: closed. CBD Support runtime-selection acceptance is separately tracked
as Phase 8 `P8-61`.

Purpose:

- align generated SimpleEntity CRUD source with CNCF's canonical embedded,
  framework-managed revision contract after the retired token API removal;
- remove obsolete generated `cncfRevision` request transport and let the
  Entity/UnitOfWork boundary manage revision lifecycle and concurrency;
- retain the corrected Cozy development `0.3.0-SNAPSHOT` source contract and
  transfer driver-CAR regeneration and SQLite-backed persistence acceptance to
  CBD Support when its launcher selects a different effective runtime;
- keep this dependency repair separate from Phase 24 Component Skill
  Distribution.

Primary reference:

- `docs/phase/phase-25.md`
- `docs/phase/phase-25-checklist.md`
- `docs/journal/2026/07/entity-revision-generator-alignment-handoff-2026-07-26.md`

### Phase 26: Article Media Publication and BoK Integration

Status: closed. The SmartDox dependency was satisfied by accepted
closed Phase 1 commit `fa21316973416c24bca7f8e366d65572c72720b7` and the
development integration coordinate `org.smartdox:smartdox_2.12:2.4.17-SNAPSHOT`.
Public/non-SNAPSHOT publication is not a Phase 26 start gate.

Purpose:

- consume SmartDox's provider-neutral article-media publication contract in a
  Cozy BoK build;
- keep the accepted SmartDox record surface separate from Cozy-owned
  association, integrity, artifact version, hash, and provenance records;
- register locale-specific detailed infographics and internally hosted video
  presentations against stable article identities;
- keep generated MP4, captions, transcripts, and repository-resident media
  outside Git while retaining their paths, hashes, versions, and provenance in
  the BoK publication registry;
- pass only registered metadata and configured repository context to SmartDox;
- stage and publish the BoK site plus artifact repository as one public URL
  space; and
- preserve existing `.video` publication and ordinary `bok build` behavior.

Primary reference:

- `docs/phase/phase-26.md`
- `docs/phase/phase-26-checklist.md`
- `docs/design/article-media-publication.md`
- `docs/spec/article-media-publication.md`
- `docs/notes/article-media-publication-bok-integration.md`
- `docs/journal/2026/08/article-media-publication-bok-integration-handoff-2026-08-03.md`

### Phase 27: SmartDox Site Media Registration

Status: closed. AM27-00 through AM27-04 are complete, and Part 5
normal-package acceptance passed.

Purpose:

- register infographic and accepted externally hosted video media from a
  normal Cozy media package into the SmartDox site registry for the special
  `simplemodeling.org` BoK, whose site is built directly by SmartDox rather
  than through Cozy BoK build;
- keep ordinary article registration/discovery in SmartDox while requiring
  skills and Cozy video publication to use supported product commands for
  media registration;
- keep SmartDox responsible for the provider-neutral article-media
  publication schema/model, validation, and site projection, while Cozy owns
  normal-media-package orchestration because it knows `media.yaml` resources,
  public paths, and accepted video evidence;
- require explicit article identity and exact locale, with deterministic
  owner-bundle role/locale merge, lock/preflight/atomic replacement, and
  preservation of unrelated entries; and
- drive the end-to-end acceptance from Part 5, with Part 4 retained for
  incident evidence only.

The normative AM27-00 contract is `cozy media register-site <media-file>
--publication <dir> [--target <resource-id>] [--dry-run]`, with explicit
descriptor `articleMedia.articleIdentity`, `publicationProfile`, and selected
resource association. It requires exact-locale deterministic owner-bundle
merge, complete preflight, one real-root lock, and atomic replacement. SmartDox
records remain provider-neutral and contain no Cozy internals. The phase
excludes `cozy bok publish-media`, BoK scan/build/repository/staging
dependencies, arbitrary target scans, direct skill/manual registry edits, media
generation/upload/site deployment, coupled deployment, and implicit host
fallback.

Primary references:

- `docs/phase/phase-27.md`
- `docs/phase/phase-27-checklist.md`
- `docs/phase/phase-26.md`
- `docs/phase/phase-26-checklist.md`
- `docs/design/article-media-publication.md`
- `docs/spec/article-media-publication.md`
- `docs/design/smartdox-site-media-registration.md`
- `docs/spec/smartdox-site-media-registration.md`

### Phase 28: Project Configuration and Profile Resolution

Status: closed. AM28-00 and AM28-01 are complete.

Purpose and boundaries:

- freeze the special `simplemodeling.org` `smartdox-site` boundary without
  changing standard-BoK or Phase 27 production behavior;
- discover the nearest direct non-symlink project `conf/cozy/config.yaml`
  without Git and expose deterministic configuration provenance;
- separate publication workflow selection, media publication destinations,
  and audiovisual credit-profile selection;
- support shared project credit/publication profiles while retaining
  package-local, standalone, and explicit override compatibility; and
- require explicit top-level publication-profile selection, discovered
  project kind, and resource-level article-media opt-in.

The approved 2026-08-12 split kept the first delivery unit and source history
as Phase 28. Its conservative estimate was 4–6 hours at minimum xhigh effort.
The existing design/spec documents are the frozen AM28-00 authority, and
AM28-00/AM28-01 implementation review and completion evidence are complete;
the Phase ledger remains operational rather than normative.

Primary references:

- `docs/phase/phase-28.md`
- `docs/phase/phase-28-checklist.md`
- `docs/design/simplemodeling-org-wip-article-media.md`
- `docs/spec/simplemodeling-org-wip-article-media.md`

### Phase 28.1: WIP Local Article Media Registration

Status: closed. AM28-02 implementation, focused validation, fifth-article
JA/EN WIP acceptance, and independent review are complete.

Purpose and boundaries:

- stage normalized, hash-verified, exact-locale local MP4s beneath disposable
  `website.d` through a supported provider-neutral Cozy command;
- emit local WIP video and infographic records without spoofing published
  YouTube or production QA evidence;
- preserve unrelated registry data through preflight, drift detection,
  rollback, and atomic replacement;
- reject symlinks, broad roots, unsafe destinations, stale identities, locale
  fallback, and opposite-locale leakage; and
- perform no upload, network publication, deploy, direct registry edit, or
  standard-BoK rerouting.

This reusable capability is estimated at 4–6 hours at minimum xhigh effort.
SimpleModeling.org script integration and rendered-card acceptance are left to
Phase 28.2.

Primary references:

- `docs/phase/phase-28.1.md`
- `docs/phase/phase-28.1-checklist.md`
- `docs/phase/phase-28.md`

### Phase 28.2: SimpleModeling.org Part 5 Integration and Regression

Status: closed. This final split unit completed AM28-03 and AM28-04 with
accepted Part 5 runtime, full executable regression, independent review, and
ledger-convergence evidence.

Purpose and boundaries:

- add SimpleModeling.org root configuration, shared profiles, and explicit
  Part 5 article-media bindings using the completed Phase 28 contract;
- wire `etc/runweb-wip.sh` only through supported Cozy/Dox product commands;
- use `development-process/object-modeling` as the deterministic JA/EN test
  driver and render introduction cards linking each locale's infographic and
  playable local video beneath `website.d`;
- verify admitted-artifact hashes, exact-locale behavior, repeat generation,
  and no opposite-locale leakage even when Part 5 is outside five visible card
  slots; and
- regress Phase 27 external-YouTube production, package/standalone behavior,
  and standard-BoK repository/publication placement.

This final split unit is estimated at 3–5 hours at minimum high effort. Actual
Part 5 WIP requires no YouTube publication; production acceptance remains a
separate evidence-backed path and listening may remain pending as non-gating
evidence.

Primary references:

- `docs/phase/phase-28.2.md`
- `docs/phase/phase-28.2-checklist.md`
- `docs/phase/phase-28.1.md`
- `docs/design/smartdox-site-media-registration.md`
- `docs/spec/smartdox-site-media-registration.md`

### Phase 29: Project-Owned Site BoK Metadata Finalization

Status: closed.

Purpose and boundaries:

- add a public `cozy bok finalize-metadata` boundary for an already generated
  project-owned site;
- reuse Cozy's canonical KnowledgeSource, RDF graph-summary, and
  component-reference normalization without invoking a full `cozy bok build`;
- preserve project-owned SmartDox, Antora, Arcadia, media-registration, direct
  asset, upload, and deployment orchestration;
- make finalization failure-atomic, deterministic, and limited to an explicit
  machine-metadata mutation set; and
- use SimpleModeling.org WIP and production wrappers as the acceptance driver,
  proving that their special site processing remains intact while Textus BoK
  receives a complete compatible handoff.

This Phase is estimated at 4–6 hours at minimum high effort. It does not move
SimpleModeling.org site generation into Cozy and does not add new Textus BoK
resource schemas.

Primary references:

- `docs/phase/phase-29.md`
- `docs/phase/phase-29-checklist.md`
- `docs/phase/phase-14.md`
- `docs/phase/phase-22.md`
- `docs/phase/phase-28.2.md`

### Phase 34: BoK Metadata Input Admission Hardening

Status: closed.

Purpose and boundaries:

- admit configured BoK source paths only after canonical project-root and
  symlink-safe validation;
- validate glossary and component-reference resources unconditionally before
  they can be staged or declared by a KnowledgeSource manifest; and
- preserve Phase 29's public finalization surface, failure atomicity, metadata
  allowlist, and prohibition on site-build or project-workflow execution.

This Phase owns and addresses `CPB-29-01` and `CPB-29-02` from the Phase 29
full review. BOK34-01 and BOK34-02 were provisionally accepted in Cozy commits
`e1a6416457d5692513741f686c7e1a34a56d390e` and
`c464d7788e939d4987c79250c27df76ee40b626d`; normal closure repair
`CPB-BOK34-001` and exceptional closure repair `CB-P34-CFB2-001` were
provisionally accepted
with focused invocation `52873-20260824T043314Z` (`testOnly cozy.CozyBokSpec
cozy.CozyBokMetadataFinalizationSpec`, 16 succeeded/0 failed/0 aborted, SBT 0,
wrapper 0, lock released), and the fresh focused re-review returned
`FOCUSED_PASS` with no Current Boundary Blocker, Hygiene, or Development
Candidate finding. CFB2 permits a safely absent in-project source only during
configuration resolution; actual Build admission remains strict. The final
official full Cozy test wrapper invocation `58874-20260824T044406Z` then
reported 1,369 total, 1,364 succeeded, 5 failed, 8 canceled, 99 suites
completed, and 0 aborted; SBT and wrapper exit codes were 1 and the lock was
released. All 5 failures are `cozy.bok.CozyBokSpec` actual-Build scenarios
using the default `src/main/doxsite` without making its local fixture:
configured Textus image, Arcadia, production direct assets, unrelated
YAML/direct assets, and the default production RDF missing-artifact policy.
Strict actual-Build admission remains correct. CFB3 then added local
`src/main/doxsite` fixtures in all five scenarios without changing production
behavior or adding an external project dependency. Valid focused evidence is
invocation `85555-20260824T054332Z`, exact command
`testOnly cozy.bok.CozyBokSpec`, with 60 succeeded/0 failed/0 canceled, one
suite, SBT and wrapper 0, and lock released; the fresh focused re-review was
`FOCUSED_PASS` with no findings and preserved CFB2 safe absence at
configuration time plus strict actual-Build admission. The candidate final
full Cozy `test` receipt `22693-20260824T094231Z` reported 1,376 succeeded, 0
failed, 8 canceled, 100 suites, and 0 aborted; SBT and wrapper exit codes were
0 and the lock was released. Phase 34 is closed; no Phase 35 successor work is
started and no SmartDox/Textus consumer execution or acceptance is claimed.
It does not repeat SmartDox literal-label work or generated-site runtime
acceptance: SmartDox Phase 8 `LITERAL8-03` and Textus BoK consumer acceptance
remain separate and are not evidence this Phase performs or claims.

Primary references:

- `docs/phase/phase-34.md`
- `docs/phase/phase-34-checklist.md`
- `docs/phase/phase-29.md`

### Phase 35: BoK Executable-Spec Source Fixture Self-Containment

Status: superseded; not started.

Purpose and boundaries:

- preserve CFB2's configuration-time safe-absence admission and strict
  actual-Build source admission;
- make only actual-Build executable-spec source fixtures self-contained local
  safe sources, or revise the stated behavior after rules/spec/design work;
- specify the exact future behavior in rules, spec, and design before any
  implementation; and
- keep SmartDox/Textus consumer acceptance separate from this Cozy correction.

This former successor for the Phase 34 final full-suite executable-spec fixture
regression is superseded by CFB3, which resolved its proposed fixture scope in
P34. Its historical boundaries must not weaken lexical, canonical, symlink,
outside-root, or strict actual-Build rejection, and no downstream site-build,
external SimpleModeling.org source, or SmartDox workaround was used. All Phase
35 items remain unexecuted; no Phase 35 implementation is started by this
record.

Primary references:

- `docs/phase/phase-35.md`
- `docs/phase/phase-35-checklist.md`
- `docs/journal/2026/08/2026-08-24-phase-34-development-candidates.md`

### Phase 30: Unified Storyboard and Three-Gate Video Review Workflow

Status: COMPLETE; explicit single-Phase execution closed 2026-08-26.

Purpose and boundaries:

- replace source-managed dialogue `script.json` on the new path with one
  versioned Storyboard contract;
- use `storyboard.md` for human authoring and content review and
  `storyboard.json` for external machine input/output;
- parse both representations into one typed Cozy `Storyboard` with lossless,
  deterministic conversion and common validation;
- make `storyboard.md` the normal, required content-review gate;
- allow image-backed visual-story slides only when individual PNG frames,
  diagrams, layout, or image selection need separate inspection;
- keep PowerPoint generation in the Dox/presentation boundary while Cozy owns
  normalized review evidence, identities, and stale-input rejection;
- build a confirmation video from the approved Storyboard separately from the
  final video, with separate output identities and lifecycle state;
- reuse unchanged audio and render chunks when their scene inputs are
  unchanged, while retaining deterministic invalidation for changed inputs;
- build the final video only after the accepted confirmation video and
  production settings in `video.yaml`; and
- retain a separate final-review gate for the final MP4 and rendered-video
  evidence. A video-derived review PPTX is an explicit special-purpose output
  for distribution, meeting, handoff, or archive use only.

The required workflow is:

```text
storyboard.md review
  -> optional image-backed visual-story review
  -> confirmation video review
  -> final video and rendered-video evidence review
```

The Phase was estimated at 10–15 hours at recommended high effort. The user
explicitly authorized one long-running Phase without splitting it into child
phases. Storyboard schema/Markdown/JSON, optional visual-story review evidence,
and confirmation/final build plus final-review integration are internal Steps
`P30-01`, `P30-02`, and `P30-03`, preceded by authorization and specification/
design foundation Step `P30-00`. Encoding policy profiles remain Phase 31's
concern. This closed delivery shape does not authorize a successor Phase,
external repository mutation, or Dox/PPTX/SmartDox/Textus runtime acceptance.

Primary references:

- `docs/phase/phase-30.md`
- `docs/phase/phase-30-checklist.md`
- `docs/spec/video-storyboard.md`
- `docs/design/video-storyboard.md`
- `docs/journal/2026/08/2026-08-26-phase-30-single-phase-authorization.md`

### Phase 36: Common Visual Page and Cross-Media Presentation Contract

Status: COMPLETE; VIS36-01 through VIS36-06 are DONE. P36-06's closed
Cross-media Review route is accepted in
`245ec94dccc8abcf81cb810cd0630d91ebb15e05`; its representative article-summary
fixture and separate test-image inspection are recorded in the Phase 36
checklist. The independent Phase review, bounded duplicate-JSON repair, and
focused closure re-review are complete. Phase 37 is complete under its
separate release closure.

Purpose and boundaries:

- define one normalized Visual Page carrying a one-screen Presentation
  Semantics IR: a typed Logical Pattern, semantic node/Relation graph,
  separately selected Visual Pattern, parameters, assets, sources, language,
  and stable identity;
- use the same Visual Page contract for one article-summary presentation slide
  and the displayed screen of one video Storyboard scene;
- define a versioned Visual Pattern Catalog and profile/template binding while
  keeping coordinates, fonts, and renderer object identities outside the
  semantic IR;
- implement the P36-03B versioned business-binding contract as a strict
  direct-file JSON boundary: bind every resolved Visual Pattern exactly once,
  use the canonical `knowledge`, `nodes`, `relations`, `assets`, and
  `parameters` semantic slots, retain only opaque physical-slot tokens, and
  derive deterministic binding identity without invoking a renderer;
- implement P36-03C as a separately closed `visual-page-v1` presentation
  branch with fixed catalog/binding renderer argv, canonical v2 renderer and
  review evidence, and explicit existing receipt inputs while leaving the
  legacy Slide IR route unchanged;
- define versioned closed Logical Pattern and semantic Relation catalogs so
  visually identical arrows retain distinct `next`, `causes`, `depends-on`,
  `enables`, or `maps-to` meaning;
- allow multiple compatible Visual Patterns for one logical graph without
  changing its semantic identity, while keeping coordinates, fonts, colors,
  Shape kinds, and renderer object IDs below the Visual Pattern boundary;
- provide human-reviewable restricted Markdown and structured YAML/JSON as
  lossless serializations of the same normalized Visual Page identity;
- replace `cozy.slide-ir.v1` as the future semantic authority through an
  explicit, diagnostic compatibility or migration path rather than silent
  reinterpretation;
- keep narration, timing, transition, and audiovisual review in the video
  Storyboard workflow;
- bind Visual Page, catalog, parameters, binding, template, renderer, and
  selected assets into Media Package receipts, review state, and stale-input
  rejection; and
- keep PPTX, slide PNGs, video frames, montage, renderer manifests, and video
  outputs as generated delivery or review artifacts.

Phase 36 starts only after Phase 30 closes its active video Storyboard
contract. VIS36-01 through VIS36-06 are DONE. Its accepted Cross-media Review
route verifies currentness/identity only, including strict rejection of
duplicate JSON object fields before decode; it does not expand Phase 30.
Phase 37 is complete under its separate release closure. Subject/Explanation
Pattern composition and multi-slide/multi-scene projection are accepted Cozy
contracts; external consumer acceptance remains separate.

Primary references:

- `docs/phase/phase-36.md`
- `docs/phase/phase-36-checklist.md`
- `docs/spec/media-package.md`
- `docs/design/media-package-operation.md`
- `docs/journal/2026/08/2026-08-26-presentation-semantics-ir-phase-36-37.md`

### Phase 37: Logical Explanation Composition and Media Projection

Status: COMPLETE. The Phase 37 release closure records the accepted logical
explanation composition and media projection contract.

Purpose and boundaries:

- define Subject Pattern as the typed logical structure of what is explained
  and Explanation Pattern as the independently selected Narrative / Argument
  strategy by which it is developed for an audience and purpose;
- deterministically validate, normalize, and copy one selected subject,
  explanation pattern, typed parameter set, and explicitly authored ordered
  explanation steps into an ordered, medium-neutral Explanation Step plan
  retaining the authored typed Logical Patterns and semantic Relation graphs;
- introduce the closed authored `cozy.explanation-projection-map.v1` between
  Plan and final Projection with independent page and scene mappings and no
  resource, renderer, layout, timing, narration, or approval state;
- project Explanation Steps independently into multiple Visual Pages for a
  presentation and multiple Storyboard scenes containing Visual Pages for
  video, without requiring equal slide and scene counts;
- require explicitly named `--explanation-catalog` and
  `--presentation-catalog` companions, bind the P36 logical-catalog identity
  in Plan, and bind both P36 logical and full presentation-catalog identities
  in the final receipt without discovery configuration;
- define `expand` as deterministic validation, normalization, and copying of
  explicitly authored Composition steps and their Logical Pattern/Relation
  graphs into ordered Plan steps; it never generates or infers those graphs.
  The `product-overview`, `product-mechanism`, and `problem-solution` cases
  preserve their authored typed roles and Relations;
- keep subject analysis, pattern selection, and parameter authoring with humans
  or AI while Cozy owns deterministic validation, normalization/copying,
  projection, identity, and stale-input rejection;
- admit `software-product` as the first representative Subject Pattern,
  `product-overview` with `vision`, `goal`, `context`, `use-case`, and
  `main-scenario` as the first representative Explanation Pattern, and
  `product-mechanism` as the relationship from goals/use cases to realization
  mechanisms; and
- preserve logical composition, Visual Page, Storyboard, PPTX, and MP4 as
  distinct authority or artifact layers;
- use the authority chain `Narrative / Argument Pattern -> Logical Pattern +
  Relation graph -> Visual Pattern -> renderer binding`, never deriving
  semantic meaning from PowerPoint arrows or Shapes;
- define a reusable Narrative / Argument catalog spanning problem/solution,
  current/target, observation/insight/implication, claim/evidence,
  why/what/how, input/process/output, strategy/execution/outcome, and related
  forms while keeping the Phase 37 acceptance subset bounded; and
- keep the IR renderer-neutral enough for later HTML, infographic, article
  figure, Mermaid/PlantUML, and SVG renderers without making them Phase 37
  acceptance requirements.

Phase 37 started only after Phase 36 accepted the common Visual Page and
cross-media display contracts. The user-authorized P37-01B documentation
repair established the P37-01 design/specification foundation; later accepted
Steps implemented and specified direct-file composition, expansion, and
projection. The Phase full review closed `CPB-P37-001` through
`CPB-P37-005` in one bounded repair cycle and a focused closure re-review.
The release closure binds full Cozy validation and status synchronization. No
publication, push, or downstream consumer acceptance is claimed.

Primary references:

- `docs/phase/phase-37.md`
- `docs/phase/phase-37-checklist.md`
- `docs/phase/phase-36.md`
- `docs/spec/media-package.md`
- `docs/design/media-package-operation.md`
- `docs/journal/2026/08/2026-08-26-presentation-semantics-ir-phase-36-37.md`

### Phase 38: Generated BoK Knowledge Boundary

Status: COMPLETE. BOK38-01 through BOK38-07 are complete under the accepted
Phase closure; Phase 37 remains closed.

Purpose and boundaries:

- make `src/main/doxsite` the public human-readable SmartDox knowledge source
  instead of a mixed source/generated-machine-input root;
- keep durable article-media packages and the publication registry in
  `src/main/media` and `src/main/publication` respectively;
- generate effective RDF, JSON-LD, graph-summary metadata, the standard
  Manual, the History dashboard, and the standard UI during the Cozy build;
- stop scaffolding or requiring project-local `doxsite/manual`, `history`,
  `rdf`, `metadata`, and a copied standard Antora UI bundle;
- derive graph nodes and edges from SmartDox, project, publication, CNCF
  component-reference, and SIE evidence, including registered component nodes
  that previously required a duplicate source graph overlay;
- retain an absent-by-default `src/main/extensions/rdf` boundary only for
  explicit non-derived project ontology, schema, or graph declarations;
- classify public knowledge by semantic subject rather than notes/design/spec
  lifecycle stage, leaving repository operation, journal, design, and
  specification authority under `docs/`; and
- accept `/Users/asami/src/Project2026/bok-knowledgehub` as the driver project
  in its reorganized final layout without restoring legacy source paths.

Phase 38 is COMPLETE. Its paired source-boundary design/specification,
scaffold/doctor/configuration alignment, generated outputs, driver acceptance,
full validation, independent review, and release closure are recorded in its
canonical Phase documents. No publication, push, or downstream consumer
acceptance is claimed.

Primary references:

- `docs/phase/phase-38.md`
- `docs/phase/phase-38-checklist.md`
- `docs/design/bok-metadata-finalization.md`
- `docs/spec/bok-metadata-finalization.md`
- `docs/design/bok-sie-integration-contract.md`
- `docs/design/bok-sie-information-handoff.md`
- `/Users/asami/src/Project2026/bok-knowledgehub/STRUCTURE.md`

### Phase 39: PDF Command Contract and Semantics

Status: COMPLETE. Phase 38 and Phase 39.1 are closed.

Purpose and boundaries:

- make `cozy pdf --help` display command help rather than treating `--help` as
  an input document;
- clarify the relationship between PDF `--latex-format` and media `--profile`,
  including enumeration, validation, diagnostics, and compatibility.

Handwritten heading numbers are explicitly outside this Phase. Source headings
remain unnumbered and the renderer owns automatic numbering. Phase 39 does not
start until Phase 38 closes or the user explicitly changes active-Phase order.

Phase 39 defines and freezes the Cozy PDF command contract. It does not own
working-directory portability, selected-runtime discovery, launcher classpath
resolution, or cross-directory driver acceptance; those belong exclusively to
the ordered child Phase 39.1. Markdown image admission and PDF receipt
semantics are deferred as `DEV-012`: SmartDox owns the image model, and a
future separately planned integration Phase owns any receipt contract.

Primary references:

- `docs/phase/phase-39.md`
- `docs/phase/phase-39-checklist.md`
- `/Users/asami/src/Project2026/bok-knowledgehub/src/main/media/architecture/knowledgehub-component-architecture/review/cozy-gaps.yaml`

### Phase 39.1: Cozy Launcher PDF Portability

Status: COMPLETE. This ordered child closes the selected-runtime discovery and
supported-working-directory portability boundary without changing Phase 39
PDF command semantics.

Purpose and boundaries:

- discover the configured Cozy runtime and classpath consistently from every
  documented project working directory;
- remove the project-root `Runtime / fullClasspath` failure and package-root
  workaround while preserving the accepted Phase 39 command contract;
- prove source identity, artifact semantics, and receipt identity across the
  repository root, media package root, and each other documented project CWD;
  and
- use KnowledgeHub only as a read-only driver with isolated temporary outputs.

Phase 39.1's primary implementation owner is `cozy-launcher`. It excludes
image syntax, command help, format/profile meaning, receipt semantics, driver
source/configuration mutation, Textus BoK verification, publication, upload,
and downstream consumer acceptance.

Primary references:

- `docs/phase/phase-39.1.md`
- `docs/phase/phase-39.1-checklist.md`
- `/Users/asami/src/Project2026/bok-knowledgehub/src/main/media/architecture/knowledgehub-component-architecture/review/cozy-gaps.yaml`

### Phase 40: Article and Summary Slide PDF Generation and Currentness

Status: COMPLETE. This Phase follows the accepted SmartDox Phase 9
article-media PDF contract and has its distinct local release commit.

Purpose and boundaries:

- make localized article and summary-slide PDFs first-class Cozy media-package
  outputs with deterministic generation, review evidence, and currentness;
- keep any renderer-owned PPTX internal and outside public registration or
  delivery;
- freeze the accepted SmartDox PDF role bindings without mutating a site
  registry; and
- hand off current PDF resources and receipts to Phase 40.1 for normal/WIP
  registration.

Phase 40 owns PDF generation/currentness, not a new explanation-review
interface or site registration. Its ordered child Phase 40.1 owns registration;
Phase 41 instead owns a repository-controlled Visual Page fixture for its
separate integrated review HTML.

Primary references:

- `docs/phase/phase-40.md`
- `docs/phase/phase-40-checklist.md`

### Phase 40.1: Article and Summary Slide PDF Registration and Driver Acceptance

Status: COMPLETE. Phase 40 is closed. This ordered child completes the
normal/WIP registration contract, current full Cozy validation, independent
Phase review, and local release closure.

Purpose and boundaries:

- register only accepted current PDF roles through normal and WIP SmartDox site
  routes with exact locale and atomic preservation of existing records;
- record the selected SimpleModeling.org driver without fabricating its absent
  PDF/summary-slide authority; defer its Article 8 operational acceptance as
  post-Phase-42 `P401-DC-001`; and
- consume, rather than redefine, Phase 40's PDF resource/receipt/currentness
  handoff.

Phase 40.1 excludes PDF generation and receipt semantics, public PPTX,
SmartDox schema/projection work, `DEV-012`, editorial work, video regeneration,
publication, deployment, upload, push, and series backfill.

Primary references:

- `docs/phase/phase-40.1.md`
- `docs/phase/phase-40.1-checklist.md`

### Phase 41: Explanation Structure Review HTML

Status: closed. It follows Phase 40.1 closure, uses a repository-controlled
accepted Visual Page fixture, and does not change an earlier Phase boundary.

Purpose and boundaries:

- generate one deterministic, self-contained review HTML that shows the
  selected Explanation Pattern, ordered Steps, and Step-to-Page mapping;
- show every page's Logical Pattern, semantic nodes, typed Relations, Visual
  Pattern, and parameters in the same overview;
- reuse the accepted Phase 36/37 semantic authorities without inference or a
  parallel IR;
- keep HTML/CSS/inline-SVG layout below the Visual Pattern boundary and make
  the HTML review evidence rather than a renderer or authoring authority;
- bind every consumed input, preview renderer/profile, and HTML identity in a
  currentness receipt; and
- preserve the existing per-page `cozy media visual-page preview` unchanged.

Phase 41 excludes semantic authoring, pattern selection, slide/PDF/video
replacement, Web hosting, publication, upload, deployment, and public PPTX
delivery. Its repository-controlled Visual Page fixture is a driver, not
semantic input authority.

Its local closure records the mandatory Phase review, two bounded focused
closure reviews, and final serialized Cozy validation (`91007-20260830T053008Z`:
1,597 succeeded, 0 failed, 121 suites). No push, publish, deployment, or
downstream consumer acceptance is claimed.

Primary references:

- `docs/phase/phase-41.md`
- `docs/phase/phase-41-checklist.md`
- `docs/journal/2026/08/2026-08-29-explanation-structure-review-html.md`
- `docs/journal/2026/08/2026-08-30-phase-41-hygiene-follow-up.md`

### Phase 42: Document Project Contract Kernel and Workflow Instance

Status: complete. It is the first child of the 2026-08-31 approved Phase 42
split, follows Phase 41, and does not change any active, closed, or earlier
planned Phase boundary.

Purpose and boundaries:

- establish the Content Core authority boundary, public Document Project
  schemas, command/scaffold grammar, and compatibility diagnostics;
- resolve a reusable logical-operation DAG into one Workflow Instance through
  deliverable, profile, provider, and workspace bindings;
- make authorities, plans, candidates, review projections, deliverables, and
  receipts first-class Work Products with typed completion criteria; and
- produce the accepted frozen contract/model handoff for Phase 42.1 without
  generating state, review/dashboard output, or exercising external drivers.

Phase 42 retains the expensive public-contract reasoning kernel. It excludes
evidence-derived state, append-only attempt persistence, stale propagation,
review/dashboard rendering, and driver acceptance, which belong to Phase 42.1;
it also excludes semantic invention, a general scheduler or daemon, arbitrary
command descriptors, dashboard write-back, replacement of existing media or
review authorities, implicit workspace mutation, and legacy article migration.

DP42-01 and DP42-02 are accepted locally in
`6fa01ac3687d66a8a24b0f20ec6c1d8b3b597729` and
`a26f32d4c96fc1c35404f91ad1b18ee57cf99406`. The mandatory Phase review's
`CPB-42-001` has a focused validation/re-review closure. Final serialized Cozy
validation `33960-20260831T101434Z` passed (1,619 succeeded, 0 failed, 122
suites; SBT/wrapper 0 and lock released). Phase 42.1 has since completed its
separate evidence, review-projection, and bounded-driver closure.

Primary references:

- `docs/phase/phase-42.md`
- `docs/phase/phase-42-checklist.md`

### Phase 42.1: Document Project Evidence, Review Projection, and Driver Acceptance

Status: complete locally. It is the ordered second child of the approved Phase
42 split. It consumed the frozen contract/model handoff without reopening it;
its final local closure makes no external consumer claim.

Purpose and boundaries:

- derive completion coverage, currentness, review decision, and operation
  readiness from exact source, receipt, review, and append-only attempt
  evidence rather than mutable progress fields;
- generate deterministic `core-review.html`, `video-review.html` where active,
  and the self-contained Workflow, Work Product matrix, and Work Product detail
  dashboard views; and
- accept the same logical workflow in a standalone directory and one
  non-Article-8 BoK-hosted or isolated driver without changing Article 7 or
  implicitly registering, building, publishing, deploying, or uploading the
  host workspace.

Phase 42.1 was the lower-cost execution child. It consumed rather than
redefined the Phase 42 public kernel, and excluded semantic invention, a
general scheduler or daemon, arbitrary command descriptors, dashboard
write-back, replacement of existing media or review authorities, implicit
workspace mutation, and legacy article migration.

Primary references:

- `docs/phase/phase-42.1.md`
- `docs/phase/phase-42.1-checklist.md`
- `docs/notes/document-project-workflow-management-specification-proposal.md`
- `docs/journal/2026/08/2026-08-30-document-project-content-core-direction.md`

### Phase 43: Logical UI Model and Review HTML

Status: complete locally. Phase 43 follows the accepted Phase 42.1 closure and
introduces a platform-neutral Logical UI Model before Flutter or another
target-framework generator.

Purpose and boundaries:

- bind Application Core and Business/System/UI UseCases to exact public CML/
  CNCF Component identities without creating a parallel domain model;
- define UseCase-to-Screen Projection and Logical Screen Composition;
- freeze the minimum closed Purpose, Display, and Interaction Pattern
  vocabularies required by a representative SalesOrder driver;
- project Datatype, Value, DbC, Powertype, and StateMachine meaning while
  keeping domain, Workflow, and UI interaction state distinct;
- generate deterministic self-contained Logical UI Review HTML with coverage,
  reachability, authority, validation, lifecycle, failure, and currentness
  diagnostics; and
- accept one repository-controlled SalesOrder fixture through focused/full
  Cozy validation and independent Phase review.

Independent full Phase review receipt `P43-FULL-REVIEW-001` is `PASS` with zero
Current Phase Blockers. Final serialized Cozy validation receipt
`P43-FINAL-TEST-013`, invocation `86897-20260901T171129Z`, completed
successfully with 1,677 succeeded, 126 suites completed, and 0 failed/aborted;
SBT and wrapper exits were 0. The local Phase release commit binds this
accepted closure; no commit SHA is recorded before that commit exists.

Phase 43 excludes Flutter, target widgets, URL routing, target state-management
libraries, REST/Form API client generation, application packaging, generated
binaries, publication, deployment, and external-driver mutation. A later
Policy plus target-generation phase may consume its accepted Logical UI Model
only after Phase 43 closes. That successor owns a `presentation` Subcomponent
with independent Component/CAR identity. It is a reusable multi-application-
kind Flutter development environment with separate versioned application-kind
and Web/iPhone/Android/Desktop target-platform profiles,
generator/completion ownership, platform artifact production, self-contained
manuals, artifact inventory, compatibility, licenses, Help/MCP, and
provenance/integrity resources. Its terminal development result is a
deterministic verified CAR; Component Repository publication is the subsequent
product-distribution operation. Acquiring the CAR must be sufficient to
inspect, verify, select, extract, and prepare distribution of its platform
artifacts without the generating workspace. Running the CAR under CNCF exposes
authorized Help, Manual, MCP, identity, compatibility, provenance, and artifact
information. An admitted Web target supports both external-server export and
CNCF-hosted direct Web publication. An explicit parent/child Web-exposure
binding lets the parent Component publish the connected Presentation
Subcomponent's internal Web app without transferring bundle ownership or
backend Operation ownership. No Flutter business, mobile/desktop platform
execution, deployment, or official-distribution Component Operation is
introduced. Exact mobile artifact or desktop
installer/package extraction and official platform-channel distribution are
separate downstream operations; CAR publication or discovery must not perform
them implicitly.

Primary references:

- `docs/phase/phase-43.md`
- `docs/phase/phase-43-checklist.md`
- `docs/notes/logical-ui-model-specification-proposal.md`
- `docs/journal/2026/09/2026-09-01-logical-ui-model-direction.md`

### Phase 44: SimpleModeler Concurrent Generation Isolation

Status: complete locally. Phase 44 separated a failed full Cozy validation
boundary from the behavior-preserving 2026-09-02 Hygiene Resolution Batch and
repaired its confirmed upstream shared-state cause.

Purpose and boundaries:

- replace SimpleModeler's process-global clear/register/resolve registry
  dependence with generation-request-owned declared-type resolution;
- prove that simultaneous different-model transformations in one JVM cannot
  observe or replace each other's type state;
- preserve sequential generated-source and type-resolution compatibility;
- establish concurrent generation as a supported foundation for future
  Web/service-hosted Cozy operation; and
- validate the correction through focused upstream/downstream generation
  coverage, a normal-parallel full Cozy validation, and independent Phase
  review before unblocking the Hygiene batch.

Phase 44 excludes Media, BoK, Logical UI, Visual Page, Storyboard, PDF,
publication, deployment, persistence-metadata reclassification, implementation
of a Web endpoint, and external-driver mutation. Disabling Cozy test
parallelism or serializing the whole application is not an accepted repair.
The independent final Hygiene review required only a bounded Scala-header
maintenance repair and fresh focused re-review. The post-review normal-parallel
full Cozy gate `P44-HYG-FINAL-VAL-001` / `86195-20260902T004624Z` passed with
1,677 succeeded, 126 suites, and 0 failures, resolving the batch in the same
local closure commit. No remote publication, upload, push, deployment, or
external-driver mutation is claimed.

Primary references:

- `docs/phase/phase-44.md`
- `docs/phase/phase-44-checklist.md`
- `docs/journal/2026/09/2026-09-02-hygiene-resolution-batch-handoff.md`

### Phase 45: Document Project v2 Authoring Contract and Content Core Acceptance

Status: complete. P45-01, Versioned Authoring Contract, is complete under
`P45-01A-VAL-008` (49 focused Document Project specs passed) and focused
closure review 3 (no actionable findings; `CB-P45-RR-001` closed). P45-02,
Content Core candidate/acceptance, is complete after the exceptional Terra
xhigh full recovery review, the bounded `CPB-P45-003` writer-lock-precedence
repair, and focused convergence re-review. Final serialized Cozy validation
`P45-FINAL-VAL-011` / `67794-20260902T164202Z` passed 1,695 tests in 126
suites with 0 failures. The former 14–20 hour Phase 45 plan was split on
2026-09-02; this retained first Phase follows Phase 44 closure. It replaces the
unoperated v1 kernel with a closed v2 authored descriptor and implements the
AI-assisted Content Core candidate, feedback, revision, provenance, explicitly
selected provider operation, and explicit human-acceptance loop. The
pre-existing read-only dashboard may show selected `article-review-html` as
`No action: contract-only in Phase 45`; this adds neither a renderer/CLI/output
nor an action capability. It retains neither a v1 reader nor a
migration/compatibility mode.

### Phase 45.1: Document Project Review Projections and User Action Dashboard

Status: complete locally after Phase 45. It exclusively delivered new
first-class article/video review projections, Phase 41 explanation review
consumption, and the expanded user-oriented dashboard with explicit
optional-deliverable and safe-operation selection. Review/dashboard HTML is
deterministic, self-contained, read-only evidence and does not become semantic
authority. Independent Phase review plus focused closure re-review converged,
and final Cozy validation `P451-FINAL-VAL-001` / `40446-20260903T040445Z`
passed 1,707 tests in 126 suites with 0 failures. No Phase 45.2, Article 8,
publication, deployment, upload, push, provider execution, or external
consumer acceptance is claimed.

### Phase 45.2: Document Project Alignment and Article 8 Local Acceptance

Status: complete locally after Phase 45.1. It completed Japanese/English and
per-artifact alignment, shared-infographic currentness, and one Article 8 local
driver acceptance through a safe normal `index.dox` source projection. The
separately granted SimpleModeling.org update root was limited to the selected
driver. The whole sequence excludes v1 compatibility or migration, retrofitting
Article 7 or earlier articles, autonomous semantic acceptance, a general
scheduler or remote workflow service, publication, deployment, upload, push,
registration, and external-service mutation.

Primary references:

- `docs/phase/phase-45.md`
- `docs/phase/phase-45.1.md`
- `docs/phase/phase-45.2.md`
- `docs/journal/2026/08/2026-08-30-document-project-content-core-direction.md`

### Phase 46: Content Core Logical Presentation Semantics

Status: complete. Phase 46 followed the closed Phase 45.2 sequence and
corrected the semantic-traceability gap without reopening its history.

Purpose and boundaries:

- make Content Core explicitly own the complete Story Flow and each local
  Explanation Structure;
- reuse Phase 37 Explanation Pattern/ordered Steps and Phase 36 Logical
  Pattern/semantic-node/typed-Relation contracts rather than introducing a
  parallel page grammar;
- carry the whole presentation-semantics boundary through one immutable typed
  aggregate instead of generic maps or loose multi-parameter handoffs;
- reject unknown, lossy, unbound, incompatible, or ambiguous semantic content
  with structured diagnostics rather than success placeholders;
- freeze a versioned deterministic logical-to-visual Projection Policy and
  exact identity/currentness inputs; and
- produce the accepted typed handoff consumed by Phase 46.1.

Phase 46 excludes slide, video, or integrated review rendering; automatic
semantic inference or acceptance; permanent permissive aliases; publication,
deployment, upload, push, and external effects. It was implemented as the
public-contract kernel using `gpt-5.6-terra / xhigh` at the parent boundary and
lower-cost registered implementation/review roles where the contract was fully
frozen.

### Phase 46.1: Cross-Media Logical Projection and Cozy-Local Closure

Status: complete. It consumed rather than redefined the accepted Phase 46
contract.

Purpose and boundaries:

- project the same Story Steps and Explanation Structures independently into
  slide Visual Pages and video Storyboard scenes;
- generate one deterministic self-contained confirmation HTML that exposes
  Story Flow, local Logical Pattern/Relations, Visual Pattern selection, and
  article/slide/video mapping together;
- bind semantic, policy, mapping, renderer, source, asset, and output
  identities while proving semantic coverage separately from currentness;
- reject placeholder success for declared semantics that cannot be normalized
  or projected; and
- exclude the separately created Article 8 driver work without changing Article
  7 or earlier content or leaking private Document Project state into public
  source.

Phase 46.1 completed as an approximately six-hour lower-cost execution Phase
using `gpt-5.6-luna / xhigh`, with Terra high used for the mandatory full
Phase review. It excludes contract redefinition, automatic semantic acceptance,
Article 8 driver promotion/acceptance/confirmation, publication, registration,
deployment, upload, push, and external-service mutation.

Primary references:

- `docs/phase/phase-46.md`
- `docs/phase/phase-46.1.md`
- `docs/notes/document-project-logical-presentation-projection-specification-proposal.md`
- `docs/journal/2026/09/2026-09-04-document-project-logical-presentation-projection-decision.md`

### Phase 31: Video Encoding Policy Profiles

Status: complete; VP31-01 through VP31-03 are complete.

Purpose and boundaries:

- establish lightweight 1280x720, 18 fps, CRF 32 output as the default Cozy
  video baseline;
- add `renderer.policy: lightweight|standard|quality` for coarse encoding
  intent while allowing explicit fields to override individual values;
- separate encoding policy from composition strategy, renderer engine,
  visual-effect profile, and narration configuration;
- apply effective CRF and x264 preset to Remotion execution and expose all
  resolved settings consistently through inspect, manifests, RDF, and review
  evidence; and
- verify output dimensions, frame rate, file size, and visual readability with
  representative character-dialogue runtime evidence.

This Phase is estimated at 4-6 hours at minimum high effort. It does not change
video semantics, narration, scene timing, publication, or the Phase 30
Storyboard authority model.

Primary references:

- `docs/phase/phase-31.md`
- `docs/phase/phase-31-checklist.md`

### Phase 33: Declared Cozy Runtime Selection for CAR Publication

Status: completed.

Purpose:

- make the CAR-owned `project.yaml build.cozyVersion` select the executing
  Cozy runtime for `publish`, `publishLocal`, `cozyPublishCar`, and
  `cozyPublishLocalCar`;
- remove the operational requirement to add a temporary `.cozy` runtime
  setting before CAR publication;
- preserve `.cozy` for optional non-runtime local configuration rather than
  treating it as CAR publication authority;
- retain fail-fast descriptor and generation-provenance checks when the
  declared runtime cannot be selected; and
- establish focused Cozy Launcher / sbt-cozy acceptance for development and
  release CAR publication without altering archive or catalog semantics.

Primary references:

- `docs/phase/phase-33.md`
- `docs/phase/phase-33-checklist.md`
- `docs/journal/2026/08/entity-revision-generator-downstream-acceptance-transfer-2026-08-03.md`

### Phase 72: CML Failure Model

Status: COMPLETE (updated 2026-10-03); SOURCE, ABI and HANDOFF accepted; sole Phase-wide review and final full validation passed; the containing local release closes this Phase.

Cozy admits explicit Execution Model defaults and Component/Service/Operation
IN_SCOPE/OUT_OF_SCOPE deltas, preserving source identities and ordered effective
development metadata. SOURCE commit `6c15b65cd83181fdf61aa8674c9a847f79751805`
and ABI commit `1d9c80775e74f7d0ba0dd60f1cf4730ef84c3843` are accepted, with
105/105 focused tests and actual Scala 3.3.8 normal/value/mixed consumer
compilation (2/2/5 sources). CNCF91 owns canonical types, validation and runtime
resolution; sm-workflow depends on receiver acceptance and uses only resolved
effective owner contracts. Execution names choose no failures or mechanisms.

The [Phase](../phase/phase-72.md), [checklist](../phase/phase-72-checklist.md) and
authored [recipient handoff](../phase/phase-72-cncf-handoff.md) record exact
contracts, fixture comparisons, reproduction and recipient prerequisites.
HANDOFF static validation is accepted and independent Step review is PASS with
zero blockers. Its parent manual local commit is
`783a48552de5fa6a4b34a8dfe9c1184f005de62f`; the sole Phase-wide review passed.
Final full validation passed; the containing distinct parent manual local release commit closes Cozy Phase 72. Receiver/workflow
integration remains recipient-owned. Existing
nonblocking maintenance stays in the separate
[hygiene follow-up](../journal/2026/10/2026-10-03-phase-72-hygiene-follow-up.md).
This status projection preserves the Phase 71/75 history and other priorities;
it selects no successor and records no final release.

### Phase 91: Document and Section Structure Patterns

Status: all six Steps are locally accepted and committed; Phase validation 289 reported compile/test success. The independent Phase review identified a repair on 2026-11-20. See the [Phase record](../phase/phase-91.md) and Phase native record for subsequent closure.

Purpose: make document-wide structure and recursive section explanation patterns first-class Cozy authoring inputs, with a versioned successor to the recursive Core, structural validation, skeleton authoring support, native logic-tree confirmation and explicit Document/prose correspondence.

The initial scope is two document patterns (background-first and definition-first) and eight section patterns. Preserve the distinction among section semantic roles, explanation patterns, local logical graphs, containment and reading Flow. Reuse Phase 37's catalog and explicit-selection design without changing its closed v1 acceptance subset. Pattern selection and semantic authoring remain human/AI responsibilities; Cozy owns deterministic model admission, validation and projection.

[Phase 91](../phase/phase-91.md) and its [checklist](../phase/phase-91-checklist.md) own P91-01–P91-06. The [proposal](../notes/document-and-section-structure-patterns.md) supplies planned capability details; design/spec promotion is P91-01 work. Use an observed-model-derived Cozy-local fixture for acceptance. Existing Phase priority and current implementation work remain unchanged. Publication, deployment, directive distribution and bulk manuscript migration remain outside this Phase.

As of 2026-11-16, the three shared writing documents are present in Cozy's pinned ai-directive revision 606cb56. P91-01 confirms that candidate revision and its catalog correspondence; rule distribution is not a new entry prerequisite and does not establish implementation acceptance. The earlier journal retains the historical undistributed state.

### Future Follow-up: Explicit Component Root Generation

Status: planned, low priority.

Purpose:

- treat one explicit CML `COMPONENT` definition as sufficient input for
  `modeler-scala` to create the corresponding generated component root;
- preserve the declared component name, package, and component identity even
  when the model contains no Entity, Value, Datatype, Powertype, StateMachine,
  Service, or Operation;
- keep `COMPONENTLET` optional and independent so neither a participant
  declaration nor a synthetic domain declaration is required to trigger
  component generation;
- emit the generated component type and factory-facing contract
  deterministically for a component-only model;
- prove the behavior with Executable Specifications covering minimal input,
  cold and repeated generation, generated artifact identity, compilation of a
  factory using the generated root, and generation-provenance validation;
- preserve `modeler-scala-value` as the value-only generation path and do not
  introduce an implicit component root there.

Origin:

- `docs/journal/2026/07/spi-only-component-generation-handoff-2026-07-28.md`

## 9. Development Item Status

| ID | Source | Development item | Disposition | Target | Status |
| --- | --- | --- | --- | --- | --- |
| DEV-001 | `docs/journal/2026/08/2026-08-19-cncf-compatibility-naming-hygiene-follow-up.md` (`HYG-P57.4-001`) | Make `Resolved.projectRelativePath` the canonical CML source-result field, retiring the former source-result name without a deprecated accessor, constructor, or named-argument compatibility alias. | NEW_PHASE | [Phase 32](../phase/phase-32.md) | RESOLVED |
| DEV-002 | `docs/journal/2026/04/cml-operation-design-note.md` (Future Work) | Decide the action hierarchy, result type, async/job model, and CLI/OpenAPI mapping as one future CML operation design boundary. | STRATEGY_ITEM | Strategy section 9 | CANDIDATE |
| DEV-003 | User-reported CAR publication runtime-selection defect, corroborated by `docs/journal/2026/08/entity-revision-generator-downstream-acceptance-transfer-2026-08-03.md` | Make CAR publish paths select `project.yaml build.cozyVersion` without a temporary `.cozy` runtime override. | NEW_PHASE | [Phase 33](../phase/phase-33.md) | RESOLVED |
| DEV-004 | Phase 29 full review `CPB-29-01` / `CPB-29-02` | Canonically admit configured BoK source paths and unconditionally validate glossary/component-reference resources before manifest publication. | NEW_PHASE | [Phase 34](../phase/phase-34.md) | RESOLVED |
| DEV-005 | Phase 34 final official full test `58874-20260824T044406Z`; resolved by CFB3 | Make `cozy.bok.CozyBokSpec` actual-Build source fixtures self-contained local safe sources while preserving CFB2 configuration-time safe absence and strict actual-Build admission; specify any behavior change first. | NEW_PHASE | [Phase 34](../phase/phase-34.md) | RESOLVED |
| DEV-006 | User request on 2026-08-26 following the article-summary media workflow review | Establish a common Visual Page contract carrying a typed Logical Pattern and semantic Relation graph, projected separately through Visual Patterns into presentation slides and video Storyboard scene screens with deterministic renderer binding and receipt identity. This supersedes the earlier Markdown-only Slide IR successor proposal. | NEW_PHASE | [Phase 36](../phase/phase-36.md) | RESOLVED |
| DEV-007 | User request on 2026-08-26 following the ACE product-explanation review | Separate Subject Pattern from Explanation Pattern and deterministically project one logical explanation composition into independent multi-slide and multi-scene sequences through the common Visual Page contract. | NEW_PHASE | [Phase 37](../phase/phase-37.md) | RESOLVED |
| DEV-008 | User-approved BoK source-boundary decision on 2026-08-28 | Make public SmartDox source, durable media/publication state, generated RDF/graph/Manual/History/UI, and optional non-derived extensions separate authorities; adopt the reorganized `bok-knowledgehub` tree as the driver. | NEW_PHASE | [Phase 38](../phase/phase-38.md) | RESOLVED |
| DEV-009 | KnowledgeHub architecture article PDF production feedback on 2026-08-28; split approval on 2026-08-29 | Make Cozy PDF command help correct and distinguish LaTeX format from media profile semantics; then make `cozy-launcher` portable across supported working directories. | NEW_PHASE | [Phase 39](../phase/phase-39.md) COMPLETE → [Phase 39.1](../phase/phase-39.1.md) COMPLETE | RESOLVED |
| DEV-010 | User request for localized article and summary-slide PDF delivery on 2026-08-29; split approval on 2026-08-29 | Make localized article and summary-slide PDFs reproducible Cozy media-package outputs, keep PPTX internal, then register only accepted PDF roles through SmartDox. | NEW_PHASE | [Phase 40](../phase/phase-40.md) COMPLETE → [Phase 40.1](../phase/phase-40.1.md) COMPLETE | RESOLVED |
| DEV-011 | User request for an integrated confirmation HTML on 2026-08-29 | Generate one self-contained review HTML that exposes explanation flow, Step-to-Page mapping, per-page logical semantics, and per-page visual structure together without becoming semantic authority. | NEW_PHASE | [Phase 41](../phase/phase-41.md), after Phase 40.1 | RESOLVED |
| DEV-012 | User decision on 2026-08-29 resolving `P39-DEC-IMAGE-RECEIPT-001` | Implement Markdown image admission in the SmartDox parser/image model and, only if needed, define a separate Cozy PDF receipt contract without reusing `cozy.media.receipt.v2`. | STRATEGY_ITEM | Future explicitly planned SmartDox/Cozy integration Phase | CANDIDATE |
| DEV-013 | User-approved Document Project workflow direction on 2026-08-30; Phase 45 split approved on 2026-09-02 | Scaffold and manage one Document Project through a reusable workflow; first freeze its Content Core, command/scaffold, Workflow Instance, and Work Product kernel, then derive evidence state, review/dashboard projections, and directory/BoK driver acceptance. | NEW_PHASE | [Phase 42](../phase/phase-42.md) COMPLETE → [Phase 42.1](../phase/phase-42.1.md) COMPLETE → [Phase 45](../phase/phase-45.md) COMPLETE → [Phase 45.1](../phase/phase-45.1.md) COMPLETE → [Phase 45.2](../phase/phase-45.2.md) COMPLETE | RESOLVED |
| DEV-014 | User-approved Logical UI direction on 2026-09-01; `docs/journal/2026/09/2026-09-01-logical-ui-model-direction.md` | Establish Application Core and three-layer use-case bindings, project public Component vocabulary into Logical Screen Composition, and generate deterministic Logical UI Review HTML before target-framework generation. | NEW_PHASE | [Phase 43](../phase/phase-43.md), after Phase 42.1 | RESOLVED |
| DEV-015 | Hygiene Resolution Batch final validation receipt `68771-20260901T211250Z` and causal diagnosis on 2026-09-02 | Make SimpleModeler generation request-isolated and safe for simultaneous different-model execution in one JVM, preserve sequential compatibility, and establish the concurrency contract required by normal Cozy test execution and future Web/service hosting. | NEW_PHASE | [Phase 44](../phase/phase-44.md) COMPLETE | RESOLVED |
| DEV-016 | Article 8 Document Project review on 2026-09-02; Phase 45 split approved on 2026-09-02 | Complete the user-operable Document Project workflow: Content Core candidate/acceptance loop, first-class article and video review, user-oriented dashboard/action selection, optional deliverables, JA/EN and per-artifact alignment, shared-media currentness, and safe SimpleModeling.org Article 8 projection. | NEW_PHASE | [Phase 45](../phase/phase-45.md) COMPLETE → [Phase 45.1](../phase/phase-45.1.md) COMPLETE → [Phase 45.2](../phase/phase-45.2.md) COMPLETE | RESOLVED |
| DEV-017 | Article 8 confirmation-HTML semantic-loss diagnosis and user clarification on 2026-09-04 | Make Content Core explicitly own Story Flow and per-unit Explanation Structures, normalize them through shared typed Phase 36/37 contracts, and project the same accepted meaning into Cozy-local slides, video, and integrated confirmation HTML with semantic-coverage evidence. The separately created Article 8 driver is excluded. | NEW_PHASE | [Phase 46](../phase/phase-46.md) COMPLETE → [Phase 46.1](../phase/phase-46.1.md) COMPLETE | RESOLVED |
| DEV-018 | `docs/journal/2026/09/2026-09-06-article-9-presentation-semantics-operational-integration.md`; user-approved Phase 49 split on 2026-09-09 | Make the accepted Phase 46 presentation-semantics authority operable through Document Project scaffold followed by workflow integration, preserving strict validation, explicit authoring-incomplete/current/stale state, and reuse of the Phase 46.1 cross-media confirmation kernel. | NEW_PHASE | [Phase 48](../phase/phase-48.md) COMPLETE → [Phase 49](../phase/phase-49.md) COMPLETE → [Phase 49.1](../phase/phase-49.1.md) CLOSED (forced release `e580a9a`; canceled work in its [closure note](../journal/2026/09/2026-09-27-phase-49.1-closure-note.md)) → [Phase 49.2](../phase/phase-49.2.md) CLOSED → [Phase 49.3](../phase/phase-49.3.md) CLOSED | RESOLVED |
| DEV-019 | `docs/journal/2026/09/2026-09-07-document-project-production-workflow-greenfield-decision.md`; user-approved Phase 56 split on 2026-09-10 | Make `document-project run` execute one typed provider and atomically close validated outputs, receipts, append-only attempts, derived currentness, closed executability state, and structural-by-default verification without adapting the legacy article-media workflow. | NEW_PHASE | [Phase 56](../phase/phase-56.md) COMPLETE → [Phase 56.1](../phase/phase-56.1.md) COMPLETE → [Phase 56.2](../phase/phase-56.2.md) COMPLETE | RESOLVED |
| DEV-020 | `docs/journal/2026/09/2026-09-07-document-project-production-workflow-greenfield-decision.md`; user-approved Phase 57 split on 2026-09-10 | Export only selected current public Document Project Work Products through a versioned manifest/receipt, add a SimpleModeling.org target binding, and make the future publication-preparation skill a client of native run/verify/export contracts rather than a compatibility adapter. | NEW_PHASE | [Phase 57](../phase/phase-57.md) COMPLETE → [Phase 57.1](../phase/phase-57.1.md) COMPLETE → [Phase 57.2](../phase/phase-57.2.md) COMPLETE → [Phase 57.3](../phase/phase-57.3.md) COMPLETE | RESOLVED |
| DEV-021 | `docs/journal/2026/09/2026-09-07-register-site-context-currentness-gap.md` (`COZY-GAP-REGISTER-SITE-CONTEXT-001`) | Make `media register-site` and `register-site-wip` validate currentness with the same effective site-root/site-config authority as build and receipt creation, preserving direct registration of current site-aware artifacts and fail-closed stale detection. | NEW_PHASE | [Phase 55](../phase/phase-55.md) COMPLETE | RESOLVED |
| DEV-022 | User-approved Phase 47.2 split on 2026-09-08 | Deliver CML logical actions through the existing CNCF Free × UnitOfWork model in the ordered consumer-foundation, Cozy compiler/ABI, and cross-repository composition-acceptance boundaries. | NEW_PHASE | [Phase 47.2](../phase/phase-47.2.md) CLOSED (`94319cd`) → [Phase 47.2.1](../phase/phase-47.2.1.md) DONE → [Phase 47.2.2](../phase/phase-47.2.2.md) FINAL (Cozy producer; CNCF consumer external pending) | ADOPTED |
| DEV-023 | Component Dashboard metadata decision on 2026-09-07; GitHub semantic-capability reconciliation and user direction on 2026-09-17 | Supply versioned, source-attributed CML semantic metadata for Textus CBD Support in an ordered inventory/identity, Structure, Classification, dynamic, Use Case/Actor, Terminology/BoK, Event Storming, and consumer-fixture sequence. The supplier records absent semantics explicitly and does not implement CBD Support UI, mutate SimpleModeling.org, or claim external acceptance. | NEW_PHASE | [Phase 54](../phase/phase-54.md) CLOSED → [Phase 54.1](../phase/phase-54.1.md) CLOSED → [Phase 54.2](../phase/phase-54.2.md) CLOSED → [Phase 54.3](../phase/phase-54.3.md) CLOSED → [Phase 54.4](../phase/phase-54.4.md) CLOSED → [Phase 54.5](../phase/phase-54.5.md) CLOSED → [Phase 54.6](../phase/phase-54.6.md) CLOSED → [Phase 54.7](../phase/phase-54.7.md) PLANNED | ADOPTED |
| DEV-024 | `docs/journal/2026/09/2026-09-11-phase-58-recursive-content-core-decision.md`; user-approved reconstruction on 2026-09-11 | Replace the flat localized Content Core authoring model in one bounded vertical slice with a locale-independent recursive `content/core.yaml` whose Steps own local Structure, child Flow, and nested child Steps, then project the real Article 9 logic into one overview HTML and one Step-slide HTML. | NEW_PHASE | [Phase 58](../phase/phase-58.md) COMPLETE | RESOLVED |
| DEV-025 | `docs/journal/2026/09/2026-09-12-phase-58.1-document-summary-description-dsl-decision.md`; user-approved Phase 58.1 creation on 2026-09-12 | Add media-independent complete-document and summary-slide-level authoring DSLs over the recursive Content Core, separate localized content from renderer chrome, and prove both with strict Article 9 Japanese review projections that preserve semantically distinct Step Flow and local Structure. | NEW_PHASE | [Phase 58.1](../phase/phase-58.1.md) COMPLETE | RESOLVED |
| DEV-026 | `docs/journal/2026/09/2026-09-12-phase-58.2-interactive-confirmation-projection-decision.md`; user-approved Phase 58.2 planning on 2026-09-12; operational closure and normal-acceptance resumption decisions on 2026-09-13 | Generate interactive Document and Summary confirmation workspaces equivalent to the approved Article 9 reference behavior, with strict v2 semantic labels, coordinate-free diagrams, retained points, explicit omissions, no renderer-side inference, and preserved v1 contracts. | NEW_PHASE | [Phase 58.2](../phase/phase-58.2.md) CLOSED (`2a9ad1a`); the bounded repair closed one diagnostic-only export-currentness regression without altering Article 9 projection behavior; DP-02 broader redesign remains future and DP-04 remains accepted operational refinement | RESOLVED |
| DEV-027 | `docs/journal/2026/09/2026-09-13-phase-59-summary-slide-pdf-projection-decision.md`; user direction on 2026-09-13 after Phase 58.2 closure | Project the current bound v2 Summary Description through an explicit source-grounded Visual Page profile and invoke the existing Phase 40 `summary_slides_pdf` route, preserving PDF renderer/receipt/currentness authority and Article 9 local acceptance. | NEW_PHASE | [Phase 59](../phase/phase-59.md) PLANNED | ADOPTED |
| DEV-028 | `docs/journal/2026/09/2026-09-14-smartdox-article-and-core-confirmation-decision.md`; in-place revision recorded in `2026-09-14-confirmation-views-and-make-dependencies-decision.md`; time-bound split applied on 2026-09-14 | Add structure-centered and document-centered DSL confirmation plus actual SmartDox article HTML through Document Project, with ordinary make-level timestamp dependencies and no hash-based local artifact management; then add goal-driven Codex DSL dependency resolution and generation. | NEW_PHASE | [Phase 60](../phase/phase-60.md) CLOSED, P600-01–P600-05 → [Phase 60.1](../phase/phase-60.1.md) CLOSED, P600-06–P600-08; Phase 60.1 binds the final-only repository-full validation in its release closure | RESOLVED |
| DEV-029 | `docs/journal/2026/09/2026-09-14-video-middle-dot-and-tail-silence-decision.md`; Article 9 Japanese video feedback and explicit development-planning request on 2026-09-14; split applied on 2026-09-15 | Add opt-in speech-only Japanese middle-dot normalization and scene-authored post-utterance silence based on actual synthesized WAV length, with unchanged display terms, backward-compatible target timing, and aligned pipeline/evidence/currentness. | NEW_PHASE | [Phase 61](../phase/phase-61.md) CLOSED, P610-01–P610-02 → [Phase 61.1](../phase/phase-61.1.md) PLANNED, P610-03–P610-05; only P610-03–P610-05 remain OPEN and Phase 61.1 owns final-only repository-full validation | ADOPTED |
| DEV-030 | User direction on 2026-09-16; StateMachine API/SPI reconciliation on 2026-09-17; split applied on 2026-09-17 | Add first-class CML `WORKFLOW` lowering to StateMachine / Composite StateMachine semantics, then generic StateMachine Provided API / Required SPI, `Completed | Suspended(Continuation) | Failed`, provider binding and stale-result protection. Historical Action/Participant InvocationBinding is superseded; a Provider determines ActionExecution. | NEW_PHASE | [Phase 62](../phase/phase-62.md) CLOSED → [Phase 62.1](../phase/phase-62.1.md) CLOSED → [Phase 62.2](../phase/phase-62.2.md) CLOSED (repository-full validation deferred to Phase 62.3) → [Phase 62.3](../phase/phase-62.3.md) CLOSED / aggregate final owner → CNCF [Phase 77](../../../cloud-native-component-framework/docs/phase/phase-77.md) CLOSED → CNCF [Phase 77.1](../../../cloud-native-component-framework/docs/phase/phase-77.1.md) CLOSED (accepted Phase 73 producer ABI) → Textus `sm-workflow` Phase 1 | ADOPTED |
| DEV-031 | `docs/journal/2026/09/2026-09-16-multi-cml-generation-provenance-development-candidate.md`; user direction on 2026-09-16; split applied on 2026-09-16 | Let one Cozy project retain provenance for multiple declared CML inputs without arbitrary source selection: Phase 63 owns the aggregate/rebind contract and Cozy validation; Phase 63.1 consumes that handoff for the sbt-cozy bridge, side-output installation and the `simplemodeling-model` driver receipt. This completed Cozy Phase 63 is independent of CNCF's separately numbered non-Workflow StateMachine-normalization Phase 63; neither is a handoff or authority for the other. | NEW_PHASE | [Phase 63](../phase/phase-63.md) CLOSED, MCML-63-01–02 → [Phase 63.1](../phase/phase-63.1.md) CLOSED, MCML-63-03–04; each child completed its own full SBT validation | RESOLVED |
| DEV-032 | GitHub Phase 55 Dart planning record; user Phase-number reconciliation on 2026-09-17 | Generate null-safe Dart model and typed API contracts from Cozy IR for a Textus CBD Support client boundary, reusing generated contracts instead of a client-local shadow model. The plan is Phase 65 because local Phase 55 remains the completed site-context media-registration closure. | NEW_PHASE | [Phase 65](../phase/phase-65.md) CLOSED; authoritative [checklist](../phase/phase-65-checklist.md) records final acceptance | RESOLVED |
| DEV-033 | CNCF Phase 64 SWF-07 producer-gap investigation and user reprioritization on 2026-09-20/21 | Produce a future generalized Composite StateMachine semantic artifact with explicit identities/versions, typed constituents/rules/actions, exact provenance, deterministic encoding, and producer diagnostics. Start only from a concrete consumer requirement after the first `sm-workflow` vertical slice; then hand the artifact to CNCF Phase 89 for admission and runtime projection. Do not absorb the existing CNCF-driven Cozy delta or make this a current CNCF prerequisite. | NEW_PHASE | [Phase 70](../phase/phase-70.md) PLANNED with deferred execution priority and evidence-bound entry -> CNCF [Phase 89](../../../cloud-native-component-framework/docs/phase/phase-89.md) PLANNED consumer admission; [Phase 70.1](../phase/phase-70.1.md) SUPERSEDED before implementation | ADOPTED |
| DEV-034 | [2026-09-21 Phase 71 decision](../journal/2026/09/2026-09-21-phase-71-core-rooted-media-regeneration-decision.md), revised by the 2026-09-28 hash-removal decision; time-bound split applied 2026-09-29; [Phase 71.5 adoption](../journal/2026/10/2026-10-03-phase-71.5-removal-plan-adoption.md) on 2026-10-03; [main-route-first revision](../journal/2026/10/2026-10-08-phase-71-main-route-first.md) on 2026-10-08 | Resolve Core/DSL/Storyboard/video behavior. Phase 71.4 completes the real representative generation/final-build/audible-EOF route and video Specs; 71.5 removes remaining management hashes and artifact protection while keeping that route working. Phase 71.7 owns remaining integration breadth and aggregate full validation. Keep completed removals and all history. | NEW_PHASE | [71–71.3](../phase/phase-71.md) CLOSED → [71.4](../phase/phase-71.4.md) CLOSED on 2026-10-08 / representative JA accepted, F04 committed as `d0b646a`, sole full review and M0 closure chain accepted; distinct Phase release; 75 and 75.1 CLOSED → [71.5](../phase/phase-71.5.md) CLOSED on 2026-10-10 / six Steps, sole full review PASS, JA34 route and distinct release `P715-RELEASE-20261010@1`; four-root full SBT and broader integration deferred-not-run to 71.7 → [71.6](../phase/phase-71.6.md) CLOSED projection on 2026-10-11 under `P716-RELEASE-20261011@1`, effective only on parent verification of the distinct native release commit; three Steps and sole full review PASS accepted → [71.7](../phase/phase-71.7.md) PLANNED and unstarted, aggregate owner | ADOPTED |
| DEV-035 | [CNCF Phase 77 design authority](https://github.com/asami/goldenport-cncf/blob/766df74a3bcd6e8286c5ef88fa2bf1bf9fbae036/docs/phase/phase-77.md), [Candidate-Admission producer ABI](../design/cml-candidate-admission-producer-abi.md), and a demonstrated absence of `JudgmentAction` / `Judgment` producer semantics in the current Cozy Scala source and executable specifications | Supply the minimum versioned, provider-neutral CML StateMachine/Workflow Candidate-Admission Model producer contract that enables CNCF Phase 77 development: explicit candidate-producing Action classification, typed candidate/result/rationale/evidence requirements, deterministic admission boundary, provenance, diagnostics, and Phase 62.3 compatibility. CNCF retains runtime admission/progression/commitment, provider dispatch, transport, and `sm-workflow` implementation. | NEW_PHASE | [Phase 73](../phase/phase-73.md) CLOSED on 2026-09-23 after CB-73-01/02 repair, full validation, and independent re-review; CNCF Phase 77.1 CWF-77-04C subsequently accepted the producer ABI in `3006494c`. `DP-73-01` remains for later compatible-release consumption, not receiver creation or runtime completion. | RESOLVED |
| DEV-036 | [2026-10-05 encoder selection request and placement decision](../journal/2026/10/2026-10-05-video-encoder-selection-and-benchmark-request.md); [main-route-first revision](../journal/2026/10/2026-10-08-phase-71-main-route-first.md) | Add explicit per-tool host/Docker configuration, local software/hardware encoder selection, Docker rendering with host encoding, and measured native/end-to-end comparison while preserving video semantics and the removal policy. | NEW_PHASE | [Phase 71.6](../phase/phase-71.6.md) CLOSED projection on 2026-10-11 under `P716-RELEASE-20261011@1`, effective only on parent verification of the distinct native release commit; all three Steps, actual representative mixed software/selected hardware execution and current hearing, 233 focused specifications in nine suites and sole full review PASS at ledger revision 8 accepted; three nonblocking maintenance Hygiene records retained; remaining combinations, benchmark and repository-full SBT deferred-not-run to [Phase 71.7](../phase/phase-71.7.md), PLANNED and unstarted | ADOPTED |
| DEV-037 | [2026-10-11 joint video/audio quality-profile request and same-day ladder refinement](../journal/2026/10/2026-10-11-phase-71.8-video-quality-profile-plan.md) | Select picture/audio quality together with individual overrides across direct rendering and assembly. Rename current lightweight to new standard, shift existing upper settings upward and add a lower-quality faster practice profile. Preserve narration/end-card semantics; accept preset audio quality and practice speed through actual observations. | NEW_PHASE | [Phase 71.8](../phase/phase-71.8.md) CLOSED on 2026-10-13; release `bcd3ba2`; joint profiles, actual JA/EN listening and measured practice speed accepted; full Cozy suite and runtime classpath export passed | ADOPTED |
| DEV-038 | User direction on 2026-10-25 to record claim-linked body figures/tables as specification and Phase planning | Add localized Figure/Table Document blocks grounded in Core claims, concise tree navigation, native HTML explanations and existing SmartDox article/PDF continuity, with actual paired JA/EN acceptance. | NEW_PHASE | [Phase 87](../phase/phase-87.md) / [checklist](../phase/phase-87-checklist.md), CLOSED under `cozy-p87-release-20261025@1` after native commit/receipt verification; all five Steps and 24 criteria accepted, actual paired PDFs inspected, sole Phase review PASS, final FULL 3,972 passed (23 existing cancellations), follow-ups retained | ADOPTED |
| DEV-039 | [2026-11-11 internal package request](../journal/2026/11/2026-11-11-private-document-package-plan.md); [2026-11-15 Git policy refinement](../journal/2026/11/2026-11-15-document-project-workroot-git-policy.md); [2026-11-16 bilingual media scope](../journal/2026/11/2026-11-16-phase90-bilingual-media-resource-scope.md) | Package editable Document Projects and final products for internal case folders; render and preview outside the synchronized tree, then refresh selected deliverables. Cover JA/EN article PDFs, infographics, summary slides, audio and video through an external WorkRoot and shared settings. Preserve editable inputs and selected final products; accept isolated Runtime Evidence Model and Knowledge Harness cases, keeping intermediate outputs, logs and caches out of the project/synchronized tree and Git. | NEW_PHASE | [Phase 90](../phase/phase-90.md) / [checklist](../phase/phase-90-checklist.md), four Steps locally committed; see the Phase native record for acceptance and closure | ADOPTED |
| DEV-040 | [2026-11-15 document/section pattern request](../journal/2026/11/2026-11-15-document-and-section-structure-patterns-plan.md) | Make five document structure patterns and nine recursive section explanation patterns first-class Core authoring inputs, with catalog/version selection, typed role references, structural validation, skeleton support, native HTML and Document/prose correspondence. | NEW_PHASE | [Phase 91](../phase/phase-91.md) / [checklist](../phase/phase-91-checklist.md), all six Steps committed; Phase validation 289 compile/test passed; see Phase native record for review repair and closure | ADOPTED |
| DEV-041 | [LexiDox proposal](../phase/lexidox-typed-schema-proposal.md); [2026-11-16 allocation and reconciliation](../journal/2026/11/2026-11-16-development-plan-review-reconciliation.md) | Consume SmartDox-owned typed sections, free sections and agreed Knowledge Space/Term/Concept metadata through existing Cozy BoK integration; confirm producer ownership and identity semantics before implementation. | NEW_PHASE | [Phase 92](../phase/phase-92.md) / [checklist](../phase/phase-92-checklist.md), checklist evidence complete; native local closure governed by retained workflow result | ADOPTED |
| DEV-042 | [2026-11-09 strict generation plan](../phase/phase-89.md); [2026-11-16 Strategy registration](../journal/2026/11/2026-11-16-development-plan-review-reconciliation.md) | Deliver SLP-COZY normal generation and direct-emitter qualification to sm-workflow 8.1-B/C, preserving the existing COZY-01–COZY-05 scope and the independent B/C dependency boundaries. | MERGED_EXISTING_PHASE | [Phase 89](../phase/phase-89.md) / [checklist](../phase/phase-89-checklist.md), PLANNED, unstarted | ADOPTED |
| DEV-043 | [2026-11-17 DDD review request](../journal/2026/11/2026-11-17-term-pattern-presentation-plan.md) | Carry glossary-owned labels and original-language pattern names through accepted producer metadata into HTML and LaTeX/PDF color and typography. Supply LexiDox grammar/parser/validation/serialization delivery, versioned Core-side term identity/presentation intent and Document/renderer propagation, original-language/established-Japanese-translation/Japanese profiles, PDF selection and HTML reader switching, including bold/color pattern styles; deliver usable versions/configuration before downstream DDD adoption. | NEW_PHASE | [Phase 93](../phase/phase-93.md) / [checklist](../phase/phase-93-checklist.md), four Steps accepted; documentation-repair re-review and native release closure pending | ADOPTED |
| DEV-044 | [2026-11-25 KnowledgeHub provenance report review](../journal/2026/11/2026-11-25-logic-tree-display-improvement-plan.md) | Show the Core Step hierarchy as the initial view of the v2 logic tree and reveal a selected node’s detail card, with bilingual and keyboard acceptance. | NEW_PHASE | [Phase 96](../phase/phase-96.md) / [checklist](../phase/phase-96-checklist.md), PLANNED, unstarted | ADOPTED |
| DEV-045 | [CAR scaffold](../spec/car-project-scaffold.md) | Extend component initialization with optional CML, Phase, Checklist and independent AI setup. | NEW_PHASE | [Phase 97](../phase/phase-97.md) / [checklist](../phase/phase-97-checklist.md), PLANNED, unstarted | ADOPTED |
| DEV-046 | [2026-12-25 rule direction](../journal/2026/12/2026-12-25-cml-function-and-rule-direction.md) | Define functions, decision tables and rules in CML, check them, and generate Scala that builds the CNCF standard rule model. | NEW_PHASE | [Phase 99](../phase/phase-99.md) / [checklist](../phase/phase-99-checklist.md), PLANNED, unstarted | ADOPTED |

The Phase 71 sequence is a serial, single-Cozy-repository planning split.
The current user-approved completion boundaries are in the
[2026-10-05 decision](../journal/2026/10/2026-10-05-phase-71-completion-boundaries.md),
as revised by the [2026-10-08 main-route-first plan](../phase/phase-71.md#current-series-execution-plan--2026-10-08).
Closed 71–71.3 history remains; no validation/review result or original base is
reset. Original split estimates are historical, not estimates for this revision.

The selected Phase 75 -> 75.1 priority is complete. Phase 75 closed with local
release `218ea19` on 2026-10-06; Phase 75.1 closed with local release `e1e1db5`
on 2026-10-08. Consume their accepted preservation, selected deployment,
declarations and site-recovery results without repeating those operations.
Retained artifact gaps and deferred work remain explicit in their own ledgers.
The accepted S07 pause is historical. Following the user's explicit resumption,
the same Phase 71.4 Goal completed the representative JA generation, final
build and audible EOF, with F04 committed as `d0b646a`. The sole full Phase
review and factual M0 closure chain are accepted; its distinct release closes
71.4 on 2026-10-08. Phase 71.5 closes on 2026-10-10 under the distinct release
`P715-RELEASE-20261010@1`: six accepted Steps, all R715-01..15 / E715-01..05
selected contracts, the sole full Phase review PASS and the post-removal JA34
generation/assembly/audible/end-card/EOF route. Ten Hygiene and two Development
Candidate records, warnings and historical S36/S37 OPEN_UNVERIFIED / S40
FAILED/NOT RUN evidence remain. Four-root repository-full SBT and broader
integration are deferred-not-run to 71.7. Phase 71.6 has its final closed
projection on 2026-10-11 under distinct release binding
`P716-RELEASE-20261011@1`, effective only when the parent verifies its native
release commit. All three Step commits, actual software/hardware media and
current hearing are accepted. Latest focused validation passed 233/233
specifications in nine suites with no warnings, SBT/wrapper exits 0/0 and
terminal serial lock release. The sole full Phase review
`107704e9-a669-40fa-98c2-6f040484b9ee@1` is accepted PASS at ledger revision 8.
Legacy-spec workspace, Model-size and macOS say workspace remain three
accepted nonblocking maintenance Hygiene records; resolved header history
remains. Repository-full SBT, remaining native combinations and timed benchmark
remain deferred-not-run to 71.7. Phase 71.7 is planned and unstarted.

### Phase 75 sequence — closed status updated 2026-10-08

| Ordered member | Accepted ownership | Historical split estimate / parent | Validation and closure |
| --- | --- | --- | --- |
| [Phase 75](../phase/phase-75.md), CLOSED | COZY-75-10/09; preservation, four-role warehouse contract/migration and selected canonical deployment | 6.5h / gpt-6.1-sol high | 2,478 successful Cozy tests in 183 suites, native operational evidence, sole full Phase review PASS and release `218ea19` |
| [Phase 75.1](../phase/phase-75.1.md), CLOSED | Current-site recovery and media management/card links: accepted producer Step, connected P751-02/03 A/B work and final P751-04/C assurance | 7.5h / gpt-6.1-sol high | 2,511 successful Cozy tests in 187 suites and 461 SmartDox tests in 42 suites, normal site build/browser evidence, sole full Phase review PASS and release `e1e1db5` |

Phase 75.1 restores the normal `etc/runweb-production.sh` build on current
real inputs, producing `website.d` with twelve admitted articles and eleven
required SITE outputs. Accepted canonical media registration/placement and
article-card links consume existing artifacts and YouTube URLs; Web building
does not implicitly render, place or upload media. Its
[current checklist](../phase/phase-75.1-checklist.md#current-delivery-checklist--2026-10-08)
records the delivered site boundary and evidence limits. Broader coverage,
operations tooling and optional improvements remain in
[DP-751-01..03](../phase/phase-75.1-deferred.md), not claimed implemented.
Both Cozy full suites retain twelve explicit optional cancellations; the
SmartDox suite retains four historical ignored cases. They are not passed
coverage or a reason to replay accepted deployment.

The owner explicitly selected each-phase full test. Neither child defers full
validation or belongs to the Phase 71 aggregate chain. Their accepted results,
preservation and owner-decision history remain. The split applied on 2026-10-06;
the [frozen proposal](../notes/phase-75-split-proposal.md) records the
pre-split time-bound gate, no-comparable-evidence estimates, 120-minute added
closure/handoff overhead, and mandatory merging of the short producer candidate
with site work. No additional semantic edge, parent-profile transition or cost
saving is claimed. This Strategy update starts no execution or Goal transition.
Phase 74 and later numeric identities are unchanged.

The next planned sequence, after explicit 71.4 resumption, is
71.4 -> 71.5 -> 71.6 -> 71.7. Phase 71.4 first completes normal Cozy generation,
final assembly and actual audible playback through EOF for the existing JA
VOICEVOX 34-scene Model Harness route, then finishes bounded video-ending work,
corresponding Executable Specifications and required review/commits. Keep all
removals already made, but do not require additional removal or a global hash audit.
Phase 71.5 owns remaining management-hash/protection removal. Its exit condition
is selected removal, passing existing Specs for retained behavior and the same
working representative generation/playback route after removal, with normal
review/commits. Unstarted 71.4 S08 is reconciled here against the current
no-exception policy; do not execute its historical distribution-retention
manifest unchanged. Delete/amend obsolete protection assertions; do not add
removal-proof tests, verification machinery or expanding coverage requirements.
Ordinary product validity remains under the [removal policy](../design/artifact-protection-removal.md).

Phase 71.6 implements explicit per-tool host/Docker selection with Docker
defaults, local `~/.cozy/config.*` settings, software/hardware encoder invocation
and mixed Docker rendering/host encoding, with corresponding Executable Specs.
First run Docker frames through host software encoding to final audible video,
then actually run selected VideoToolbox hardware on that route before expanding
configuration branches. Missing selected prerequisites leave their outcomes open;
command construction or encoder listing alone is not native acceptance.

Phase 71.7 consumes those working routes and completes remaining locale/player,
media/site/packaging coverage, the existing five-case native benchmark with three
warmed runs per supported case and separate cold startup, and one final aggregate
repository-full suite. Main-route failures are repaired in their owning Phase
before closure; they are not first deferred to 71.7. Reuse applicable real
results and recheck affected behavior without adding per-playback/helper reviews.
Current declarations across 71–71.7 name that owner; original handoffs naming
71.4 remain historical. Deferred-not-run results remain so until actually run.
Phases 75 and 75.1 are not aggregate-chain members. Keep integration scenarios finite,
reuse relevant existing results and fix integration defects within 71.7 rather
than reopening closed Phases. No unchanged-input proof or protection substitute
is introduced. Phase 72 and other identities/scopes remain unchanged.

The user added [Phase71.8](../phase/phase-71.8.md) on2026-10-11 for unified
picture/audio quality profiles after71.7 closure. Current picture defaults to
`lightweight`; current audio remains fixed AAC320k. The new plan supports joint
quality selection and individual overrides across encoding and assembly. The
same-day refinement makes current lightweight the new standard/default,
shifts current standard/quality upward and adds a faster lower-quality practice
lightweight profile. Confirm candidate audio values by listening and practice
speed by comparable actual generation measurements. It does not change the active
71.7 Goal, its fixed benchmark settings or its aggregate validation ownership.
See the [candidate note](../notes/video-quality-profiles.md); implementation,
specification promotion and separate71.8 acceptance were unstarted at that planning decision.

Current result — 2026-10-13: [Phase 71.7](../phase/phase-71.7.md) and
[Phase 71.8](../phase/phase-71.8.md) are CLOSED in their canonical plans and
checklists. Phase 71.7 release is `83ee0f2`; Phase 71.8 release is `bcd3ba2`.
Phase 71.8 completed joint quality selection, propagation, listening and measured
practice-profile acceptance; its final Cozy suite passed 2,457 specifications
with zero failures (31 canceled), and `cozyExportRuntimeClasspath` succeeded.
The dated candidate note retains the original proposal; it does not override the
accepted video specification or reopen either Phase.

The Phase 61 sequence is an independently planned video-authoring boundary.
Phase 61 is CLOSED for P610-01/P610-02, closing the protected contract and
speech-policy authority before Phase 61.1 consumes that handoff for timing,
pipeline and acceptance execution. Phase 61.1 is PLANNED, and only P610-03
through P610-05 remain OPEN. The final-only split keeps the one repository-full
SBT suite with Phase 61.1. It reuses existing video workflow and encoding
contracts, preserves Phase 59/60 work and priorities, and leaves the remaining
implementation Steps within that successor boundary OPEN. Article 9 is an
isolated driver rather than authorization to edit, regenerate or publish that
project.

Phase 60 was split before implementation because its calibrated 860-minute
delivery could not fit the eight-hour ceiling. Phase 60 closed P600-01 through
P600-05: two DSL document views, a normal SmartDox article-rendering target and
ordinary make-level dependency timestamps, without mandatory article/Core
annotations. Phase 60.1 closed P600-06 through P600-08: the goal-driven Codex
dependency-resolution and generation workflow. The children are serial and use
final-only full validation, with Phase 60.1 as the owner. Accepted Phase 58.2
and independent Phase 59/61 priorities are preserved; no P600 Step remains
open.

## Current Priority

Phase 30, Phase 36, and Phase 37 are closed. Phase 36 VIS36-01 through
VIS36-06 and Phase 37 LOGIC37-01 through LOGIC37-06 are DONE.
Phase 38 is closed for the generated BoK knowledge boundary. Phase 39 is
closed for the Cozy PDF command contract and semantics; Markdown image
admission and PDF receipt semantics remain deferred to `DEV-012`. Phase 39.1
is closed for `cozy-launcher` portability and does not expand either closed
Phase boundary.
Phase 40 is closed for localized article and summary-slide PDF
generation/currentness. Its ordered child Phase 40.1 is closed for normal/WIP
SmartDox registration; its external Article 8 driver acceptance is the
explicit post-Phase-42 `P401-DC-001` follow-up.
Phase 41 is closed for the integrated Explanation Structure Review HTML and
uses a repository-controlled accepted Visual Page fixture as its representative
driver. Its closure is local only and makes no external consumer claim.
Phase 42 is complete locally as the first Document Project contract-kernel and
Workflow Instance successor. Its ordered child, Phase 42.1, is also complete
locally for evidence-derived Work Product visibility, review/dashboard output,
and bounded directory/BoK driver acceptance. Neither child adds work to the
closed Phase 30/36/37 boundaries or claims provider execution, registration,
publication, push, or external consumer mutation.

Phase 43 is closed locally after the accepted Phase 42.1 closure. It owns the
Logical UI contract kernel, UseCase-to-Screen Projection, Logical Screen
Composition, closed semantic pattern selections, CML/CNCF Component bindings,
validation/state semantics, deterministic review HTML, and a
repository-controlled SalesOrder acceptance driver. It stops before Flutter
or any other target-framework generation. Its independent full Phase review
receipt `P43-FULL-REVIEW-001` is `PASS` with zero Current Phase Blockers. Final
serialized Cozy validation receipt `P43-FINAL-TEST-013`, invocation
`86897-20260901T171129Z`, completed successfully with 1,677 succeeded, 126
suites completed, and 0 failed/aborted; SBT and wrapper exits were 0. The
local Phase release commit binds this accepted closure; no commit SHA is
recorded before that commit exists. Its successor is expected to produce
the Flutter application as a `presentation` Subcomponent, distribute its
independent self-contained CAR as the product boundary, support Web export and
CNCF-hosted publication including explicit parent-connected exposure, and
expose separately authorized operations that extract mobile/Desktop artifacts
and distribute them through official platform channels.

The PLANNED UI sequence was split on 2026-10-08 by explicit
`$cncf-split-phase 50`: [Phase 50](../phase/phase-50.md) ->
[Phase 50.1](../phase/phase-50.1.md) -> unchanged Phase 51. Phase 50 owns the
minimum genuine candidate-preview contract and actual compact-browser
list/select/detail/confirm/success route, with aligned structural HTML.
Phase 50.1 extends the working flow with input/validation, failure/recovery,
responsive/remaining metadata decisions, feedback and exact complete accepted
target-ready inputs. Both expect 6.5h (5.5–8.5h range), with gpt-6.1-sol/high
parents under standard mode. The original 12h expected gate is dated pre-split
evidence; current structural gates are PROCEED. Added closure/handoff overhead
is approximately 1h; no reasoning-cost saving is claimed.

The [main-route ledger](../phase/phase-50-checklist.md) owns narrow increment
outcomes. All 59 original rows remain verbatim, open and owned exactly once by
the [complete successor ledger](../phase/phase-50.1-checklist.md). One shared
SalesOrder matrix preserves main-route-first execution and reuses evidence.
Final-only / sbt-full-suite assigns the single aggregate full Cozy validation
for PHASE-50 and PHASE-50.1 to final owner 50.1. Every member retains focused
validation, independent Phase review, Step acceptance, closure and its release;
50 records full-suite deferral explicitly. Phase 51 consumes only 50.1's exact
accepted target-ready identity and owns Flutter projection. Runtime Display
Model/Android integration remains outside this sequence's prerequisites.
No implementation or acceptance is recorded by this planning split.

Phase 74 has accepted its minimum Abstract/Logical UI runtime List/Detail
contract and Cozy executable fixtures while preserving the Phase 43/50
semantic authority. The one full Phase review and bounded cycle-1 focused
closure review leave no Current Phase Blocker. Repository-full validation
passed 2,053 tests in 161 suites with 0 failed and 8 canceled; a distinct local
Phase release closes this provisional acceptance at `0.3.3-SNAPSHOT`. Existing
test prerequisites are resolved in a separate Hygiene acceptance. CNCF Phase 96 may consume this
provisional contract in parallel with Android mock development; actual Android
integration acceptance remains separately owned follow-up work.

Phase 45, Phase 45.1, and Phase 45.2 are closed locally after the approved
Document Project v2 authoring/Content Core acceptance loop, deterministic
review projections, expanded dashboard/action surface, localized-artifact
alignment, and safe Article 8 local acceptance. The sequence does not retain
v1 compatibility and does not authorize publication, deployment, upload, push,
registration, or external-service mutation.

Phase 46 is closed with the typed Content Core Story Flow and Explanation
Structure contract plus deterministic Projection Policy/currentness kernel.
Phase 46.1 is closed with Cozy-local slide/video projection, integrated
confirmation HTML, semantic-coverage receipts, independent review, bounded
repair convergence, and local validation. It excludes Article 8 driver
promotion, acceptance, and confirmation as separately created work, and does
not rewrite accepted Phase 45.* history or start a successor Phase.

Phase 47.2 is an approved sequential three-Phase CML/CNCF execution sequence:
Phase 47.2 establishes the UnitOfWork planning and deterministic-test
foundation, Phase 47.2.1 produces the CML logical-action compiler and generated
ABI, and Phase 47.2.2 closes Cozy's Order/Payment/Shipment producer handoff.
The sequence preserves `UnitOfWorkOp` as the sole execution algebra; CNCF
Phase 64.2 remains the consumer-owned runtime authority and external
acceptance owner.

The Phase 62 sequence is a separately planned CML language/producer boundary.
Phase 62 is CLOSED for first-class `WORKFLOW` source/lowering while preserving
Phase 47 StateMachine / Composite StateMachine semantics and Phase 47.2.1
logical-Action. Phase 62.1 is CLOSED for generic StateMachine API/SPI,
`ActionExecution = Completed | Suspended | Failed`, typed durable Continuation
and ContextSnapshot stale-result protection. It retains StateMachine Required
SPI -> Provider binding -> Provider execution -> ActionExecution; no
Action/Participant InvocationBinding ABI remains. Phase 62.2 is CLOSED for the
frozen generated ABI/bootstrap after focused producer validation and a full
review with no Current Boundary Blocker; its repository-full validation was
deferred to final owner Phase 62.3. Phase 62.3 is CLOSED after proving the
producer fixture, running the sequence's one aggregate full SBT validation, and
handing frozen evidence to CNCF Phase 77. Textus `sm-workflow` retains SQLite-backed runs, `advance` and
public skill behavior. Entity-local StateMachine persistence remains entity
owned; CML Workflow has no entity-field shortcut for its consumer-owned runtime
instance. UI Workflow, Flutter and Workflow Connection remain follow-up work.

Phase 66 is COMPLETE at Cozy delivery of minimal Retry / Timeout CML
semantics, lossless generated ABI and the CNCF consumer handoff, as directed
by the user on 2026-10-02. Its independent full review, bounded M0 closure
and passing normal Cozy full validation are recorded in the
[Phase66 checklist](../phase/phase-66-checklist.md). Historical S66.3 pure
receiver/fixture evidence is retained. CNCF owns the remaining connection
and CNCF-wide validation; Phase81 after Phase80 owns execution enforcement.
[Phase 67](../phase/phase-67.md) is COMPLETE at Cozy producer delivery of
Deadline, Timer/Wait, Cancellation and durable suspension/resumption metadata;
its [CNCF82 handoff](../phase/phase-67-cncf-handoff.md) is accepted through S67.1-S67.3.
The sole comprehensive review passed; final Cozy validation/local release
evidence is recorded in the [checklist](../phase/phase-67-checklist.md). CNCF Phase 82
separately owns receiver integration and scheduling/lifecycle runtime behavior.
[Phase 68](../phase/phase-68.md) is COMPLETE for failure/execution-safety metadata;
all three Steps and its [CNCF83 handoff](../phase/phase-68-cncf-handoff.md) are
accepted. Sole full Phase review and final Cozy validation passed; the containing
local release completes closure as recorded in the
[checklist](../phase/phase-68-checklist.md). [Phase 69](../phase/phase-69.md) is COMPLETE for goal-oriented
iteration semantics: all three Steps and the
[CNCF84 handoff](../phase/phase-69-cncf-handoff.md) are accepted. The sole full
Phase review and final Cozy full suite passed; the containing local release closes
the [checklist](../phase/phase-69-checklist.md). Cozy owns syntax, model validation, lowering, and
generated ABI; CNCF owns runtime scheduling, execution, and enforcement.

Phase 70 is a planned future generalized Composite StateMachine semantic
artifact, with execution deferred until after the first `sm-workflow` vertical
slice and a concrete consumer requirement. It owns explicit identities and
versions, typed constituents/rules/actions, exact provenance, deterministic
encoding, and producer diagnostics; it does not own runtime execution. CNCF
Phase 89 is the paired consumer and owns schema admission, compatibility
diagnostics, `ComponentFactory` discovery, and runtime projection. Both begin
only after the stable first `sm-workflow` vertical slice and a concrete
consumer requirement. The earlier plan incorrectly mixed that reusable
feature with the shortest route
to `sm-workflow`, even though closed Phase 62.3 already provides the generated
Workflow ABI and producer fixture named by CNCF Phase 77 and `sm-workflow`
Phase 1. Phase 70.1 is therefore superseded. Existing CNCF-driven Cozy commits
and working-tree changes remain preserved as separate work and are neither
accepted nor expanded by Phase 70. CNCF Phase 64 first composes the released
Phase 62.3 fixture with its own accepted Phase 63.2/64 contracts.

Phase 73 is a closed Candidate-Admission Model producer ABI boundary. It
inherits the user-selected CNCF Phase 77 design authority that defines
`JudgmentAction`, `JudgmentResult`, Provider-selected `ActionExecution`, and
StateMachine-owned admission/progression. It retained that immutable upstream
reference and implemented the selected versioned Cozy producer extension; it
did not request a duplicate ABI definition. CAM-73-01 through CAM-73-04 are
complete, and CB-73-01/02 preserved the Phase 62.3 no-CAM compatibility tree.
CNCF Phase 77.1 later accepted the named producer ABI in CWF-77-04C;
compatible-release consumption remains `DP-73-01`. This closure does not
reinterpret the closed Phase 62.3 generic
Action/Continuation ABI as CAM, change its fixture without a compatibility
decision, or displace the current Phase 71 media-generation priority. CNCF
runtime admission and `sm-workflow` acceptance remain independently owned.

The immediate Document Project priority is planned Phase 59. It connects the
current v2 Summary Description to the accepted Phase 40 summary-slide PDF
route through an explicit, source-grounded Visual Page projection. This Cozy
producer step reuses the established renderer, PDF verification, receipt, and
currentness contracts; it does not edit, build, register, publish, deploy,
upload, or push SimpleModeling.org. The approved Phase 54 semantic-metadata
supplier foundation is CLOSED after four accepted Steps, a clean full Phase
review, and the validated distinct release. Phase 54.1 is CLOSED; Phase 54.2 is CLOSED with all three Steps CLOSED (`3cc21f3`, `1294676`, `036a553`), 102 focused tests and independent lightweight S54.2.3 PASS. The sole full Phase review and accepted M0 cycle 1 have no remaining blockers. Ordinary full validation passed 2730 tests across 189 suites; this distinct parent manual local release binds final closure. Phase 54.3 is CLOSED with all three native Steps (`feb4ba8`, `4a57f37`, `2ef722d`), 141 focused tests and sole full Phase review PASS, zero blockers. Ordinary full validation passed 2769 tests across 192 suites, with 9 pre-existing canceled cases recorded; SBT/wrapper exit 0, lock released. Its distinct parent manual local release binds P543-CLOSURE-001 revision 1. The dynamic handoff is frozen; one original legacy-projector Hygiene is persisted separately. Phase 54.4 is CLOSED with all three Steps (`fcfa285`, `2ea6137`, `8d204fd`), 181 focused tests and sole full Phase review PASS, zero blockers/Hygiene/Development Candidates. Ordinary full validation passed 2802 tests across 195 suites; 9 pre-existing optional/deferred canceled cases recorded, SBT/wrapper exit 0 and lock released. Its distinct parent manual local release binds P544-CLOSURE-001 revision 1. The Use Case/Actor supplier handoff is frozen. Phase 54.5 is CLOSED with all three Steps (`81cd3bb`, `3501758`, `09d9ca8`), 214 focused tests and sole full Phase review PASS, zero blockers/Hygiene/Development Candidates. Ordinary full validation passed 2835 tests across 198 suites, with 9 pre-existing optional/deferred canceled cases, SBT/wrapper exit 0 and lock released. Its distinct parent manual local release binds `P545-CLOSURE-001@1`. The Terminology/BoK supplier handoff is frozen. Phase 54.6 is CLOSED with all three native Steps (`1d928b3`, `661e11b`, `2360d78`), 247 focused tests in 19 suites and sole independent full Phase review PASS, zero Current Phase Blockers/Hygiene/Development Candidates. Ordinary full validation passed 2868 tests across 201 suites, zero failures/aborted suites, with 9 pre-existing optional/deferred canceled cases, SBT/wrapper exit 0 and lock released. Its distinct parent manual local release binds `P546-CLOSURE-001@1`; its native commit and closure receipt are verified after committing these final records. The [Causal supplier handoff](../design/cml-causal-metadata-handoff.md) is frozen. Only Phase 54.7 remains PLANNED and unstarted.
The closed foundation provides stable identity, provenance, explicit absence, and versioned
publication foundation for a future editing-oriented SimpleModeling.org
consumer; following children add Structure, Classification, dynamic
Workflow/StateMachine, and Use Case/fixture acceptance. Textus CBD Support
retains Dashboard presentation and external consumer acceptance.

Phase 48 is closed for deterministic public-profile presentation-semantics
scaffolding with direct generated-Core byte binding and deliberately
authoring-incomplete semantics. The approved Phase 49 sequence retains Phase
49 for the Work Product/state/public-operation grammar, then Phase 49.1 for
read-only workflow surfaces, Phase 49.2 for public confirmation routing, and
  Phase 49.3 for stale propagation plus Article-9-shaped local acceptance under
`DEV-018`. Phase 55 is closed for
site-context-preserving normal and WIP media registration; it preserves direct
registration and fail-closed receipt currentness without deleting the downstream
adapter or claiming external acceptance. After Phase 49.3, the approved Phase
56 sequence completed typed provider execution in Phase 56 and atomic evidence
closure in Phase 56.1 and closed executability state plus structural-by-default
verification in Phase 56.2. Phase 57 is closed for selection-only public-export
admission. Phase 57.1 is closed for the versioned manifest/receipt, five
currentness authorities, and project-free bundle verification under its
single-operator export conditions. Phase 57.2 is closed for the typed
SimpleModeling.org target, original site-aware registration, stale/partial
rejection and snapshot revalidation. Phase 57.3 is closed for native task-private publication preparation, its
client-only skill and executable failure proof. Two nonblocking maintenance
records remain in the [Phase 57.3 Hygiene follow-up](../journal/2026/10/2026-10-01-phase-57.3-hygiene-follow-up.md). These closures
do not authorize publication, deployment, upload, push, or production site mutation.

Phase 58 is closed as the bounded semantic reconstruction slice under
`DEV-024`. It keeps completed Phase 46/46.1 history intact while proving a
recursive, locale-independent `content/core.yaml` and two visual HTML
projections with the real Article 9 driver. Wider Document Project migration
and retirement of prior semantic products remain outside this first slice.

Phase 58.1 is closed as the `DEV-025` authoring vertical slice. It adds strict
Document Description and Summary Description authorities over that Core and
reader-facing Article 9 review projections without treating HTML as semantic
authority. Its closure keeps the existing `HYG-P58-001` dispatcher follow-up
separate and does not authorize SmartDox production integration, publication,
deployment, upload, push, or external-service mutation.

Phase 58.2 is complete under `DEV-026`. The resumed normal-acceptance route
retained the Article 9 focused and browser evidence as provenance, completed
an independent full Phase review, restored receipt-semantic export currentness
after its one diagnostic-only regression finding, and completed latest-tree
full Cozy validation plus a distinct local release commit. DP-02's broader
long/dense redesign remains future work, while DP-04 remains accepted
operational refinement. The instruction
`レスポンシブは考慮しなくていよい。サンプルを完全に再現して。`
prioritizes complete sample/Desktop layout and functionality; no responsive
redesign or mobile/full-responsive parity claim is authorized here without
observation. Strict v1/v2 boundaries and typed edge grounding remain
unchanged. Wider migration, production integration, publication, deployment,
upload, push, and external-service mutation remain outside this acceptance.

Phase 34 is closed after the candidate final official full Cozy validation.
The earlier invocation
`58874-20260824T044406Z` reported 1,369 total, 1,364 succeeded, 5 failed, 8
canceled, 99 suites completed, and 0 aborted; SBT and wrapper exit codes were 1
and the lock was released. All 5 failures are actual-Build
`cozy.bok.CozyBokSpec` scenarios whose default `src/main/doxsite` fixture was
not created locally; CFB3 subsequently added those five local fixtures without
changing production behavior or adding an external project dependency. Its
valid focused invocation `85555-20260824T054332Z` (`testOnly
cozy.bok.CozyBokSpec`) reported 60 succeeded/0 failed/0 canceled, one suite,
SBT and wrapper 0, lock released, and fresh focused re-review `FOCUSED_PASS`
with no findings. The earlier failure is superseded; no new full-suite test has
has been superseded by CFB3 and the candidate final receipt
`22693-20260824T094231Z` (`test`, 1,376 succeeded/0 failed/8 canceled, 100
suites, 0 aborted, SBT/wrapper 0, lock released). Strict actual-Build admission
remains correct. No Phase 35 implementation is started here. Phase 36 and
Phase 37 are closed under their respective Phase release boundaries. No
SmartDox/Textus consumer execution or acceptance is claimed.
SmartDox Phase 8
`LITERAL8-03` owns regenerated-site runtime
finalization, metadata-only inventory/hash evidence, and Textus BoK consumer
acceptance; those downstream checks remain separate and are not evidence this
Phase performs or claims.

Phase 29 is closed with the public `cozy bok finalize-metadata` boundary,
canonical metadata finalization, executable specifications, and static
SimpleModeling.org wrapper integration accepted. Its transferred correction
items are resolved in closed Phase 34 without changing the Phase 29
no-site-build or no-SmartDox-workaround boundary.

Phase 6 through Phase 23 are closed. Phase 23 completed scalar Entity
persistence round-trip, driver-CAR verification, and the CBD Support P8-42
Entity Aggregate handback. Phase 24 remains separately planned and blocked on
CNCF Phase 66 closure and its `SK24-01` evidence handoff. Phase 25 is a separate,
focused generator alignment now closed with the Cozy generator contract and
Executable Specifications complete. The attempted CBD Support acceptance was
blocked by that project's launcher selecting Cozy `0.3.1-SNAPSHOT`; its
deterministic runtime selection, regeneration, and persistence acceptance are
explicit Phase 8 `P8-61` work. Phase 26 is closed with its BoK article-media
publication, build handoff, and staged bilingual acceptance complete. Its
SmartDox dependency was satisfied by accepted closed
Phase 1 commit `fa21316973416c24bca7f8e366d65572c72720b7` through development
coordinate `org.smartdox:smartdox_2.12:2.4.17-SNAPSHOT`; public/non-SNAPSHOT
publication is not a start gate. It does not require a video binary to enter
Git or make ordinary `bok build` generate media. Phase 27 is closed with
normal-package site registration, skill integration, and Part 5 exact-locale
panel acceptance complete. Phase 28 is closed with AM28-00/AM28-01
implementation, review, and completion evidence complete. Phase 28.1 is closed
with AM28-02 WIP staging/registration, fifth-article JA/EN artifact acceptance,
and independent review complete. Phase 28.2 is closed. AM28-03 is complete in
SimpleModeling.org commit
`fd460312d992b15086225341360e7586a9acbe35`, with exact-locale local-media
cards, deterministic repeat output, and a clean focused re-review. AM28-04
completed standard-BoK, package/standalone, and Phase 27 production regression,
the 95-suite/1300-test Cozy full gate, final Part 5 runtime acceptance,
independent clean review, and ledger convergence. Phase 24
remains separately planned and blocked on CNCF Phase 66 closure and the Cozy
`SK24-01` evidence handoff, preserving the closed Phase 27 production boundary.

Phase 20 introduced provider-neutral narration with VOICEVOX, host-only macOS
`say`, and a portable Piper Docker route, then used that contract to migrate the
Japanese and English SimpleModeling.org Overview videos to a Cozy-only command
workflow. Cozy owns the common synthesis outputs and provenance, while
`textus-toolchain-runner` owns the pinned portable TTS runtime and
license-audited model files. Generic credit profiles resolve character-material
usage and actual audio-manifest provenance into one effective credit set for
both the in-video page and publication-ready Markdown. User-level profile
selection keeps recurring policy out of individual video projects.

Phase 19 added portable knowledge-centered Media Packages and the `cozy media`
inspect, plan, build, verify, and publish workflow. Publication profiles project
one package into a site or external artifact archive without embedding
machine-specific destinations. AI-assisted skills own thesis extraction,
bilingual writing, localization, and visual review; Cozy owns deterministic
conversion, validation, copying, and hashes.

Phase 18 added a shared video
pronunciation dictionary at the VOICEVOX boundary with script-local override,
longest-match, and non-cascading conversion contracts. Phase 17 introduced
profile-driven video scaffolding and established deterministic
`<slug>.video/` source packages, two composition profiles, independent
section-start/summary/final-page settings, and generated license-safe
placeholder assets. Named effect profiles expand to renderer-neutral primitives
with explicit capability diagnostics, and asset slots resolve project-owned
local files or generated placeholders through a machine-readable provenance
contract. The Remotion adapter now consumes the initial primitive set,
preserves project-owned assets, applies deterministic summary and final-page
timing, and carries the profile contract through RDF and publication. Real
Remotion integration verifies both composition profiles and a required
project-owned SVG through the pinned Textus toolchain snapshot image.

Phase 16 established coherent operation Values, CNCF-owned predefined Results,
generated nominal Datatypes, powertype/statemachine ownership, semantic text
and I18N behavior, domain length constraints, confidentiality projection, and
canonical scaffold output. User Notification and User Account verify the
accepted contract through generated Scala 3.3.8 code and CAR boundaries.

Phase 15 completed CAR project metadata centralization. Cozy scaffolds now
generate `project.yaml` as the CAR-local source of identity, Scala version,
exact development dependencies, descriptor metadata, and runtime compatibility.
Generated SBT files project this metadata and do not use the runtime minimum as
the compile dependency version.

Post-closure CAR documentation maintenance adds documentation findings to
integrated `cozy lint car`. The deterministic lint verifies a packaged reference
manual, a user guide, and descriptive component/service/operation metadata. CNCF
generated Help remains responsible for CLI, Help, Manual, OpenAPI, and MCP route
navigation, so CAR authors do not duplicate framework-owned URLs in CML prose.

Phase 8 completed the first-class `cozy video` workflow: structured
project/script parsing, inspect, dry-run artifact/command planning, dependency
checks, Docker-first toolchain mode, unified Textus toolchain image consumption,
VOICEVOX synthesis, rendering, final muxing/encoding, transcription, replay
generation, RDF output, and `.video` publication metadata handoff to SmartDox.

Phase 9 completed Video Publication Registration. `publish-video` registry
output now carries RDF/provenance metadata through `src/main/publication`, and
SmartDox/BoK consumers can use publication metadata instead of workspace or
warehouse scans.

Phase 10 completed one-stop BoK build and operation integration. `cozy bok` can
coordinate publication metadata, registered video artifacts, SmartDox site
generation, and registered Turtle RDF merge behavior.

Phase 11 completed BoK publication and upload workflow productionization.
`cozy bok publish` now has dry-run, preflight, operation manifest, step-level
diagnostics, and external upload workflow boundaries.

Phase 12 completed KnowledgeHub BoK operational onboarding. The driver project
was `/Users/asami/src/Project2026/bok-knowledgehub`, and the phase closed after
production build, CloudFront serving, upload workflow, and ignored generated
state were operationally verified.

Phase 13 implemented BoK tag knowledge navigation. Tags are lightweight
cross-cutting labels that connect articles, terms, scenarios, projects,
bibliography entries, history, and RDF resources without replacing categories
or glossary terms. Phase 13 also completes the generic Project-to-Component
Repository CAR knowledge layer before the SIE-specific Phase 14 catalog
integration.

Phase 14 integrates SIE with Cozy BoK and CAR/SAR publication workflows.
The first concrete contract is
`metadata/cncf/knowledge-source.json`, which lets SIE ingest generated BoK
sites through metadata resources instead of rendered HTML. The boundary is
explicit: Cozy publishes and validates BoK/SIE metadata for navigation and
diagnostics, while SIE remains responsible for semantic integration runtime
behavior and Information-schema materialization.

Current follow-up directions include:

- Post-Phase-16 CML policy backlog, when promoted into a separately scoped
  phase
- Explicit component root generation from a CML `COMPONENT` definition without
  requiring Entity, Value, Datatype, Service, Operation, or `COMPONENTLET`
- Video publication registration follow-up, if richer article/navigation
  integration is needed
- Knowledge source compiler expansion
- Model-driven CAR project scaffolding

Phase 90 local completion is determined by the native acceptance record appended to the [Phase document](../phase/phase-90.md) and the native Terminal; the status above describes the record-repair snapshot.
