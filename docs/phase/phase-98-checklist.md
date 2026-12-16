# Phase 98 Checklist — SalesOrder CQRS generation and CNCF handoff

status=planned
execution_started=false

Plan: [Phase 98](phase-98.md)

## P98-01 — Baseline

- [ ] Parse the sample, trace its owning root, ordered nested items, named command and separate Views through normalized CML, and compile the generated consumer Scala and CAR.
- [ ] Round-trip two lines with exact order/line identity and quantities; verify no standalone line persistence or line CRUD is exposed.

## P98-02 — Named Command

- [ ] Generate or bind the exact typed named operation to the declared Aggregate command; verify order ID, line number, quantity and access metadata, preserving the conventional update route.
- [ ] Verify missing, ambiguous or unsupported bindings fail with attributable diagnostics and no Entity CRUD fallback. Explicitly account for the supplied domain implementation and server-side validation.

## P98-03 — View and Display

- [ ] Generate or supply an explicit typed mapping for distinct summary/detail outputs from the same committed root. Detail preserves line order; total is server-owned and not entered in the GUI.
- [ ] Compile and admit the exact producer artifact through the selected Display ABI. Verify Display consumes the typed View and only formats the quantity/amounts, without changing source state.

## P98-04 — CNCF handoff

- [ ] From a clean fixture, commit quantity 2 → 3 for line 1 on the same order. Re-query independently; prove persisted root/items, View and Display agree (¥2,900 → ¥4,100), with line 2 unchanged.
- [ ] Reject quantity 0 and prove the next Query still shows quantity 3 and ¥4,100. Do not count metadata, a simulated screen, a command payload, or an optimistic client update as proof.
- [ ] Record the exact released pair and validated routes. If any valid generated handoff fails, record the first failing boundary and assign the missing behavior to Cozy, CNCF or the demo client before proposing further phase work.
