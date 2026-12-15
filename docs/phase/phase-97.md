# Phase 97 — Initialize a Textus component from CML with optional AI tools

status=planned
execution_started=false

Planned: 2026-12-14
Progress: [Phase 97 checklist](phase-97-checklist.md)
Baseline: [CAR project scaffold](../spec/car-project-scaffold.md)
Consumer: textus-toolchain-runner Phase 1 (Takumi Item Catalog)

## Goal

Extend `cozy init component` so a developer can generate a buildable Textus
project, import development documents and optionally install project-local AI
tools. A component can serve as the application. Keep one entry point, with
no new `init project` command or `--type textus` requirement.

## Planned interface

```sh
cozy init component --model takumi-item-catalog.cml \
  --phase phase-1.md --checklist phase-1-checklist.md \
  --ai --save=./takumi-item-catalog
```

| Input | Contract |
| --- | --- |
| `--save` | Required destination. Retain existing project file policies. |
| `--kind` | Preserve CLI and config precedence, with `car` as the default and `car-sar` supported. |
| `--model` | Use the supplied CML for the build. Generate the existing sample only when omitted. |
| `--phase`, `--checklist` | Import each supplied file under its original name at the project root. Omit absent files. Preserve links and report unresolved references. |
| `--ai` | Opt in to project-local AI assets. Off by default, including when both documents are present. |

Providing documents never starts a workflow. An external AI environment can
consume them without installing the bundled tools. Initialization needs
neither Codex authentication nor a running AI provider.

## Planned Steps

1. P97-01 — Share the model-aware scaffold path with `car-sbt-project`. Preserve
   existing commands, config, layouts and generated SBT metadata. Validate
   inputs before writing. Keep the supplied CML at the project root under its original name so
   relative document links work. Derive any layout-specific build copy
   from that single editable source.
2. P97-02 — Import the selected documents independently of AI setup. Preserve
   the project identity and input filenames. Keep the application plan separate
   from the Toolchain delivery plan. Report conflicts without silently replacing
   local edits. Never run generation cleanup against existing user sources.
3. P97-03 — Install a versioned bundle only on `--ai`. Toolchain supplies
   the bundle and Docker wrapper. Cozy expands `AGENTS.md`, `.agents/skills/`,
   `.codex/agents/`, `.codex/rules/`, Textus `rules/RULE.md` and required
   references and scripts into the project. Validate the selected bundle and
   relative paths. Do not import credentials, personal settings or machine-local
   links. Leave user homes untouched. Keep project trust under user control.
4. P97-04 — Build a fresh project, run the standard admin without AI, and
   qualify the optional bundle with the Toolchain consumer. Document the CLI,
   output paths, versions and compatibility results. Deliver a pinned Cozy
   artifact for the P1-03 build and P1-04 application workflow.

## Acceptance

Use the same CML to compare plain, documents-only, AI-only and combined
initialization. Plain and documents-only runs must work without the bundle.
AI-enabled runs must diagnose an absent or incompatible bundle before leaving
a partial installation. Keep application generation separate from building,
starting services and submitting work to sm-workflow.
