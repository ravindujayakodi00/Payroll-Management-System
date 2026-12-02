# CLAUDE.md — project rules for AI assistants and humans

Multi-tenant, Sri Lanka–first payroll + HR SaaS. Planning docs live in `docs/` — read `docs/02-architecture.md`
before changing structure, and `docs/07-development-todo.md` to see where the project is.

## Stack
- `backend/` — Java 25, Spring Boot 4.2, Spring Modulith, Gradle (Kotlin DSL, wrapper `./gradlew`), PostgreSQL, Flyway
  - `payroll-engine/` — pure Java calculation core. **No Spring, JPA, I/O, clock or randomness.**
  - `rules-lk/` — Sri Lanka rule packs (versioned, effective-dated data) + golden tests
  - `app/` — Spring Boot application; one package per Spring Modulith module under `lk.payroll.*`
- `frontend/` — Next.js 16 (App Router), TypeScript strict, pnpm. UI + backend-for-frontend only:
  **no business rules, no database access, no tokens in the browser.**
  - Next.js 16 changed APIs: read `frontend/node_modules/next/dist/docs/` (see `frontend/AGENTS.md`) before writing Next.js code.
  - Node.js 24 LTS (`frontend/.nvmrc`).
- `infra/` — Docker Compose for local Postgres, Keycloak, Gotenberg

## Commands
| Task | Command |
|---|---|
| Backend: format | `cd backend && ./gradlew spotlessApply` |
| Backend: all checks + tests | `cd backend && ./gradlew check` (Spotless, Error Prone + NullAway, SpotBugs + FindSecBugs, tests, JaCoCo, PIT) |
| Backend: mutation report | `cd backend && ./gradlew :payroll-engine:pitest` → `payroll-engine/build/reports/pitest/index.html` |
| Backend: run app | `cd backend && ./gradlew :app:bootRun` (needs `infra` services) |
| Frontend: install | `cd frontend && pnpm install` |
| Frontend: format | `cd frontend && pnpm format` |
| Frontend: lint / types / tests | `cd frontend && pnpm format:check && pnpm lint && pnpm typecheck && pnpm test` |
| Frontend: browser tests | `cd frontend && pnpm build && pnpm test:e2e` (first time: `pnpm exec playwright install chromium`) |
| Frontend: dev server | `cd frontend && pnpm dev` |
| Local services | `docker compose -f infra/docker-compose.yml up -d` (role/password changes need `down -v` first) |

## Non-negotiable rules
1. **Money:** never `double`/`float` (Java) or `number` arithmetic (TS) for money. Use `Money` (BigDecimal, explicit `RoundingMode`). Store as integer minor units.
2. **Tenancy:** every tenant-owned table has `tenant_id` + an RLS policy. Never bypass `TenantContext`. Every repository needs a cross-tenant test.
   The app connects as `payroll_app` (no DDL, not owner, no BYPASSRLS); only Flyway uses `payroll_owner`.
   Never run the app or integration tests as a table owner or superuser — they silently skip RLS.
3. **Authorization:** every controller/service entry point is protected (`@PreAuthorize` via the central `PermissionEvaluator`). Deny by default.
4. **Finalized pay runs are immutable.** Corrections = adjustment runs.
5. **Statutory rules are data** in `rules-lk`, with source citations and golden tests. Never hard-code tax bands or rates in code.
6. **AI agents propose, humans approve.** Agent tools never write payroll data directly.
7. **No secrets in git.** Use `.env` (ignored) locally and a secret manager in the cloud. `.env.example` documents variables.
8. **No PII or salary figures in logs.**

## Conventions
- Java: records for value objects/DTOs, constructor injection only, google-java-format via Spotless.
- Null safety: NullAway treats everything in `lk.payroll` as non-null unless marked `@org.jspecify.annotations.Nullable`.
- SpotBugs exclusions go in `backend/config/spotbugs/exclude.xml`, one pattern + one class each, with the reason. Prefer fixing the code.
- Module boundaries: modules talk via their public API package or domain events (Spring Modulith verifies this).
- Tests: write the failing test first for anything that calculates money. Test names describe behaviour.
- Small PRs (< ~400 changed lines), Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `chore:`).
- Every architectural decision → an ADR in `docs/adr/`.
- Items marked **[VERIFY]** in docs are unconfirmed statutory facts — do not encode them without expert sign-off.
