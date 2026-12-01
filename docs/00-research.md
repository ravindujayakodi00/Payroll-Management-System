# 00 — Research Findings

> Status: Draft v0.2 · Date: 2026-12-01 · Scope: Sri Lanka–first, multi-tenant SaaS payroll + HR
>
> ⚠️ Every statutory figure below must be verified against the primary source (IRD, EPF/CBSL, ETFB,
> Department of Labour, documents.gov.lk) before it is encoded into a rule pack. Items marked **[VERIFY]**
> had conflicting or secondary-only sources during research.

---

## 1. Sri Lanka statutory landscape (what the engine must compute)

### 1.1 APIT — Advance Personal Income Tax (formerly PAYE)
| Item | Finding | Confidence |
|---|---|---|
| Tax-free relief | LKR 1,800,000 / year (LKR 150,000 / month) from Y/A 2025/26 (1 Apr 2025) | High (IRD Table 08 text + multiple guides) |
| Monthly bands (Table 01, primary employment) | 0–150,000: 0% · 150,001–233,333: 6% · 233,334–275,000: 18% · 275,001–316,667: 24% · 316,668–358,333: 30% · >358,333: 36% | Medium **[VERIFY against IRD Table 01 PDF]** |
| Multiple tables | IRD publishes separate tables (primary employment, secondary employment, lump-sum / terminal benefits, non-resident, foreign-employer remote work = Table 08, etc.) | Medium **[VERIFY full list]** |
| Cumulative method | Some tables work on *cumulative* income from the start of the Y/A, not monthly in isolation | Medium |
| Y/A boundary | Year of assessment runs 1 April → 31 March | High |
| Employee certificate | T-10 annual APIT certificate per employee | High |
| 2026/27 | Guides say the same tables carry into 2026/27 | Low **[VERIFY — check Budget 2026 changes]** |

**Design implication:** tax tables are *data*, not code. They must be effective-dated, versioned, and selectable
per employee (primary vs secondary employment, residency, remote-for-foreign-employer). Both "monthly table" and
"cumulative" methods must be supported, and every payslip must record which table version was used.

### 1.2 EPF — Employees' Provident Fund (administered via CBSL)
- Employee 8%, employer 12% (minimum statutory) of *total earnings* as defined by the EPF Act. Many employers pay more — rates must be configurable per tenant with a statutory floor.
- Due by the last working day of the following month; late payment surcharges apply (Section 37A cited by secondary sources) **[VERIFY surcharge schedule]**.
- e-Return system via CBSL / licensed commercial banks. Older CBSL FAQ: e-returns mandatory for ≥ 50 employees **[VERIFY current threshold]**.
- Outputs required: monthly contribution file (e-return format), Form C equivalent, member registration data.

### 1.3 ETF — Employees' Trust Fund
- Employer-only 3% of total earnings.
- **From July 2026 contributions (due 31 Aug 2026): electronic payment and return submission mandatory** — the ETFB notice applies this to employers with ≥ 15 employees. Cheques/cash/manual returns no longer accepted.
- Outputs required: monthly ETF e-return file, half-yearly return (R4) **[VERIFY format and whether R4 still exists]**.

### 1.4 Minimum wage
- National Minimum Wage of Workers (Amendment) Act No. 11 of 2025:
  - 1 Apr 2025 – 31 Dec 2025: LKR 27,000 / month, LKR 1,080 / day
  - **From 1 Jan 2026: LKR 30,000 / month, LKR 1,200 / day**
- Daily rate is fixed by the Act — do **not** derive it from the monthly figure (/26 would underpay).
- Wages Boards and collective agreements may set higher sector rates → per-sector minimum-wage rules.
- **Engine requirement:** a hard validation that blocks pay-run approval if any employee falls below the applicable floor (unless an approved exemption is recorded).

### 1.5 Working time, overtime, leave (Shop & Office Employees Act and Wages Boards)
- Normal hours: 8/day, 45/week (excluding meal and rest intervals).
- Overtime (Shop & Office): hourly OT rate = monthly remuneration × 1.5 / 240. Wages Board sectors use different divisors **[VERIFY per sector]** → the divisor must be a configurable rule.
- Annual leave: 14 days after one full year of service; first-year pro-rating depends on the joining quarter **[VERIFY — sources conflict]**.
- Casual leave: 7 days / year; first-year accrual rule unresolved **[VERIFY]**.
- Act No. 28 of 2024 amended the Shop & Office Act (s.10) — read the consolidated 2024 text before encoding.
- Factory workers, plantation workers, etc. fall under different Acts/Wages Boards → "employment category" drives which leave/OT rules apply.

### 1.6 Gratuity
- Payment of Gratuity Act No. 12 of 1983: payable on termination/retirement after ≥ 5 years of service, for employers with ≥ 15 workers.
- Commonly applied formula: ½ month's last-drawn salary × completed years of service **[VERIFY against Act text]**.
- Payment deadline after termination and surcharge for late payment **[VERIFY]**.
- Gratuity provisions (accruals) are also needed for employer accounting (LKAS 19).

### 1.7 Data protection — PDPA
- Personal Data Protection Act No. 9 of 2022, amended by Act No. 22 of 2025.
- **Gazette 2498/16 (22 Jul 2026): core provisions (s.2, s.3, Part I processing, Part III controllers & processors) come into force 1 January 2027.** This is before our expected launch → PDPA compliance is a launch blocker, not a later item.
- As a SaaS, **we are a *processor*; each tenant is a *controller***. We need: a Data Processing Agreement, records of processing, data-subject rights tooling (access, correction, erasure where lawful), breach notification workflow, cross-border transfer analysis for our hosting region, and a DPO contact.
- Payroll data includes NIC numbers, bank accounts, salary and health-related leave data → treat as high-risk and apply field-level encryption.

### 1.8 Payments out
- Salary disbursement via bank bulk files (SLIPS / CEFTS through LankaClear; each bank has its own upload format) **[VERIFY formats with target banks]**.
- MVP: generate bank-specific files. Later: direct bank API integration where banks offer one.

---

## 2. Market and feature benchmark (2026)

What modern payroll/HR SaaS products compete on (global leaders plus Sri Lankan local vendors):

| Capability | Table stakes | Differentiator ("next level") |
|---|---|---|
| Payroll calc | Gross → net, statutory deductions, payslips | Real-time "live" payroll preview while inputs change; explainable line-by-line calculation trace |
| Compliance | Tax tables, statutory returns | Effective-dated rule packs with AI-assisted change detection and human-approved updates |
| Pay run workflow | Approve → pay | Pre-flight checks, anomaly detection, variance explanations, maker-checker approvals |
| HR | Employee records, documents | Self-service with mobile-first UX, Sinhala/Tamil/English localization |
| Time & leave | Leave requests, attendance import | Policy engine with statutory floors, biometric/device integrations, shift rules |
| Insight | Standard reports | Natural-language analytics ("Why did OT cost rise 18% in Finance?") with citations |
| Trust | Audit trail | Tamper-evident, hash-chained audit log; reproducible historical pay runs |
| Integrations | CSV import/export | Accounting GL journals, bank files, open API + webhooks |

---

## 3. Technology research (stack decisions as of Dec 2026)

Decision (v0.2): **Java Spring Boot backend + Next.js frontend.** Versions are confirmed when the projects are scaffolded.

| Area | Choice | Why |
|---|---|---|
| Backend language | **Java 25 LTS** | Long-term support; records, sealed types, pattern matching, virtual threads |
| Backend framework | **Spring Boot 4.x (Spring Framework 7)** + **Spring Modulith** | Mature enterprise ecosystem; Modulith enforces module boundaries and provides a transactional outbox for events |
| Frontend | **Next.js 16.x (App Router)**, TypeScript strict | UI + thin backend-for-frontend; Turbopack default; React Compiler stable; `proxy.ts` replaces `middleware.ts` |
| DB | **PostgreSQL 17+** | ACID, row-level security for tenant isolation, `numeric` type, pgvector for AI retrieval |
| Persistence | Spring Data JPA (Hibernate 7) + Flyway; jOOQ/native SQL for reports | Hibernate `@TenantId` discriminator + RLS; versioned SQL migrations |
| Batch / jobs | **Spring Batch** (pay-run calculation), **JobRunr** (async and scheduled jobs) | Chunked, restartable, idempotent processing; Postgres-backed, no extra broker |
| Auth | Spring Security (OAuth2 resource server) + **Keycloak** (OIDC, MFA, passkeys, SAML brokering) | Standards-based; tokens stay server-side via the Next.js BFF |
| Money math | `BigDecimal` inside a `Money` value object; integer minor units at rest | No floating point in pay calculations; explicit `RoundingMode` |
| Validation | Jakarta Bean Validation (backend), Zod for form UX (frontend) | Backend is authoritative; frontend validation is convenience only |
| API contract | springdoc-openapi → generated TypeScript client | One typed contract between the two codebases; breaking changes caught in CI |
| UI | Tailwind CSS + shadcn/ui + TanStack Table | Accessible components, dense data grids |
| PDF | HTML templates → PDF via Gotenberg (headless Chromium) | Correct Sinhala/Tamil text shaping in payslips and forms |
| AI | Claude API (Sonnet 5.5 for agents, Haiku 5.5 for classification/extraction) via Spring AI or the Anthropic Java SDK | Strong tool use and reasoning; model IDs confirmed at build time |
| Observability | Actuator + Micrometer + OpenTelemetry → Grafana/Tempo/Loki or Datadog; Sentry | Traces across frontend → API → batch jobs |
| Testing | JUnit 5, jqwik, PIT, ArchUnit, Testcontainers (backend); Vitest, Playwright (frontend); k6 | See `04-quality-and-testing.md` |
| Build / repo | Gradle (Kotlin DSL) for backend, pnpm for frontend, one monorepo | Shared OpenAPI contract and one CI pipeline with path filters |

### 3.1 Hosting research (low-cost start)
| Option | Free tier (as researched Dec 2026) | Fit |
|---|---|---|
| Vercel Hobby | Free, **non-commercial use only**; Pro ~$20/month for commercial | Next.js frontend |
| Google Cloud Run | Always-free 240k vCPU-s, 450k GiB-s, 2M requests/month; $300 trial credit for 90 days | Spring Boot API, scale to zero (use a GraalVM native image for fast cold starts) |
| Render | 512 MB free web service, sleeps after 15 min idle; free Postgres expires after 30 days; paid from ~$7/month | Demos only; JVM is tight in 512 MB |
| Oracle Cloud Always Free | ARM VM, now 2 OCPU / 12 GB (halved in 2026) | Run everything in Docker Compose at $0; self-managed |
| Neon | Free Postgres, ~1 GB per project, scale to zero | Dev/demo database |
| Supabase | 500 MB free; pauses after 1 week idle | Dev/demo database |
| Railway / Koyeb / Fly.io | Trial-style or card-required; small machines | Not recommended for the JVM at $0 |
| AWS | $100–200 credits for new accounts, expiring | Not a long-term free option |

Conclusion: $0 is fine for development and demos; real payroll data needs a paid setup with backups and an always-on worker (see `02-architecture.md` §10).

---

## 4. Key risks identified during research

1. **Regulatory drift** — rates/tables change with each budget. *Mitigation:* rule packs as versioned data with effective dates, golden tests per version, and a compliance-watch agent that only **proposes** updates.
2. **Conflicting secondary sources** (leave pro-rating, OT divisors, gratuity) — *Mitigation:* engage a Sri Lankan payroll/labour-law consultant to sign off rule packs; cite the primary source in every rule definition.
3. **PDPA in force 1 Jan 2027** — *Mitigation:* privacy-by-design from sprint 0; DPA template; region selection.
4. **Month-end load spike** — every tenant runs payroll in the same few days. *Mitigation:* queue-based, chunked, idempotent calculation with per-tenant concurrency limits (see architecture §6).
5. **AI errors in a financial system** — *Mitigation:* AI never writes payroll data directly; every AI action is a proposal requiring an authorized human approval; full audit of AI tool calls.

---

## Sources
- [IRD — APIT Tax Table No. 08 (2025/26)](https://www.ird.gov.lk/en/publications/APIT_Tax_Tables/2025-2026/Table%20-%208/09.%20APIT_2526_Table_08_Text.pdf)
- [Lankan Tax — PAYE/APIT 2026](https://lankantax.com/paye-tax-sri-lanka/)
- [Dulan Dias — APIT tables 2025/26 & 2026/27](https://www.dulandias.com/calculators/apit-tax-tables)
- [BizAdvisor — APIT guide](https://bizadvisor.lk/handbook/APIT-advance-personal-income-tax-srilanka)
- [D.L. & F. De Saram — Minimum wage increases 2025–2026](https://www.desaram.com/insights/minimum-wages-increased-2)
- [Ceylon Public Affairs — Minimum wage revision Jan 2026](https://ceylonpublicaffairs.com/sri-lanka-minimum-wage-revision-2026/)
- [DPA Sri Lanka — PDPA operation dates](https://dpa.gov.lk/est.php)
- [PDPA (Amendment) Act No. 22 of 2025](https://dpa.gov.lk/acts/22-2025_E_251104_201549.pdf)
- [Gazette Extraordinary 2498/16 (2026)](https://documents.gov.lk/view/egz/2026/7/2498-16_E.pdf)
- [Daily FT — Data protection regime takes effect 1 Jan 2027](https://www.ft.lk/front-page/Data-protection-compliance-regime-takes-effect-on-1-Jan-2027/44-795776)
- [ETFB — Mandatory electronic payment notice](https://etfb.lk/wp-content/uploads/2026/04/NOTICE-Mandatory-Electronic-Payment-English.pdf)
- [EPF — Remitting contributions](https://epf.lk/?p=171)
- [EPF — FAQs for employers](https://epf.lk/?p=811)
- [Shop and Office Employees Act — consolidated 2024](https://lankalaw.net/wp-content/uploads/2025/03/Shop-and-Office-Employees-Consolidated-2024.pdf)
- [Shop and Office (Amendment) Act No. 28 of 2024](https://documents.gov.lk/view/acts/2024/5/28-2024_E.pdf)
- [WageIndicator — Compensation and working time (LK)](https://wageindicator.org/en-lk/work-in-sri-lanka/labour-law/compensation-and-working-time)
- [BIPO Times Feb 2026](https://www.biposervice.com/wp-content/uploads/2026/02/BIPO-TIMES-Feb-2026.pdf)
- [Next.js 16 release](https://nextjs.org/blog/next-16) · [Next.js 16.4](https://nextjs.org/blog/next-16-4)
- [Render Java hosting](https://render.com/hosting/java) · [Free tiers side by side (Sept 2026)](https://flaviocopes.com/hosting-free-tiers/) · [Render vs Railway vs Fly.io pricing](https://hostim.dev/blog/render-vs-railway-vs-fly-pricing/)
- [Neon free plan limits](https://neon.com/faqs/free-plan-limits-and-quotas) · [Supabase free tier limits 2026](https://automationatlas.io/answers/supabase-free-tier-limits-2026/)
- [Oracle Always Free resources](https://docs.oracle.com/iaas/Content/FreeTier/resourceref.htm) · [InfoQ: Oracle free tier limits](https://infoq.com/news/2026/07/oracle-cloud-free-tier-limits/)
- [Vercel fair use policy](https://vercel.com/docs/limits/fair-use-policy) · [Cloud Run pricing](https://cloud.google.com/run/pricing) · [AWS Free Tier credits](https://aws.amazon.com/about-aws/whats-new/2025/07/aws-free-tier-credits-month-free-plan)
