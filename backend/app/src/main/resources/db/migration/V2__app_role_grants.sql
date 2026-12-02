-- Runs as the migration owner (payroll_owner). Gives the runtime role (${appRole}) row-level
-- access to application tables — read and write rows only, never change the schema.
-- See infra/postgres/init/01-app-roles.sh for how the two roles are created.

-- Tables and sequences that already exist (V1).
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO ${appRole};
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO ${appRole};

-- Every table and sequence the owner creates in later migrations gets the same grants automatically.
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO ${appRole};
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO ${appRole};

-- The app must never read or tamper with the migration history.
REVOKE ALL ON ${flyway:table} FROM ${appRole};
