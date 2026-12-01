# 01 — Product Requirements (PRD)

> Working name: **PayrollOS** (placeholder) · Status: Draft v0.1 · 2026-12-01

## 1. Vision
A multi-tenant, Sri Lanka–first payroll and HR platform where every number is **correct, explainable and
reproducible**, compliance changes are caught before they hurt, and AI agents remove the busywork of a pay run
without ever taking control away from people.

## 2. Personas and roles (RBAC)
| Role | Scope | Key permissions |
|---|---|---|
| Platform Admin | All tenants (our staff) | Tenant lifecycle, rule-pack publishing. **No salary data access** except time-boxed, audited, tenant-approved break-glass |
| Tenant Owner | One tenant | Billing, settings, role assignment |
| Payroll Admin | Tenant / legal entity | Configure pay items, run payroll (maker) |
| Payroll Approver | Tenant / legal entity | Approve/finalize pay runs (checker). Cannot approve their own run |
| HR Manager | Tenant / departments | Employee records, contracts, leave policies |
| Line Manager | Direct/indirect reports | Approve leave, OT, timesheets |
| Employee | Self | Payslips, T-10, leave, profile change requests |
| Auditor | Tenant, read-only | Reports, audit log, historical runs |

Permissions are evaluated as **RBAC + attribute checks** (legal entity, department, cost centre, reporting line).
Segregation of duties is enforced in code: maker ≠ checker.

## 3. Modules and features

### M1 — Platform and tenancy
- Tenant sign-up, legal entities (one tenant can hold several companies with separate EPF/ETF/TIN registrations), branches, cost centres
- Subscription plans and usage metering (active employees per month)
- Localization: English, Sinhala, Tamil (UI and payslips); LKR currency; Asia/Colombo time zone; SL public/bank/mercantile holiday calendars

### M2 — Core HR
- Employee master: personal data, NIC (old and new formats with validation), EPF number, TIN, bank accounts (with split pay), emergency contacts
- Employment: contract type, category (Shop & Office / Wages Board sector / Factory / Executive), grade, position, reporting line, probation, confirmation
- **Effective-dated history** for salary, position and department (bitemporal: "as of" and "as known on")
- Documents (contracts, letters) with templates and e-signature hook
- Onboarding/offboarding checklists; final settlement trigger

### M3 — Payroll engine and pay runs
- Pay items: earnings, deductions, employer contributions, non-cash benefits; formula-based items with a safe expression DSL (no `eval`)
- Statutory: APIT (all applicable tables, monthly and cumulative), EPF 8/12 (configurable upward), ETF 3%, minimum-wage validation, gratuity
- Pay frequencies: monthly (MVP), plus semi-monthly/weekly/daily-rated for Wages Board sectors
- Pro-rating (joiners/leavers, unpaid leave), arrears and retro pay, loans and salary advances with schedules, bonus/lump-sum with correct APIT table
- **Pay run lifecycle:** Draft → Calculating → Calculated → In Review → Approved → Finalized (immutable) → Paid. Corrections go through adjustment/off-cycle runs and never edit a finalized run
- **Calculation trace:** every line on a payslip links to the rule, rule version, inputs and formula that produced it
- **Regulatory changes** (see `06-regulatory-change-management.md`): effective-dated rule-pack versions, change notifications to tenants, "what-if" simulation of announced budget changes, and proposed adjustment runs when a change is backdated
- **Pre-flight checks:** missing bank details, below minimum wage, negative net pay, >X% variance vs last period, missing TIN, duplicate bank accounts
- Outputs: payslips (PDF + ESS), bank salary files (per bank format), EPF e-return, ETF e-return, APIT monthly schedule, T-10 certificates, GL journal export, payroll register

### M4 — Time and leave
- Leave types and policies with **statutory floors** (the system blocks a configuration below the legal minimum for the employment category)
- Accruals, carry-forward, encashment, first-year pro-rating rules
- Attendance import (CSV, biometric device APIs), shifts, rosters
- Overtime: rules per category (divisor, multiplier, weekly thresholds), approval workflow, feeds pay run
- Holiday calendar with poya days and mercantile holidays

### M5 — Employee self-service (ESS)
- Responsive web (PWA) first; native app later
- Payslips, T-10, leave balance and requests, attendance view, profile change requests (approved by HR), loan requests
- Notifications: email, SMS, push

### M6 — AI agents (see architecture §7)
- **Pay-run Copilot:** explains variances, flags anomalies, drafts the approver summary
- **Compliance Watch:** monitors IRD/EPF/ETFB/DOL/gazette publications, drafts rule-pack changes for expert review
- **HR Policy Assistant:** answers employee and manager questions from the tenant handbook and labour law, with citations
- **Document Intake:** extracts structured data from uploaded contracts, NIC copies and bank letters into *draft* records
- **Insights:** natural-language questions over payroll data, scoped by the asker's permissions

### M7 — Reporting and integrations
- Standard reports: payroll register, cost by department, statutory summaries, headcount, leave liability, gratuity provision
- Public REST API + webhooks (OpenAPI documented), API keys per tenant with scopes
- Accounting exports (GL journals; QuickBooks/Xero connectors later)

## 4. Non-functional requirements
| Area | Target |
|---|---|
| Correctness | 100% match with the golden test set for every rule-pack version; zero floating-point money math |
| Reproducibility | Any finalized run re-calculates to the identical result from stored inputs and rule versions |
| Performance | 10,000-employee pay run calculated in < 5 min; UI p95 < 300 ms for standard pages |
| Scale | Month-end peak: 2,000 tenants running payroll within the same 72 hours |
| Availability | 99.9% monthly (99.95% target during the payroll window, days 20–5) |
| Security | OWASP ASVS Level 2 at launch (L3 for auth and payroll modules); annual third-party pen test |
| Privacy | PDPA compliant by 1 Jan 2027; data residency selectable per tenant (later) |
| Accessibility | WCAG 2.2 AA |
| Audit | Tamper-evident log of every change to employee, pay and configuration data, kept ≥ 7 years [VERIFY retention requirement] |
| Backups | PITR, RPO ≤ 5 min, RTO ≤ 1 h; quarterly restore drills |

## 5. MVP cut (Release 1)
**In:** M1 (single region, English + Sinhala), M2 core, M3 monthly payroll with APIT Table 01 + EPF + ETF + min-wage check, payslips, bank file (2 banks), EPF/ETF e-returns, M4 leave (Shop & Office rules) + OT input, M5 ESS web (payslips, leave), M6 Pay-run Copilot (read-only explanations).

**Later:** Wages Board sectors, weekly/daily pay, biometric integrations, Tamil, native mobile, Compliance Watch, Insights, Document Intake, accounting connectors, multi-country.

## 6. Open questions (need a product decision)
1. Hosting region and data residency (PDPA cross-border transfer rules) — e.g. Singapore or Mumbai cloud region vs a local data centre.
2. Which banks to support first for salary files?
3. Which Wages Board sectors matter for the first customers?
4. Pricing model (per employee per month vs tiered).
5. Will we offer an "assisted payroll" (bureau) service later? This affects the role model.
6. Do we need a sign-off from a licensed Sri Lankan tax/labour consultant per rule-pack release? (Recommended: yes.)
