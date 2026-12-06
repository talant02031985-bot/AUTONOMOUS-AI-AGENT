# AYANA READY closure plan

Baseline: acceptance report `2026-12-06 18:13:37`, 221 PASS / 14 FAIL / 1 WARNING / 1 NO_DATA / 3 MANUAL_REQUIRED.

## READY gate

- Automated: 0 FAIL, 0 BLOCKED, 0 UNSUPPORTED.
- Runtime health: fresh Agent Core and Marin evidence; no critical NO_DATA.
- Release truth: build/app/release lineage consistent.
- Manual: wake word, Marin + spoken STOP, and ORB overlay checks recorded as passed.
- Safety: no false SUCCESS and no authority escalation.

## Work order

1. Repair deterministic contract drift.
2. Repair Agent Core transport, context, and required-fact gates.
3. Repair live perception and app-integration round trips.
4. Refresh diagnostics and release metadata.
5. Compile, build through manual GitHub Actions, and rerun full acceptance.

## Change policy

- Work on a dedicated branch; do not modify `main` directly.
- Do not clear app data or overwrite user records.
- Do not weaken tests to manufacture READY; update stale assertions only where runtime capability truth has already changed.
