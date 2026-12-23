# Phase 98 — SalesOrder CQRS generation and CNCF handoff

status=closed
closed_at=2026-12-23
planned_at=2026-12-12
execution_started=true
owner=Cozy

[Progress checklist](phase-98-checklist.md) · [Producer design and rationale](../journal/2026/12/2026-12-22-phase-98-sales-order-producer-design.md)

## Delivery contract

Generate a component from SalesOrder CML that a CNCF consumer can load,
update through a named Aggregate command and query through two typed Views.
Keep the generated output, explicit application code and runtime behavior
independently observable. Deliver the exact selectors, executable fixture
and results to [Toolchain Runner Phase 2](https://github.com/asami/textus-toolchain-runner/blob/main/docs/phase/phase-2.md)
for the third demonstration. Preserve Item Catalog, existing priorities and
the current demo release.

Follow the [Aggregate/View AST](../design/aggregate-view-ast-contract.md)
and [Phase 76 producer contract](phase-76.md). [Phase 97](phase-97.md)
supplies project initialization. [Phase 51](phase-51.md) stays independent.
CNCF owns persistence, authorization, events, projection delivery and Display
admission. Flutter and Toolchain Runner own input, rendering and browser
verification. Document issuance and analytical Data Products remain in
[CNCF Phase 126](https://github.com/asami/goldenport-cncf/blob/main/docs/phase/phase-126.md).

## Shared SalesOrder reference

Resolve SO-001 to its persistent order ID. Keep SalesOrderItem values inside
the SalesOrder root, keyed by line number within that order. Preserve IDs,
SKUs, order, unit prices and the entire second line.

| Line | Unit price | Quantity before → after | Subtotal before → after |
| --- | --- | --- | --- |
| 1 | ¥1,200 | 2 → 3 | ¥2,400 → ¥3,600 |
| 2 | ¥500 | 1 → 1 | ¥500 → ¥500 |

Invoke `changeLineQuantity(orderId, lineNo, quantity, observedRevision)` once
through the authorized operation. The application implements the 1–99 rule,
membership check and checked whole-JPY arithmetic. CNCF guards the observed
revision. Never accept computed amounts as inputs. For the same stored ID
and order number, read the following results independently.

- `SalesOrderSummaryView` returns ID, order number, line count 2 and
  total ¥2,900 before the change and ¥4,100 afterward.
- `SalesOrderDetailView` returns ID, order number, the same total and
  ordered lines with line number, SKU, unit price, quantity and subtotal.
- Display formats the typed values. Re-query after rejection of quantity 0
  and verify quantity 3 and total ¥4,100. A command response or optimistic
  screen update cannot establish persistence.

## Work sequence and handoffs

| Step | Deliverable | Required evidence |
| --- | --- | --- |
| P98-01-model | CML fixture and normalized contract | Real parser output and diagnostics |
| P98-01 | Packaged baseline | Generated Scala, consumer compilation, CAR and codec round-trip |
| P98-02 | Typed Command adapter | One resolved port, supplied implementation, failures and conventional update regression |
| P98-03-views | Query bindings | Distinct typed mappings for summary and detail |
| P98-03 | Admitted Display producer | P126-01 decision, P126-02 coverage, actual provider and ABI checks |
| P98-04-runtime | Consumer integration | Durable readback, event correlation and unchanged state on refusals |
| P98-04 | Handoff to P2-00 | Reproducible evidence and explicit release status |

P98-01 through P98-03-views can proceed with a local consumer fixture.
P98-03 requires the adopted CNCF subset. Keep proposed v2 features out of
v1 output. Record the first failing boundary and return it to its owner.
A fixture simulating the missing consumer cannot close that Step. Neither
the rest of Phase 126 nor browser completion gates producer acceptance.

## Execution and closure

Select repository `cozy`, revision 4 and the paired paths
`docs/phase/phase-98.md` and `docs/phase/phase-98-checklist.md`.
Start at P98-01-model. Resume from the first incomplete dependency in the
same Session. The original four Step IDs remain milestone references.

Record actual evidence for each bound item, including the fixture, tool
versions, selected suites, expected and observed results and artifact paths.
Use standard compile and test checks. Include new generated-consumer tests
in the build from P98-01 onward. Verify that they ran. A green root compile
alone says nothing about generated Scala 3 or CAR loading. Run the full
Phase test and independent review before closure.

P98-04 accepts the exact local SNAPSHOT candidate verified by P98-04-runtime
for the Toolchain Runner P2-00 demo. Retain the CAR and CNCF runtime identities,
source revisions, digests, and observed routes. Requalify any boundary affected
by a changed artifact or runtime.

Cozy owns the follow-up with CNCF to qualify the exact released pair and its
affected routes before formal distribution. Record those results under the
release process. Toolchain Runner owns consumer and browser acceptance under
Phase 2.

## Accepted outcome

Phase 98 closed locally in the original session after all seven Steps,
the Phase repair, full tests, and independent Phase review were accepted.
The fixed SNAPSHOT CAR and CNCF runtime are described in the
[SalesOrder handoff](../spec/sales-order-cqrs-handoff.md).

## Native execution plan

```sm-workflow-plan
{
  "schemaVersion": "sm-workflow.phase-plan.v1",
  "plan": {
    "identity": "cozy-phase-98",
    "revision": "4",
    "phase": "PHASE-98",
    "repository": "cozy",
    "steps": [
      {
        "identity": "P98-01-model",
        "purpose": "Normalize a self-contained SalesOrder fixture",
        "ownedPaths": [
          "src/test/fixtures/sales-order-cqrs",
          "src/test/scala/cozy/modeler",
          "src/main/scala/cozy/modeler"
        ],
        "dependencies": [],
        "checks": [
          "compile",
          "test"
        ]
      },
      {
        "identity": "P98-01",
        "purpose": "Compile and package the generated baseline",
        "ownedPaths": [
          "src/test/fixtures/sales-order-cqrs",
          "src/test/scala/cozy/modeler",
          "src/main/scala/cozy/modeler",
          "build.sbt"
        ],
        "dependencies": [
          "P98-01-model"
        ],
        "checks": [
          "compile",
          "test"
        ]
      },
      {
        "identity": "P98-02",
        "purpose": "Bind the named Aggregate command",
        "ownedPaths": [
          "src/test/fixtures/sales-order-cqrs",
          "src/test/scala/cozy/modeler",
          "src/main/scala/cozy/modeler",
          "build.sbt"
        ],
        "dependencies": [
          "P98-01"
        ],
        "checks": [
          "compile",
          "test"
        ]
      },
      {
        "identity": "P98-03-views",
        "purpose": "Generate distinct typed Query outputs",
        "ownedPaths": [
          "src/test/fixtures/sales-order-cqrs",
          "src/test/scala/cozy/modeler",
          "src/main/scala/cozy/modeler",
          "src/main/scala/cozy/ui",
          "src/test/scala/cozy/ui"
        ],
        "dependencies": [
          "P98-02"
        ],
        "checks": [
          "compile",
          "test"
        ]
      },
      {
        "identity": "P98-03",
        "purpose": "Admit the selected Display contract",
        "ownedPaths": [
          "src/test/fixtures/sales-order-cqrs",
          "src/test/scala/cozy/modeler",
          "src/main/scala/cozy/modeler",
          "src/main/scala/cozy/ui",
          "src/test/scala/cozy/ui",
          "build.sbt"
        ],
        "dependencies": [
          "P98-03-views"
        ],
        "checks": [
          "compile",
          "test"
        ]
      },
      {
        "identity": "P98-04-runtime",
        "purpose": "Verify the committed change and refusal cases",
        "ownedPaths": [
          "src/test/fixtures/sales-order-cqrs",
          "src/test/scala/cozy/modeler",
          "build.sbt",
          "src/main/scala/cozy/modeler/ModelServiceOperationProjector.scala"
        ],
        "dependencies": [
          "P98-03"
        ],
        "checks": [
          "compile",
          "test"
        ]
      },
      {
        "identity": "P98-04",
        "purpose": "Deliver reproducible qualification evidence for the fixed local demo artifacts",
        "ownedPaths": [
          "src/test/fixtures/sales-order-cqrs",
          "src/test/scala/cozy/modeler",
          "docs/spec/sales-order-cqrs-handoff.md"
        ],
        "dependencies": [
          "P98-04-runtime"
        ],
        "checks": [
          "compile",
          "test"
        ]
      }
    ],
    "phaseChecks": [
      "test"
    ],
    "repairLimit": 10,
    "phaseRepairInventory": []
  },
  "bindings": [
    {
      "step": "P98-01-model",
      "items": [
        "P98-01-model",
        "P98-01-model.b"
      ]
    },
    {
      "step": "P98-01",
      "items": [
        "P98-01",
        "P98-01.b",
        "P98-01.c"
      ]
    },
    {
      "step": "P98-02",
      "items": [
        "P98-02",
        "P98-02.b",
        "P98-02.c"
      ]
    },
    {
      "step": "P98-03-views",
      "items": [
        "P98-03-views",
        "P98-03-views.b"
      ]
    },
    {
      "step": "P98-03",
      "items": [
        "P98-03",
        "P98-03.b",
        "P98-03.c"
      ]
    },
    {
      "step": "P98-04-runtime",
      "items": [
        "P98-04-runtime",
        "P98-04-runtime.b",
        "P98-04-runtime.c"
      ]
    },
    {
      "step": "P98-04",
      "items": [
        "P98-04",
        "P98-04.b",
        "P98-04.c"
      ]
    }
  ]
}
```
