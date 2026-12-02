# 07 — Development To-Do List

> Status: v0.1 · 2026-12-01 · How to build this system step by step **while understanding every part of it**.
>
> Tick items as you go (`- [x]`). Each phase ends with a **"Do you understand it?"** check: if you can't answer those
> questions without looking, don't move on yet. Phases match `05-roadmap.md`.

---

## How to stay fully aware while building (read first)
These habits matter more than any single task:

1. **Small steps.** One feature per branch, one pull request (PR) per feature, ideally < 400 changed lines. Big changes hide mistakes.
2. **Read every diff before it merges**, including code an AI assistant wrote. If you can't explain a line, ask for an explanation or rewrite it.
3. **Tests first for money logic.** For the payroll engine, write the test case (expected LKR amounts) *before* the code.
4. **Write down decisions.** Every technical choice → a short ADR in `docs/adr/`. Every week → a few lines in `docs/devlog.md` (what changed, what you learned, open questions).
5. **Run it yourself.** After each feature, run the app locally and click through the flow. Don't rely only on "tests pass".
6. **Keep `CLAUDE.md` current.** It tells AI assistants the project rules (stack, conventions, "never use double for money", etc.), so every session starts with the same context.
7. **Ask "how could this go wrong?"** for every feature: wrong tenant, wrong permission, wrong rounding, crash halfway, run twice.

---

## Overview: setup steps vs feature steps
The work splits into two kinds:
- **Setup steps** build the foundation the app runs on (tools, security, login, multi-company isolation). Done once, before features.
- **Feature steps** build what payroll admins, managers and employees actually use.

The detailed checklists further down (Phases A–I) break each of these into smaller tasks.

### Part 1 — Setup steps (foundation)
✅ done · 👤 you · 💻 developer / AI assistant

| # | Setup step | Who | Status |
|---|---|---|---|
| S1 | Project structure, Git, GitHub repo | 💻 | ✅ |
| S2 | Backend (Spring Boot) and frontend (Next.js) skeletons | 💻 | ✅ |
| S3 | CI on every push (build, tests, security scans) | 💻 | ✅ |
| S4 | Quality tools (Error Prone, NullAway, SpotBugs, PIT, Prettier, Playwright) | 💻 | ✅ |
| S5 | Install Docker on your computer | 👤 | ⬜ |
| S6 | Switch to Node 24 LTS | 👤 | ⬜ |
| S7 | Protect the `main` branch on GitHub; install the Renovate app | 👤 | ⬜ |
| S8 | Separate database users (migration owner vs restricted app user) | 💻 | ✅ |
| S9 | Multi-company foundation: row-level security so one company can never see another's data | 💻 | ⬜ **next** (needs Docker locally; CI has it) |
| S10 | Login system (Keycloak + secure server-side sessions) | 💻 | ⬜ needs Docker |
| S11 | Roles and permissions framework (Payroll Admin, HR Manager, Manager, Employee, Auditor) | 💻 | ⬜ |
| S12 | Audit log: tamper-evident record of every change | 💻 | ⬜ |
| S13 | App layout: menu, navigation, language switch (English / Sinhala) | 💻 | ⬜ |
| S14 | Encryption for sensitive data (NIC, bank accounts) | 💻 | ⬜ |
| S15 | Free online test environment (Vercel + Cloud Run + Neon) | 💻 + 👤 accounts | ⬜ |

When S1–S15 are done you can sign in to a working, secure, empty app — nothing payroll-specific yet.

### Part 2 — Feature steps (in build order)

**HR — Company and employee management (Core HR)**
| # | Feature | What the user can do |
|---|---|---|
| HR1 | Company setup | Register a company; add legal entities (EPF/ETF/TIN numbers), departments, branches, cost centres |
| HR2 | User invitations | Invite staff and give them roles |
| HR3 | Employee records | Add, view and edit employees (NIC, contact, job, bank details) |
| HR4 | Salary and job history | Record salary changes and promotions, including future-dated ones |
| HR5 | Bulk import | Upload employees from Excel/CSV with an error report |
| HR6 | Employee documents | Upload contracts and letters |

**PAY — Payroll (the core product)**
| # | Feature | What the user can do |
|---|---|---|
| PAY1 | Pay items | Define earnings, allowances, deductions |
| PAY2 | Sri Lanka rules | APIT, EPF 8%/12%, ETF 3%, minimum-wage checks (consultant-verified) |
| PAY3 | Pay calendar | Set up monthly pay periods |
| PAY4 | Run payroll | Calculate, review, approve (maker-checker), finalize |
| PAY5 | Pre-run checks | Warnings: missing bank details, below minimum wage, big changes from last month |
| PAY6 | Payslips | Payslip PDFs in English and Sinhala |
| PAY7 | Loans and advances | Salary advances and loans with automatic deductions |

**LV — Leave and attendance**
| # | Feature | What the user can do |
|---|---|---|
| LV1 | Holiday calendar | Public, bank, mercantile and poya holidays |
| LV2 | Leave policies | Annual, casual, sick leave with legal minimums enforced |
| LV3 | Leave requests | Employee applies → manager approves → balance updates |
| LV4 | Attendance and overtime | Import attendance, claim and approve OT, which flows into payroll |

**OUT — Government and bank outputs**
| # | Feature | What the user can do |
|---|---|---|
| OUT1 | Bank salary files | Download salary transfer files for the bank |
| OUT2 | EPF and ETF returns | Generate monthly e-return files |
| OUT3 | APIT reports | Monthly tax schedule and annual T-10 certificates |
| OUT4 | Accounting export | Payroll journal for the accounts system |
| OUT5 | Tax rule changes | Apply budget changes, simulate them, correct backdated changes (`06-regulatory-change-management.md`) |

**ESS — Employee self-service**
| # | Feature | What the user can do |
|---|---|---|
| ESS1 | My payslips | View and download payslips and T-10 |
| ESS2 | My leave | See balances, apply for leave |
| ESS3 | My profile | Request profile or bank-detail changes (with security checks) |

**RPT — Reports and dashboards**
| # | Feature | What the user can do |
|---|---|---|
| RPT1 | Standard reports | Payroll register, cost by department, headcount, leave liability |
| RPT2 | Dashboard | Key numbers at a glance |

**AI — AI assistants**
| # | Feature | What the user can do |
|---|---|---|
| AI1 | Pay-run Copilot | Explains why pay changed and flags anything unusual |
| AI2 | HR Policy Assistant | Answers leave and policy questions with sources |

### Where we are
- **Setup:** S1–S4 and S8 done. **Next: S9** (row-level security). You: S5–S7.
- **Features:** not started. Begins with **HR1 Company setup** once S8–S14 are done.

---

## Phase A — Preparation (before writing code)

### A1. Decisions and people
- [ ] Answer the open questions in `01-product-requirements.md` §6 (hosting region, first banks, Wages Board sectors, pricing)
- [ ] Find a Sri Lankan payroll/tax consultant; agree they will verify the **[VERIFY]** items in `00-research.md`
- [ ] Get the consultant to fill a **golden test spreadsheet**: 30–50 employees with inputs and expected APIT, EPF, ETF, OT, net pay
- [ ] Collect official file specs: EPF e-return (CBSL), ETF e-return (ETFB), salary file formats for the first 2 banks
- [ ] Download and save the official IRD APIT tables for 2025/26 and 2026/27 into `docs/sources/`

### A2. Learn the stack (skip what you already know)
- [ ] Java 25 basics you'll use daily: records, sealed interfaces, `BigDecimal` + `RoundingMode`, streams, Optional
- [ ] Spring Boot 4: dependency injection, REST controllers, configuration profiles, Spring Data JPA, transactions
- [ ] Spring Security: OAuth2 resource server, JWT, `@PreAuthorize`
- [ ] PostgreSQL: indexes, transactions, row-level security (RLS), `EXPLAIN`
- [ ] Flyway migrations
- [ ] Next.js 16 App Router: Server Components, route handlers, `proxy.ts`
- [ ] OIDC login flow (Authorization Code + PKCE) — draw it on paper once
- [ ] Docker and Docker Compose basics
- [ ] Git: branches, rebase, PRs, resolving conflicts

### A3. Accounts and tools
- [ ] Install: JDK 25, Gradle (wrapper is enough), Node.js LTS + pnpm, Docker Desktop, IntelliJ IDEA (backend) + VS Code (frontend), Git
- [ ] Create a GitHub repository (private) and push the `docs/` folder
- [ ] Turn on branch protection for `main` (PR required, checks required, no force-push)
- [ ] Create free accounts for later: Vercel, Google Cloud, Neon (don't put real data in them)

**Do you understand it?** Can you explain, in your own words, how APIT, EPF and ETF are calculated for one employee earning LKR 250,000? What is RLS and why do we use it?

---

## Phase B — Sprint 0: Foundations

### B1. Repository skeleton
- [x] `git init`, `.gitignore`, `README.md`, `docs/` (first commit still to do)
- [x] Write `CLAUDE.md` with project rules (stack, folder layout, money rules, security rules, test commands)
- [x] Create `backend/` Gradle multi-project: `payroll-engine`, `rules-lk`, `app`
- [x] Create `frontend/` Next.js 16 app with TypeScript strict
- [x] Create `infra/docker-compose.yml` with PostgreSQL, Keycloak, Gotenberg
- [ ] One command to start everything locally (e.g. `make dev` or a script) — document it in README

### B2. Quality gates (set up before features, not after)
- [x] Backend: Spotless, JaCoCo (engine coverage gate 95%)
- [x] Backend: Error Prone + NullAway, SpotBugs + FindSecBugs, PIT (engine mutation score ≥ 80%)
- [ ] Backend: Checkstyle (optional — google-java-format + Error Prone already cover most style rules)
- [x] Backend: ArchUnit test — `payroll-engine` must not import Spring or JPA
- [x] Backend: Spring Modulith `verify()` test
- [x] Frontend: ESLint, Vitest with a sample test
- [x] Frontend: Prettier, Playwright (desktop + mobile smoke tests in CI)
- [x] GitHub Actions CI: build + test backend and frontend (path filters), CodeQL, gitleaks
- [x] Renovate for dependency updates
- [x] PR template with the checklist from `04-quality-and-testing.md` §5 (Definition of Done)

### B3. Auth and tenancy skeleton
- [ ] Keycloak realm configured locally (users, MFA option)
- [ ] Backend: Spring Security resource server validates JWT
- [ ] Frontend: login via Keycloak; tokens kept server-side in Next.js (BFF), session cookie only in browser
- [x] Split DB users: Flyway migration owner (`payroll_owner`) + restricted runtime role (`payroll_app`), proven by `DatabaseRolesIntegrationTest`
- [ ] `tenant`, `user`, `membership` tables with Flyway migrations
- [ ] `TenantContext` set per request; Hibernate `@TenantId`; `SET LOCAL app.tenant_id` per transaction; RLS policies
- [ ] **Cross-tenant test**: tenant A cannot read tenant B through any repository (must stay green forever)
- [ ] Audit log table (append-only, hash-chained) + one audited action
- [ ] OpenAPI spec generated by backend → TypeScript client generated in frontend
- [ ] Deploy the $0 dev environment (Vercel Hobby + Cloud Run + Neon) — no real data

**Do you understand it?** Walk through a login from button click to an authenticated API call. Where is the token stored? What stops tenant A seeing tenant B's data if a developer forgets a `WHERE` clause?

---

## Phase C — Core HR (Sprints 3–5)
- [ ] Value objects with tests: `Nic` (old + new format validation), `Money`, `EffectiveDateRange`
- [ ] Legal entity, department, cost centre CRUD
- [ ] Employee master: create / view / edit with validation
- [ ] Effective-dated employment and compensation history (change salary from a future date)
- [ ] Field-level encryption for NIC, bank account, TIN + blind index for search; masked display in UI
- [ ] Roles and permissions: `PermissionEvaluator` + policy matrix tests (HR Manager, Manager, Employee, Auditor)
- [ ] CSV import of employees with row-level error report
- [ ] Documents upload (private storage, signed URLs)
- [ ] Audit trail visible per employee
- [ ] Playwright E2E: HR creates an employee, changes salary, views history

**Do you understand it?** How is a future-dated salary change stored and read? How does encryption work, and where is the key?

---

## Phase D — Payroll engine (Sprints 6–10) — the most important phase
### D1. Engine core (pure Java, no Spring)
- [ ] Turn the consultant's golden spreadsheet into test data files in `rules-lk/src/test/resources`
- [ ] Write failing golden tests first
- [ ] `Money` with explicit rounding; ArchUnit/Error Prone rule banning `double`/`float` for money
- [ ] `CalculationStep` interface + pipeline (earnings → pro-ration → OT → gross → EPF/ETF → APIT → deductions → net → validations)
- [ ] Calculation trace for every line
- [ ] Property tests (jqwik) for the invariants in `04-quality-and-testing.md` §3
- [ ] Determinism test (same input → same result hash)
- [ ] PIT mutation testing ≥ 80% on the engine

### D2. Sri Lanka rule pack
- [ ] Rule-pack JSON format + JSON Schema validation
- [ ] APIT Table 01, EPF, ETF, minimum wage (monthly + daily), Shop & Office OT
- [ ] Rule-pack versioning, statuses and publish workflow (`06-regulatory-change-management.md`)
- [ ] Consultant signs off all golden results ✅

### D3. Pay runs in the app
- [ ] Pay items + formula DSL (safe parser, no script engines)
- [ ] Pay calendar and periods
- [ ] Pay-run state machine with maker-checker
- [ ] Spring Batch partitioned calculation; restart after a simulated crash works
- [ ] Pre-flight checks (minimum wage, missing bank details, negative net, big variance)
- [ ] Payslip PDF (Gotenberg) in English + Sinhala
- [ ] Load test: 10,000 employees calculated in < 5 minutes

**Do you understand it?** Pick one golden employee and calculate their payslip by hand. Does it match the system line by line? What happens if the worker crashes at employee 4,000 of 10,000?

---

## Phase E — Time and leave (Sprints 11–13)
- [ ] Holiday calendar (public, bank, mercantile, poya days)
- [ ] Leave types and policies with statutory floors (blocked if below the legal minimum)
- [ ] Accruals, carry-forward, first-year pro-rating (as verified by the consultant)
- [ ] Leave request → manager approval → balance update
- [ ] Attendance CSV import; OT claims with approval
- [ ] Approved OT and unpaid leave flow into the pay run
- [ ] E2E: leave and OT appear correctly on the payslip

---

## Phase F — Outputs and employee self-service (Sprints 14–16)
- [ ] Bank salary files for 2 banks (validated with the bank's test upload)
- [ ] EPF e-return and ETF e-return files (validated with official specs/test uploads)
- [ ] APIT monthly schedule; T-10 annual certificate
- [ ] GL journal export
- [ ] Backdated rule change → proposed adjustment run; what-if simulation
- [ ] ESS (mobile-friendly web): payslips, T-10, leave balance/requests, profile change requests
- [ ] Bank-detail change protection: re-auth, approval, notification, cooling-off
- [ ] Sinhala UI translation

---

## Phase G — AI agents (Sprints 17–19)
- [ ] `AiModelPort` + Claude integration (Spring AI or Anthropic Java SDK); confirm current model IDs
- [ ] Tool registry where every tool re-checks the caller's permissions
- [ ] `ai_proposal` table + human review screen (agents never write payroll data directly)
- [ ] Pay-run Copilot: explains variances with exact figures from the database
- [ ] HR Policy Assistant with citations (pgvector retrieval, tenant-isolated)
- [ ] Eval suite in CI + red-team tests (prompt injection in documents, asking for a colleague's salary)
- [ ] Cost budget per tenant; all prompts and tool calls audited
- [ ] Data protection impact assessment (DPIA) written

**Do you understand it?** Can an agent change a salary? Trace exactly what stops it.

---

## Phase H — Hardening, compliance and beta (Sprints 20–22)
- [ ] Move to paid Stage 2 hosting (always-on worker, managed Postgres with point-in-time recovery, region decided)
- [ ] PDPA checklist in `03-security-and-compliance.md` §4 complete; Data Processing Agreement template ready
- [ ] Backup restore drill done and timed
- [ ] Peak load test (`TC-LOAD-001/002`) passes
- [ ] OWASP ZAP scan clean; third-party penetration test done; all high/critical fixed
- [ ] Runbooks: incident response, failed pay run, wrong tax version published, data breach
- [ ] Monitoring and alerts (errors, batch latency, queue backlog)
- [ ] 3–5 pilot companies run **parallel payroll** for 2 months; results match their current system
- [ ] Terms of service, privacy policy, pricing page

**Do you understand it?** If payroll breaks on the 25th at 9 pm, what do you check first, and how do you roll back?

---

## Phase I — Launch and after
- [ ] General availability launch
- [ ] Weekly: review Renovate updates, security alerts, error dashboard
- [ ] Every budget cycle: follow `06-regulatory-change-management.md`
- [ ] Quarterly: restore drill, access review, dependency audit
- [ ] Yearly: penetration test, rule-pack audit with the consultant
- [ ] Backlog after GA: Wages Board sectors, Tamil, Compliance Watch agent, mobile app, integrations
