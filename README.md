# Payroll Management System (2026)

Multi-tenant, Sri Lanka–first payroll + HR SaaS with agentic AI assistants.

- **Backend:** Java 25 + Spring Boot 4 (modular monolith with Spring Modulith), PostgreSQL
- **Frontend:** Next.js 16 (UI + backend-for-frontend; no business logic)

**Phase:** Sprint 0 — foundations (see [the development to-do list](docs/07-development-todo.md)).

## Getting started
Prerequisites: JDK 25, Node.js 24 LTS + pnpm, Docker (Docker Desktop, OrbStack or similar).

```bash
# 1. Local services: PostgreSQL, Keycloak (http://localhost:8180), Gotenberg
docker compose -f infra/docker-compose.yml up -d

# 2. Backend API (http://localhost:8080)
cd backend && ./gradlew check && ./gradlew :app:bootRun

# 3. Frontend (http://localhost:3000)
cd frontend && pnpm install && pnpm dev
```

| Folder | Contents |
|---|---|
| `backend/payroll-engine` | Pure Java calculation core (`Money` value object so far) |
| `backend/rules-lk` | Sri Lanka rule packs (empty until values are expert-verified) |
| `backend/app` | Spring Boot API: security, modules, Flyway, Batch |
| `frontend` | Next.js 16 UI + BFF |
| `infra` | Docker Compose for local development |
| `.github` | CI (build, tests, secret scan), CodeQL, PR template |

Project rules for humans and AI assistants: [CLAUDE.md](CLAUDE.md).

## Planning documents
| Doc | Contents |
|---|---|
| [00 — Research](docs/00-research.md) | Sri Lanka statutory rules (APIT, EPF, ETF, minimum wage, leave/OT, gratuity, PDPA), market benchmark, tech stack, hosting options, risks |
| [01 — Product requirements](docs/01-product-requirements.md) | Personas/roles, modules, non-functional requirements, MVP cut, open questions |
| [02 — Architecture](docs/02-architecture.md) | System design, repo layout, frontend–backend integration, data model, payroll engine, load management, AI agents, hosting stages |
| [03 — Security & compliance](docs/03-security-and-compliance.md) | Threat model, backend and frontend controls, data protection, PDPA checklist, security testing |
| [04 — Quality & testing](docs/04-quality-and-testing.md) | Code standards (Java + TypeScript), test pyramid, engine invariants, test case catalogue, Definition of Done |
| [05 — Roadmap](docs/05-roadmap.md) | Phases, exit criteria, Sprint 0 backlog |
| [06 — Regulatory change management](docs/06-regulatory-change-management.md) | How budget/law changes (APIT, EPF, ETF, minimum wage…) are detected, approved, published and applied, including backdated changes |
| [07 — Development to-do list](docs/07-development-todo.md) | Setup steps vs feature steps overview, plus a step-by-step checklist from preparation to launch with "do you understand it?" checks |
| [ADRs](docs/adr/README.md) | Architecture decisions and trade-offs |
