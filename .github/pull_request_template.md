## What and why
<!-- One or two sentences. Link the to-do item / issue. -->

## How to test
<!-- Steps a reviewer can follow locally. -->

## Definition of Done (docs/04-quality-and-testing.md §5)
- [ ] I read the whole diff and can explain every line
- [ ] Tests added for new behaviour, including at least one negative / authorization case
- [ ] Money: no `double`/`float`/JS `number` arithmetic; rounding comes from a rule pack
- [ ] Tenancy: new tenant-owned tables have `tenant_id`, an RLS policy and a cross-tenant test
- [ ] Authorization checked on every new endpoint / service method
- [ ] Audit events emitted for state changes; no PII or salary figures in logs
- [ ] Docs / ADR updated if behaviour or architecture changed
- [ ] CI green
