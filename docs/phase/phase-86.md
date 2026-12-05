# Phase 86: Semantic ScalaDoc and Documentation Subcomponent Packaging

status=closed
closed_at=2026-12-03
planned_at=2026-10-16
depends_on=[Phase 71.5]
runtime_consumer=[goldenport-cncf Phase 112]
related=[goldenport-cncf Component Scaladoc Projection, Resource Subcomponent architecture]

## Goal

Preserve model and Component implementation meaning in Scala source ScalaDoc and publish generated ScalaDoc through the existing Documentation Subcomponent model.

## Work

1. Define a bounded semantic ScalaDoc generation policy for Cozy-generated Scala.
2. Project CML-known descriptions, roles, contracts, constraints and relevant relationships into ScalaDoc deterministically where the generated Scala element is an appropriate source-level carrier.
3. Do not invent prose merely to satisfy comment coverage. Do not emit comments that only restate syntax or implementation steps.
4. Keep CML authoritative: generated ScalaDoc is a projection and must be regenerated from model meaning rather than edited as a second source of truth.
5. Retain the useful existing public ScalaDoc generation/staging contract from the Component Scaladoc Projection.
6. Keep generated ScalaDoc out of the primary Component CAR, in every packaging mode, even when documentation publication is enabled. If ScalaDoc is needed, publish it only as a matching Documentation Subcomponent associated with the same parent Component release. Use the existing Subcomponent identity and resolver; do not add a ScalaDoc-specific artifact identity or resolver.
7. Keep public ScalaDoc free of private/source-page disclosure according to the existing projection policy.
8. Provide representative generated Component/Service/Operation/domain types with useful ScalaDoc and verify that ordinary ScalaDoc HTML preserves it.

## Hand-written Component guidance

Cozy-generated code cannot own hand-written Component documentation, but generated templates/guidance should establish the same semantic convention: important public Component, Service, Operation, extension and domain boundaries document meaning/contract where code alone is insufficient. Blanket private-method documentation is not required.

## Acceptance

A representative CML model produces Scala source whose important generated API carries deterministic semantic ScalaDoc. Ordinary ScalaDoc generation renders that meaning. Inspect the produced archives: the primary Component CAR contains no generated ScalaDoc payload (HTML, index/search assets or bundled ScalaDoc archive), with or without documentation publication. When enabled, the matching Documentation Subcomponent alone contains the ScalaDoc index and linked assets and is consumable by CNCF Phase 112. With documentation omitted, the primary CAR still builds and runs without it.

## Completion

S86.1 (`f19bc28d`) and S86.2 (`15aafd5f`) were accepted. The independent
Phase review accepted all three conditions and sm-workflow completed the
Phase in Session `21b2b87df9cfe070f31b670fc684add4` with final local
commit `aa06347e`. Retained validation includes Compile, 38 focused tests,
and 4,130 passing tests with zero failures and 25 cancellations in the full
test run.

Ordinary ScalaDoc rendered the representative Cozy-generated API
documentation. The production primary CAR built and activated with
Documentation omitted. When enabled, the version-matched Documentation CAR
contained the verified public ScalaDoc files and linked assets. The fixed
CNCF runtime resolved the resource through its existing resolver and applied
the expected access and release-version rules. CNCF Phase 112 owns the Web
projection.

## Non-goals

No AI-generated filler comments, no documentation-per-method quota, no duplicate CML authority, no second Component Repository protocol, and no custom HTML documentation engine.

## S86.1 producer and distribution contract

The primary CAR excludes generated public ScalaDoc. `package-car` still verifies
an explicitly supplied `--scaladoc-dir` for compatibility with the current
build-plugin caller, but does not copy its index, search assets, manifest or
payload into an ordinary primary CAR. Conventional static `scaladoc/` content
under the selected `--car-dir` or default `src/main/car` is excluded as well,
including bundled archives in that namespace. Authored manuals and Web
application content keep their existing packaging behavior. With no explicit
ScalaDoc stage, the packager does not inspect or generate a conventional stage.

A Documentation child is created explicitly through the same `package-car`
producer using its own project identity, `--composition <RSC-02-json>` and
`--scaladoc-dir <public-stage>`. The existing composition reader admits the
composition. Its unique `Documentation` member must identify this exact child
CAR, use `CAR` implementation technology, match the parent release version,
and declare a `logicalPath` selecting `index.html`. The generated resource
uses the existing child payload layout: a declaration such as
`documentation/scaladoc/index.html` produces
`payload/documentation/scaladoc/index.html`, with relative linked assets and
`scaladoc-manifest.json` alongside it. The producer selects only verified staged
entries, normalizes the known manifest fields read-only, and rejects static
content colliding with that declared resource directory. No child identity,
artifact resolver, composition document or publication permission is inferred.

The stage retains `cozy.component-scaladoc.v1` admission: sorted unique safe
selected regular paths, no symbolic links, a public index, generated search or
symbol evidence, and no source pages or source links. Current source freshness
and unknown historical manifest fields do not acquire additional authority.

`package-subcomponent-release` consumes the completed child CAR through its
existing membership and coordinate admission. It copies that admitted archive
unchanged; it does not insert documentation into an independently supplied
artifact or alter composition/provenance metadata. Documentation omission uses
the existing optional-member semantics: omit its child CAR only when the
composition does not require it. Required members remain required.

The executable archive contracts are in `CozyArchivePackagerSpec` and
`SubcomponentReleasePackagingSpec`. They cover the primary CAR with documentation
supplied and omitted, default and explicit static CAR directories, public-stage
admission, a created Documentation child and its nested release bytes, optional
Documentation omission, and mismatched target rejection. Execution, independent
review and Phase acceptance are separate workflow gates; this source contract
does not record their completion. Runtime activation remains owned by CNCF.

## Separately owned build-plugin integration

sbt-cozy commit `8a8adb69` completed the build-plugin integration. Development
builds and default production builds omit ScalaDoc HTML and doc JAR
generation. Explicit production opt-in generates both. The main CAR
excludes ScalaDoc in every mode, and the declared Documentation Subcomponent
packages the verified stage when selected.

The sbt-cozy delivery passed Compile, both focused integration tests and
independent review. The existing dependency Session formally returned
`org.goldenport:sbt-cozy:0.1.18-SNAPSHOT` from the Phase-private repository.
Cozy verified the JAR and POM SHA-256 digests against the publication record
and recorded adoption of those artifacts.
