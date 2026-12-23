# SalesOrder CQRS consumer handoff

Toolchain Runner P2-00 uses the frozen SalesOrder CAR and CNCF runtime
identified below. Phase 98 plan revision 4 defines this exact local SNAPSHOT
combination as the P98-04 qualification target. Toolchain owns the P2-00
consumer and browser acceptance. Cozy and CNCF own qualification of the
released pair before formal distribution.

## Reproducible inputs and identity

The source candidate is Cozy commit `8cf5ad227ad3d0c9b9d7b51f030bb527e0d4875a`,
tree `e7472ab78fc283fdda8c7ff561da4154bd006cd4`. Its fixture is
`src/test/fixtures/sales-order-cqrs/sales-order.cml`. The `display-v2` project
combines that file with its CML fragments. The supplied
`SalesOrderCommands.scala` and `SalesOrderReads.scala` are in
`src/main/scala/salesorder/application` under the fixture.
`display-v2/src/main/scala` supplies `DisplayRows.scala` and `Bindings.scala`.
`display-v2/project.yaml` and `display-v2/src/main/car/component-descriptor.json`
provide packaging inputs.

The actual generator is `cozy.Cozy` run from the root project's compiled
classpath at the source candidate above. The fixture's `project.yaml` declares
Cozy `0.3.5.1`. The fixture uses Scala 3.3.8, sbt 1.9.7 and CNCF
`org.goldenport:goldenport-cncf_3:0.5.8-SNAPSHOT`. The corresponding CNCF source
is commit `a71fe22c291f6e7904a6faedde7c15e877b7781d`. Identify the runtime by
source, coordinate and SHA-256.

The retained private handoff is
`target/sm-workflow/tasks/cozy-phase98-20261222/p98-04-toolchain-handoff/`
in the Cozy checkout. It contains `qualification.json`, the exact derived CML,
CAR metadata, `SHA256SUMS`, the tested CAR and CNCF JAR and POM. Use Table 1
and `SHA256SUMS` to verify the three files before use.

**Table 1. Frozen local artifacts**

| Input | SHA-256 |
| --- | --- |
| `fixture-sales-order-cqrs-0.1.0-SNAPSHOT.car` | `cee159ccbb4d8b421cd15c5df697532ef6f6080fbd2f1d0cf5936891b8bafd16` |
| `goldenport-cncf_3-0.5.8-SNAPSHOT.jar` | `83bd3626885ffd51a36414e2e9dae4f7584c200575413ca4cce29f4a43944804` |
| `goldenport-cncf_3-0.5.8-SNAPSHOT.pom` | `874cc228c9586a0e69f42dd51fe9e14bda608ef267c91fc8debec3444a9270f7` |

The retained `runtime-classpath.txt` records the on-host dependency paths.
Verify each dependency path in the consumer environment and use the preserved
CNCF JAR as the sole CNCF runtime on the JVM and component dependency
classpaths. The original execution selected and loaded
`~/.ivy2/local/org.goldenport/goldenport-cncf_3/0.5.8-SNAPSHOT/jars/goldenport-cncf_3.jar`
as the code source of `DisplayV2Provider`. The measured SHA-256 matched the
producer handoff independently of the JVM property described below, and the
preserved JAR has the same digest. The test originally loaded its generated
fixture CAR from `src/test/fixtures/sales-order-cqrs/display-v2/target/`. The
handoff holds the frozen copy.

## Generation and registration

To reproduce the package from source, use clean output directories at the Cozy
revision above. The `salesOrderDisplayV2Fixture` managed-source task first
derives the embedded `SimpleEntity` variant, adds the command's `requestKey`,
and selects the v2 Views and Display. It inserts `view.cml.inc`,
`values.cml.inc`, `queries.cml.inc` and `operations.cml.inc`, in that order,
before the VALUE, RELATIONSHIP, SERVICE and EVENT sections respectively. It
replaces the Logical UI section with the v2 declaration followed by
`display.cml.inc`, then writes `target/sales-order-v2-derived.cml` in the
fixture project. The retained derived CML provides a comparison input.

The task clears its generated Scala and Cozy metadata directories and invokes
the root project's `cozy.Cozy` runner with these arguments.

```text
modeler-scala <derived-cml> --save <empty-output> --component-namespace org.example.fixture --component-id SalesOrderCqrs
```

The fixture compiles the generated and supplied Scala, installs the generated
provider SPI resource and `META-INF/cozy/statemachine-workflow-abi.json`, and
packages the compiled component with `cozyBuildCar`. The CAR excludes
dependencies as declared in `project.yaml`. Use the repository's registered
serial SBT route for the task selectors below.

```text
compile
salesOrderDisplayV2Fixture / clean
salesOrderDisplayV2Fixture / cozyBuildCar
salesOrderDisplayV2Fixture / Test / testOnly SalesOrderDisplayV2CarSpec
test
```

For clean reproduction, run the fixture clean before generation and keep all
reproduction outputs outside the handoff directory. Compare the derived CML,
CAR contents and SHA-256, and loaded CNCF digest with the retained evidence.
Keep any rebuilt CAR separately identified according to the measured result.

The clean reproduction produced identical derived CML and identical contents
for every CAR member, including `component/main.jar`, and all 549 members of
that JAR. The regenerated CAR in the fixture's `display-v2/target/` directory
had outer archive SHA-256
`55010c74dcbd8ccf845c861695514f564f5a2f868e9f0676c07b37fe16660e58`.
The qualified frozen CAR retains the distinct SHA-256 in Table 1. See
`p98-04-toolchain-handoff/p98-04-clean-reproduction-comparison.json`
under `target/sm-workflow/tasks/cozy-phase98-20261222/`.

The SBT test task forks and builds its own CAR. To exercise the frozen CAR,
use the fixture's compiled test runtime with the handoff CAR, external
dependencies and digest supplied as JVM properties. Table 2 maps each
property to its input.

**Table 2. Fixed-artifact test inputs**

| Property | Value for the fixed-artifact run |
| --- | --- |
| `salesorder.v2.car` | Absolute path to the frozen CAR in Table 1. |
| `salesorder.v2.dependencies` | JVM path-separated dependency files with exactly one CNCF runtime JAR, the preserved copy in Table 1. Ensure the test JVM resolves the same JAR. |
| `salesorder.v2.cncf.sha256` | Expected CNCF SHA-256 in Table 1. Pass it explicitly for artifact qualification. |

Use `show salesOrderDisplayV2Fixture / Test / fullClasspath` to locate the
compiled test runtime, select the preserved CNCF JAR there, and run the suite
from a scratch working directory for its fresh SQLite output.

```text
java -Dsalesorder.v2.car=<frozen-car> -Dsalesorder.v2.dependencies=<dependencies> -Dsalesorder.v2.cncf.sha256=<cncf-sha256> -cp <fixture-test-classpath> org.scalatest.tools.Runner -o -s SalesOrderDisplayV2CarSpec
```

`SalesOrderDisplayV2CarSpec` requires exactly one selected CNCF JAR and checks
that it is the same file as the loaded provider class origin. The digest
comparison in the spec activates when `salesorder.v2.cncf.sha256` is supplied.
`producer-jar-qualification.json` records the independent exact comparison
for the retained predecessor run.

The CAR identifies `org.example.fixture.SalesOrderCqrs` version
`0.1.0-SNAPSHOT` with dependencies excluded. Its component descriptor declares
`displayV2Abi: "2"` and optimistic concurrency for `sales_order`. The main
JAR contains the generated
`META-INF/services/org.goldenport.cncf.display.DisplayV2Provider` registration
and the ABI sidecar. The fixture loads the CAR through
`GenericSubsystemFactory.default` with the external dependencies. It verifies
artifact source type `car` and the `ComponentLocalFirstClassLoader`.

## Consumer sequence

Use a fresh managed SQLite resource for both the root and the
`ComponentEventDomain`, with
`textus.component.datastores.application.policy=external-required`,
`textus.datastore.kind=sqlite` and `textus.datastore.sqlite.path` set to the
new database path. The host binds the actual component instance and
embedded-revision root to the `application` store, with dedicated cursor,
event, index and receipt collections, and initializes the domain. Reopening
existing storage requires the CNCF reopen contract. The executable fixture
configures the domain and authorized history reader through
`SalesOrderEventFixture` and admits the subsystem through
`RuntimeBindingAdmissionFixture`. A consumer host provides equivalent
CNCF configuration and authorization. The qualification caller was an
authenticated user with `content_manager`, the component's
`service-grant:consumer:org.example.fixture.SalesOrderCqrs`, and `event_view`
for authorized history access. CNCF owns authorization, revision checks,
transaction and committed-event publication.

Use the following sequence to correlate the command, state and event history.

1. Create the order through `entity.createSalesOrder` with `orderNumber=SO-001`
   and the restored canonical `EntityId` as `id`. The fixture uses major
   `major`, minor `minor`, the generated SalesOrder collection, `Instant.EPOCH`
   and suffix `one`. Seed ordered lines `(2, SKU-2, 500, 1, 500)`
   and `(1, SKU-1, 1200, 2, 2400)` as `(lineNo, SKU, unit price, quantity,
   subtotal)`, total 2900 yen. Use `textus.runtime.command.execution-mode =
   sync-direct-no-job`. Retain the canonical ID from the seed for all
   subsequent requests. Authorized event history starts empty.
2. Independently call `SalesOrderService.readSummary` and `readDetail` with
   `orderId` set to that ID. Call `display-v2.query` with `resourceType =
   SalesOrder`, `screenId = sales-order-v2-list`, and `display-v2.read` with
   the same `resourceType`, `screenId = sales-order-v2-detail` and the
   canonical `resourceId`. Display uses the registered
   `SalesOrderService.listDisplay` bounded Store query for the list and
   `SalesOrderService.readDisplay` for the detail snapshot. Each resource
   carries the ID and revision of its corresponding read. The initial root is
   revision 1. Compare revisions across SQLite, the single-ID Detail View and
   both Display resources. The single-ID Summary View returns the ID, order
   number, line count and total.
3. Submit `SalesOrderService.changeLineQuantity` once, synchronously, with
   `orderId`, `lineNo = 1`, `quantity = 3`, `observedRevision = 1`, and
   `requestKey = change-original`. Use `sync-direct-no-job` here too. Request
   keys are 1–128 ASCII letters, digits, periods, underscores or hyphens. A
   new request needs a new key. After an uncertain response, independently
   inspect the persisted root and authorized history before recovery. The
   consumer sequence issues no automatic retry. An intentional identical
   replay is a separate idempotency probe.
4. Independently reread SQLite, both Views, both Display surfaces and authorized
   committed-event history. Expect two lines, total 4100 yen, revision 2,
   line 1 subtotal 3600, unchanged unit prices and line 2, and one new
   `salesOrderLineQuantityChanged` event. Check that its `component.root.id`
   is the canonical persisted root ID and `component.root.revision` is 2.

## Retained observations and boundaries

P98-04-runtime validation
`2c6a4ba51ab9704ae2f3dc934bd75c2e:ordered-validation:1070:validation`
records terminal exit 0 for both `compile` and `test` for tree
`e7472ab78fc283fdda8c7ff561da4154bd006cd4`. The checks are in
`read-p98-04-runtime-independent-review-1079/response.json`, and the review
acceptance is in `p98-04-runtime-independent-review-1079-dispatch/worker-result.json`.
Both paths are relative to `target/sm-workflow/tasks/cozy-phase98-20261222/`.
The sibling directory `p98-04-runtime-revalidation-car-evidence/` contains
`all-test-summary.txt`, which records 4,171 successes in 284 root suites,
25 canceled and two ignored, nine successes in six baseline fixture suites,
and two successes in one Display CAR suite. All three groups recorded zero
failures or aborted suites. This predecessor run qualifies the frozen CAR.

The retained `display-car-test.log` records the passing before and after
assertions and the empty event baseline. The SQLite readback used the
`orders.sqlite3` path in `sqlite-source.txt`. `persisted-root.json` records
`SO-001` at
`major-minor-entity-ec1_5_major_5_minor_11_sales_order-0-one`, revision 2,
with ordered lines 2 and 1, quantities 1 and 3, subtotals 500 and 3600 yen,
and total 4100 yen. `persisted-events.json` records one transactional stored
`salesOrderLineQuantityChanged` event at history sequence 1 for the same ID
and committed revision 2. The executable assertions confirm the initial
2900 yen and revision 1, both single-ID View reads, both independent Display
reads and the separately authorized history read.

For the initial P98-04 handoff candidate, Step receipt
`2c6a4ba51ab9704ae2f3dc934bd75c2e:ordered-validation:1111:validation`
records exit 0 for `compile` and `test`. Under the same task directory,
`p98-04-rev4-step-validation-evidence/test-summary.txt` records 4,171 root
test successes, nine baseline fixture test successes and two test successes
using the regenerated Display CAR, with zero failures across the three
groups. The regenerated-artifact run supports the clean reproduction.
Full Phase validation was pending at this review boundary. The Phase
workflow records its validation and closure separately.

Table 3 maps the qualification and regression evidence to its producer.

**Table 3. Producer and regression evidence**

| Producer or boundary | Retained evidence |
| --- | --- |
| Cozy model, packaging and command | `SalesOrderCqrsNormalizationSpec` covers declarations and use of the typed committed-event writer for the embedded request-key variant. `SalesOrderPackageSpec` and `SalesOrderCommandsSpec` cover baseline packaging and the supplied command. `SalesOrderDisplayV2CarSpec` exercises the named operation and authorized queries through the normal CAR. |
| CNCF state, revision and event | CNCF's managed SQLite domain commits the generated operation through `aggregate_update_observed_with_events_c`. The CAR spec reads the root independently through SQLite and the authorized history through `SalesOrderEventFixture`. |
| Cozy conventional generation and existing Logical UI | The accepted root run covers standard update-record generation in `ModelerScalaGenerationSpec`, conventional SimpleEntity projection in `SalesOrderCqrsNormalizationSpec`, and the existing Logical UI contracts in `LogicalUiAbiGenerationSpec`, `CozyLogicalUiSpec` and `CozyLogicalUiRuntimeSpec`. |
| Cozy single-ID and baseline read compatibility | The baseline fixture run covers typed single-ID reads and command readback in `SalesOrderCommandRuntimeSpec`, typed read bindings in `SalesOrderReadBindingCompileSpec`, and line and row contracts in `SalesOrderLineCodecSpec` and `SalesOrderListRowSpec`. |
| Toolchain Item Catalog baseline | `item-catalog-regression-baseline.json` points to the earlier Toolchain verification. Clean generation with plain inputs and with the formal AI bundle, and all browser variants, passed on arm64 and amd64. That run used Cozy `0.3.5.1` at `0413859b6527eb02c0b0bf8ac9eef0a3f7a4a20a` with CNCF `0.5.7`. It supplies independent compatibility context for the Item Catalog. |

After the successful change, the CAR spec compares persisted state and
authorized event history after explicit identical replay, reuse of the same
key with a different quantity, and an old revision submitted under a new
key. The stale response has reason `stale-entity-revision` with observed
revision 1 and current revision 2. The spec also checks quantities 0 and 100,
unknown line 999, an unknown order, an unauthorized mutation, and isolated
multiplication and addition overflow. The refusals preserve the corresponding
root, revision and event history. The missing root stays absent and has empty
history. Anonymous and ungranted Display callers receive a failure without
the protected order number or canonical ID. Unauthorized history access also
fails.

Toolchain's P2-00 consumer acceptance uses the frozen artifacts and the
operation sequence above. Toolchain verifies SalesOrder browser behavior
under its own acceptance route. Before formal distribution, Cozy and CNCF
identify the released artifacts and source revisions, verify their origins
and runtime resolution, rerun the ordinary generated-CAR acceptance on the
affected routes, and record the results under their release process.
