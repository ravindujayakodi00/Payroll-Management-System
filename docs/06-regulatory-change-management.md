# 06 — Regulatory Change Management

> Status: Draft v0.1 · 2026-12-01 · Applies to: APIT, EPF, ETF, minimum wage, overtime, leave, gratuity and any future statutory rule
>
> Goal: when a budget, amendment act or gazette changes a statutory rule, every affected payslip is correct from the
> legal effective date, past results stay reproducible, and no change goes live without evidence and expert sign-off.

## 1. Principles
1. **Rules are data.** Most changes (rates, bands, thresholds, floors, divisors) are a new rule-pack *version*, not a code deploy.
2. **Append, never overwrite.** A new version closes the previous one's `effectiveTo`; old versions stay forever.
3. **Effective date drives selection.** The engine picks the version valid for each pay period's date, not "the latest".
4. **Announced ≠ enacted.** A budget proposal is not law. Only enacted versions are used for real payroll.
5. **Finalized runs are untouchable.** Corrections for backdated changes go through adjustment runs.
6. **Evidence and two approvals.** Every version cites the primary source and is approved by a payroll expert and a second reviewer.

## 2. Typical Sri Lankan timeline
| When | Event | System action |
|---|---|---|
| ~November | Budget speech announces changes | Compliance Watch alert → draft version with status **Announced** |
| Nov – Mar | Amendment bill / act, gazettes | Draft updated as details firm up; customers can run what-if simulations |
| Before / after 1 Apr | IRD publishes new APIT tables; EPF/ETF/DOL notices | Golden tests built from the official tables → expert sign-off → **Enacted** |
| 1 Apr (Y/A start) | New rules legally effective | Pay runs for April onwards use the new version automatically |
| If law passes late | Act certified after the effective date | Backdated adjustment process (§6) |

Not every change follows the budget cycle: minimum-wage acts, Wages Board decisions and EPF/ETF notices can arrive at any time. The same process applies.

## 3. Rule-pack version lifecycle

```
 Draft ──▶ Announced ──▶ In Review ──▶ Enacted ──▶ Active ──▶ Superseded
   │           │              │            (effectiveFrom reached)
   └───────────┴──────────────┴──▶ Withdrawn (proposal dropped or changed before enactment)
```

| Status | Meaning | Usable for |
|---|---|---|
| Draft | Being written | Tests only |
| Announced | Based on a budget proposal or bill, not yet law | What-if simulations only, clearly labelled |
| In Review | Built from enacted law / official tables; awaiting sign-off | Tests and simulations |
| Enacted | Approved and published; effective date may be in the future | Real pay runs for periods on/after `effectiveFrom` |
| Active | Enacted and currently in effect | Real pay runs |
| Superseded | Replaced by a newer version for later periods | Still used for periods inside its own date range, recalculations and audits |
| Withdrawn | Never became law | Nothing (kept for history) |

### Rule-pack record (additions to the data model in `02-architecture.md` §5)
```
rule_pack_version
  id, country, rule_set (e.g. APIT_TABLE_01, EPF, ETF, MIN_WAGE, OT_SHOP_OFFICE, GRATUITY)
  version, status, effective_from, effective_to
  content JSONB, json_schema_version, checksum (sha256)
  legal_references[]   -- act/gazette/IRD table, URL, section, date
  announced_on, enacted_on, published_at
  author, approvals[] (expert, reviewer, timestamps)
  supersedes_id, change_summary, impact_notes
```
Unique constraint: no two **Enacted/Active** versions of the same `country + rule_set` may have overlapping date ranges.

## 4. Roles
| Role | Who | Can |
|---|---|---|
| Rule Author | Our payroll specialist (platform staff) | Create drafts, attach sources, write golden cases |
| Compliance Watch agent | AI, scheduled | Detect publications, open a change ticket, *propose* a draft. Cannot approve or publish |
| Statutory Expert | Licensed Sri Lankan tax/labour consultant | Approve content correctness |
| Release Reviewer | Second platform engineer or payroll lead | Approve publishing (maker ≠ checker) |
| Tenant Payroll Admin | Customer | View changes, run simulations, approve adjustment runs, update their own above-floor settings |

## 5. Change process (step by step)
1. **Detect.** The Compliance Watch agent monitors IRD, EPF (CBSL), ETFB, Department of Labour and gazette publications, plus a manual intake form. It opens a change ticket with the source link and a summary. Every detection is confirmed by a human.
2. **Draft.** The rule author creates a new version with `legal_references` and a plain-language `change_summary`.
3. **Simulate (optional, Announced stage).** Tenants can run "what-if" against their real data: per-employee net-pay difference, total employer cost difference. Results are labelled *proposal — not law* and are never saved as pay results.
4. **Build golden tests.** Test cases copied from the official tables and worked examples, including every band boundary. The **full regression suite for all older versions must still pass unchanged**.
5. **Approve.** Statutory Expert approves content; Release Reviewer approves publishing. Both approvals are audited.
6. **Publish.** Status → Enacted; checksum frozen; tenants are notified in-app and by email with the change summary, effective date and a link to run an impact report.
7. **Apply.** Pay runs for periods on/after `effectiveFrom` pick the new version automatically. Each pay result stores the `rule_pack_version_id` and checksum used.
8. **Monitor.** After the first live pay run under a new version, a report compares totals with the simulation; large unexplained differences raise an alert.

## 6. Backdated (retroactive) changes
Used when the law is enacted after its effective date, or a published version is found to be wrong.

1. When a version with `effectiveFrom` in the past is published, the system finds every **finalized** pay run whose period falls inside the new range, for each tenant.
2. For each affected employee it recalculates the period with the new version (without changing the finalized result) and computes the **difference per pay line**.
3. It creates a **proposed adjustment run** per tenant:
   - Refund lines (e.g. APIT over-deducted) or recovery lines (under-deducted).
   - EPF/ETF differences with the corrected contribution amounts.
   - Recovery may be spread over several periods if tenant policy allows and the law permits.
4. The tenant's Payroll Admin reviews, edits within policy, and approves (maker-checker applies as normal).
5. Statutory outputs are regenerated: amended EPF/ETF returns where required, APIT schedule corrections, and T-10 certificates reflect the final figures.
6. Employees see a clear "adjustment" section on their next payslip explaining the reason.

### Cumulative APIT
For tables that use the cumulative method, year-to-date taxable income and tax are recomputed under the new version, and the difference is settled in the current period or spread over the remaining months, per IRD instructions for that table **[VERIFY with IRD guidance each year]**.

## 7. Special cases
| Case | Handling |
|---|---|
| Mid-period effective date (e.g. minimum wage from the 15th) | The period is split at the effective date; each part is calculated with its own version and pro-rated |
| Tenant setting above the statutory floor (e.g. employer EPF 15%) | Tenant settings layer on top of the statutory floor. If a new floor exceeds the tenant's value, pay-run approval is blocked until the tenant updates it |
| Tenant setting falls below a new floor (e.g. leave policy, minimum wage) | Blocking validation plus a task for the tenant admin |
| Law delayed past the effective date | Keep using the current Active version; process via §6 once enacted |
| Published version contains an error | Publish a corrected version with the same date range (status flow repeats with expedited approval); the faulty one is marked Superseded with reason "correction"; §6 handles finalized runs |
| Proposal withdrawn | Announced version → Withdrawn; simulations referencing it are marked obsolete |
| Different rules by employee type (primary/secondary employment, residency, Wages Board sector) | Each is a separate `rule_set` with its own versions; the employee's tax profile and category select the set |

## 8. When a code change is required
Needed only when the budget introduces a new *kind* of rule: a new levy with a new formula shape, a new relief category, a new statutory return format, or new employee attributes.

1. A developer implements a new `CalculationStep` (or exporter) in the engine with full tests.
2. The step is activated by the rule pack (the version declares which steps it uses), so the code can ship **weeks before** the effective date and stays dormant until then.
3. Old versions do not reference the new step, so historical results are unaffected.
4. Normal release gates apply (code review by 2 approvers, golden tests, mutation testing on the engine).

## 9. Service levels (targets)
| Change type | Target from official publication to Enacted in production |
|---|---|
| Rate/band/threshold change (data only) | ≤ 5 working days |
| New calculation type (code) | ≤ 15 working days, or before the effective date if announced early |
| Correction of a published error | ≤ 2 working days |

## 10. Audit and evidence
- Every version stores its sources, approvals, checksum and change summary.
- Every pay result stores the version and checksum it used, so any historic payslip can be reproduced and explained.
- An annual compliance pack per tenant lists the rule versions applied during the year of assessment.

## Related
- Engine and data model: `02-architecture.md` §5–6
- Test cases TC-REG-*: `04-quality-and-testing.md`
- Decision record: ADR 0011 in `adr/README.md`
