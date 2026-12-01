# 02 — System Architecture

> Status: Draft v0.2 · 2026-12-01 · Stack: **Java Spring Boot backend + Next.js frontend** · See `adr/` for individual decisions.
>
> v0.2 change: the backend moved from Next.js server code to a separate Spring Boot service. Next.js is now the UI and a thin backend-for-frontend (BFF) layer only; it contains no business logic and has no database access.

## 1. Principles
1. **The payroll engine is a pure function.** `PayrollEngine.calculate(inputs, rulePack) → result + trace` is a plain Java module with no Spring, no database, no clock and no randomness. That makes it testable, reproducible, and safe to run in a worker, a preview or a test.
2. **Rules are data, versioned and effective-dated.** A tax band change does not require a code change.
3. **Finalized is immutable.** History is corrected by appending, never by editing.
4. **Tenant isolation in depth:** application checks + Hibernate tenant discriminator + PostgreSQL row-level security + per-tenant encryption keys for sensitive fields.
5. **AI proposes, humans dispose.** Agents have read tools and *proposal* tools; they never commit payroll changes.
6. **SOLID at module boundaries:** hexagonal (ports and adapters). Domain code depends on interfaces, not on JPA, Spring Web or the AI SDK. Boundaries are enforced by Spring Modulith and ArchUnit tests.
7. **The backend is the only source of truth.** The browser and the Next.js server never decide anything about pay, permissions or tax; they display what the API returns.

## 2. High-level view

```
 Browser / PWA
      │  HTTPS (httpOnly session cookie, no tokens in the browser)
      ▼
┌──────────────────── frontend/ — Next.js 16 ─────────────────────┐
│ proxy.ts: session check, locale, security headers              │
│ App Router UI (React Server Components, shadcn/ui)             │
│ BFF route handlers: attach access token, call API server-side  │
│ Generated, typed API client (from OpenAPI)                     │
└───────────────┬────────────────────────────────────────────────┘
                │ HTTPS + OAuth2 bearer token (server-to-server)
                ▼
┌──────────────────── backend/ — Spring Boot 4 (Java 25) ─────────┐
│ REST API /api/v1 (springdoc OpenAPI) · Spring Security          │
│   (OAuth2 resource server, method security)                     │
│ Spring Modulith modules:                                        │
│   tenancy · identity · employee · compensation · payroll ·      │
│   leave · attendance · statutory · ess · ai · audit · notify    │
│ Domain events → event publication registry (transactional       │
│   outbox)                                                       │
│ Batch: Spring Batch (pay-run calculation, partitioned)          │
│ Async/scheduled: JobRunr (PDFs, bank files, emails, agents)     │
└──────┬──────────────┬───────────────┬────────────────┬─────────┘
       ▼              ▼               ▼                ▼
 payroll-engine   PostgreSQL 17    Object storage    Claude API
 + rules-lk       (RLS, PITR,      (payslips, docs,  (agents via
 (pure Java)       read replica)    encrypted)        tool use)

 Identity provider (OIDC): Keycloak (self-hosted) or a managed
 IdP. It issues tokens; the backend validates them.
```

## 3. Repository layout (single monorepo, two toolchains)

```
backend/                          Gradle (Kotlin DSL) multi-project
  payroll-engine/                 Pure Java 25: Money, PayPeriod, CalculationStep, trace. No Spring.
  rules-lk/                       Sri Lanka rule pack: JSON tables + JSON Schema + golden tests
  app/                            Spring Boot application
    src/main/java/.../
      tenancy/                    Tenants, legal entities, plans
      identity/                   Users, memberships, roles, RBAC/ABAC policy (PermissionEvaluator)
      employee/                   Employee master, employment history, documents
      compensation/               Pay items, salary history, formula DSL
      payroll/                    Pay calendars, pay runs (state machine), results, Spring Batch jobs
      leave/  attendance/         Policies, balances, requests, OT claims
      statutory/                  EPF/ETF/APIT files, T-10, bank files, GL export
      ess/                        Employee self-service endpoints
      ai/                         Agent runner, tool registry, guardrails, proposals
      audit/                      Hash-chained audit log
      notify/                     Email/SMS/push
      shared/                     Value objects, tenant context, errors (no business logic)
    src/main/resources/db/migration/   Flyway migrations (incl. RLS policies)
  build-logic/                    Convention plugins: Checkstyle, Error Prone, SpotBugs, JaCoCo, PIT
frontend/                         pnpm + Next.js 16 (App Router, TypeScript strict)
  app/                            Routes: (auth), (admin), (ess)
  lib/api/                        Client generated from backend OpenAPI spec (openapi-typescript / orval)
  components/                     Design system (shadcn/ui, TanStack Table)
api/openapi.yaml                  Contract published by the backend build; checked for breaking changes in CI
infra/                            Docker Compose (local), Terraform/OpenTofu (cloud)
docs/
```

Dependency rules (enforced in CI):
- `payroll-engine` → JDK only (+ a decimal/JSON library). ArchUnit test fails on any `org.springframework` or `jakarta.persistence` import.
- Spring Modulith `ApplicationModules.verify()`: modules talk only through their public API packages or domain events. No reaching into another module's internals.
- `frontend` → backend only through the generated client. No direct database or business-rule code in the frontend.

## 4. Frontend ↔ backend integration
- **Auth flow (BFF pattern):** the user signs in through the identity provider (OIDC Authorization Code + PKCE). The Next.js server keeps the tokens in an encrypted, httpOnly, SameSite session; the browser only ever has the session cookie. BFF route handlers and Server Components call the Spring API with the access token server-side.
- **Contract-first:** springdoc generates `openapi.yaml` from the backend; the frontend generates a typed client from it. CI fails on breaking API changes (openapi-diff) unless the API version is bumped.
- **Errors:** RFC 9457 Problem Details from the backend, mapped to UI messages in the frontend.
- **Long operations:** pay-run calculation returns `202 Accepted` + a job resource; the UI polls or uses Server-Sent Events for progress.
- **Public API for customers** uses the same `/api/v1` endpoints with tenant-scoped API keys/OAuth clients, so there is one API, not two.

## 5. Data model (core entities)

```
tenant ─┬─ legal_entity (EPF reg no, ETF reg no, TIN)
        ├─ user ─ membership(role, scope)
        ├─ employee ─┬─ employment (effective-dated: category, grade, dept, manager)
        │            ├─ compensation (effective-dated: pay items & amounts)
        │            ├─ bank_account (encrypted, split %)
        │            └─ tax_profile (primary/secondary, residency, table selection)
        ├─ pay_item_definition (earning/deduction/employer; formula DSL; EPF/ETF/APIT applicability flags)
        ├─ pay_calendar ─ pay_period
        ├─ pay_run (status, period, rule_pack_version, input_snapshot_hash)
        │     └─ pay_result (per employee) ─ pay_result_line (amount, rule_ref, trace JSONB)
        ├─ leave_policy ─ leave_balance ─ leave_request
        ├─ attendance_record ─ overtime_claim
        ├─ document
        ├─ audit_event (append-only, hash-chained)
        └─ ai_proposal (agent, payload, status, reviewer)
rule_pack (global): country, version, effective_from/to, content JSONB, checksum, approved_by
event_publication (Spring Modulith outbox) · BATCH_* (Spring Batch job repository) · jobrunr_* tables
```

Conventions:
- Every tenant-owned table has `tenant_id`. Two layers enforce it:
  1. Hibernate `@TenantId` discriminator: every query and insert is scoped automatically from the request's `TenantContext`.
  2. PostgreSQL RLS policy `tenant_id = current_setting('app.tenant_id')::uuid`. A transaction hook runs `SET LOCAL app.tenant_id = ?` at the start of every transaction, and the app connects as a non-owner role with RLS forced. A bug in layer 1 still cannot leak data.
- Money is stored as `bigint` minor units (cents) plus a currency code; in Java it is a `Money` value object over `BigDecimal` with explicit `RoundingMode`. `double`/`float` are banned for money (Error Prone / ArchUnit rule).
- Sensitive columns (NIC, bank account no., TIN) use envelope encryption (per-tenant data key wrapped by cloud KMS) via a JPA `AttributeConverter`, with a **blind index** (HMAC) column for exact-match search.
- UUID v7 primary keys (time-ordered, index-friendly).
- Schema changes only through Flyway; expand → migrate → contract for zero-downtime deploys.

## 6. Payroll engine design
- **Input:** employee snapshot (employment, compensation, tax profile), period, attendance/OT/leave aggregates, YTD figures, rule pack.
- **Pipeline (Chain of Responsibility + Strategy):**
  `Earnings → Pro-ration → Overtime → Gross → EPF/ETF base → EPF/ETF → Taxable income → APIT → Other deductions (loans, advances) → Net → Validations`
- Each step implements `CalculationStep` and is registered by the rule pack, so a new country = a new rule pack + steps, with no engine changes (Open/Closed).
- Value objects are Java `record`s (immutable, validated in compact constructors): `Money`, `Rate`, `PayPeriod`, `EffectiveDateRange`, `Nic`.
- The **formula DSL** for custom pay items is a small parsed expression language (whitelisted functions, no reflection, no script engines).
- **Rounding policy** is explicit in the rule pack (e.g. APIT per IRD table, EPF to the cent).
- **Output:** lines + full trace + validation findings (error / warning / info).
- **Determinism test:** the same inputs and rule-pack checksum must produce a byte-identical result hash.
- **Rule-pack versions** have a lifecycle (Draft → Announced → In Review → Enacted → Active → Superseded / Withdrawn). Only Enacted/Active versions are used for real pay runs; selection is by the pay period's date. Budget changes, backdated corrections and adjustment runs are covered in `06-regulatory-change-management.md`.
- **Pay-run state machine** lives in the `payroll` module: Draft → Calculating → Calculated → In Review → Approved → Finalized → Paid. Illegal transitions throw; maker ≠ checker is checked on approve.

## 7. Load management (month-end peak)
- **Pay-run calculation = a Spring Batch job** with a partitioned step: the employee list is split into partitions (e.g. 200 employees each) processed in parallel; each chunk writes results in its own transaction.
- **Restartable and idempotent:** Spring Batch's job repository records progress, so a crashed run resumes from the last committed chunk. Result rows are upserted on `(pay_run_id, employee_id)`.
- **One active calculation per pay run:** enforced by a unique job parameter + a DB lock on the pay run row.
- **Fair scheduling:** an admission controller limits concurrent pay runs per tenant and globally, so one 20,000-employee tenant cannot starve small tenants.
- **Virtual threads** (Java 21+) for I/O-bound request handling; a bounded platform-thread pool for CPU-bound calculation; HikariCP pool sized to the database's capacity.
- **Workers scale horizontally:** the same Spring Boot image runs in an `api` profile and a `worker` profile. Worker instances scale on queue depth / pending batch jobs.
- **Reads** for reports/analytics go to a read replica; heavy exports run as jobs and are delivered as files.
- **API rate limiting** per tenant and per API key (Bucket4j with a Postgres or Redis backend).
- **Capacity tests** with k6 simulate the peak (see the QA doc); SLO alerts on batch latency.

## 8. Agentic AI architecture
```
User / schedule ──▶ Agent Runner (ai module)
                     ├ System prompt + tenant policy
                     ├ Tool registry (Java methods with JSON Schema) ── each tool re-checks the caller's permissions
                     │    read tools: getPayRunSummary, getVariance, getEmployee (masked), searchPolicy
                     │    proposal tools: proposeAdjustment, proposeRulePackChange, draftEmployeeRecord
                     ├ Guardrails: PII redaction, injection-safe document handling, token/cost budget per tenant
                     └ Audit: every prompt, tool call and output stored (with retention policy)
                                  │
                                  ▼
                       ai_proposal (pending) ──▶ human review UI ──▶ normal use case (with authz + audit)
```
- Implementation: Spring AI (Anthropic chat model + tool calling) or the official Anthropic Java SDK, behind an `AiModelPort` interface so the provider can be swapped.
- Agents run **as the requesting user** (delegated permissions); scheduled agents run as a scoped service identity.
- Retrieval: pgvector in the same Postgres, tenant-partitioned with RLS; the global labour-law corpus is separate and versioned.
- Uploaded documents and web content are treated as **untrusted data**; agents cannot follow instructions found in them.
- Model routing: Sonnet-class model for reasoning agents, Haiku-class for extraction/classification; prompt caching for large policy contexts.
- Evals: golden question sets per agent run in CI (accuracy, citation correctness, refusal when out of scope, tenant-leak tests).

## 9. Cross-cutting backend concerns
| Concern | Choice |
|---|---|
| Security | Spring Security 7: OAuth2 resource server (JWT), `@PreAuthorize` + custom `PermissionEvaluator` for ABAC, CORS locked to the frontend origin |
| Identity provider | Keycloak (MFA, WebAuthn/passkeys, SAML/OIDC brokering for enterprise SSO). For the $0 stage, a managed IdP free tier is acceptable; OIDC keeps it swappable |
| Validation | Jakarta Bean Validation on DTOs; domain invariants in value objects |
| Mapping | MapStruct (compile-time, no reflection) |
| Persistence | Spring Data JPA (Hibernate 7) for aggregates; jOOQ or native SQL for reporting queries |
| Migrations | Flyway |
| Events | Spring Modulith application events + event publication registry (outbox) |
| Jobs | Spring Batch (pay runs), JobRunr (async/scheduled jobs) |
| PDFs | HTML templates → PDF via a Gotenberg (headless Chromium) container, for correct Sinhala/Tamil text shaping |
| Observability | Spring Boot Actuator + Micrometer → OpenTelemetry (traces, metrics); structured JSON logs with PII redaction; Sentry for errors |
| API docs | springdoc-openapi |

## 10. Deployment and hosting

Both services ship as containers (backend as a GraalVM native image where possible; JVM image as fallback), so they can move between providers without code changes.

| Stage | Frontend | Backend | Database | Approx. cost |
|---|---|---|---|---|
| **1. Dev / demo** (no real data) | Vercel Hobby (non-commercial use only) | Google Cloud Run free tier, scale to zero, native image for fast cold starts | Neon free tier | $0 |
| **1b. Alternative** | All on one Oracle Cloud Always Free ARM VM (2 OCPU / 12 GB) with Docker Compose: Next.js, Spring Boot, Postgres, Keycloak | | | $0 (you run the server) |
| **2. Pilot** (real payroll data) | Vercel Pro | Cloud Run with min 1 API instance + worker instance (no cold start on payday) | Paid managed Postgres with PITR (Neon paid / Cloud SQL) | ~$25–60/month |
| **3. Production** | Vercel Pro/Enterprise or container | Cloud Run / GKE or AWS ECS, autoscaled workers | Cloud SQL / RDS HA + read replica | Scales with tenants |

Notes:
- Choose the Singapore or Mumbai region for latency; confirm against the PDPA cross-border transfer rules before real data goes in.
- Free tiers are never used for real employee data: no SLA, no point-in-time recovery, servers sleep, databases pause.
- Scale-to-zero kills background work, so the worker always has at least one instance from Stage 2, or pay runs run as Cloud Run Jobs.
- Environments: local (Docker Compose) → preview (per PR) → staging (anonymized data) → production.
- CI/CD: GitHub Actions with path filters (backend/frontend), required checks, blue/green or rolling deploys.
