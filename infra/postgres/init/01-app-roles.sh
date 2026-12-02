#!/bin/sh
# Runs once, when the Postgres data volume is first created (local Docker Compose AND the
# Testcontainers database used by integration tests — see TestcontainersConfiguration).
#
# Two roles, least privilege (docs/02-architecture.md §5, docs/adr ADR 0002):
#   payroll_owner — owns the schema objects; used ONLY by Flyway to run migrations.
#   payroll_app   — used by the running application. Can read/write rows, cannot change the
#                   schema, is not a superuser and cannot bypass row-level security (RLS).
# Table owners and superusers skip RLS, so the app must never connect as either.
#
# In cloud environments these roles are created by infrastructure code, not this script.
set -eu

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" \
  -v db="$POSTGRES_DB" \
  -v owner_password="${PAYROLL_OWNER_PASSWORD:-payroll_owner_dev}" \
  -v app_password="${PAYROLL_APP_PASSWORD:-payroll_app_dev}" <<'SQL'
CREATE ROLE payroll_owner LOGIN PASSWORD :'owner_password'
  NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS;
CREATE ROLE payroll_app LOGIN PASSWORD :'app_password'
  NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS;

GRANT CONNECT ON DATABASE :"db" TO payroll_owner, payroll_app;

-- Only the owner may create tables. The app may only use what exists.
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
GRANT USAGE, CREATE ON SCHEMA public TO payroll_owner;
GRANT USAGE ON SCHEMA public TO payroll_app;
SQL
