# 05 — Delivery Roadmap

> Status: Draft v0.2 · 2026-12-01 · 2-week sprints; estimates assume a small team (3–5 engineers + QA + part-time payroll/legal expert). Adjust after the team is sized.

| Phase | Sprints | Goal | Exit criteria |
|---|---|---|---|
| **0. Foundations** | 1–2 | Monorepo (Gradle backend + pnpm frontend), CI/CD, quality gates, Keycloak + Spring Security + Next.js BFF login, tenancy skeleton, RLS, audit log, OpenAPI client generation, design system | Sign up → create tenant → invite user with role; cross-tenant test suite green; Spring Modulith/ArchUnit checks green; $0 dev environment deployed (Vercel Hobby + Cloud Run + Neon) |
| **1. Core HR** | 3–5 | Employee master, effective-dated employment/compensation, encryption of sensitive fields, documents, CSV import | HR can onboard 1,000 employees via import; masked display; audit trail complete |
| **2. Payroll engine (LK)** | 6–10 | Pure Java engine, rule-pack format, LK pack (APIT Table 01, EPF, ETF, min wage), pay items + DSL, pay-run state machine, Spring Batch partitioned calculation, payslips (Gotenberg), rule-pack versioning + publish workflow (expert and reviewer approval, tenant notifications) | Golden test set signed off by a payroll expert; 10k-employee run < 5 min; maker-checker enforced; PIT mutation score ≥ 80% on the engine |
| **3. Time & leave** | 11–13 | Leave policies with statutory floors, accruals, holiday calendar, attendance import, OT claims → payroll | Leave and OT flow end-to-end into a pay run |
| **4. Outputs & ESS** | 14–16 | Bank files (2 banks), EPF/ETF e-returns, APIT schedule, T-10, GL export, ESS web (payslips, leave, profile requests), Sinhala UI, backdated-change adjustment runs and what-if simulation | Files accepted in bank/CBSL/ETFB test uploads; ESS usable on mobile; a backdated APIT change produces a correct adjustment run |
| **5. AI agents (v1)** | 17–19 | Agent runtime, tool registry, guardrails, evals; Pay-run Copilot; HR Policy Assistant | Eval thresholds met; red-team suite green; DPIA done |
| **6. Hardening & beta** | 20–22 | Move to paid Stage 2 hosting (always-on worker, managed Postgres with PITR), load tests at peak, pen test, PDPA checklist complete, runbooks, DR drill, pilot with 3–5 design-partner companies running a parallel payroll | 2 consecutive parallel runs matching the incumbent system; no high/critical findings open |
| **GA** | — | Public launch | — |

**Post-GA:** Wages Board sectors and weekly/daily pay, Tamil, Compliance Watch agent, Insights agent, Document Intake, biometric integrations, native mobile app, accounting connectors, SSO, open API marketplace, second country pack.

The detailed, tickable checklist for every phase is in `07-development-todo.md`.

## Immediate next steps (Sprint 0 backlog)
1. Confirm open questions in PRD §6 (region, banks, sectors, pricing).
2. Engage a Sri Lankan payroll/tax consultant to verify every **[VERIFY]** item in `00-research.md` and produce the golden test spreadsheet.
3. Obtain official file specs: CBSL EPF e-return, ETFB e-return, target banks' salary-file formats.
4. Scaffold the monorepo:
   - `backend/`: Gradle (Kotlin DSL), Java 25, Spring Boot 4, Spring Modulith, Spring Security, Spring Data JPA, Flyway, Spring Batch, JobRunr, springdoc; modules `payroll-engine`, `rules-lk`, `app`; JUnit 5, jqwik, PIT, ArchUnit, Testcontainers.
   - `frontend/`: pnpm, Next.js 16, TypeScript strict, shadcn/ui, generated OpenAPI client, Vitest, Playwright.
   - `infra/`: Docker Compose with Postgres, Keycloak, Gotenberg for local development.
5. Write the full ADRs listed in `adr/README.md`.
6. Set up GitHub repo, branch protection, CI pipeline (path-filtered backend/frontend jobs), CodeQL, gitleaks, Renovate.
7. Set up the $0 dev environment: Vercel Hobby (frontend), Cloud Run (backend native image), Neon (database).
