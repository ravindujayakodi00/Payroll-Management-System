# 03 — Security, Privacy and Compliance Plan

> Status: Draft v0.2 · 2026-12-01 · Baseline: OWASP ASVS 5.0 L2 (L3 for auth, payroll, AI tools) · Stack: Spring Boot API + Next.js BFF

## 1. Threat model (STRIDE highlights)
| Threat | Example | Controls |
|---|---|---|
| Spoofing | Credential stuffing on payroll admin | MFA mandatory for payroll roles, passkeys, rate limiting, breached-password check, anomaly alerts |
| Tampering | Admin edits a finalized pay run; insider changes bank account before payday | Immutable finalized runs, maker-checker, bank-detail changes require re-auth + approval + cooling-off period + employee notification |
| Repudiation | "I didn't approve that" | Hash-chained audit log with actor, IP, user agent, before/after diff |
| Information disclosure | Cross-tenant leak (IDOR); salary visible to wrong manager | RLS + app-level ABAC, automated cross-tenant tests, field-level encryption, masked display by default |
| Denial of service | Month-end overload, expensive report queries | Queue isolation, per-tenant quotas, statement timeouts, WAF |
| Elevation of privilege | Employee calls an admin API endpoint directly; prompt injection makes an agent call a write tool | Authorization in every action, agents limited to the caller's permissions and proposal-only tools |

## 2. Application security controls

### Backend (Spring Boot) — the security boundary
- **Authentication:** Spring Security OAuth2 resource server; validate JWT signature, issuer, audience and expiry; short-lived access tokens.
- **Authorization:** central `PermissionEvaluator` (`can(actor, action, resource)`) used via `@PreAuthorize` on every service method; deny by default; unit-tested policy matrix. An ArchUnit rule fails the build if a public controller method has no security annotation.
- **Input:** Jakarta Bean Validation on every DTO (API, AI tool calls, file imports); reject unknown JSON fields; CSV-injection escaping in exports.
- **Persistence:** parameterized queries only (JPA/jOOQ); no string-built SQL; Semgrep rule blocks it.
- **Mass assignment:** request DTOs are separate from JPA entities (MapStruct mapping), never bind requests to entities directly.
- **Formula DSL:** sandboxed parser/evaluator (whitelist of functions); no `ScriptEngine`, reflection or SpEL on user input.
- **Deserialization:** Jackson default typing disabled; no Java native serialization.
- **Actuator:** only `health` exposed publicly; everything else on a separate management port behind auth.
- **Errors:** RFC 9457 Problem Details without stack traces or internal IDs.

### Frontend (Next.js BFF)
- Tokens never reach the browser: the Next.js server keeps them in an encrypted, httpOnly, `Secure`, `SameSite=Lax` session.
- BFF route handlers and Server Actions are treated as public endpoints: check the session, add CSRF protection, and forward to the API, which still makes every authorization decision.
- No secrets in client bundles (`server-only` imports; only `NEXT_PUBLIC_` variables are public, and none of them are secrets).
- **Headers:** CSP (nonce-based), HSTS, X-Content-Type-Options, frame-ancestors none, Referrer-Policy. CORS on the API allows only the frontend origin.

### Shared
- **Files:** type sniffing, size limits, malware scan, stored privately, served by short-lived signed URLs.
- **Secrets:** cloud secret manager, rotation, short-lived DB credentials where possible.
- **Dependencies / supply chain:** Gradle and pnpm lockfiles + Gradle dependency verification, Renovate, OWASP Dependency-Check / `pnpm audit`, Socket or similar for malicious npm packages, SBOM (CycloneDX) per release for both apps, signed container images, GitHub Actions pinned by SHA.

## 3. Data protection
| Data | Classification | Protection |
|---|---|---|
| NIC, TIN, bank account no. | Restricted | Envelope encryption (per-tenant DEK, KMS KEK) + blind index; masked in UI (`••••1234`) |
| Salary, pay results | Confidential | RLS, ABAC (only scoped roles), encrypted at rest (DB + backups) |
| Medical/leave reasons | Sensitive personal data | Minimal capture, restricted visibility |
| Audit log | Confidential | Append-only role, hash chain, WORM backup |

- TLS 1.2+ everywhere; DB encryption at rest; backups encrypted and restore-tested.
- Logs and traces never contain PII or salary figures (structured logging with a redaction allowlist).
- AI: send the minimum necessary data; mask identifiers where possible; use provider settings that exclude our data from training and set retention per our policy.

## 4. PDPA (Act No. 9 of 2022, as amended by No. 22 of 2025) — readiness checklist (in force 1 Jan 2027)
- [ ] Role mapping: tenant = controller, we = processor; Data Processing Agreement template
- [ ] Record of processing activities
- [ ] Lawful basis per processing purpose (contract/legal obligation for payroll)
- [ ] Privacy notice for employees (tenant-customizable) and for our own users
- [ ] Data-subject request tooling: access/export, rectification, erasure/restriction (with statutory-retention exceptions)
- [ ] Retention schedule per data class and automated deletion jobs
- [ ] Breach response runbook and notification timelines **[VERIFY timelines in Act/regulations]**
- [ ] Cross-border transfer assessment for hosting region and AI sub-processors
- [ ] Sub-processor list published (cloud, email, SMS, AI provider)
- [ ] DPO appointed / contact published
- [ ] DPIA for high-risk processing (AI agents over employee data)

## 5. Payroll-specific compliance controls
- Rule-pack releases require: primary-source citations, golden tests passing, expert sign-off, and dual approval to publish.
- Minimum-wage and statutory-floor validations block approval.
- Statutory deadlines calendar (EPF/ETF due dates, APIT remittance, T-10 issuance) with reminders.
- Reproducibility: finalized runs store the input snapshot + rule-pack checksum.

## 6. Security testing program
- SAST: CodeQL (Java + TypeScript), SpotBugs + FindSecBugs, Semgrep (custom rules: controller methods without `@PreAuthorize`, string-built SQL, `double`/`float` money ops, BFF handlers without a session check).
- Secret scanning: gitleaks pre-commit and CI.
- DAST: OWASP ZAP baseline against preview/staging.
- Cross-tenant test suite (must stay green): every repository method is exercised with a foreign tenant context and must return nothing.
- AI red-team suite: prompt injection via uploaded documents, data exfiltration attempts, privilege escalation through tools.
- Third-party pen test before GA, then annually; bug bounty after GA.
