# CAR Project Scaffold Specification

## Generated Files

For a `car` layout, `cozy init component` and `cozy car-sbt-project` must
generate:

- `project.yaml`;
- `build.sbt`;
- `project/ProjectYamlBuild.scala`;
- `project/build.properties`;
- `project/plugins.sbt`;
- the requested CML, Scala, test, CAR, Web, and script surfaces.

For a `car-sar` layout, the same metadata contract is generated at
`component/project.yaml`, while `ProjectYamlBuild.scala` remains under the root
SBT `project/` directory.

## Supplied CML

Use `cozy init component --model <file.cml>` or pass `<file.cml>` as the
positional model to `cozy car-sbt-project`. Both layouts keep the supplied
bytes and filename at the application root. The CAR+SAR component build reads
that same root model. Generation refreshes a derived input under the component
build's `target/` directory each time it checks for changes. A fresh build, a
build after `clean`, and a build after a root model edit all use the current
root file. The scaffold reads CML WEB metadata for the initial form descriptor.

When no project identity is supplied, a single CML component whose declared
package matches its canonical JVM package can seed `project.namespace` and
`project.id`. These initial values are written to `project.yaml`. Authored
canonical project configuration takes precedence, and explicitly supplied
legacy identity inputs retain their existing behavior.

An explicit model must be a readable regular file. A missing option value, an
unreadable input, or a conflicting model at the destination fails before project
files are written. Reusing the same model file or an identical existing root
copy preserves it. The scaffold overwrite policy applies to generated project
files, while the authored CML is protected in every policy. `--no-project-files`
skips installing the model and scaffold. Existing Scala sources are preserved.

Omitting the model creates the legacy sample under `src/main/cozy` in the
component directory. `car-sbt-project` also retains its legacy non-CML source
route, including Dox.

## Authored Development Documents

`cozy init component` accepts `--phase` and `--checklist` independently, in
separate or equals form. Each selected readable regular file is copied unchanged
to the application root under its original basename. These documents do not
select AI installation or affect project identity. Existing identical files are
reused; differing files, duplicate destinations and conflicts with scaffold
paths fail before writes, including in overwrite mode. `--no-project-files`
skips installation. Relative Markdown links are checked against the resulting
project inventory and existing paths; unresolved targets are reported without
rewriting content or importing additional files.

Destination collision checks use Unicode canonical decomposition, followed by
locale-independent lowercase and uppercase mapping and another decomposition,
for names on every platform, including file and parent-directory overlaps.
This conservative comparison protects authored
inputs before any project files are made, including on filesystems that treat
different Unicode spellings as the same name. Imported filenames and contents
retain their original form.

## Optional Toolchain AI Bundle

Use `cozy init component --ai --ai-bundle <archive.zip> --ai-bundle-sha256 <sha256>`
to install the Toolchain AI bundle. Both selector options accept
separate or equals form and must be supplied together. With `--ai` and an
explicit `--config`, the selector can instead come from `project.aiBundle.path`
and `project.aiBundle.sha256`. A relative archive path is interpreted from the
config file's directory. The CLI pair takes precedence as a unit. Obtain the
archive digest independently from the Toolchain handoff. `--ai` is a standalone
switch. Ordinary initialization and builds have no bundle dependency.
`--no-project-files` suppresses bundle selection and installation.

Cozy accepts Toolchain's `takumi-project-ai` version `0.1.0-dev.1`, schema
`takumi.project-ai-bundle.v1` and consumer contract `p97-03-v1`. Cozy `0.3.5.1`
accepts exactly `0.1.1` and `0.1.1-SNAPSHOT` as the manifest's
`compatibility.smWorkflowVersion`. The ZIP has a root `manifest.json` and the
exact `project/<path>` entries it declares. Cozy checks the archive pin,
producer, compatibility, permitted roles and paths, and per-file digests and
modes. It checks the direct Markdown references in the root instructions,
project rules and skills against the installed inventory.
The separate `cncf-delegate-task` maintenance skill and transitive historical
references are outside that inventory.

Both layouts install the declared assets under the application root, including
`AGENTS.md`, project-local `.agents/` and `.codex/` files, Textus `rules/`, and
`scripts/takumi/run-workflow.sh`. The wrapper uses mode `0755`, and the other
files use `0644`. Cozy records the producer, version, contract and archive digest
in `.cozy/ai-bundle.json`. Existing identical files with the declared modes can
be reused. An incompatible bundle, unsafe path or conflict fails before any
scaffold writes, including in overwrite mode. Initialization installs files
only. Toolchain supplies the wrapper's runtime inputs separately, and host
authentication and trust stay with the host.

## Independent Initializer Selections

For the same supplied model, document import and AI installation are independent
selections in both layouts. Plain initialization adds neither; documents-only
adds the selected root documents; AI-only adds the admitted bundle and its
attribution; combined initialization adds both. The shared scaffold, build
inputs and project identity remain the same. Existing external AI settings are
preserved in each route. `ModelerScaffoldSpec` compares the resulting file
inventories and contents with a self-contained bundle fixture.

Initialization, model generation, component build and application startup are
separate operations. Initialization does not invoke the wrapper, start a
service, submit workflow work or require an AI login. A source specification
for these selections does not establish that a particular delivered artifact
builds or that its application starts. Consumer qualification identifies the
executing artifact and dependencies and records build, regeneration and runtime
results separately for each execution environment. Toolchain acceptance is a
separate integration result.

## Metadata Contract

The generated `project.yaml` must declare:

```yaml
build:
  scalaVersion: "3.3.8"
  dependencies:
    compile:
      - "org.goldenport::goldenport-cncf:<development-version>"
    test:
      - "org.scalatest::scalatest:3.2.19"
      - "org.scalatestplus::scalacheck-1-18:3.2.19.0"

packaging:
  kind: car
  car:
    abi:
      dependencies: []
    manifest_metadata:
      boundedContext: "<bounded-context>"
      domain: "<domain>"
    runtime:
      cncf:
        minimum: "<required-version>"
        excluded: []
        tested:
          - "<tested-version>"
```

Both CAR layouts must include ScalaTest and the matching ScalaTestPlus
ScalaCheck integration in `build.dependencies.test`. The integration supplies
ScalaCheck transitively and enables property specifications in a fresh project.
Neither dependency belongs in `build.dependencies.compile` or the CAR ABI
dependency list. These test dependencies are part of the standard project
metadata even without `--tests`; that option controls starter specification
source generation only. Both initialization commands follow the same contract.

`build.cozyVersion` may be added as an exact Cozy generator override; the
generated build does not write it by default. The CNCF build dependency selects
the newest proven compatible Cozy runtime when no override exists and is the exact generated-code compile
coordinate. `minimum`, `excluded`, and `tested` independently describe runtime
compatibility and validation.

`packaging.car.abi.dependencies` is the canonical declaration of component ABI
dependencies. Each non-empty entry declares `name` and `abiRange`; Maven/JVM
libraries remain under build or CAR-local dependency declarations and must not
be copied into the component ABI dependency surface.

## Build Projection

The generated build must read organization, name, component version, Scala
version, optional exact Cozy generator override, dependencies, component name, and
descriptor metadata from `project.yaml`.

The generated build must not:

- hardcode CAR identity or dependency versions;
- use `packaging.car.runtime.cncf.minimum` as the compile dependency version;
- generate `BuildVersion.scala`;
- generate `src/main/car/component-descriptor.json`; packaging must derive it
  from the current `project.yaml` identity;
- redefine standard CAR `publish` or `publishLocal` tasks.

These properties are executable in `ModelerScaffoldSpec`.

## Package Admission

For `packaging.kind: car`, packaging must use the unmerged `project.yaml` as
the authority for an optional `build.cozyVersion`, the unique CNCF compile dependency, and
`packaging.car.runtime.cncf`. Merged operation defaults must not replace those
values.

`cozy package-car` must require `--project-dir`. The referenced
`project.yaml` must explicitly classify the project as a CAR; missing or
non-CAR classification must fail before archive output. Optional generic
metadata inspection is not an archive-admission decision.

If `assembly-descriptor.yaml` is packaged, its root `version` and the
`components` entry matching the primary component must both equal
`project.component.version`. Missing or stale assembly self coordinates must
fail before archive output; packaging does not infer or rewrite them.

Packaging must resolve exactly one `META-INF/cncf/runtime.yaml` descriptor from
the actual main/library JAR set. Its root `runtime`, `module`, and `version`
must identify the exact CNCF compile dependency. The resolved version must be
inside the declared minimum/maximum range, absent from `excluded`, and present
in `tested`. Missing, multiple, malformed, mismatched, excluded, or untested
evidence must fail before the CAR archive is accepted.

If `target/cozy/generation-provenance.json` exists, packaging must revalidate
its source, generated Scala identities and bytes, aggregate digest, evidence
digest, CNCF target, and Cozy generator. It must copy accepted bytes unchanged
from the validated immutable snapshot to `generation-provenance.json` in the
CAR and reject contradictory evidence before writing the archive. Provenance
remains optional for non-generated and legacy CAR sources and must not become
a runtime dependency.

Packaging an accepted CAR project contract must also generate
`car-runtime-manifest.json` after final staging. It must preserve the declared
CNCF runtime range and hash every other regular CAR entry. A scaffold source
directory must not provide that reserved filename.

These properties are executable in `CarMetadataCompatibilitySpec` and
`CozyArchivePackagerCv06Spec`; `CozyCarRuntimeManifestSpec` fixes the
deterministic range/digest projection property.

## Review and Publication Admission

Integrated CAR lint and the Review Provider must evaluate the same unmerged
project-only compatibility decision. An accepted report must identify the
exact generator, CNCF compile coordinate, and runtime range. A rejected report
must retain the package gate's typed diagnostic code and structured detail.

CAR publication must evaluate that decision before creating warehouse output.
For an accepted declared CAR, the catalog runtime requirement must be projected
from the accepted contract even when operation defaults disagree. Resolved-JAR
identity remains package evidence and is not required again by Review or
publication.

The publication version must equal `project.component.version`. CAR/SAR
generation must read exactly one CNCF compile dependency from the unmerged
project metadata before launching the delegated generator. An optional
`build.cozyVersion` is an exact override; without it, the launcher selects
the newest proven Cozy runtime for that CNCF version. Missing CNCF authority
or a missing proven runtime mapping fails; the plugin version and ambient
settings are not substitutes.

These properties are executable in `CozyCarLintSpec`,
`CozyCarReviewProviderSpec`, and `CozyCarPublisherSpec`.


## Textus Component Project Area and Git Ignore Baseline

Project scaffolds MUST follow the CNCF Phase 101 Component Project Resource convention. Generated projects MUST include a project-generation-time Git ignore rule equivalent to:

```gitignore
.textus/*/work.d/
```

This is the generic Textus rule for all Components. Cozy MUST NOT generate component-specific ignore entries for SQLite files, worktrees, caches, temporary files, or other runtime work resources.

The standard Component project area is logically:

```text
.textus/<component>/
  config.yaml / definition files     # version-controlled
  resources/                         # version-controlled
  work.d/                            # ignored runtime/work resources
```

Cozy project generation may create only the directories/files needed by the generated project; it does not need to pre-create every Component area or every `work.d` subdirectory. The stable `.gitignore` rule MUST nevertheless be present so Components introduced later can use CNCF Phase 101 resources without modifying project Git policy.

CNCF Phase 101 owns the logical resource/layout contract. Cozy owns deterministic projection of the project scaffold and baseline `.gitignore`; generated application/domain code MUST NOT depend on the physical layout.
