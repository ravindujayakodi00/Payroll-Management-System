# Architecture Decision Records

| # | Decision | Status |
|---|---|---|
| 0001 | Two applications in one monorepo: **Spring Boot backend** (modular monolith) + **Next.js frontend** (UI + BFF only). Not microservices | Accepted (v0.2) — replaces "all-in-Next.js" |
| 0002 | Multi-tenancy: shared schema with `tenant_id`, Hibernate `@TenantId` discriminator + PostgreSQL row-level security, plus app-level ABAC | Proposed |
| 0003 | Payroll engine is a pure, deterministic Java module; country rules are versioned, effective-dated data ("rule packs") | Proposed |
| 0004 | Money as integer minor units at rest, `BigDecimal` in a `Money` value object in memory, explicit rounding in rule packs | Proposed |
| 0005 | Spring Batch for pay-run calculation; JobRunr for async/scheduled jobs; Spring Modulith event publication registry as the outbox | Proposed — replaces pg-boss |
| 0006 | AI agents are proposal-only, run with the caller's permissions, and every tool call is audited; provider behind an `AiModelPort` | Proposed |
| 0007 | Spring Data JPA (Hibernate) + Flyway for aggregates; jOOQ/native SQL for reporting | Proposed — replaces Drizzle |
| 0008 | Keycloak (OIDC) + Spring Security resource server; Next.js BFF keeps tokens server-side | Proposed — replaces Better Auth |
| 0009 | Contract-first integration: springdoc OpenAPI → generated TypeScript client; breaking changes fail CI | Proposed |
| 0010 | Staged hosting: $0 dev (Vercel Hobby + Cloud Run + Neon) → paid pilot (~$25–60/month) before any real employee data | Proposed |
| 0011 | Rule-pack versions have a lifecycle (Announced ≠ Enacted), never overlap, are never edited after publishing, and backdated changes are applied via proposed adjustment runs, not by editing finalized results | Proposed |

Format for each full ADR (to be written in Sprint 0): Context → Decision → Alternatives considered → Consequences → Review trigger.

## Key trade-offs already weighed
- **Separate Spring Boot backend vs backend inside Next.js (0001):** a separate backend adds a second deployable and an API contract to maintain. In return we get Java's mature enterprise tooling (Spring Security, Spring Batch, Hibernate multi-tenancy), a clear security boundary (the frontend never touches the database), and one API that serves the web app, a future mobile app and customer integrations.
- **Modular monolith vs microservices (0001):** the team is small and domain boundaries are still forming. Spring Modulith gives enforced module boundaries and events at a fraction of the operational cost. A module (e.g. `payroll`) can be extracted into its own service later if needed.
- **Schema-per-tenant vs RLS (0002):** schema-per-tenant makes migrations across thousands of tenants painful. A discriminator column plus RLS keeps one schema and gives a database-enforced safety net. A dedicated-database option can be offered to enterprise customers later.
- **Spring Batch + JobRunr vs a message broker (0005):** both store state in Postgres, so there is no extra infrastructure at the start, and Spring Batch gives restartable, chunked pay runs out of the box. A broker (Kafka/RabbitMQ/SQS) can be introduced behind the same ports if throughput requires it.
- **Keycloak vs a managed IdP (0008):** Keycloak is free and full-featured but is another JVM service to run and patch. During the $0 stage a managed IdP free tier is acceptable; because everything is standard OIDC, switching later is a configuration change.
- **JVM vs GraalVM native image (0010):** a native image starts in well under a second and uses far less memory, which suits scale-to-zero hosting. Some libraries need extra reflection configuration; keep a regular JVM image as a fallback.
