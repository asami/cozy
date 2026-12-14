# CAR Project Metadata Ownership

## Purpose

Keep each CAR independently buildable while making `project.yaml` the canonical
project metadata source. Generated SBT files project that metadata into the
build; they do not redefine it.

## Ownership

`project.yaml` owns:

- project organization and artifact name;
- component name, class name, display name, and version;
- Scala version;
- an optional exact Cozy generator override for the generated build;
- exact compile and test dependencies used for development;
- CAR descriptor metadata;
- CNCF runtime compatibility requirements.

`build.cozyVersion` is an optional exact build-time generator override.
Without it, the launcher selects the newest proven Cozy version for the
project's exact CNCF compile dependency. Generated SBT wiring does not pin
the scaffold-time Cozy version. The selected executing generator version is
recorded in generation evidence and used for package admission.

The exact CNCF dependency under `build.dependencies.compile` records the
version used to compile and test the CAR. The
`packaging.car.runtime.cncf` block independently records the runtime versions
that can execute the CAR. Those values may coincide, but they express different
contracts and must not be derived from each other.

`build.sbt` owns only SBT and Cozy wiring:

- enabling `sbt-cozy`;
- projecting required `project.yaml` values into SBT settings;
- configuring project-specific resolvers and Cozy execution settings.

The generated `project/ProjectYamlBuild.scala` converts dependency coordinates
to SBT `ModuleID` values. A single colon selects an exact artifact name. A
double colon selects the Scala binary-cross artifact.

`project/plugins.sbt` remains a bootstrap exception because `sbt-cozy` must be
resolved before `project.yaml` can be projected into the loaded build.

## CML Model Metadata

The CML model-metadata producer owns descriptive source `path`, `compiler`, and
`cozyVersion`, plus the unchanged semantic surface, ordered model elements,
and optional component-style snapshot. Its v1 JSON/YAML projection contains no
local CML source digest or replacement identity. Both actual source routes
retain required readable-regular-input checks: `fromCml` parses that input and
`fromKaleidox` consumes the selected already parsed model while requiring the
actual source independently. CAR distributed bytes retain their separate
integrity owner. Generation provenance now has the separate nonhash contract below. Runtime,
publication distribution-integrity, and scaffold ownership remain independent;
Phase 71.4 validation and acceptance are still pending.

## Package Gate

For a CAR, package admission reads the unmerged `project.yaml` contract.
Operation defaults may still configure unrelated packaging behavior, but they
cannot replace an explicit `build.cozyVersion`, the CNCF compile dependency, or
`packaging.car.runtime.cncf`.

The concrete `package-car` command therefore requires `--project-dir` and an
explicit CAR classification in that project's `project.yaml`. Generic metadata
inspection may treat a non-CAR project as out of scope, but an archive-producing
boundary must not emit a manifest-less CAR by applying that optional result.

The package gate resolves exactly one CNCF runtime descriptor from the actual
input JARs. Its runtime, module organization/artifact/version, and root
descriptor version must identify the exact CNCF compile dependency. That same
resolved version must lie within the declared minimum and optional maximum,
must not be excluded, and must be present in `tested`. Missing, duplicated, or
contradictory evidence is rejected before archive acceptance.

When generation produced `target/cozy/generation-provenance.json`, the package
gate validates its known exact versions and canonical declarations against
the readable selected project source, actual generated Scala path inventory, and
accepted CNCF/Cozy coordinates. Direct v1 and aggregate v2 retain their existing
schema/path identities. Generic historical JSON extras are ignored at every
object level; known required types, nonempty versions, safe canonical paths,
unique sorted sources/artifacts, and the v2 source/output path union remain
strict. Shared paths deduplicate independently of readable content. Readable
local source/generated content changes alone do not invalidate the metadata. It then copies the unchanged
byte snapshot to the top-level CAR entry `generation-provenance.json`. This
provenance is inspectable build metadata and is not a runtime dependency.

The producer owns a selected `SourceInput(path, identity)` reference and checks
actual regular-file readability by opening and closing the source; the modeler
and model metadata read the actual path directly. It retains no source-byte
capture or replacement certificate. Direct and aggregate metadata stages check
their required inputs and path contracts before replacing the final document,
then use validated temporary JSON and an atomic move with cleanup. A failed
stage preserves previous successful metadata, and preflight no longer clears
it. This does not create a new backend source-install transaction.
`requireValidPackagedMetadata` checks known schema/versions/declarations and v2
union without accessing local project sources.

After all CAR files and placeholder entries are staged, Cozy projects the
accepted CNCF runtime range into CNCF-owned
`car-runtime-manifest.json` and records the SHA-256 of every other regular
entry. The name is reserved from `src/main/car`; generated runtime evidence
cannot be replaced by source content. This manifest is runtime input, whereas
generation provenance remains build-time metadata.

## Review and Publication Gates

### Explicit Snapshot source-build inputs

For local development CARs, `package-car` accepts the paired options
`--source-cncf-version` and `--source-cozy-version`. Both must be nonblank
Snapshot coordinates and the canonical component version must be a Snapshot.
Before normal package admission, a narrow projection changes only the version
of the single canonical CNCF compile dependency and `build.cozyVersion` in the
unmerged metadata. Organization/artifact spelling, other dependencies, authored
keys, identity, source policies and runtime compatibility remain unchanged.
Partial pairs and missing or multiple canonical CNCF coordinates fail.

The source pair names actual compile/generator inputs. It neither supplies
runtime support nor replaces resolved-JAR evidence: all existing descriptor,
compatibility, ABI and provenance gates still apply. The selected CNCF version
must independently appear in the project-owned runtime `tested` set and satisfy
the authored minimum, maximum and exclusions. No flags retains ordinary package
behavior. The sbt-cozy opt-in supplies the native source project's packaged JAR
and derives this pair from its effective generation metadata.

These flags do not change publication admission or published/default build
coordinates. A development CAR built against a different source pair is not
thereby publishable against the canonical project's compile/generator pair.

CAR lint and the Review Provider evaluate the same unmerged project contract
before resolved-JAR admission. An accepted report exposes the exact generator,
compile coordinate, and runtime range; a rejected report preserves the same
typed diagnostic code and structured detail as the package gate.

CAR publication applies that project-only decision before creating repository
output. Its catalog runtime projection comes from the accepted contract, not
from merged operation defaults. Resolved-JAR identity remains a package-only
responsibility. Projects that do not declare a CAR retain the legacy partial
publication behavior.

The normal sbt-cozy path publishes the archive produced by `cozyBuildCar` as a
prebuilt CAR. Prebuilt is an archive transport mode, not an admission bypass.
For a declared CAR, publication revalidates the package-generated runtime
manifest against the project-owned identity and runtime contract, requires an
exact archive path set, and verifies every recorded SHA-256 digest. A generated
release CAR must also carry bytes equal to an immutable snapshot of the owning
project's generation provenance after that evidence has been revalidated
against the readable selected CML source, actual generated Scala path
inventory, and the accepted exact CNCF/Cozy pair. Local source/generated content
changes alone do not invalidate an intact CAR. The source-to-packaged metadata
byte comparison protects actual distribution transfer independently of local
provenance currentness. Cozy snapshots the prebuilt CAR before admission and copies the same
snapshot into the repository. Validation completes before repository writes.

For a declared CAR, the project component version also owns publication
lifecycle. The explicit publication version must equal it; a command-line
value cannot turn a SNAPSHOT project into release output or publish a different
release identity. CAR/SAR generation requires the project-owned exact CNCF
compile coordinate; the exact Cozy coordinate is selected at delegation from
an explicit override or the proven runtime catalog.

## Scaffold Boundary

Both `cozy init component` and `cozy car-sbt-project` generate the same metadata
contract for `car` and `car-sar` layouts. The CAR+SAR root build reads the
component's `component/project.yaml`; it does not create a second CAR identity
or dependency-version source.

The supplied CML at the application root owns the editable model contents.
`build.sbt` prepares a build-only copy under the component's `target/` before
the Cozy generation task graph reads its source directory. The copy keeps the
original basename and is refreshed from the root model during generation. The
same root placement allows CAR and CAR+SAR applications to retain the model
when the component build moves below `component/`.

A component name and matching declared JVM package can supply the initial
canonical identity when the caller leaves project identity unspecified. The
scaffold writes the projected identity once to `project.yaml`. Later CML edits
change generation input while the build continues to project identity from
`project.yaml`.

The scaffold resolves its destinations before writing. Authored model admission
applies independently of the generated-file policy, so overwrite mode cannot
replace a different root model or write through an alias to the selected input.
Legacy eager generation runs in a temporary output directory and installs only
new outputs into the project.

Imported Phase and Checklist documents remain authored root files. Their
basenames and bytes are independent of project identity and AI installation.
The scaffold checks their destinations alongside generated files before writes
and reports unresolved relative references without taking ownership of linked
external material.

The Toolchain owns the optional AI release, its archive pin, instructions and
wrapper. An explicit `cozy init component --ai` supplies the installation
decision independently of the model, documents and build. Cozy verifies the
selected archive and checks its destinations against authored inputs, generated
files and planned backups before writing. Both scaffold layouts install the
same admitted bytes under the application root. Existing AI files can be reused
when their bytes and permissions agree with the release. The installation path
creates missing files and preserves existing permissions.

The project-local `.cozy/ai-bundle.json` records release attribution and the
exact archive digest. CAR metadata and dependency versions remain owned by
`project.yaml`. The installed wrapper is available for a later explicit
invocation using separately supplied runtime inputs. Host credentials and
trust remain under host ownership.

The four combinations of document import and explicit AI installation share the
same model, generated build and project metadata boundary. Documents and bundle
assets add project-local inputs; neither owns component identity or build
dependencies. Initialization installs these files without invoking the wrapper
or starting application services. Generation, build and application runtime
are subsequent operations with their own inputs and evidence. Toolchain
integration acceptance is independent of the scaffold and build outcomes.

Generated projects do not create `BuildVersion.scala` and do not duplicate
standard `publish` or `publishLocal` delegation. Those publication tasks are
owned by `sbt-cozy` when `packaging.kind` is `car` or `sar`.

Generated projects also do not create
`src/main/car/component-descriptor.json`. CAR packaging derives the descriptor
name, version, component identity, and extensions from the SBT settings
projected from `project.yaml`. A source descriptor would duplicate identity and
make a `project.yaml`-only version update fail descriptor validation.

When a CAR supplies `assembly-descriptor.yaml`, its subsystem version and its
primary component entry must equal the CAR name/component version projected
from `project.yaml`. Packaging validates this self coordinate before writing
the archive. Assembly dependency coordinates remain independently authored
runtime inputs.
