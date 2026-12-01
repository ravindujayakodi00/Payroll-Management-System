# Frontend — Next.js 16

UI and backend-for-frontend (BFF) for the payroll system. No business rules, no database access, no tokens in the
browser — see the root `CLAUDE.md`.

Next.js 16 has API changes from older versions: read the bundled docs in `node_modules/next/dist/docs/`
(see `AGENTS.md`) before writing Next.js code.

```bash
pnpm install
cp .env.example .env.local   # then fill in values
pnpm dev                     # http://localhost:3000
pnpm lint && pnpm typecheck && pnpm test && pnpm build
```

Node.js 24 LTS is the supported version (`.nvmrc`).
