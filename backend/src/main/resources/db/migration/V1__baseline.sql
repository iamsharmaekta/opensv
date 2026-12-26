-- Phase 1 baseline. Later phases add control-plane tables in new versions.
CREATE TABLE platform_metadata (
    id UUID PRIMARY KEY,
    schema_name VARCHAR(64) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO platform_metadata (id, schema_name)
VALUES ('00000000-0000-0000-0000-000000000001', 'opensv');
