# Phase 97 Checklist — Textus component initialization

status=planned
execution_started=false

Plan: [Phase 97](phase-97.md)

## P97-01 — Shared scaffold

- [ ] Verify the legacy sample, config precedence, required destination, both layouts and existing `car-sbt-project` calls.
- [ ] Build from supplied CML. Change one label and rebuild from the same source. Reject missing or invalid explicit input without substituting the sample.

## P97-02 — Development documents

- [ ] Test neither document, each alone and both together. Verify names, contents, relative links and root selection by the consumer.
- [ ] Verify that documents alone install no AI assets and start no workflow. Check repeated initialization, conflicts and preservation of user sources.

## P97-03 — Optional AI bundle

- [ ] With and without documents, verify `--ai` installs the matching instructions, Skills, Agents, Rules and wrapper with working references and executable permissions.
- [ ] Check missing or incompatible bundles, conflicting local assets and absence of credentials, host-specific links and writes to user homes. Without `--ai`, preserve an existing external setup.

## P97-04 — Consumer qualification

- [ ] Verify all four combinations of documents and AI setup using one model. Build and start the generated component without a Codex login.
- [ ] Record the Cozy artifact and bundle versions, invocation and output inventory. With Toolchain, confirm the generated app documents and project-local AI assets can drive an issued task and accepted return. Keep host and container evidence separate.
